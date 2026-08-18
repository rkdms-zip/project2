package com.example.cheongon.login;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;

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

        etSignupId = findViewById(R.id.etSignupId);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        etSignupPasswordCheck = findViewById(R.id.etSignupPasswordCheck);
        btnSignup = findViewById(R.id.btnSignup);

        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(view -> {
            finish();
        });

        btnSignup.setOnClickListener(view -> {

            String id = etSignupId.getText().toString().trim();
            String password = etSignupPassword.getText().toString().trim();
            String passwordCheck =
                    etSignupPasswordCheck.getText().toString().trim();

            if (id.isEmpty()) {
                etSignupId.setError("아이디를 입력해주세요.");
                return;
            }

            if (password.isEmpty()) {
                etSignupPassword.setError("비밀번호를 입력해주세요.");
                return;
            }

            if (passwordCheck.isEmpty()) {
                etSignupPasswordCheck.setError(
                        "비밀번호를 다시 입력해주세요."
                );
                return;
            }

            if (!password.equals(passwordCheck)) {
                etSignupPasswordCheck.setError(
                        "비밀번호가 일치하지 않습니다."
                );
                return;
            }

            Toast.makeText(
                    SignupActivity.this,
                    "회원가입 기능을 연결할 예정입니다.",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}