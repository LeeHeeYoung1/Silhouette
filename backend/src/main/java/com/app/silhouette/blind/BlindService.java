package com.app.silhouette.blind;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.app.silhouette.matching.IdealMatchingDAO;

/*
 * 블라인드 랜덤 매칭 대기열 (메모리)
 *  - 이성끼리만, 서로 차단한 사이는 제외, 먼저 온 순서대로 매칭
 *  - 웹소켓 연결이 끊기면 대기열에서 제거
 *  - 서버를 재시작하면 대기열은 비워짐 (진행 중인 방은 DB에 있어서 영향 없음,
 *    대기 중이던 화면은 재연결 시 다시 등록 요청을 보냄)
 *
 * 매칭 결과 알림: /sub/user/{loginId}/match → { status: 'MATCHED', roomSeq }
 *   (익명 유지를 위해 상대 정보는 보내지 않음)
 */
@Service
public class BlindService {

    private static final Logger log = LoggerFactory.getLogger(BlindService.class);

    // 대기 중인 회원 (loginId → 정보), 들어온 순서 유지
    private final Map<String, Waiting> queue = new LinkedHashMap<>();

    private final BlindDAO dao;
    private final BlindChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final IdealMatchingDAO idealDao;

    public BlindService(BlindDAO dao, BlindChatService chatService, SimpMessagingTemplate messagingTemplate,
            IdealMatchingDAO idealDao) {
        this.dao = dao;
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
        this.idealDao = idealDao;
    }

    static final String NO_TICKET_MESSAGE = "오늘 무료 매칭을 모두 사용했습니다. 이용권을 구매해 주세요.";
    static final String BUSY_MESSAGE ="이상형 매칭이 진행 중이에요. 이상형 매칭을 먼저 취소해 주세요.";

    // 블라인드 매칭 대기 중인지 (이상형 매칭 신청 시 동시 진행 막기용)
    public boolean isWaiting(long memberSeq) {
        synchronized (queue) {
            return queue.values().stream().anyMatch(w -> w.memberSeq() == memberSeq);
        }
    }

    private record Waiting(String loginId, long memberSeq, String gender, String sessionId) {
    }

    // =========================================================
    // 대기열 등록 → 조건 맞는 상대가 있으면 바로 매칭
    // =========================================================
    public void joinQueue(String loginId, String sessionId) {
        if (!chatService.isMatchingEnabled()) {
            messagingTemplate.convertAndSend("/sub/user/" + loginId + "/match",
                    (Object) Map.of("status", "MAINTENANCE", "message", "현재 블라인드 매칭 시스템 점검 중입니다."));
            return;
        }

        // 블라인드 매칭 일일 무료 횟수 및 이용권 잔여 서버 검증
        MatchLimitStatusDTO limit = chatService.checkMatchLimit(loginId);
        if (limit.getRemainingFreeCount() <= 0 && limit.getTicketBalance() <= 0) {
            notifyNoTicket(loginId);
            return;
        }

        BlindQueueMemberDTO member = dao.selectQueueMember(loginId);
        if (member == null) {
            return;
        }

        // 진행 중인 블라인드 대화가 있으면 그 방으로 다시 보냄 (새로고침·재접속)
        Long activeRoom = dao.selectActiveRoomSeq(member.getMemberSeq());
        if (activeRoom != null) {
            notifyMatched(loginId, activeRoom);
            return;
        }

        synchronized (queue) {
            // 이상형 매칭 대기(또는 매칭 결과 수신 전)면 블라인드 매칭을 같이 돌리지 않음
            // 대기열 잠금 안에서 확인 → 이상형 신청 쪽(등록 후 isWaiting 확인)과 동시에 둘 다 통과할 수 없음
            if (idealDao.selectQueueStatus(member.getMemberSeq().intValue()) != null) {
                queue.remove(loginId);
                messagingTemplate.convertAndSend("/sub/user/" + loginId + "/match",
                        (Object) Map.of("status", "BUSY", "message", BUSY_MESSAGE));
                return;
            }

            queue.remove(loginId);   // 재등록이면 세션 정보만 갱신 (순서는 맨 뒤로)
            Waiting me = new Waiting(loginId, member.getMemberSeq(), member.getGender(), sessionId);

            // 상대가 매칭권이 없으면 그 상대만 빼고 다음 후보로 (매 회 후보를 대기열에서 빼므로 반드시 끝남)
            while (true) {
                Waiting partner = findPartner(me);
                if (partner == null) {
                    queue.put(loginId, me);
                    log.info("블라인드 대기열 등록 - 대기 인원: {}", queue.size());
                    return;
                }

                queue.remove(partner.loginId());
                try {
                    // 먼저 기다리던 사람이 슬롯 1
                    BlindRoomDTO room = chatService.createRoom(partner.memberSeq(), me.memberSeq());
                    notifyMatched(partner.loginId(), room.getBlindChatRoomSeq());
                    notifyMatched(me.loginId(), room.getBlindChatRoomSeq());
                    log.info("블라인드 매칭 성공 - room {}", room.getBlindChatRoomSeq());
                    return;
                } catch (BlindNoTicketException e) {
                    // 대기 중에 매칭권이 없어짐(환불, 이상형 매칭에서 사용 등)
                    // → 매칭권이 없는 사람만 대기 종료, 나머지는 계속 매칭 (트랜잭션 롤백이라 차감은 없음)
                    if (e.getMemberSeq() == partner.memberSeq()) {
                        notifyNoTicket(partner.loginId());
                        log.info("블라인드 대기자 매칭권 없음 → 대기열에서 제거");
                        continue;                       // 나는 다른 후보 탐색
                    }
                    queue.put(partner.loginId(), partner);   // 상대는 그대로 대기
                    notifyNoTicket(me.loginId());
                    return;
                } catch (RuntimeException e) {
                    // 그 밖의 방 생성 실패 → 두 사람 모두 대기열에 다시 넣어 다음 기회에 매칭
                    queue.put(partner.loginId(), partner);
                    queue.put(me.loginId(), me);
                    log.error("블라인드 방 생성 실패", e);
                    return;
                }
            }
        }
    }

    private void notifyNoTicket(String loginId) {
        messagingTemplate.convertAndSend("/sub/user/" + loginId + "/match",
                (Object) Map.of("status", "NO_TICKET", "message", NO_TICKET_MESSAGE));
    }
    }

    // 이성 + 차단 관계 아님 → 가장 먼저 온 사람
    private Waiting findPartner(Waiting me) {
        Iterator<Waiting> it = queue.values().iterator();
        while (it.hasNext()) {
            Waiting w = it.next();
            if (w.memberSeq() == me.memberSeq()) continue;
            if (!isOppositeGender(w.gender(), me.gender())) continue;
            if (dao.isBlocked(me.memberSeq(), w.memberSeq())) continue;
            return w;
        }
        return null;
    }

    private boolean isOppositeGender(String g1, String g2) {
        if (g1 == null || g2 == null) return false;
        boolean m1 = "MALE".equalsIgnoreCase(g1) || "M".equalsIgnoreCase(g1);
        boolean m2 = "MALE".equalsIgnoreCase(g2) || "M".equalsIgnoreCase(g2);
        return m1 != m2;
    }

    // =========================================================
    // 대기 취소 / 연결 끊김
    // =========================================================
    public void cancelQueue(String loginId) {
        synchronized (queue) {
            if (queue.remove(loginId) != null) {
                log.info("블라인드 대기 취소 - 남은 인원: {}", queue.size());
            }
        }
    }

    // 웹소켓 연결이 끊기면 그 연결로 대기 중이던 회원 제거
    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        synchronized (queue) {
            queue.values().removeIf(w -> w.sessionId().equals(sessionId));
        }
    }

    private void notifyMatched(String loginId, long roomSeq) {
        messagingTemplate.convertAndSend("/sub/user/" + loginId + "/match",
                (Object) Map.of("status", "MATCHED", "roomSeq", roomSeq));
    }
}
