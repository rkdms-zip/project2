package com.example.cheongon.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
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

    EditText etId;
    EditText etPassword;
    Button btnLogin;
    TextView tvSignUp;
    TextView tvFindPassword;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etId = findViewById(R.id.etId);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);
        tvFindPassword = findViewById(R.id.tvFindPassword);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(view -> finish());

        btnLogin.setOnClickListener(view -> {
            String id = etId.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (id.isEmpty()) {
                etId.setError("아이디를 입력해주세요.");
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("비밀번호를 입력해주세요.");
                return;
            }

            // 👇 서버와 통신하는 부분 추가
            ApiService apiService = ApiClient.getClient().create(ApiService.class);
            Map<String, String> loginData = new HashMap<>();
            loginData.put("email", id); // 서버가 email을 받으므로 id 값을 email 키로 전송
            loginData.put("password", password);

            apiService.login(loginData).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> body = response.body();
                        Map<String, Object> user = (Map<String, Object>) body.get("user");

                        if (user != null) {
                            // 안전한 형변환 (Number를 통해 소수점 방지)
                            int userId = ((Number) user.get("id")).intValue();
                            String userName = (String) user.get("name");
                            String userEmail = (String) user.get("email");

                            saveLoginInfo(userId, userName, userEmail);

                            Toast.makeText(LoginActivity.this, "청온에 오신 것을 환영합니다!", Toast.LENGTH_SHORT).show();

                            // 메인으로 이동
                            Intent intent = new Intent(LoginActivity.this, Main.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "이메일 또는 비밀번호가 올바르지 않습니다.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(LoginActivity.this, "서버 연결에 실패했습니다.", Toast.LENGTH_SHORT).show();
                }
            });
        });

        tvSignUp.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        tvFindPassword.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, FindPasswordActivity.class);
            startActivity(intent);
        });
    }

    // SharedPreferences에 사용자 정보 저장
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