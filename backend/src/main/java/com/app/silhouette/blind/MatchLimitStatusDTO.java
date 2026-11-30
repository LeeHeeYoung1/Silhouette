package com.app.silhouette.blind;

public class MatchLimitStatusDTO {
    private int dailyMatchLimit;     // 관리자가 설정한 1일 무료 매칭 한도 (예: 3)
    private int todayMatchCount;     // 오늘 진행한 총 매칭 수
    private int remainingFreeCount;  // 남은 무료 매칭 횟수
    private int ticketBalance;       // 보유 중인 이용권 잔여 개수
    private boolean hasTicket;       // ticketBalance > 0
    private boolean canMatchFree;    // 무료 매칭 가능 여부 (remainingFreeCount > 0)
    private boolean matchingEnabled = true; // 매칭 시스템 활성화 여부 (ON/OFF)

    public MatchLimitStatusDTO() {}

    public MatchLimitStatusDTO(int dailyMatchLimit, int todayMatchCount, int remainingFreeCount, int ticketBalance) {
        this(dailyMatchLimit, todayMatchCount, remainingFreeCount, ticketBalance, true);
    }

    public MatchLimitStatusDTO(int dailyMatchLimit, int todayMatchCount, int remainingFreeCount, int ticketBalance, boolean matchingEnabled) {
        this.dailyMatchLimit = dailyMatchLimit;
        this.todayMatchCount = todayMatchCount;
        this.remainingFreeCount = remainingFreeCount;
        this.ticketBalance = ticketBalance;
        this.hasTicket = ticketBalance > 0;
        this.canMatchFree = remainingFreeCount > 0;
        this.matchingEnabled = matchingEnabled;
    }

    public int getDailyMatchLimit() { return dailyMatchLimit; }
    public void setDailyMatchLimit(int dailyMatchLimit) { this.dailyMatchLimit = dailyMatchLimit; }

    public int getTodayMatchCount() { return todayMatchCount; }
    public void setTodayMatchCount(int todayMatchCount) { this.todayMatchCount = todayMatchCount; }

    public int getRemainingFreeCount() { return remainingFreeCount; }
    public void setRemainingFreeCount(int remainingFreeCount) { this.remainingFreeCount = remainingFreeCount; }
    public int getRemainingFreeMatches() { return remainingFreeCount; }

    public int getTicketBalance() { return ticketBalance; }
    public void setTicketBalance(int ticketBalance) { this.ticketBalance = ticketBalance; }

    public boolean isHasTicket() { return hasTicket; }
    public void setHasTicket(boolean hasTicket) { this.hasTicket = hasTicket; }

    public boolean isCanMatchFree() { return canMatchFree; }
    public void setCanMatchFree(boolean canMatchFree) { this.canMatchFree = canMatchFree; }

    public boolean isMatchingEnabled() { return matchingEnabled; }
    public void setMatchingEnabled(boolean matchingEnabled) { this.matchingEnabled = matchingEnabled; }
}
