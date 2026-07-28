package com.example.cheongon;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cheongon.R;

public class Main extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    private LinearLayout layoutLoggedOut;
    private LinearLayout layoutLoggedIn;
    private LinearLayout layoutMemberMenu;

    private TextView tvUserName;
    private TextView btnLogin;
    private TextView btnSignUp;
    private TextView btnLogout;

    private SharedPreferences loginPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);

        layoutLoggedOut = findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = findViewById(R.id.layoutLoggedIn);
        layoutMemberMenu = findViewById(R.id.layoutMemberMenu);

        tvUserName = findViewById(R.id.tvUserName);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogout = findViewById(R.id.btnLogout);

        loginPreferences =
                getSharedPreferences("loginInfo", MODE_PRIVATE);

        // 현재 로그인 상태에 맞춰 메뉴 표시
        updateDrawerLoginState();

        btnLogin.setOnClickListener(view -> {
            Intent intent = new Intent(Main.this, LoginActivity.class);
            startActivity(intent);
        });

        btnSignUp.setOnClickListener(view -> {
            Intent intent = new Intent(Main.this, SignupActivity.class);
            startActivity(intent);
        });

        layoutLoggedIn.setOnClickListener(view -> {
            Intent intent = new Intent(Main.this, MyPageActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(view -> {
            loginPreferences.edit()
                    .clear()
                    .apply();

            updateDrawerLoginState();
            drawerLayout.closeDrawers();
        });

        // 로그인, 회원가입 버튼
        TextView btnLogin = findViewById(R.id.btnLogin);
        TextView btnSignUp = findViewById(R.id.btnSignUp);

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(Main.this, LoginActivity.class);
            startActivity(intent);
        });

        btnSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(Main.this, SignupActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // 로그인 화면에서 메인으로 돌아왔을 때 다시 갱신
        updateDrawerLoginState();
    }

    private void updateDrawerLoginState() {

        boolean isLoggedIn =
                loginPreferences.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            layoutLoggedOut.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);
            layoutMemberMenu.setVisibility(View.VISIBLE);

            String userName =
                    loginPreferences.getString("userName", "사용자");

            tvUserName.setText(userName + "님");

        } else {
            layoutLoggedOut.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
            layoutMemberMenu.setVisibility(View.GONE);
        }
    }
}