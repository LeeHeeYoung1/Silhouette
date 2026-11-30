package com.app.silhouette.matching;

// 이상형 매칭 잔여 매칭권 (메인 화면 표시용)
public class IdealTicketDTO {

    private int daily_limit;       // 하루 무료 횟수
    private int daily_used;        // 오늘 쓴 무료 횟수
    private int daily_remaining;   // 오늘 남은 무료 횟수
    private int paid_tickets;      // 구매한 매칭권 잔여

    public IdealTicketDTO() {
    }

    public IdealTicketDTO(int daily_limit, int daily_used, int paid_tickets) {
        this.daily_limit = daily_limit;
        this.daily_used = Math.min(daily_used, daily_limit);
        this.daily_remaining = Math.max(0, daily_limit - daily_used);
        this.paid_tickets = Math.max(0, paid_tickets);
    }

    // 지금 매칭 1번을 할 수 있는지
    public boolean canUse() {
        return daily_remaining > 0 || paid_tickets > 0;
    }

    public int getDailyLimit() { return daily_limit; }
    public void setDailyLimit(int daily_limit) { this.daily_limit = daily_limit; }

    public int getDailyUsed() { return daily_used; }
    public void setDailyUsed(int daily_used) { this.daily_used = daily_used; }

    public int getDailyRemaining() { return daily_remaining; }
    public void setDailyRemaining(int daily_remaining) { this.daily_remaining = daily_remaining; }

    public int getPaidTickets() { return paid_tickets; }
    public void setPaidTickets(int paid_tickets) { this.paid_tickets = paid_tickets; }
}
