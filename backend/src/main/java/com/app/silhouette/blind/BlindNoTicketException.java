package com.app.silhouette.blind;

// 블라인드 매칭 성사 시 차감할 매칭권이 없음 (무료 횟수 소진 + 구매 매칭권 0장)
// 대기 중에 매칭권이 없어진 경우(환불, 이상형 매칭에서 사용 등) 방 생성에서 발생
// → BlindService가 그 회원만 대기열에서 빼고 NO_TICKET 알림
public class BlindNoTicketException extends RuntimeException {

    private final long memberSeq;

    public BlindNoTicketException(long memberSeq) {
        super("매칭권 없음 - memberSeq: " + memberSeq);
        this.memberSeq = memberSeq;
    }

    public long getMemberSeq() {
        return memberSeq;
    }
}
