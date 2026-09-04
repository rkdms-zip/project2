package com.example.cheongon.recommendation;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.FloatingChatbotHelper;
import com.example.cheongon.main.TopHeader;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PolicyDetailActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvCategory, tvPolicyTitle, tvApplyPeriod, tvApplyLink;
    private TextView tvOrganization, tvAgeRange, tvDescription;

    private String policyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy_detail);

        new TopHeader(this);
        new BottomMenu(this);

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

// 1. 인텐트로부터 정책 ID 받아오기 (문자열 및 숫자 모두 안전하게 대응)
        policyId = getIntent().getStringExtra("policy_id");
        if (policyId == null) {
            policyId = getIntent().getStringExtra("POLICY_ID");
        }

        // 만약 문자열이 아니라 숫자로(int) 넘어왔을 경우를 대비한 예외 처리
        if (policyId == null) {
            try {
                int intId = getIntent().getIntExtra("policy_id", -1);
                if (intId != -1) {
                    policyId = String.valueOf(intId);
                }
            } catch (Exception e) {
                // 무시
            }
        }

        // 2. 뷰 초기화
        initViews();

        // 3. 이벤트 리스너 설정
        setupListeners();

        // 4. 서버 데이터 로드
        if (policyId != null && !policyId.equals("-1")) {
            loadPolicyData();
        } else {
            Toast.makeText(this, "정책 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvCategory = findViewById(R.id.tvCategory);
        tvPolicyTitle = findViewById(R.id.tvPolicyTitle);
        tvApplyPeriod = findViewById(R.id.tvApplyPeriod);
        tvApplyLink = findViewById(R.id.tvApplyLink);
        tvOrganization = findViewById(R.id.tvOrganization);
        tvAgeRange = findViewById(R.id.tvAgeRange);
        tvDescription = findViewById(R.id.tvDescription);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(view -> finish());
    }

    private void loadPolicyData() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        // 서버의 app.get("/api/policy/:policy_id", ...) 과 통신
        Call<Map<String, Object>> call = apiService.getPolicyDetail(policyId);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> resBody = response.body();

                    // 서버 구조상 'policy' 객체를 가져옴
                    Map<String, Object> policy = (Map<String, Object>) resBody.get("policy");

                    if (policy != null) {
                        // 제목
                        String title = (String) policy.get("title");
                        tvPolicyTitle.setText(title != null ? title : "-");

                        // 카테고리
                        String category = (String) policy.get("category");
                        tvCategory.setText(category != null ? category : "청년정책 > 주거지원");

                        // 기간
                        String period = (String) policy.get("period");
                        tvApplyPeriod.setText("신청기간: " + (period != null ? period : "상시"));

                        // 기관
                        String org = (String) policy.get("organization");
                        tvOrganization.setText("지원 기관: " + (org != null ? org : "-"));

                        // 나이 제한
                        Object minAgeObj = policy.get("min_age");
                        Object maxAgeObj = policy.get("max_age");
                        if (minAgeObj != null && maxAgeObj != null) {
                            tvAgeRange.setText("지원 나이: " + minAgeObj + "세 ~ " + maxAgeObj + "세");
                        } else {
                            tvAgeRange.setText("지원 나이: 제한 없음");
                        }

                        // 지원 내용 / 상세 정보 합쳐서 보여주기
                        String desc = (String) policy.get("description");
                        String support = (String) policy.get("support_content");
                        tvDescription.setText("지원 내용:\n" + (desc != null ? desc : "-") + "\n\n상세 정보:\n" + (support != null ? support : ""));

                        // 신청 링크 처리
                        String applyUrl = (String) policy.get("apply_url");
                        if (applyUrl != null && !applyUrl.isEmpty()) {
                            if (!applyUrl.startsWith("http://") && !applyUrl.startsWith("https://")) {
                                applyUrl = "https://" + applyUrl;
                            }
                            final String finalUrl = applyUrl;
                            tvApplyLink.setText("신청 링크: 바로가기 →");
                            tvApplyLink.setOnClickListener(v -> {
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
                                startActivity(intent);
                            });
                        } else {
                            tvApplyLink.setText("신청 링크: 링크 없음");
                            tvApplyLink.setOnClickListener(null);
                        }
                    }
                } else {
                    Toast.makeText(PolicyDetailActivity.this, "정책 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(PolicyDetailActivity.this, "서버 통신 실패: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}