package com.example.cheongon; // 여기도 패키지명 맞추기

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("api/policy")
    Call<List<Map<String, Object>>> getPolicies();
}