package com.example.cheongon.login;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
    EditText etSignupEmail;
    EditText etSignupPassword;
    EditText etSignupPasswordCheck;

    Button btnSignup;
    ImageView btnBack;

    // [추가] 아이디 중복 확인 완료 여부
    boolean isIdChecked = false;

    // [추가] 이메일 중복 확인 완료 여부
    boolean isEmailChecked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etSignupId = findViewById(R.id.etSignupId);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        etSignupPasswordCheck = findViewById(R.id.etSignupPasswordCheck);

        btnSignup = findViewById(R.id.btnSignup);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(view -> finish());

        // [추가] 아이디 내용 변경 시 기존 중복 확인 결과 무효화
        etSignupId.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                isIdChecked = false;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // [추가] 이메일 내용 변경 시 기존 중복 확인 결과 무효화
        etSignupEmail.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                isEmailChecked = false;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // [추가] 아이디 입력 후 다른 입력칸으로 이동하면 자동 중복 확인
        etSignupId.setOnFocusChangeListener((view, hasFocus) -> {

            if (!hasFocus) {

                String userId =
                        etSignupId.getText()
                                .toString()
                                .trim();

                if (!userId.isEmpty()) {
                    checkId(userId);
                }
            }
        });

        // [추가] 이메일 입력 후 다른 입력칸으로 이동하면 자동 중복 확인
        etSignupEmail.setOnFocusChangeListener((view, hasFocus) -> {

            if (!hasFocus) {

                String email =
                        etSignupEmail.getText()
                                .toString()
                                .trim();

                if (!email.isEmpty()) {
                    checkEmail(email);
                }
            }
        });

        btnSignup.setOnClickListener(view -> {

            String userId =
                    etSignupId.getText()
                            .toString()
                            .trim();

            String email =
                    etSignupEmail.getText()
                            .toString()
                            .trim();

            String password =
                    etSignupPassword.getText()
                            .toString()
                            .trim();

            String passwordCheck =
                    etSignupPasswordCheck.getText()
                            .toString()
                            .trim();

            if (userId.isEmpty()) {

                etSignupId.setError(
                        "아이디를 입력해주세요."
                );

                return;
            }

            // [추가] 자동 중복 확인을 통과하지 않은 아이디는 회원가입 불가
            if (!isIdChecked) {

                etSignupId.setError(
                        "사용할 수 없거나 아직 확인되지 않은 아이디입니다."
                );

                Toast.makeText(
                        this,
                        "아이디 중복 확인을 완료해주세요.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (email.isEmpty()) {

                etSignupEmail.setError(
                        "이메일을 입력해주세요."
                );

                return;
            }

            // [추가] 자동 중복 확인을 통과하지 않은 이메일은 회원가입 불가
            if (!isEmailChecked) {

                etSignupEmail.setError(
                        "사용할 수 없거나 아직 확인되지 않은 이메일입니다."
                );

                Toast.makeText(
                        this,
                        "이메일 중복 확인을 완료해주세요.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (password.isEmpty()) {

                etSignupPassword.setError(
                        "비밀번호를 입력해주세요."
                );

                return;
            }

            if (passwordCheck.isEmpty()) {

                etSignupPasswordCheck.setError(
                        "비밀번호 확인을 입력해주세요."
                );

                return;
            }

            if (!password.equals(passwordCheck)) {

                etSignupPasswordCheck.setError(
                        "비밀번호가 일치하지 않습니다."
                );

                return;
            }

            Map<String, String> user =
                    new HashMap<>();

            // [수정] 기존 name 대신 앱에서 user_id라는 이름으로 서버에 전달
            // 서버에서 DB의 기존 name 컬럼에 저장
            user.put(
                    "user_id",
                    userId
            );

            user.put(
                    "email",
                    email
            );

            user.put(
                    "password",
                    password
            );

            ApiService apiService =
                    ApiClient.getClient()
                            .create(ApiService.class);

            apiService.signup(user).enqueue(
                    new Callback<Map<String, Object>>() {

                        @Override
                        public void onResponse(
                                Call<Map<String, Object>> call,
                                Response<Map<String, Object>> response
                        ) {

                            if (response.isSuccessful()) {

                                Toast.makeText(
                                        SignupActivity.this,
                                        "회원가입이 완료되었습니다!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();

                            } else {

                                String errorMessage =
                                        "회원가입 실패";

                                try {

                                    if (
                                            response.errorBody()
                                                    != null
                                    ) {

                                        errorMessage =
                                                response.errorBody()
                                                        .string();
                                    }

                                } catch (Exception e) {

                                    e.printStackTrace();
                                }

                                Toast.makeText(
                                        SignupActivity.this,
                                        errorMessage,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onFailure(
                                Call<Map<String, Object>> call,
                                Throwable t
                        ) {

                            Toast.makeText(
                                    SignupActivity.this,
                                    "서버 연결 실패: "
                                            + t.getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );
        });
    }

    // [추가] 아이디 자동 중복 확인
    private void checkId(String userId) {

        isIdChecked = false;

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        Map<String, String> request =
                new HashMap<>();

        request.put(
                "user_id",
                userId
        );

        apiService.checkIdDuplicate(request)
                .enqueue(
                        new Callback<Map<String, Object>>() {

                            @Override
                            public void onResponse(
                                    Call<Map<String, Object>> call,
                                    Response<Map<String, Object>> response
                            ) {

                                if (response.isSuccessful()) {

                                    isIdChecked = true;

                                    etSignupId.setError(null);

                                    Toast.makeText(
                                            SignupActivity.this,
                                            "사용 가능한 아이디입니다.",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                } else {

                                    isIdChecked = false;

                                    etSignupId.setError(
                                            "이미 사용 중인 아이디입니다."
                                    );
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<Map<String, Object>> call,
                                    Throwable t
                            ) {

                                isIdChecked = false;

                                etSignupId.setError(
                                        "아이디 확인 실패"
                                );
                            }
                        }
                );
    }

    // [추가] 이메일 자동 중복 확인
    private void checkEmail(String email) {

        isEmailChecked = false;

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        Map<String, String> request =
                new HashMap<>();

        request.put(
                "email",
                email
        );

        apiService.checkEmailDuplicate(request)
                .enqueue(
                        new Callback<Map<String, Object>>() {

                            @Override
                            public void onResponse(
                                    Call<Map<String, Object>> call,
                                    Response<Map<String, Object>> response
                            ) {

                                if (response.isSuccessful()) {

                                    isEmailChecked = true;

                                    etSignupEmail.setError(null);

                                    Toast.makeText(
                                            SignupActivity.this,
                                            "사용 가능한 이메일입니다.",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                } else {

                                    isEmailChecked = false;

                                    etSignupEmail.setError(
                                            "이미 사용 중인 이메일입니다."
                                    );
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<Map<String, Object>> call,
                                    Throwable t
                            ) {

                                isEmailChecked = false;

                                etSignupEmail.setError(
                                        "이메일 확인 실패"
                                );
                            }
                        }
                );
    }
}