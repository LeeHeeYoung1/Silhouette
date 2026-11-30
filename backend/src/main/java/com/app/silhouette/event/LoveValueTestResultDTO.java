package com.app.silhouette.event;

import java.time.LocalDateTime;

public class LoveValueTestResultDTO {
    // DB 컬럼 매핑용 (CONVENTION.md 6-4)
    private Long love_value_test_result_seq;
    private Long member_seq;
    private String result_type;
    private String result_title;
    private String result_emoji;
    private String tags;
    private String ideal_match_desc;
    private String answers;
    private LocalDateTime created_at;

    public LoveValueTestResultDTO() {}

    public LoveValueTestResultDTO(Long love_value_test_result_seq, Long member_seq, String result_type,
            String result_title, String result_emoji, String tags, String ideal_match_desc, String answers,
            LocalDateTime created_at) {
        this.love_value_test_result_seq = love_value_test_result_seq;
        this.member_seq = member_seq;
        this.result_type = result_type;
        this.result_title = result_title;
        this.result_emoji = result_emoji;
        this.tags = tags;
        this.ideal_match_desc = ideal_match_desc;
        this.answers = answers;
        this.created_at = created_at;
    }

    // camelCase getters/setters (CONVENTION.md 6-4)
    public Long getLoveValueTestResultSeq() { return love_value_test_result_seq; }
    public void setLoveValueTestResultSeq(Long love_value_test_result_seq) { this.love_value_test_result_seq = love_value_test_result_seq; }

    public Long getMemberSeq() { return member_seq; }
    public void setMemberSeq(Long member_seq) { this.member_seq = member_seq; }

    public String getResultType() { return result_type; }
    public void setResultType(String result_type) { this.result_type = result_type; }

    public String getResultTitle() { return result_title; }
    public void setResultTitle(String result_title) { this.result_title = result_title; }

    public String getResultEmoji() { return result_emoji; }
    public void setResultEmoji(String result_emoji) { this.result_emoji = result_emoji; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getIdealMatchDesc() { return ideal_match_desc; }
    public void setIdealMatchDesc(String ideal_match_desc) { this.ideal_match_desc = ideal_match_desc; }

    public String getAnswers() { return answers; }
    public void setAnswers(String answers) { this.answers = answers; }

    public LocalDateTime getCreatedAt() { return created_at; }
    public void setCreatedAt(LocalDateTime created_at) { this.created_at = created_at; }
}
