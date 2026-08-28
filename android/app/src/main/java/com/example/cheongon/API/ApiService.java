package com.example.cheongon.API;
import com.example.cheongon.recommendation.Bookmark;
import com.example.cheongon.recommendation.Recommendation;

import java.util.List;
import java.util.Map;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.Call;
import retrofit2.http.GET;
import com.example.cheongon.recommendation.BookmarkActivity;

public interface ApiService {
    @GET("api/policy")
    Call<List<Map<String, Object>>> getPolicies();

    // 정책 추천 결과
    @GET("api/recommendations/{users_id}")
    Call<List<Recommendation>> getRecommendations(
            @Path("users_id") int usersId
    );

    // 회원가입
    @POST("signup")
    Call<Map<String, Object>> signup(
            @Body Map<String, String> user
    );

    // 로그인
    @POST("login")
    Call<Map<String, Object>> login(
            @Body Map<String, String> user
    );

    // 조건입력
    @POST("api/user-conditions")
    Call<Map<String, Object>> saveUserConditions(@Body Map<String, Object> conditions);

    // 찜 추가
    @POST("api/bookmark")
    Call<Map<String, Object>> addBookmark(
            @Body Map<String, Integer> bookmark
    );

    // 찜 목록 조회
    @GET("api/bookmark/{users_id}")
    Call<List<Bookmark>> getBookmarks(
            @Path("users_id") int usersId
    );

    // 찜 삭제
    @retrofit2.http.DELETE("api/bookmark/{bookmark_id}")
    Call<Map<String, Object>> deleteBookmark(
            @Path("bookmark_id") int bookmarkId
    );

    // 🐾 챗봇 메시지 전송 API (서버 주소 경로에 맞게 수정 가능)
    @POST("api/chat") // 서버의 챗봇 엔드포인트 주소
    Call<Map<String, Object>> sendChatMessage(@Body Map<String, String> request);
}