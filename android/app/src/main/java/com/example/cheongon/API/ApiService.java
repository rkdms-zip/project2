package com.example.cheongon.API;

import com.example.cheongon.community.Post;
import com.example.cheongon.recommendation.Bookmark;
import com.example.cheongon.recommendation.Recommendation;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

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

    // 아이디 자동 중복 확인
    // DB의 기존 name 컬럼에서 중복 확인
    @POST("api/check-id")
    Call<Map<String, Object>> checkIdDuplicate(
            @Body Map<String, String> request
    );

    // 이메일 자동 중복 확인
    @POST("api/check-email")
    Call<Map<String, Object>> checkEmailDuplicate(
            @Body Map<String, String> request
    );

    // 로그인
    @POST("login")
    Call<Map<String, Object>> login(
            @Body Map<String, String> user
    );

    // 조건입력
    @POST("api/user-conditions")
    Call<Map<String, Object>> saveUserConditions(
            @Body Map<String, Object> conditions
    );

    // 찜 추가
    @POST("api/bookmark")
    Call<Map<String, Object>> addBookmark(
            @Body Map<String, Object> request
    );
    // 찜 목록 조회
    @GET("api/bookmark/{users_id}")
    Call<List<Bookmark>> getBookmarks(
            @Path("users_id") int usersId
    );

    // 찜 삭제
    @DELETE("api/bookmark/{bookmark_id}")
    Call<Map<String, Object>> deleteBookmark(
            @Path("bookmark_id") int bookmarkId
    );

    // 챗봇 메시지 전송
    @POST("api/chat")
    Call<Map<String, Object>> sendChatMessage(
            @Body Map<String, String> request
    );

    // 전체 게시글 목록 조회
    @GET("api/posts")
    Call<List<Post>> getPosts();

    // 게시글 작성
    @POST("api/posts")
    Call<Map<String, Object>> createPost(
            @Body Map<String, Object> postData
    );

    // 내가 쓴 게시글 조회
    @GET("api/posts/my/{users_id}")
    Call<List<Post>> getMyPosts(
            @Path("users_id") int usersId
    );

    // 좋아요 누른 게시물 조회
    @GET("api/posts/liked/{users_id}")
    Call<List<Post>> getLikedPosts(
            @Path("users_id") int usersId
    );
}