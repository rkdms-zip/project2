package com.example.cheongon.community;

public class Post {
    private String title;
    private String content;
    private String date;
    private int likeCount;

    public Post() {}

    public Post(String title, String content, String date, int likeCount) {
        this.title = title;
        this.content = content;
        this.date = date;
        this.likeCount = likeCount;
    }

    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getDate() { return date; }
    public int getLikeCount() { return likeCount; }

    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setDate(String date) { this.date = date; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }
}