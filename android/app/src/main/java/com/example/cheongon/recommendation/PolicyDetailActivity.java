package com.example.cheongon.recommendation;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.FloatingChatbotHelper;
import com.example.cheongon.main.Hamburger;
import com.google.android.material.snackbar.Snackbar;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PolicyDetailActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvCategory, tvPolicyTitle, tvBenefitAmount, tvOrganization, tvApplyPeriod, tvApplyLink;
    private TextView tvSupportContent, tvDescription, tvAgeRange, tvIncomeCondition, tvEmploymentCondition, tvRegion, tvApplyCondition, tvApplicationMethod;
    private LinearLayout layoutBenefit;

    private String policyId;
    private Hamburger hamburger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy_detail);

        // 1. 공통 컴포넌트 초기화
        hamburger = new Hamburger(this);
        new com.example.cheongon.main.TopHeader(this);
        new BottomMenu(this);

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

        // 2. 인텐트로부터 정책 ID 받아오기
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
        tvBenefitAmount = findViewById(R.id.tvBenefitAmount);
        tvOrganization = findViewById(R.id.tvOrganization);
        tvApplyPeriod = findViewById(R.id.tvApplyPeriod);
        tvApplyLink = findViewById(R.id.tvApplyLink);

        tvSupportContent = findViewById(R.id.tvSupportContent);
        tvDescription = findViewById(R.id.tvDescription);

        tvAgeRange = findViewById(R.id.tvAgeRange);
        tvIncomeCondition = findViewById(R.id.tvIncomeCondition);
        tvEmploymentCondition = findViewById(R.id.tvEmploymentCondition);
        tvRegion = findViewById(R.id.tvRegion);
        tvApplyCondition = findViewById(R.id.tvApplyCondition);

        tvApplicationMethod = findViewById(R.id.tvApplicationMethod);
        layoutBenefit = findViewById(R.id.layoutBenefit);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(view -> finish());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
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
                        // 1. 정책 제목
                        String title = (String) policy.get("policy_name"); // DB 컬럼명 맞춤 (기존 title에서 수정)
                        if (title == null) title = (String) policy.get("title"); // 혹시 모를 호환성
                        tvPolicyTitle.setText(title != null ? title : "-");

                        // 2. 카테고리 & 서브카테고리 조합
                        String category = (String) policy.get("category");
                        String categorySub = (String) policy.get("category_sub");
                        String categoryText = (category != null ? category : "청년정책");
                        if (categorySub != null && !categorySub.isEmpty()) {
                            categoryText += " > " + categorySub;
                        }
                        tvCategory.setText(categoryText);

                        // 3. 지원 혜택 금액 강조
                        String benefit = (String) policy.get("benefit_amount");
                        if (benefit != null && !benefit.isEmpty() && !benefit.equals("-")) {
                            layoutBenefit.setVisibility(View.VISIBLE);
                            tvBenefitAmount.setText(benefit);
                        } else {
                            layoutBenefit.setVisibility(View.GONE); // 금액 정보 없으면 배너 숨김
                        }

                        // 4. 기관 및 기간
                        String org = (String) policy.get("organization");
                        tvOrganization.setText("지원 기관: " + (org != null && !org.isEmpty() ? org : "-"));

                        String startDate = (String) policy.get("start_date");
                        String endDate = (String) policy.get("end_date");
                        if (startDate != null || endDate != null) {
                            String periodStr = (startDate != null ? startDate : "") + " ~ " + (endDate != null ? endDate : "상시");
                            tvApplyPeriod.setText("신청 기간: " + periodStr);
                        } else {
                            tvApplyPeriod.setText("신청 기간: 상시 신청");
                        }

                        // 5. 지원 내용 및 개요
                        String support = (String) policy.get("support_content");
                        tvSupportContent.setText(support != null && !support.isEmpty() ? support : "지원 내용 정보가 없습니다.");

                        String desc = (String) policy.get("description");
                        tvDescription.setText(desc != null && !desc.isEmpty() ? desc : "상세 개요가 없습니다.");

                        // 6. 자격 조건 (나이, 소득, 취업, 지역)
                        Object minAge = policy.get("min_age");
                        Object maxAge = policy.get("max_age");
                        if (minAge != null || maxAge != null) {
                            tvAgeRange.setText("• 연령 조건: " + (minAge != null ? minAge : "0") + "세 ~ " + (maxAge != null ? maxAge : "제한없음") + "세");
                        } else {
                            tvAgeRange.setText("• 연령 조건: 제한 없음");
                        }

                        String income = (String) policy.get("income_condition");
                        if (income == null || income.isEmpty()) {
                            Object minInc = policy.get("min_income");
                            Object maxInc = policy.get("max_income");
                            if (minInc != null || maxInc != null) {
                                income = "소득 기준 충족자";
                            }
                        }
                        tvIncomeCondition.setText("• 소득 조건: " + (income != null && !income.isEmpty() ? income : "제한 없음"));

                        String employment = (String) policy.get("employment_condition");
                        tvEmploymentCondition.setText("• 취업 상태: " + (employment != null && !employment.isEmpty() ? employment : "제한 없음"));

                        String region = (String) policy.get("region");
                        tvRegion.setText("• 거주 지역: " + (region != null && !region.isEmpty() ? region : "전국"));

                        String applyCondition = (String) policy.get("apply_condition");
                        tvApplyCondition.setText(applyCondition != null && !applyCondition.isEmpty() ? applyCondition : "추가 신청 자격 요건이 없습니다.");

                        // 7. 신청 방법
                        String appMethod = (String) policy.get("application_method");
                        tvApplicationMethod.setText(appMethod != null && !appMethod.isEmpty() ? appMethod : "온라인 또는 방문 접수");

                        // 8. 신청 링크 처리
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