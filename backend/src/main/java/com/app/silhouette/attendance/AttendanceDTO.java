package com.app.silhouette.attendance;

import java.time.LocalDate;
import java.util.List;

public class AttendanceDTO {
    // DB 컬럼 매핑용 (CONVENTION.md 6-4)
    private Long attendance_seq;
    private Long member_seq;
    private LocalDate attend_date;
    private Integer continuous_days;
    private String reward_yn;
    private Integer reward_mileage;
    private Integer reward_ticket;

    // 프론트 화면 응답용 (CONVENTION.md 6-4: DTO 멤버 필드는 snake_case)
    private List<?> week_days;
    private int current_streak;
    private boolean today_attended;
    private String today_reward_title;
    private String today_reward_sub;
    private int current_mileage;
    private int current_ticket;
    
    public AttendanceDTO() {}
    
    public AttendanceDTO(Long attendance_seq, Long member_seq, LocalDate attend_date, Integer continuous_days,
            String reward_yn, Integer reward_mileage, Integer reward_ticket, List<?> week_days, int current_streak,
            boolean today_attended, String today_reward_title, String today_reward_sub, int current_mileage,
            int current_ticket) {
        this.attendance_seq = attendance_seq;
        this.member_seq = member_seq;
        this.attend_date = attend_date;
        this.continuous_days = continuous_days;
        this.reward_yn = reward_yn;
        this.reward_mileage = reward_mileage;
        this.reward_ticket = reward_ticket;
        this.week_days = week_days;
        this.current_streak = current_streak;
        this.today_attended = today_attended;
        this.today_reward_title = today_reward_title;
        this.today_reward_sub = today_reward_sub;
        this.current_mileage = current_mileage;
        this.current_ticket = current_ticket;
    }

    // camelCase getters/setters (CONVENTION.md 6-4)
    public Long getAttendanceSeq() { return attendance_seq; }
    public void setAttendanceSeq(Long attendance_seq) { this.attendance_seq = attendance_seq; }

    public Long getMemberSeq() { return member_seq; }
    public void setMemberSeq(Long member_seq) { this.member_seq = member_seq; }

    public LocalDate getAttendDate() { return attend_date; }
    public void setAttendDate(LocalDate attend_date) { this.attend_date = attend_date; }

    public Integer getContinuousDays() { return continuous_days; }
    public void setContinuousDays(Integer continuous_days) { this.continuous_days = continuous_days; }

    public String getRewardYn() { return reward_yn; }
    public void setRewardYn(String reward_yn) { this.reward_yn = reward_yn; }

    public Integer getRewardMileage() { return reward_mileage; }
    public void setRewardMileage(Integer reward_mileage) { this.reward_mileage = reward_mileage; }

    public Integer getRewardTicket() { return reward_ticket; }
    public void setRewardTicket(Integer reward_ticket) { this.reward_ticket = reward_ticket; }

    public List<?> getWeekDays() { return week_days; }
    public void setWeekDays(List<?> week_days) { this.week_days = week_days; }

    public int getCurrentStreak() { return current_streak; }
    public void setCurrentStreak(int current_streak) { this.current_streak = current_streak; }

    public boolean isTodayAttended() { return today_attended; }
    public void setTodayAttended(boolean today_attended) { this.today_attended = today_attended; }

    public String getTodayRewardTitle() { return today_reward_title; }
    public void setTodayRewardTitle(String today_reward_title) { this.today_reward_title = today_reward_title; }

    public String getTodayRewardSub() { return today_reward_sub; }
    public void setTodayRewardSub(String today_reward_sub) { this.today_reward_sub = today_reward_sub; }

    public int getCurrentMileage() { return current_mileage; }
    public void setCurrentMileage(int current_mileage) { this.current_mileage = current_mileage; }

    public int getCurrentTicket() { return current_ticket; }
    public void setCurrentTicket(int current_ticket) { this.current_ticket = current_ticket; }
}
