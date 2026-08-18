package com.example.cheongon.mypage; // 패키지명은 상황에 맞게 변경하세요

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cheongon.R;

// Retrofit 통신을 위한 import 필요 (백엔드 /api/chat 연결용)

public class ChatbotActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private TextView btnMenu;

    private ScrollView chatScrollView;
    private LinearLayout chatWindow;
    private EditText userInput;
    private Button btnSend;

    private ImageView btnBack;

    private SharedPreferences loginPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        initViews();
        setupListeners();

        // 챗봇 첫 시작 인사말 추가
        addAiMessage("안녕! 나는 청온의 도우미 청냥이야 🐾\n궁금한 거 물어봐줘!");
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);

        chatScrollView = findViewById(R.id.chatScrollView);
        chatWindow = findViewById(R.id.chatWindow);
        userInput = findViewById(R.id.userInput);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);

        loginPreferences = getSharedPreferences("loginInfo", MODE_PRIVATE);
    }


    private void setupListeners() {
        // 햄버거 메뉴 열기
        btnMenu.setOnClickListener(view -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // 메시지 전송 버튼
        btnSend.setOnClickListener(view -> {
            sendMessage();
        });

        // 엔터키 입력 처리도 필요하다면 setOnKeyListener를 추가해주세요

        btnBack.setOnClickListener(view -> {
            finish();
        });
    }

    private void sendMessage() {
        String text = userInput.getText().toString().trim();
        if (text.isEmpty()) return;

        // 1. 유저 메시지 화면에 추가
        addUserMessage(text);
        userInput.setText("");

        // 2. "생각 중..." 로딩 메시지 추가
        View loadingView = addAiMessage("생각 중...");

        // 3. 서버(OpenAI)로 요청 보내기
        // TODO: ApiService를 이용해 POST /api/chat 로 text를 전송하세요.
        /*
        ChatRequest request = new ChatRequest(text);
        apiService.sendChatMessage(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                // 로딩 뷰 제거
                chatWindow.removeView(loadingView);

                if (response.isSuccessful() && response.body() != null) {
                    addAiMessage(response.body().getReply());
                } else {
                    addAiMessage("미안하다냥! 서버 연결에 문제가 생겼다냥 🐾");
                }
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                chatWindow.removeView(loadingView);
                addAiMessage("서버 오류났다냥 🐾");
            }
        });
        */
    }

    // 유저 말풍선 생성 및 추가
    private void addUserMessage(String message) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_chat_user, chatWindow, false);
        TextView tvUserMessage = view.findViewById(R.id.tvUserMessage);
        tvUserMessage.setText(message);
        chatWindow.addView(view);
        scrollToBottom();
    }

    // 청냥이 말풍선 생성 및 추가 (View를 반환하여 나중에 '생각 중...'을 지울 수 있게 함)
    private View addAiMessage(String message) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_chat_ai, chatWindow, false);
        TextView tvAiMessage = view.findViewById(R.id.tvAiMessage);
        tvAiMessage.setText(message);
        chatWindow.addView(view);
        scrollToBottom();
        return view;
    }

    // 스크롤을 맨 아래로 내리는 함수
    private void scrollToBottom() {
        chatScrollView.post(() -> chatScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}