package com.example.cheongon.community;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PostWriteActivity extends AppCompatActivity {

    private EditText etTitle, etContent;
    private TextView btnSubmit;
    private ImageView btnBack;
    private Hamburger hamburger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_write);

        // 상단, 하단, 햄버거 메뉴 세팅
        new TopHeader(this);
        new BottomMenu(this);
        hamburger = new Hamburger(this);

        // UI 요소 연결
        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnBack = findViewById(R.id.btnBack);

        // 뒤로가기 버튼 이벤트
        btnBack.setOnClickListener(v -> finish());

        // 등록 버튼 이벤트
        btnSubmit.setOnClickListener(v -> savePost());
    }

    private void savePost() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        // 입력값 검증
        if (title.isEmpty()) {
            Toast.makeText(this, "제목을 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (content.isEmpty()) {
            Toast.makeText(this, "내용을 입력해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 현재 날짜 구하기
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        // 서버 전송 데이터 구성
        Map<String, Object> postData = new HashMap<>();
        postData.put("title", title);
        postData.put("content", content);
        postData.put("date", currentDate);

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.createPost(postData).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(PostWriteActivity.this, "게시글이 등록되었습니다.", Toast.LENGTH_SHORT).show();
                    finish(); // 작성 화면 종료 후 게시판(BoardActivity)으로 복귀
                } else {
                    // 서버 에러 상태 코드와 response body 메시지 출력
                    Log.e("PostWriteActivity", "등록 실패 HTTP Status Code: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            Log.e("PostWriteActivity", "Server Error Body: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(PostWriteActivity.this, "게시글 등록에 실패했습니다. (코드: " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e("PostWriteActivity", "통신 에러: " + t.getMessage());
                Toast.makeText(PostWriteActivity.this, "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) {
            hamburger.updateLoginState();
        }
    }
}