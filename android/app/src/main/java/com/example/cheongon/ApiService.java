package com.example.cheongon;
import java.util.List;
import java.util.Map;
import retrofit2.http.Path;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("api/policy")
    Call<List<Map<String, Object>>> getPolicies();

    // 정책 추천 결과
    @GET("api/recommendations/{users_id}")
    Call<List<RecommendationActivity>> getRecommendations(
            @Path("users_id") int usersId
    );
}