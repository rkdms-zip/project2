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

import java.util.HashMap; // ~~추가~~ : toggleBookmark() 요청 바디 생성을 위해 필요
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PolicyDetailActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvCategory, tvPolicyTitle, tvBenefitAmount, tvOrganization, tvApplyPeriod, tvApplyLink;
    private TextView tvSupportContent, tvDescription, tvAgeRange, tvIncomeCondition, tvEmploymentCondition, tvRegion, tvApplyCondition, tvApplicationMethod;
    private LinearLayout layoutBenefit;

    // ~~변경 시작~~ : 레이아웃의 layoutLike / imgLike / txtLikeCount 를 다루기 위한 필드 추가
    private LinearLayout layoutLike;       // ~~추가~~
    private ImageView imgLike;             // ~~추가~~
    private TextView txtLikeCount;         // ~~추가~~
    private boolean isBookmarked = false;  // ~~추가~~ : 현재 로그인 유저의 찜 여부
    private int usersId = -1;              // ~~추가~~ : 로그인 유저 id (SharedPreferences에서 가져옴)
    // ~~변경 끝~~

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

        // ~~추가~~ : 로그인 유저 id를 SharedPreferences에서 미리 읽어둠 (앱 로그인 저장 방식에 맞춰 key 확인 필요)
        usersId = getSharedPreferences("loginInfo", MODE_PRIVATE).getInt("id", -1); // ~~추가~~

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
            loadBookmarkStatus(); // ~~추가~~ : 상세페이지 진입 시 찜 개수/내 찜 여부를 바로 불러옴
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

        // ~~변경 시작~~ : XML의 layoutLike / imgLike / txtLikeCount 연결
        layoutLike = findViewById(R.id.layoutLike);       // ~~추가~~
        imgLike = findViewById(R.id.imgLike);              // ~~추가~~
        txtLikeCount = findViewById(R.id.txtLikeCount);    // ~~추가~~
        // ~~변경 끝~~
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(view -> finish());
        }

        // ~~변경 시작~~ : 하트 영역(layoutLike) 클릭 시 찜 토글 실행 - 커뮤니티 추천 버튼과 동일한 사용자 경험
        if (layoutLike != null) {                          // ~~추가~~
            layoutLike.setOnClickListener(v -> toggleBookmark()); // ~~추가~~
        }                                                    // ~~추가~~
        // ~~변경 끝~~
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
                        String title = (String) policy.get("policy_name");
                        com.example.cheongon.main.RecentPolicies.record(PolicyDetailActivity.this, policyId, title);
                        if (title == null) title = (String) policy.get("title");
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
                            layoutBenefit.setVisibility(View.GONE);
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

                        // ~~변경 시작~~ : getPolicyDetail 응답에 함께 내려오는 bookmarkCount / bookmarked 값으로도
                        // UI를 갱신할 수 있게 처리 (loadBookmarkStatus()를 별도로 안 태워도 여기서 1차 반영됨)
                        if (resBody.get("bookmarkCount") != null) {                         // ~~추가~~
                            isBookmarked = Boolean.TRUE.equals(resBody.get("bookmarked"));  // ~~추가~~
                            double cnt = ((Number) resBody.get("bookmarkCount")).doubleValue(); // ~~추가~~
                            updateLikeUI((int) cnt);                                        // ~~추가~~
                        }                                                                    // ~~추가~~
                        // ~~변경 끝~~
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

    // ~~변경 시작~~ : 이 메서드부터 파일 끝까지 전부 새로 추가된 부분 (찜=추천 기능)

    /**
     * 상세페이지 진입 시 서버에 현재 정책의 찜 개수와 내 찜 여부를 조회해서 하트 UI에 반영
     */
    private void loadBookmarkStatus() { // ~~추가~~
        if (usersId <= 0 || policyId == null) {
            // 비로그인 상태여도 전체 찜 개수는 보여주고 싶다면 usersId 없이도 호출 가능하도록 서버가 처리함
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getBookmarkStatus(policyId, usersId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();
                    isBookmarked = Boolean.TRUE.equals(body.get("bookmarked"));
                    double count = body.get("count") != null ? ((Number) body.get("count")).doubleValue() : 0;
                    updateLikeUI((int) count);
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                // 실패해도 화면은 그대로 유지 (기본값 표시)
            }
        });
    }

    /**
     * 하트 아이콘 채움/빈 상태 및 찜 개수 텍스트를 갱신
     */
    private void updateLikeUI(int count) { // ~~추가~~
        imgLike.setImageResource(isBookmarked ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        txtLikeCount.setText(String.valueOf(count));
    }

    /**
     * layoutLike 클릭 시 호출 - 커뮤니티 게시글 좋아요 토글과 동일한 방식으로
     * 찜 추가/취소를 서버에 요청하고, 응답으로 받은 최신 개수/상태를 바로 반영
     */
    private void toggleBookmark() { // ~~추가~~
        if (usersId <= 0) {
            Snackbar.make(findViewById(android.R.id.content), "로그인이 필요합니다.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Map<String, Object> req = new HashMap<>();
        req.put("users_id", usersId);
        req.put("policy_id", policyId);

        apiService.toggleBookmark(req).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();
                    isBookmarked = Boolean.TRUE.equals(body.get("bookmarked"));
                    double count = body.get("count") != null ? ((Number) body.get("count")).doubleValue() : 0;
                    updateLikeUI((int) count);
                } else {
                    Snackbar.make(findViewById(android.R.id.content), "찜 처리에 실패했습니다.", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Snackbar.make(findViewById(android.R.id.content), "통신 실패: " + t.getMessage(), Snackbar.LENGTH_SHORT).show();
            }
        });
    }
    // ~~변경 끝~~
}
