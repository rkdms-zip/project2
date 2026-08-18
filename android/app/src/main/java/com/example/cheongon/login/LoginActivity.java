package com.example.cheongon.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;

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

        btnBack.setOnClickListener(view -> {
            finish();
        });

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

            Toast.makeText(
                    LoginActivity.this,
                    "로그인 기능을 연결할 예정입니다.",
                    Toast.LENGTH_SHORT
            ).show();

        });

        tvSignUp.setOnClickListener(view -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    SignupActivity.class
            );
            startActivity(intent);
        });

        tvFindPassword.setOnClickListener(view -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    FindPasswordActivity.class
            );
            startActivity(intent);
        });
    }
}