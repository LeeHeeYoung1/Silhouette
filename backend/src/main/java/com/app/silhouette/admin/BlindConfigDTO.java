package com.app.silhouette.admin;

public class BlindConfigDTO {
    private int time_limit_min;          // 대화 제한 시간 (분)
    private int vote_seconds;            // 최종 투표 시간 (초)
    private int daily_match_limit;       // 블라인드 1일 무료 매칭 제한 횟수 (회)
    private int ideal_daily_limit = 3;   // 이상형 1일 무료 매칭 제한 횟수 (회)
    private boolean matching_enabled = true; // 매칭 시스템 활성화 여부 (ON / OFF 점검)

    public BlindConfigDTO() {}

    public BlindConfigDTO(int time_limit_min, int vote_seconds) {
        this(time_limit_min, vote_seconds, 3, 3, true);
    }

    public BlindConfigDTO(int time_limit_min, int vote_seconds, int daily_match_limit) {
        this(time_limit_min, vote_seconds, daily_match_limit, 3, true);
    }

    public BlindConfigDTO(int time_limit_min, int vote_seconds, int daily_match_limit, boolean matching_enabled) {
        this(time_limit_min, vote_seconds, daily_match_limit, 3, matching_enabled);
    }

    public BlindConfigDTO(int time_limit_min, int vote_seconds, int daily_match_limit, int ideal_daily_limit, boolean matching_enabled) {
        this.time_limit_min = time_limit_min;
        this.vote_seconds = vote_seconds;
        this.daily_match_limit = daily_match_limit;
        this.ideal_daily_limit = ideal_daily_limit;
        this.matching_enabled = matching_enabled;
    }

    // camelCase getters/setters (CONVENTION.md 6-4)
    public int getTimeLimitMin() { return time_limit_min; }
    public void setTimeLimitMin(int time_limit_min) { this.time_limit_min = time_limit_min; }

    public int getVoteSeconds() { return vote_seconds; }
    public void setVoteSeconds(int vote_seconds) { this.vote_seconds = vote_seconds; }

    public int getDailyMatchLimit() { return daily_match_limit; }
    public void setDailyMatchLimit(int daily_match_limit) { this.daily_match_limit = daily_match_limit; }

    public int getBlindDailyLimit() { return daily_match_limit; }
    public void setBlindDailyLimit(int daily_match_limit) { this.daily_match_limit = daily_match_limit; }

    public int getIdealDailyLimit() { return ideal_daily_limit; }
    public void setIdealDailyLimit(int ideal_daily_limit) { this.ideal_daily_limit = ideal_daily_limit; }

    public boolean isMatchingEnabled() { return matching_enabled; }
    public void setMatchingEnabled(boolean matching_enabled) { this.matching_enabled = matching_enabled; }
}
