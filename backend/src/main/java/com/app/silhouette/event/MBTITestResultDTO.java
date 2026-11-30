package com.app.silhouette.event;

import java.time.LocalDateTime;

public class MBTITestResultDTO {
    // DB 컬럼 매핑용 (CONVENTION.md 6-4)
    private Long mbti_test_result_seq;
    private Long member_seq;
    private String mbti_type;
    private String result_title;
    private String result_emoji;
    private String tags;
    private String best_match_mbti;
    private String match_desc;
    private String answers;
    private LocalDateTime created_at;
    
    public MBTITestResultDTO() {}
    
    public MBTITestResultDTO(Long mbti_test_result_seq, Long member_seq, String mbti_type, String result_title,
            String result_emoji, String tags, String best_match_mbti, String match_desc, String answers,
            LocalDateTime created_at) {
        this.mbti_test_result_seq = mbti_test_result_seq;
        this.member_seq = member_seq;
        this.mbti_type = mbti_type;
        this.result_title = result_title;
        this.result_emoji = result_emoji;
        this.tags = tags;
        this.best_match_mbti = best_match_mbti;
        this.match_desc = match_desc;
        this.answers = answers;
        this.created_at = created_at;
    }

    // camelCase getters/setters (CONVENTION.md 6-4)
    public Long getMbtiTestResultSeq() { return mbti_test_result_seq; }
    public void setMbtiTestResultSeq(Long mbti_test_result_seq) { this.mbti_test_result_seq = mbti_test_result_seq; }

    public Long getMemberSeq() { return member_seq; }
    public void setMemberSeq(Long member_seq) { this.member_seq = member_seq; }

    public String getMbtiType() { return mbti_type; }
    public void setMbtiType(String mbti_type) { this.mbti_type = mbti_type; }

    public String getResultTitle() { return result_title; }
    public void setResultTitle(String result_title) { this.result_title = result_title; }

    public String getResultEmoji() { return result_emoji; }
    public void setResultEmoji(String result_emoji) { this.result_emoji = result_emoji; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getBestMatchMbti() { return best_match_mbti; }
    public void setBestMatchMbti(String best_match_mbti) { this.best_match_mbti = best_match_mbti; }

    public String getMatchDesc() { return match_desc; }
    public void setMatchDesc(String match_desc) { this.match_desc = match_desc; }

    public String getAnswers() { return answers; }
    public void setAnswers(String answers) { this.answers = answers; }

    public LocalDateTime getCreatedAt() { return created_at; }
    public void setCreatedAt(LocalDateTime created_at) { this.created_at = created_at; }
}
