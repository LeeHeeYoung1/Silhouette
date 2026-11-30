package com.app.silhouette.matching;

import org.springframework.stereotype.Service;

import com.app.silhouette.ticket.TicketDAO;

/*
 * 이상형 매칭권
 *  - 하루 무료 3번(SYS_MATCHING_CONFIG.IDEAL_DAILY_FREE로 변경 가능), 매일 0시 초기화
 *  - 무료를 다 쓰면 구매한 매칭권(TICKET_LEDGER 잔액)을 1장씩 사용
 *  - 매칭이 "성사될 때" 두 사람 모두 차감 (대기·취소만 하면 차감 없음)
 *  - 별도 사용 기록 테이블 없이 계산:
 *      오늘 쓴 무료 = 오늘 성사된 내 이상형 매칭 수 - 오늘 구매 매칭권 사용 수
 */
@Service
public class IdealTicketService {

    private final IdealMatchingDAO dao;
    private final TicketDAO ticketDAO;

    IdealTicketService(IdealMatchingDAO dao, TicketDAO ticketDAO) {
        this.dao = dao;
        this.ticketDAO = ticketDAO;
    }

    // 잔여 매칭권 (조회용, 잠금 없음)
    public IdealTicketDTO summary(int memberSeq) {
        int limit = dao.selectDailyFreeLimit();
        int freeUsed = dao.countTodayMatches(memberSeq) - dao.countTodayPaidUses(memberSeq);
        int paid = ticketDAO.selectLatestTicketBalance((long) memberSeq);
        return new IdealTicketDTO(limit, Math.max(0, freeUsed), paid);
    }

    // 매칭 확정 트랜잭션 안에서 호출: 회원 지갑을 잠가 동시에 같은 잔액으로 계산되지 않게 함
    // (결제·환불과 같은 MEMBER_WALLET 행 잠금을 사용 → 사용 중 환불로 잔액이 꼬이지 않음)
    public void lock(int memberSeq) {
        ticketDAO.createWalletIfAbsent((long) memberSeq);
        ticketDAO.selectWalletForUpdate((long) memberSeq);
    }

    // 매칭 1번 차감 (lock 이후, 매칭 이력 INSERT 전에 호출)
    // 무료가 남았으면 아무것도 기록하지 않음 (이상형 매칭 이력 자체가 무료 사용 기록)
    // 무료를 다 썼으면 구매 매칭권 1장 사용 기록
    public void consume(int memberSeq, IdealTicketDTO ticket) {
        if (ticket.getDailyRemaining() > 0) {
            return;
        }
        dao.insertTicketUse(memberSeq, ticket.getPaidTickets() - 1);
    }
}
