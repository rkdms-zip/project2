package com.example.cheongon.mypage;

import android.content.Intent;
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
import com.example.cheongon.login.LoginActivity;
import com.example.cheongon.login.SignupActivity;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.recommendation.ConditionInputActivity;
import com.example.cheongon.main.Main;

// Retrofit 관련 패키지 임포트 필요 (나중에 서버 연결 시)

public class ChatbotActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private TextView btnMenu;
    private ImageView btnBack; // 👈 방금 추가하신 파란 바 뒤로가기 버튼

    // 햄버거 메뉴 레이아웃 요소들
    private LinearLayout layoutLoggedOut;
    private LinearLayout layoutLoggedIn;
    private LinearLayout layoutMemberMenu;

    private TextView tvUserName;
    private TextView btnLogin;
    private TextView btnSignUp;
    private TextView btnLogout;

    private TextView drawerHome;
    private TextView drawerPolicy;

    private SharedPreferences loginPreferences;

    // 챗봇 화면 요소들
    private ScrollView chatScrollView;
    private LinearLayout chatWindow;
    private EditText userInput;
    private Button btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        new BottomMenu(this);

        loginPreferences = getSharedPreferences("loginInfo", MODE_PRIVATE);

        initViews();
        updateDrawerLoginState();
        setupListeners();

        // 챗봇 첫 시작 인사말 추가
        addAiMessage("안녕! 나는 청온의 도우미 청냥이야 🐾\n궁금한 거 물어봐줘!");
    }



    @Override
    protected void onResume() {
        super.onResume();
        // 화면으로 다시 돌아올 때 로그인 상태 새로고침
        updateDrawerLoginState();
    }

    private void initViews() {
        // 공통 상단바 뷰
        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        btnBack = findViewById(R.id.btnBack);

        // 챗봇 영역 뷰
        chatScrollView = findViewById(R.id.chatScrollView);
        chatWindow = findViewById(R.id.chatWindow);
        userInput = findViewById(R.id.userInput);
        btnSend = findViewById(R.id.btnSend);

        // 햄버거 메뉴 내부 뷰
        layoutLoggedOut = findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = findViewById(R.id.layoutLoggedIn);
        layoutMemberMenu = findViewById(R.id.layoutMemberMenu);

        tvUserName = findViewById(R.id.tvUserName);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogout = findViewById(R.id.btnLogout);

        drawerHome = findViewById(R.id.drawerHome);
        drawerPolicy = findViewById(R.id.drawerPolicy);
    }

    private void setupListeners() {
        // 뒤로가기
        btnBack.setOnClickListener(view -> finish());

//        // 햄버거 메뉴 열기
//        btnMenu.setOnClickListener(view -> drawerLayout.openDrawer(GravityCompat.START));
//
//        // 메시지 전송 버튼
//        btnSend.setOnClickListener(view -> sendMessage());
//
//        // ==========================================
//        // 햄버거 메뉴 리스너 설정
//        // ==========================================
//
//        // 로그인
//        btnLogin.setOnClickListener(view -> {
//            Intent intent = new Intent(ChatbotActivity.this, LoginActivity.class);
//            startActivity(intent);
//        });
//
//        // 회원가입
//        btnSignUp.setOnClickListener(view -> {
//            Intent intent = new Intent(ChatbotActivity.this, SignupActivity.class);
//            startActivity(intent);
//        });
//
//        // 홈 이동
//        drawerHome.setOnClickListener(view -> {
//            Intent intent = new Intent(ChatbotActivity.this, Main.class);
//            startActivity(intent);
//            drawerLayout.closeDrawers();
//        });
//
//        // 정책 찾기 이동
//        drawerPolicy.setOnClickListener(view -> {
//            Intent intent = new Intent(ChatbotActivity.this, ConditionInputActivity.class);
//            startActivity(intent);
//            drawerLayout.closeDrawers();
//        });
//
//        // 로그인 후 프로필 (마이페이지) 클릭
//        layoutLoggedIn.setOnClickListener(view -> {
//            Intent intent = new Intent(ChatbotActivity.this, MyPageActivity.class);
//            startActivity(intent);
//            drawerLayout.closeDrawers();
//        });
//
//        // 로그아웃
//        btnLogout.setOnClickListener(view -> {
//            loginPreferences.edit().clear().apply();
//            updateDrawerLoginState();
//            drawerLayout.closeDrawers();
//            Toast.makeText(this, "로그아웃 되었습니다.", Toast.LENGTH_SHORT).show();
//        });
    }

    private void updateDrawerLoginState() {
        boolean isLoggedIn = loginPreferences.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            layoutLoggedOut.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);
            layoutMemberMenu.setVisibility(View.VISIBLE);

            String userName = loginPreferences.getString("userName", "사용자");
            tvUserName.setText(userName + "님");
        } else {
            layoutLoggedOut.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
            layoutMemberMenu.setVisibility(View.GONE);
        }
    }

    private void sendMessage() {
        String text = userInput.getText().toString().trim();
        if (text.isEmpty()) return;

        // 1. 유저 메시지 화면에 추가
        addUserMessage(text);
        userInput.setText("");

        // 2. "생각 중..." 로딩 메시지 추가
        View loadingView = addAiMessage("생각 중...");

        // 3. 서버(OpenAI)로 요청 보내기 (나중에 주석 풀고 구현하시면 됩니다!)
        // TODO: ApiService를 이용해 POST /api/chat 통신 구현
        /*
        ChatRequest request = new ChatRequest(text);
        apiService.sendChatMessage(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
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

    // 유저 말풍선 뷰 생성
    private void addUserMessage(String message) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_chat_user, chatWindow, false);
        TextView tvUserMessage = view.findViewById(R.id.tvUserMessage);
        tvUserMessage.setText(message);
        chatWindow.addView(view);
        scrollToBottom();
    }

    // 청냥이 말풍선 뷰 생성 (나중에 지울 수 있도록 View 객체 반환)
    private View addAiMessage(String message) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_chat_ai, chatWindow, false);
        TextView tvAiMessage = view.findViewById(R.id.tvAiMessage);
        tvAiMessage.setText(message);
        chatWindow.addView(view);
        scrollToBottom();
        return view;
    }

    // 메시지가 추가될 때마다 스크롤을 맨 아래로 이동
    private void scrollToBottom() {
        chatScrollView.post(() -> chatScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}