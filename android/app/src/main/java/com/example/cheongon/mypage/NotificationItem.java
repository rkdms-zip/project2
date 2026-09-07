package com.example.cheongon.mypage;

/** 알림 API 연결 시 서버의 type 값을 아래 분류로 변환하세요. */
public final class NotificationItem {
    public enum Category {
        POLICY("추천 정책"), DEADLINE("마감 안내"), COMMUNITY("커뮤니티"), SERVICE("서비스");
        public final String label;
        Category(String label) { this.label = label; }
    }
    public final String id, title, body;
    public final Category category;
    public final long createdAt;
    public boolean read;
    public NotificationItem(String id, Category category, String title, String body, long createdAt, boolean read) {
        this.id = id; this.category = category; this.title = title;
        this.body = body; this.createdAt = createdAt; this.read = read;
    }
}
