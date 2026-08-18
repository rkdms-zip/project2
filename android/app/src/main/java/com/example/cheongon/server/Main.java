package com.example.cheongon.server;

import android.widget.FrameLayout;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cheongon.mypage.MyPageActivity;
import com.example.cheongon.R;
import com.example.cheongon.login.SignupActivity;
import com.example.cheongon.login.LoginActivity;
import com.example.cheongon.recommendation.ConditionInputActivity;
import com.example.cheongon.mypage.ChatbotActivity;

public class Main extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    private LinearLayout layoutLoggedOut;
    private LinearLayout layoutLoggedIn;
    private LinearLayout layoutMemberMenu;

    private TextView tvUserName;
    private TextView btnLogin;
    private TextView btnSignUp;
    private TextView btnLogout;

    private TextView btnMenu;
    private TextView drawerHome;
    private TextView drawerPolicy;

    private SharedPreferences loginPreferences;

    private FrameLayout bannerLayout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);

        // 배너 레이아웃 연결 (XML의 id가 bannerLayout이어야 합니다)
        bannerLayout = findViewById(R.id.bannerLayout);

        layoutLoggedOut = findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = findViewById(R.id.layoutLoggedIn);
        layoutMemberMenu = findViewById(R.id.layoutMemberMenu);

        tvUserName = findViewById(R.id.tvUserName);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogout = findViewById(R.id.btnLogout);

        btnMenu = findViewById(R.id.btnMenu);
        drawerHome = findViewById(R.id.drawerHome);
        drawerPolicy = findViewById(R.id.drawerPolicy);

        loginPreferences =
                getSharedPreferences("loginInfo", MODE_PRIVATE);

        updateDrawerLoginState();

        // 햄버거 메뉴 열기
        btnMenu.setOnClickListener(view -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // 챗봇 배너 클릭 시 챗봇 화면으로 이동
        bannerLayout.setOnClickListener(view -> {
            Intent intent = new Intent(Main.this, ChatbotActivity.class);
            startActivity(intent);
        });

        // 로그인
        btnLogin.setOnClickListener(view -> {
            Intent intent =
                    new Intent(Main.this, LoginActivity.class);
            startActivity(intent);
        });

        // 회원가입
        btnSignUp.setOnClickListener(view -> {
            Intent intent =
                    new Intent(Main.this, SignupActivity.class);
            startActivity(intent);
        });

        // 홈
        drawerHome.setOnClickListener(view -> {
            drawerLayout.closeDrawers();
        });

        // 정책 찾기
        drawerPolicy.setOnClickListener(view -> {
            Intent intent =
                    new Intent(Main.this, ConditionInputActivity.class);
            startActivity(intent);
            drawerLayout.closeDrawers();
        });

        // 로그인 후 프로필 클릭
        layoutLoggedIn.setOnClickListener(view -> {
            Intent intent =
                    new Intent(Main.this, MyPageActivity.class);
            startActivity(intent);

            drawerLayout.closeDrawers();
        });

        // 로그아웃
        btnLogout.setOnClickListener(view -> {
            loginPreferences.edit()
                    .clear()
                    .apply();

            updateDrawerLoginState();
            drawerLayout.closeDrawers();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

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
                    loginPreferences.getString(
                            "userName",
                            "사용자"
                    );

            tvUserName.setText(userName + "님");

        } else {

            layoutLoggedOut.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
            layoutMemberMenu.setVisibility(View.GONE);
        }
    }
}