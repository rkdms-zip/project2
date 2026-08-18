package com.example.cheongon.login;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;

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

            Toast.makeText(
                    FindPasswordActivity.this,
                    "비밀번호 찾기 기능을 연결할 예정입니다.",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}