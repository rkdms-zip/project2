package com.example.cheongon.recommendation;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cheongon.R;
import com.example.cheongon.login.LoginActivity;
import com.example.cheongon.login.SignupActivity;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.TopHeader;
import com.example.cheongon.mypage.MyPageActivity;
import com.example.cheongon.main.Main;

// import com.example.cheongon.API.ApiClient;
// import com.example.cheongon.API.ApiService;
// Retrofit 관련 패키지 임포트 필요

public class PolicyDetailActivity extends AppCompatActivity {

    // 기존 화면 뷰 요소들
    private ImageView btnBack;
    private TextView tvCategory, tvPolicyTitle, tvApplyPeriod, tvApplyLink;
    private TextView tvOrganization, tvAgeRange, tvDescription;

    private String policyId;

    // 햄버거 메뉴 및 레이아웃 요소들
    private DrawerLayout drawerLayout;
    private TextView btnMenu;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy_detail);

        new TopHeader(this);

        // SharedPreferences 초기화
        loginPreferences = getSharedPreferences("loginInfo", MODE_PRIVATE);

        // 1. 인텐트로부터 정책 ID 받아오기
        policyId = getIntent().getStringExtra("POLICY_ID");

        // 2. 뷰 초기화
        initViews();

        // 3. 햄버거 메뉴 로그인 상태 초기 업데이트
//        updateDrawerLoginState();

        // 4. 이벤트 리스너 설정
        setupListeners();

        // 5. 데이터 로드
        loadPolicyData();
    }

//    @Override
//    protected void onResume() {
//        super.onResume();
//        // 화면에 다시 돌아올 때마다 로그인 상태 업데이트
//        updateDrawerLoginState();
//    }

    private void initViews() {

        new BottomMenu(this);
        // 기존 상세정보 뷰 연결
        btnBack = findViewById(R.id.btnBack);
        tvCategory = findViewById(R.id.tvCategory);
        tvPolicyTitle = findViewById(R.id.tvPolicyTitle);
        tvApplyPeriod = findViewById(R.id.tvApplyPeriod);
        tvApplyLink = findViewById(R.id.tvApplyLink);
        tvOrganization = findViewById(R.id.tvOrganization);
        tvAgeRange = findViewById(R.id.tvAgeRange);
        tvDescription = findViewById(R.id.tvDescription);

//        // 햄버거 메뉴 관련 뷰 연결
//        drawerLayout = findViewById(R.id.drawerLayout);
//        btnMenu = findViewById(R.id.btnMenu);
//
//        layoutLoggedOut = findViewById(R.id.layoutLoggedOut);
//        layoutLoggedIn = findViewById(R.id.layoutLoggedIn);
//        layoutMemberMenu = findViewById(R.id.layoutMemberMenu);

        tvUserName = findViewById(R.id.tvUserName);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogout = findViewById(R.id.btnLogout);

        drawerHome = findViewById(R.id.drawerHome);
        drawerPolicy = findViewById(R.id.drawerPolicy);

        // 상세정보 화면에서는 정책 찾기 메뉴가 보여야 하므로 VISIBLE (생략해도 기본이 VISIBLE)
        drawerPolicy.setVisibility(View.VISIBLE);
    }

    private void setupListeners() {
        // 공통 뒤로가기
        btnBack.setOnClickListener(view -> {
            finish();
        });

//        // 햄버거 메뉴 열기
//        btnMenu.setOnClickListener(view -> {
//            drawerLayout.openDrawer(GravityCompat.START);
//        });
//
//        // 로그인 이동
//        btnLogin.setOnClickListener(view -> {
//            Intent intent = new Intent(PolicyDetailActivity.this, LoginActivity.class);
//            startActivity(intent);
//        });
//
//        // 회원가입 이동
//        btnSignUp.setOnClickListener(view -> {
//            Intent intent = new Intent(PolicyDetailActivity.this, SignupActivity.class);
//            startActivity(intent);
//        });
//
//        // 홈 이동
//        drawerHome.setOnClickListener(view -> {
//            Intent intent = new Intent(PolicyDetailActivity.this, Main.class);
//            startActivity(intent);
//            drawerLayout.closeDrawers();
//        });
//
//        // 정책 찾기 이동 (조건 설정 화면으로 연결)
//        drawerPolicy.setOnClickListener(view -> {
//            Intent intent = new Intent(PolicyDetailActivity.this, ConditionInputActivity.class);
//            startActivity(intent);
//            drawerLayout.closeDrawers();
//        });
//
//        // 프로필(마이페이지) 이동
//        layoutLoggedIn.setOnClickListener(view -> {
//            Intent intent = new Intent(PolicyDetailActivity.this, MyPageActivity.class);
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

    // 로그인 상태에 따라 햄버거 메뉴 변경
//    private void updateDrawerLoginState() {
//        boolean isLoggedIn = loginPreferences.getBoolean("isLoggedIn", false);
//
//        if (isLoggedIn) {
//            layoutLoggedOut.setVisibility(View.GONE);
//            layoutLoggedIn.setVisibility(View.VISIBLE);
//            layoutMemberMenu.setVisibility(View.VISIBLE);
//
//            String userName = loginPreferences.getString("userName", "사용자");
//            tvUserName.setText(userName + "님");
//        } else {
//            layoutLoggedOut.setVisibility(View.VISIBLE);
//            layoutLoggedIn.setVisibility(View.GONE);
//            layoutMemberMenu.setVisibility(View.GONE);
//        }
//    }

    private void loadPolicyData() {
        // TODO: ApiClient와 ApiService를 사용하여 서버통신 구현
        /*
        ApiService apiService = ApiClient.getRetrofit().create(ApiService.class);
        Call<PolicyDetailResponse> call = apiService.getPolicyDetail(policyId);

        call.enqueue(new Callback<PolicyDetailResponse>() {
            @Override
            public void onResponse(Call<PolicyDetailResponse> call, Response<PolicyDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Policy policy = response.body().getPolicy();

                    // UI 업데이트
                    tvPolicyTitle.setText(policy.getTitle());
                    tvOrganization.setText("지원 기관: " + policy.getOrganization());

                    // 나이 제한 로직 등 처리
                    String ageText = (policy.getMinAge() > 0) ?
                        policy.getMinAge() + "세 ~ " + policy.getMaxAge() + "세" : "제한 없음";
                    tvAgeRange.setText("지원 나이: " + ageText);

                    tvDescription.setText("지원 내용: " + policy.getDescription());
                }
            }

            @Override
            public void onFailure(Call<PolicyDetailResponse> call, Throwable t) {
                Toast.makeText(PolicyDetailActivity.this, "데이터 로딩 실패", Toast.LENGTH_SHORT).show();
            }
        });
        */
    }
}