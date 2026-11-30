package com.app.silhouette.blind;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.app.silhouette.matching.IdealMatchingDAO;

// 블라인드 대기열: 대기 중 매칭권이 없어진 사람 처리 (DB 없이 가짜로 대체)
class BlindServiceTest {
    BlindDAO dao; BlindChatService chat; SimpMessagingTemplate mt; IdealMatchingDAO idealDao; BlindService svc;

    @BeforeEach void setUp() {
        dao = mock(BlindDAO.class); chat = mock(BlindChatService.class);
        mt = mock(SimpMessagingTemplate.class); idealDao = mock(IdealMatchingDAO.class);
        svc = new BlindService(dao, chat, mt, idealDao);
        when(chat.isMatchingEnabled()).thenReturn(true);
        when(dao.selectActiveRoomSeq(anyLong())).thenReturn(null);   // 진행 중인 방 없음 (Mockito 기본값 0L 방지)
        when(chat.checkMatchLimit(anyString())).thenReturn(new MatchLimitStatusDTO(3, 0, 3, 0, true));
        member("f1", 1L, "FEMALE");
        member("f2", 2L, "FEMALE");
        member("m1", 10L, "MALE");
    }

    void member(String loginId, long seq, String gender) {
        BlindQueueMemberDTO m = new BlindQueueMemberDTO();
        m.setMemberSeq(seq); m.setGender(gender);
        when(dao.selectQueueMember(loginId)).thenReturn(m);
    }

    BlindRoomDTO room(long seq) {
        BlindRoomDTO r = new BlindRoomDTO();
        r.setBlindChatRoomSeq(seq);
        return r;
    }

    void verifyNotified(String loginId, String status) {
        verify(mt).convertAndSend(eq("/sub/user/" + loginId + "/match"),
                (Object) argThat(p -> p instanceof Map<?, ?> m && status.equals(m.get("status"))));
    }

    @Test void partnerWithoutTicketIsRemovedAndNextCandidateIsMatched() {
        svc.joinQueue("f1", "s1");                       // f1 대기 (그 사이 매칭권이 없어짐)
        svc.joinQueue("f2", "s2");                       // f2 대기
        when(chat.createRoom(1L, 10L)).thenThrow(new BlindNoTicketException(1L));
        when(chat.createRoom(2L, 10L)).thenReturn(room(500L));

        svc.joinQueue("m1", "s3");

        verifyNotified("f1", "NO_TICKET");               // 매칭권 없는 f1만 대기 종료
        verifyNotified("f2", "MATCHED");                 // m1은 다음 후보 f2와 매칭
        verifyNotified("m1", "MATCHED");
        assertFalse(svc.isWaiting(1L));
        assertFalse(svc.isWaiting(10L));
    }

    @Test void meWithoutTicketLeavesPartnerWaiting() {
        svc.joinQueue("f1", "s1");
        when(chat.createRoom(1L, 10L)).thenThrow(new BlindNoTicketException(10L));

        svc.joinQueue("m1", "s3");

        verifyNotified("m1", "NO_TICKET");               // 매칭권 없는 나만 대기 종료
        assertTrue(svc.isWaiting(1L));                   // 상대는 계속 대기
        assertFalse(svc.isWaiting(10L));
    }

    @Test void otherFailureKeepsBothWaiting() {
        svc.joinQueue("f1", "s1");
        when(chat.createRoom(1L, 10L)).thenThrow(new RuntimeException("DB 오류"));

        svc.joinQueue("m1", "s3");

        assertTrue(svc.isWaiting(1L));
        assertTrue(svc.isWaiting(10L));
    }

    @Test void blindJoinWhileIdealWaitingIsBusy() {
        when(idealDao.selectQueueStatus(10)).thenReturn("WAITING");

        svc.joinQueue("m1", "s3");

        verifyNotified("m1", "BUSY");
        assertFalse(svc.isWaiting(10L));
    }
}
