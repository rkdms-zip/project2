package com.example.cheongon.login;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;
import com.google.android.material.snackbar.Snackbar;

public class FindPasswordActivity extends AppCompatActivity {

    EditText etFindId;
    Button btnFindPassword;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_find_password);

        etFindId = findViewById(R.id.etFindId);
        btnFindPassword = findViewById(R.id.btnFindPassword);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(view -> {
            finish();
        });

        btnFindPassword.setOnClickListener(view -> {

            String id = etFindId.getText().toString().trim();

            if (id.isEmpty()) {
                etFindId.setError("아이디를 입력해주세요.");
                return;
            }

            Snackbar.make(
                    findViewById(android.R.id.content),
                    "비밀번호 찾기 기능을 연결할 예정입니다.",
                    Snackbar.LENGTH_SHORT
            ).show();
        });
    }
}