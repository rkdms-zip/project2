package com.example.cheongon.recommendation;

public class Recommendation {

    private String id;
    private String title;
    private String description;
    private String region;
    private String category;
    private String end_date;
    private String apply_url;
    private String deadlineText;
    private double score;
    private String reason;

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRegion() {
        return region;
    }

    public String getCategory() {
        return category;
    }

    public String getEnd_date() {
        return end_date;
    }

    public String getApply_url() {
        return apply_url;
    }

    public String getDeadlineText() {
        return deadlineText;
    }

    public double getScore() {
        return score;
    }

    public String getReason() {
        return reason;
    }
}