package com.example.cheongon.API;
import com.example.cheongon.recommendation.Recommendation;

import java.util.List;
import java.util.Map;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("api/policy")
    Call<List<Map<String, Object>>> getPolicies();

    // 정책 추천 결과
    @GET("api/recommendations/{users_id}")
    Call<List<Recommendation>> getRecommendations(
            @Path("users_id") int usersId
    );

    //ㅎㅇㄱㅇ
    @POST("api/signup")
    Call<Map<String, Object>> signup(
            @Body Map<String, String> user
    );
//    // 로그인
//    @POST("login")
//    Call<Map<String, Object>> login(
//            @Body Map<String, String> user
//    );
}