package com.example.cheongon.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;
import com.example.cheongon.server.Main;
import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 뷰 연결
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnBack = findViewById(R.id.btnBack);

        // 뒤로가기 버튼
        btnBack.setOnClickListener(view -> finish());

        // 로그인 버튼 클릭
        btnLogin.setOnClickListener(view -> attemptLogin());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "이메일과 비밀번호를 모두 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Map을 사용해 서버로 보낼 데이터 묶기
        Map<String, String> loginData = new HashMap<>();
        loginData.put("email", email);
        loginData.put("password", password);

        // 2. ApiClient로 통신 준비 (getClient() 사용)
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        // 3. 비동기로 로그인 요청
        apiService.login(loginData).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // 로그인 성공!
                    Map<String, Object> body = response.body();

                    // 서버 응답 JSON에서 "user" 객체 꺼내기
                    Map<String, Object> user = (Map<String, Object>) body.get("user");

                    // Gson이 숫자를 기본적으로 Double로 변환하므로 안전하게 캐스팅
                    int userId = ((Number) user.get("id")).intValue();
                    String userName = (String) user.get("name");
                    String userEmail = (String) user.get("email");

                    // SharedPreferences에 저장
                    saveLoginInfo(userId, userName, userEmail);

                    Toast.makeText(LoginActivity.this, "청온에 오신 것을 환영합니다!", Toast.LENGTH_SHORT).show();

                    // 메인 화면으로 이동
                    Intent intent = new Intent(LoginActivity.this, Main.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                } else {
                    // 400 에러 등 실패 시
                    Toast.makeText(LoginActivity.this, "이메일 또는 비밀번호가 올바르지 않습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "서버와 연결할 수 없습니다.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // SharedPreferences에 사용자 정보 저장하는 함수
    private void saveLoginInfo(int userId, String userName, String email) {
        SharedPreferences loginPreferences = getSharedPreferences("loginInfo", MODE_PRIVATE);
        SharedPreferences.Editor editor = loginPreferences.edit();

        editor.putBoolean("isLoggedIn", true);
        editor.putInt("userId", userId);
        editor.putString("userName", userName);
        editor.putString("email", email);
        editor.apply();
    }
}