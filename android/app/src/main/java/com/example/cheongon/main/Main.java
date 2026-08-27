package com.example.cheongon.main;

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

    private Hamburger hamburgerMenu;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 햄버거
        hamburgerMenu = new Hamburger(this);

        // 하단 메뉴
        new BottomMenu(this);

        // Main 화면 자체 기능
        FrameLayout bannerLayout =
                findViewById(R.id.bannerLayout);

        bannerLayout.setOnClickListener(view -> {

            Intent intent =
                    new Intent(
                            Main.this,
                            ChatbotActivity.class
                    );

            startActivity(intent);
        });

        bannerLayout = findViewById(R.id.bannerLayout);

        // 챗봇 배너 클릭 시 챗봇 화면으로 이동
        bannerLayout.setOnClickListener(view -> {
            Intent intent = new Intent(Main.this, ChatbotActivity.class);
            startActivity(intent);
        });

        // 🐾 우측 하단 플로팅 챗봇 버튼 클릭 시 챗봇 화면으로 이동
        FrameLayout btnFloatingChatbot = findViewById(R.id.btnFloatingChatbot);
        btnFloatingChatbot.setOnClickListener(view -> {
            Intent intent = new Intent(Main.this, ChatbotActivity.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        // 햄버거 로그인 상태 갱신
        if (hamburgerMenu != null) {
            hamburgerMenu.updateLoginState();
        }
    }
}