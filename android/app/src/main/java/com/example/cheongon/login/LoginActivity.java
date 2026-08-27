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
import com.example.cheongon.main.Main;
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

                        // 1. 서버가 보낸 전체 데이터 받기
                        Map<String, Object> body = response.body();

                        // 2. 그 안에서 "user" 정보만 쏙 빼내기
                        Map<String, Object> user = (Map<String, Object>) body.get("user");

                        if (user != null) {
                            // 3. user 안에서 id와 name 꺼내기 (Gson은 숫자를 무조건 Double로 받아서 int로 바꿔줘야 합니다)
                            int userId = ((Double) user.get("id")).intValue();
                            String userName = (String) user.get("name");

                            // 4. 안드로이드 수첩(SharedPreferences)에 확실하게 적어두기!!
                            SharedPreferences loginPreferences = getSharedPreferences("loginInfo", MODE_PRIVATE);
                            SharedPreferences.Editor editor = loginPreferences.edit();
                            editor.putBoolean("isLoggedIn", true);
                            editor.putInt("id", userId);           // 👈 드디어 id 저장!
                            editor.putString("userName", userName);
                            editor.apply();

                            Toast.makeText(LoginActivity.this, "청온에 오신 것을 환영합니다!", Toast.LENGTH_SHORT).show();

                            // 메인 화면으로 이동
                            Intent intent = new Intent(LoginActivity.this, Main.class);
                            startActivity(intent);
                            finish();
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