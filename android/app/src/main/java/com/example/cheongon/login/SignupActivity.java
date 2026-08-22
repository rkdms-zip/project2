package com.example.cheongon.login;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;
import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {

    EditText etSignupId;
    EditText etSignupPassword;
    EditText etSignupPasswordCheck;
    Button btnSignup;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_signup);

        // XML 연결
        etSignupId = findViewById(R.id.etSignupId);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        etSignupPasswordCheck = findViewById(R.id.etSignupPasswordCheck);
        btnSignup = findViewById(R.id.btnSignup);
        btnBack = findViewById(R.id.btnBack);

        // 뒤로가기
        btnBack.setOnClickListener(view -> {
            finish();
        });

        // 회원가입 버튼
        btnSignup.setOnClickListener(view -> {

            String id = etSignupId.getText().toString().trim();
            String password = etSignupPassword.getText().toString().trim();
            String passwordCheck =
                    etSignupPasswordCheck.getText().toString().trim();

            // 아이디 확인
            if (id.isEmpty()) {
                etSignupId.setError("아이디를 입력해주세요.");
                return;
            }

            // 비밀번호 확인
            if (password.isEmpty()) {
                etSignupPassword.setError("비밀번호를 입력해주세요.");
                return;
            }

            // 비밀번호 확인란
            if (passwordCheck.isEmpty()) {
                etSignupPasswordCheck.setError(
                        "비밀번호를 다시 입력해주세요."
                );
                return;
            }

            // 비밀번호 일치 확인
            if (!password.equals(passwordCheck)) {
                etSignupPasswordCheck.setError(
                        "비밀번호가 일치하지 않습니다."
                );
                return;
            }

            // Retrofit API 생성
            ApiService apiService = ApiClient
                    .getClient()
                    .create(ApiService.class);

            // 서버로 보낼 회원 정보
            Map<String, String> user = new HashMap<>();

            user.put("email", id);
            user.put("password", password);
            user.put("name", id);

            // 회원가입 API 호출
            apiService.signup(user).enqueue(
                    new Callback<Map<String, Object>>() {

                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(SignupActivity.this, "회원가입이 완료되었습니다.", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                // 👇 서버가 거절한 '진짜 이유'를 꺼내서 토스트로 띄워주는 마법의 코드
                                String errorMessage = "회원가입 실패";
                                try {
                                    if (response.errorBody() != null) {
                                        errorMessage = response.errorBody().string();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                Toast.makeText(SignupActivity.this, "서버의 거절 사유: " + errorMessage, Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<Map<String, Object>> call,
                                Throwable t
                        ) {

                            Toast.makeText(
                                    SignupActivity.this,
                                    "서버 연결에 실패했습니다: "
                                            + t.getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );
        });
    }
}