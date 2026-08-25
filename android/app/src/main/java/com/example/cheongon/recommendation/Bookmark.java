package com.example.cheongon.recommendation;

public class Bookmark {

    private int bookmark_id;
    private int policy_id;
    private String title;
    private String description;
    private String region;
    private String category;
    private String end_date;
    private String apply_url;

    public int getBookmark_id() {
        return bookmark_id;
    }

    public int getPolicy_id() {
        return policy_id;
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
}