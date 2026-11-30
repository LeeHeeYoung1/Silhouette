package com.app.silhouette.admin;

public class BlindConfigDTO {
	private int timeLimitMin;   // 대화 제한 시간 (분)
	private int voteSeconds;    // 최종 투표 시간 (초)
	private int dailyMatchLimit; // 1일 무료 매칭 제한 횟수 (회)
	private boolean matchingEnabled = true; // 매칭 시스템 활성화 여부 (ON / OFF 점검)

	public BlindConfigDTO() {}

	public BlindConfigDTO(int timeLimitMin, int voteSeconds) {
		this(timeLimitMin, voteSeconds, 3, true);
	}

	public BlindConfigDTO(int timeLimitMin, int voteSeconds, int dailyMatchLimit) {
		this(timeLimitMin, voteSeconds, dailyMatchLimit, true);
	}

	public BlindConfigDTO(int timeLimitMin, int voteSeconds, int dailyMatchLimit, boolean matchingEnabled) {
		this.timeLimitMin = timeLimitMin;
		this.voteSeconds = voteSeconds;
		this.dailyMatchLimit = dailyMatchLimit;
		this.matchingEnabled = matchingEnabled;
	}

	public int getTimeLimitMin() {
		return timeLimitMin;
	}

	public void setTimeLimitMin(int timeLimitMin) {
		this.timeLimitMin = timeLimitMin;
	}

	public int getVoteSeconds() {
		return voteSeconds;
	}

	public void setVoteSeconds(int voteSeconds) {
		this.voteSeconds = voteSeconds;
	}

	public int getDailyMatchLimit() {
		return dailyMatchLimit;
	}

	public void setDailyMatchLimit(int dailyMatchLimit) {
		this.dailyMatchLimit = dailyMatchLimit;
	}

	public boolean isMatchingEnabled() {
		return matchingEnabled;
	}

	public void setMatchingEnabled(boolean matchingEnabled) {
		this.matchingEnabled = matchingEnabled;
	}
}
