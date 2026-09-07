package com.example.cheongon.mypage;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.R;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.BottomMenu;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.main.TopHeader;

import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatbotActivity extends AppCompatActivity {

    private ImageView btnBack;

    // 챗봇 화면 요소들
    private ScrollView chatScrollView;
    private LinearLayout chatWindow;
    private EditText userInput;
    private ImageButton btnSend;

    private Hamburger hamburger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // 햄버거 메뉴와 하단 메뉴 모두 활성화
        hamburger = new Hamburger(this);
        new BottomMenu(this);

        new TopHeader(this);

        initViews();
        setupListeners();

        // 챗봇 첫 시작 인사말
        addAiMessage("안녕! 나는 청온의 도우미 청냥이야 🐾\n궁금한 거 물어봐줘!");
    }

    // 화면에 다시 돌아올 때 햄버거 메뉴 로그인 정보 새로고침
    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) {
            hamburger.updateLoginState();
        }
    }

    private void initViews() {
        // 상단 뒤로가기
        btnBack = findViewById(R.id.btnBack);

        // 챗봇 영역 뷰
        chatScrollView = findViewById(R.id.chatScrollView);
        chatWindow = findViewById(R.id.chatWindow);
        userInput = findViewById(R.id.userInput);
        btnSend = findViewById(R.id.btnSend);
    }

    private void setupListeners() {
        // 뒤로가기
        btnBack.setOnClickListener(view -> finish());

        // 메시지 전송 버튼
        btnSend.setOnClickListener(view -> sendMessage());
    }

    private void sendMessage() {
        String text = userInput.getText().toString().trim();
        if (text.isEmpty()) return;

        // 1. 유저 메시지 화면에 추가
        addUserMessage(text);
        userInput.setText("");

        // 2. "생각 중..." 로딩 메시지 추가
        View loadingView = addAiMessage("생각 중...");

        // 3. 서버(Node.js /api/chat)로 요청 보내기
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        Map<String, String> request = new HashMap<>();
        request.put("message", text);

        apiService.sendChatMessage(request).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                // "생각 중..." 메시지 삭제
                chatWindow.removeView(loadingView);

                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();

                    try {
                        Map<String, Object> data = (Map<String, Object>) body.get("data");
                        String reply = (String) data.get("reply");

                        if (reply != null && !reply.isEmpty()) {
                            addAiMessage(reply);
                        } else {
                            addAiMessage("청냥이가 답장을 받아오지 못했다냥! 🐾");
                        }
                    } catch (Exception e) {
                        // 🔍 안드로이드 Logcat에 데이터 파싱 에러 출력
                        android.util.Log.e("ChatbotError", "데이터 파싱 실패: " + e.getMessage());
                        addAiMessage("응답을 처리하는 중에 문제가 생겼다냥 🐾");
                    }

                } else {
                    // 🔍 서버가 200 외의 에러 코드(400, 500 등)를 보냈을 때의 로그
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "정보 없음";
                        android.util.Log.e("ChatbotError", "서버 응답 에러 [코드 " + response.code() + "]: " + errorBody);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    addAiMessage("미안하다냥! 서버 연결에 문제가 생겼다냥 🐾");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                // "생각 중..." 메시지 삭제
                chatWindow.removeView(loadingView);

                // 🔍 아예 인터넷 연결이나 주소(IP)가 틀려서 통신 자체를 실패했을 때의 로그
                android.util.Log.e("ChatbotError", "서버 통신 실패 (네트워크/주소 오류): " + t.getMessage());
                t.printStackTrace();

                addAiMessage("서버 통신에 실패했다냥 🐾");
            }
        });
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