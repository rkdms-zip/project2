package com.example.cheongon.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.cheongon.R;
import com.example.cheongon.mypage.ChatbotActivity;
import com.example.cheongon.recommendation.ConditionInputActivity;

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

        // 챗봇 플로팅 버튼
        FrameLayout btnFloatingChatbot =
                findViewById(R.id.btnFloatingChatbot);

        btnFloatingChatbot.setOnClickListener(view -> {
            Intent intent = new Intent(
                    Main.this,
                    ChatbotActivity.class
            );
            startActivity(intent);
        });

        // 🐾 [추가] 메인 배너 클릭 시 챗봇 화면으로 이동
        CardView bannerLayout = findViewById(R.id.bannerLayout);
        if (bannerLayout != null) {
            bannerLayout.setOnClickListener(view -> {
                Intent intent = new Intent(
                        Main.this,
                        ChatbotActivity.class
                );
                startActivity(intent);
            });
        }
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