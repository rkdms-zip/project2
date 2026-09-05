package com.example.cheongon.recommendation;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.FloatingChatbotHelper;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;
import com.google.android.material.snackbar.Snackbar;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PolicyDetailActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvCategory, tvPolicyTitle, tvApplyPeriod, tvApplyLink;
    private TextView tvOrganization, tvAgeRange, tvDescription;

    private String policyId;
    private Hamburger hamburger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy_detail);

        // 1. 공통 컴포넌트 초기화 (ConditionInputActivity와 동일한 방식)
        hamburger = new Hamburger(this);
        new TopHeader(this);
        new BottomMenu(this);

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

        // 2. 인텐트로부터 정책 ID 받아오기 (문자열 및 숫자 모두 안전하게 대응)
        policyId = getIntent().getStringExtra("policy_id");
        if (policyId == null) {
            policyId = getIntent().getStringExtra("POLICY_ID");
        }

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

        // 3. 뷰 초기화
        initViews();

        // 4. 이벤트 리스너 설정
        setupListeners();

        // 5. 서버 데이터 로드
        if (policyId != null && !policyId.equals("-1")) {
            loadPolicyData();
        } else {
            Snackbar.make(findViewById(android.R.id.content), "정책 정보를 찾을 수 없습니다.", Snackbar.LENGTH_SHORT).show();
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
        if (btnBack != null) {
            btnBack.setOnClickListener(view -> finish());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 화면에 다시 돌아올 때 햄버거 메뉴의 로그인 정보 새로고침
        if (hamburger != null) {
            hamburger.updateLoginState();
        }
    }

    private void loadPolicyData() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        Call<Map<String, Object>> call = apiService.getPolicyDetail(policyId);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> resBody = response.body();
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
                    Snackbar.make(findViewById(android.R.id.content), "정책 정보를 불러오지 못했습니다.", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Snackbar.make(findViewById(android.R.id.content), "서버 통신 실패: " + t.getMessage(), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

}