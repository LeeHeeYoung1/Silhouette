package com.app.silhouette.event;

import java.sql.Timestamp;

public class FoodTestResultDTO {
	
    // DB 컬럼 매핑용 (CONVENTION.md 6-4)
    private Long food_test_result_seq;
    private Long member_seq;
    private String result_type;
    private String result_title;
    private String result_emoji;
    private String tags;
    private String recommend_menu;
    private String answers;
    private Timestamp created_at;

    public FoodTestResultDTO() {}

    public FoodTestResultDTO(Long food_test_result_seq, Long member_seq, String result_type, String result_title,
            String result_emoji, String tags, String recommend_menu, String answers, Timestamp created_at) {
        this.food_test_result_seq = food_test_result_seq;
        this.member_seq = member_seq;
        this.result_type = result_type;
        this.result_title = result_title;
        this.result_emoji = result_emoji;
        this.tags = tags;
        this.recommend_menu = recommend_menu;
        this.answers = answers;
        this.created_at = created_at;
    }

    // camelCase getters/setters (CONVENTION.md 6-4)
    public Long getFoodTestResultSeq() { return food_test_result_seq; }
    public void setFoodTestResultSeq(Long food_test_result_seq) { this.food_test_result_seq = food_test_result_seq; }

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

    public String getRecommendMenu() { return recommend_menu; }
    public void setRecommendMenu(String recommend_menu) { this.recommend_menu = recommend_menu; }

    public String getAnswers() { return answers; }
    public void setAnswers(String answers) { this.answers = answers; }

    public Timestamp getCreatedAt() { return created_at; }
    public void setCreatedAt(Timestamp created_at) { this.created_at = created_at; }
}
