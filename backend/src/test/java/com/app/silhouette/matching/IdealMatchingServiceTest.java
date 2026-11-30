package com.app.silhouette.matching;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.*;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.app.silhouette.blind.BlindService;

// 이상형 매칭: 대기 중 상태 확인 때 재탐색 + 대기 시간 전달 (DB 없이 가짜로 대체)
class IdealMatchingServiceTest {
    IdealMatchingDAO dao; IdealMatchingService service; IdealTicketService tickets; TransactionTemplate tx; BlindService blind;

    @BeforeEach void setUp() {
        dao = mock(IdealMatchingDAO.class);
        tickets = mock(IdealTicketService.class);
        tx = mock(TransactionTemplate.class);
        blind = mock(BlindService.class);
        service = new IdealMatchingService(dao, tx, tickets, blind);
        when(tickets.summary(anyInt())).thenReturn(new IdealTicketDTO(3, 0, 0));   // 기본: 무료 3회 남음
        when(dao.selectMemberSeqByLoginId("a")).thenReturn(1);
        when(dao.countProfile(1)).thenReturn(1);
    }

    @Test void startSearchesWithZeroWait() {
        when(dao.selectQueueStatus(1)).thenReturn(null, "WAITING");
        assertEquals("WAITING", service.start("a").getStatus());
        verify(dao).insertQueue(1);
        verify(dao).selectCandidate(1, 0L);
    }

    @Test void statusWhileWaitingSearchesAgain() {
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        assertEquals("WAITING", service.status("a").getStatus());
        verify(dao).selectCandidate(eq(1), anyLong());   // 예전에는 대기 중이면 다시 찾지 않았음
    }

    // ----- 나간 대기자 정리 -----
    long now = 1_000_000L;

    @Test void staleWaitingIsRemovedAfterNoPolling() {
        service.clock = () -> now;
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        service.status("a");                                   // 마지막 확인
        when(dao.selectWaitingMembers()).thenReturn(List.of(1));

        now += IdealMatchingService.STALE_MILLIS - 1000;       // 아직 기준 안 넘음
        service.removeStaleWaiting();
        verify(dao, never()).deleteWaitingQueue(1);

        now += 2000;                                           // 기준 넘김
        service.removeStaleWaiting();
        verify(dao).deleteWaitingQueue(1);
    }

    @Test void pollingKeepsWaiting() {
        service.clock = () -> now;
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        when(dao.selectWaitingMembers()).thenReturn(List.of(1));
        for (int i = 0; i < 60; i++) {                         // 3초마다 확인 × 3분
            now += 3000;
            service.status("a");
            service.removeStaleWaiting();
        }
        verify(dao, never()).deleteWaitingQueue(1);
    }

    @Test void unknownWaitingStartsTimerFirst() {                // 서버 재시작 직후: 바로 지우지 않음
        service.clock = () -> now;
        when(dao.selectWaitingMembers()).thenReturn(List.of(2));
        service.removeStaleWaiting();
        verify(dao, never()).deleteWaitingQueue(2);
        now += IdealMatchingService.STALE_MILLIS + 1;
        service.removeStaleWaiting();
        verify(dao).deleteWaitingQueue(2);
    }

    @Test void statusWhenNotQueuedIsIdle() {
        when(dao.selectQueueStatus(1)).thenReturn(null);
        assertEquals("IDLE", service.status("a").getStatus());
        verify(dao, never()).selectCandidate(anyInt(), anyLong());
    }

    // ----- 매칭권 -----

    // tx.execute가 실제로 콜백을 실행하도록 (DB 없이 confirm 흐름 확인)
    TransactionStatus txStatus;
    @SuppressWarnings("unchecked")
    void runTx() {
        txStatus = mock(TransactionStatus.class);
        when(tx.execute(any())).thenAnswer(inv -> ((TransactionCallback<Object>) inv.getArgument(0)).doInTransaction(txStatus));
    }

    IdealCandidateDTO candidate(int seq) {
        IdealCandidateDTO c = new IdealCandidateDTO();
        c.setCandidateSeq(seq);
        return c;
    }

    @Test void startWithoutAnyTicketIsRejected() {
        when(dao.selectQueueStatus(1)).thenReturn(null);
        when(tickets.summary(1)).thenReturn(new IdealTicketDTO(3, 3, 0));     // 무료 소진, 구매권 없음
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.start("a"));
        assertEquals(HttpStatus.PAYMENT_REQUIRED, e.getStatusCode());
        verify(dao, never()).insertQueue(anyInt());
    }

    @Test void startWithPaidTicketOnlyIsAllowed() {
        when(dao.selectQueueStatus(1)).thenReturn(null, "WAITING");
        when(tickets.summary(1)).thenReturn(new IdealTicketDTO(3, 3, 2));
        assertEquals("WAITING", service.start("a").getStatus());
        verify(dao).insertQueue(1);
    }

    @Test void matchConsumesTicketsOfBothMembers() {
        runTx();
        IdealTicketDTO mine = new IdealTicketDTO(3, 1, 0);
        IdealTicketDTO theirs = new IdealTicketDTO(3, 3, 5);
        when(tickets.summary(1)).thenReturn(mine);
        when(tickets.summary(2)).thenReturn(theirs);
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        when(dao.selectCandidate(eq(1), anyLong())).thenReturn(candidate(2));
        when(dao.updateQueueMatched(1, 2)).thenReturn(2);
        doAnswer(inv -> { ((IdealMatchingDTO) inv.getArgument(0)).setChatRoomSeq(20); return 1; })
            .when(dao).insertChatRoom(any());

        assertEquals("MATCHED", service.status("a").getStatus());
        verify(tickets).lock(1);
        verify(tickets).lock(2);
        verify(tickets).consume(1, mine);
        verify(tickets).consume(2, theirs);
        verify(dao).insertMatching(any());
    }

    @Test void myTicketsGoneWhileWaitingEndsWaiting() {
        runTx();
        when(tickets.summary(1)).thenReturn(new IdealTicketDTO(3, 3, 0));
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        when(dao.selectCandidate(eq(1), anyLong())).thenReturn(candidate(2));
        when(dao.updateQueueMatched(1, 2)).thenReturn(2);

        assertEquals(IdealMatchingService.NO_TICKET, service.status("a").getStatus());
        verify(txStatus).setRollbackOnly();
        verify(dao).deleteWaitingQueue(1);
        verify(dao, never()).insertMatching(any());
    }

    @Test void targetWithoutTicketIsRemovedAndSearchContinues() {
        runTx();
        when(tickets.summary(2)).thenReturn(new IdealTicketDTO(3, 3, 0));
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        when(dao.selectCandidate(eq(1), anyLong())).thenReturn(candidate(2), (IdealCandidateDTO) null);
        when(dao.updateQueueMatched(1, 2)).thenReturn(2);

        assertEquals("WAITING", service.status("a").getStatus());
        verify(dao).deleteWaitingQueue(2);
        verify(dao, never()).insertMatching(any());
    }

    @Test void lockConflictIsRetried() {
        when(dao.selectQueueStatus(1)).thenReturn("WAITING");
        when(dao.selectCandidate(eq(1), anyLong())).thenReturn(candidate(2));
        when(tx.execute(any()))
            .thenThrow(new CannotAcquireLockException("ORA-00060"))
            .thenReturn(new IdealMatchResultDTO("MATCHED", 2, 10, 20, 90.0));

        assertEquals("MATCHED", service.status("a").getStatus());
        verify(tx, times(2)).execute(any());
    }

    // ----- 블라인드 매칭과 동시 진행 막기 -----

    @Test void startWhileBlindWaitingIsRejected() {
        when(dao.selectQueueStatus(1)).thenReturn(null);
        when(blind.isWaiting(1)).thenReturn(true);
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.start("a"));
        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
        verify(dao, never()).insertQueue(anyInt());
    }

    @Test void blindJoinedRightAfterRegisterUndoesIdealQueue() {
        when(dao.selectQueueStatus(1)).thenReturn(null);
        when(blind.isWaiting(1)).thenReturn(false, true);   // 등록 직후 블라인드 대기에 들어감
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.start("a"));
        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
        verify(dao).insertQueue(1);
        verify(dao).deleteWaitingQueue(1);
    }
}
