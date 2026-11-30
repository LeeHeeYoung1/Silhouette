package com.app.silhouette.blind;

public class MatchLimitStatusDTO {
    private int daily_match_limit;     // 관리자가 설정한 1일 무료 매칭 한도 (예: 3)
    private int today_match_count;     // 오늘 진행한 총 매칭 수
    private int remaining_free_count;  // 남은 무료 매칭 횟수
    private int ticket_balance;       // 보유 중인 이용권 잔여 개수
    private boolean has_ticket;       // ticketBalance > 0
    private boolean can_match_free;    // 무료 매칭 가능 여부 (remainingFreeCount > 0)
    private boolean matching_enabled = true; // 매칭 시스템 활성화 여부 (ON/OFF)

    public MatchLimitStatusDTO() {}

    public MatchLimitStatusDTO(int daily_match_limit, int today_match_count, int remaining_free_count, int ticket_balance) {
        this(daily_match_limit, today_match_count, remaining_free_count, ticket_balance, true);
    }

    public MatchLimitStatusDTO(int daily_match_limit, int today_match_count, int remaining_free_count, int ticket_balance, boolean matching_enabled) {
        this.daily_match_limit = daily_match_limit;
        this.today_match_count = today_match_count;
        this.remaining_free_count = remaining_free_count;
        this.ticket_balance = ticket_balance;
        this.has_ticket = ticket_balance > 0;
        this.can_match_free = remaining_free_count > 0;
        this.matching_enabled = matching_enabled;
    }

    // camelCase getters/setters (CONVENTION.md 6-4)
    public int getDailyMatchLimit() { return daily_match_limit; }
    public void setDailyMatchLimit(int daily_match_limit) { this.daily_match_limit = daily_match_limit; }

    public int getTodayMatchCount() { return today_match_count; }
    public void setTodayMatchCount(int today_match_count) { this.today_match_count = today_match_count; }

    public int getRemainingFreeCount() { return remaining_free_count; }
    public void setRemainingFreeCount(int remaining_free_count) { this.remaining_free_count = remaining_free_count; }
    public int getRemainingFreeMatches() { return remaining_free_count; }

    public int getTicketBalance() { return ticket_balance; }
    public void setTicketBalance(int ticket_balance) { this.ticket_balance = ticket_balance; }

    public boolean isHasTicket() { return has_ticket; }
    public void setHasTicket(boolean has_ticket) { this.has_ticket = has_ticket; }

    public boolean isCanMatchFree() { return can_match_free; }
    public void setCanMatchFree(boolean can_match_free) { this.can_match_free = can_match_free; }

    public boolean isMatchingEnabled() { return matching_enabled; }
    public void setMatchingEnabled(boolean matching_enabled) { this.matching_enabled = matching_enabled; }
}
