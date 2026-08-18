package com.example.cheongon.recommendation;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import com.example.cheongon.R;
import com.example.cheongon.login.LoginActivity;
import com.example.cheongon.login.SignupActivity;
import com.example.cheongon.mypage.MyPageActivity;
import com.example.cheongon.server.Main;

public class ConditionInputActivity extends AppCompatActivity {

    // 화면에 있는 요소들
    private TextView tvAge;
    private TextView tvProgress;

    private SeekBar seekBarAge;

    private Spinner spinnerRegion;
    private Spinner spinnerSubRegion;
    private Spinner spinnerJob;
    private Spinner spinnerFamily;
    private Spinner spinnerWeak;
    private Spinner spinnerMilitary;
    private Spinner spinnerIncome;

    private Button btnMale;
    private Button btnFemale;
    private Button btnMatching;
    private DrawerLayout drawerLayout;
    private TextView btnMenu;
    ImageView btnBack;

    // 햄버거 메뉴 요소들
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

    private int selectedCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // activity_condition_input.xml 화면 연결
        setContentView(R.layout.activity_condition_input);

        // =========================
        // XML 요소 연결
        // =========================

        tvAge = findViewById(R.id.tvAge);
        tvProgress = findViewById(R.id.tvProgress);

        seekBarAge = findViewById(R.id.seekBarAge);

        spinnerRegion = findViewById(R.id.spinnerRegion);
        spinnerSubRegion = findViewById(R.id.spinnerSubRegion);
        spinnerJob = findViewById(R.id.spinnerJob);
        spinnerFamily = findViewById(R.id.spinnerFamily);
        spinnerWeak = findViewById(R.id.spinnerWeak);
        spinnerMilitary = findViewById(R.id.spinnerMilitary);
        spinnerIncome = findViewById(R.id.spinnerIncome);

        btnMale = findViewById(R.id.btnMale);
        btnFemale = findViewById(R.id.btnFemale);
        btnMatching = findViewById(R.id.btnMatching);

        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);

        btnBack = findViewById(R.id.btnBack);

        // 햄버거 메뉴 요소 연결
        layoutLoggedOut = findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = findViewById(R.id.layoutLoggedIn);
        layoutMemberMenu = findViewById(R.id.layoutMemberMenu);

        tvUserName = findViewById(R.id.tvUserName);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogout = findViewById(R.id.btnLogout);

        drawerHome = findViewById(R.id.drawerHome);
        drawerPolicy = findViewById(R.id.drawerPolicy);

        loginPreferences =
                getSharedPreferences("loginInfo", MODE_PRIVATE);

        updateDrawerLoginState();

        // 조건 입력 화면에서는 '정책 찾기' 숨김
        drawerPolicy.setVisibility(View.GONE);

        btnBack.setOnClickListener(view -> {
            finish();
        });

        btnMenu.setOnClickListener(view -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // 로그인
        btnLogin.setOnClickListener(view -> {
            Intent intent =
                    new Intent(ConditionInputActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // 회원가입
        btnSignUp.setOnClickListener(view -> {
            Intent intent =
                    new Intent(ConditionInputActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        // 홈
        drawerHome.setOnClickListener(view -> {
            Intent intent =
                    new Intent(ConditionInputActivity.this, Main.class);
            startActivity(intent);
            drawerLayout.closeDrawers();
        });

        // 프로필
        layoutLoggedIn.setOnClickListener(view -> {
            Intent intent =
                    new Intent(ConditionInputActivity.this, MyPageActivity.class);
            startActivity(intent);

            drawerLayout.closeDrawers();
        });

        // 로그아웃
        btnLogout.setOnClickListener(view -> {
            loginPreferences.edit()
                    .clear()
                    .apply();

            updateDrawerLoginState();
            drawerLayout.closeDrawers();
        });

        // =========================
        // 연령 슬라이더
        // =========================

        seekBarAge.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {
                        int age = 19 + progress;
                        tvAge.setText(age + "세");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar
                    ) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar
                    ) {
                    }
                }
        );

        // =========================
        // Spinner 목록 연결
        // =========================

        setSpinner(
                spinnerRegion,
                new String[]{
                        "거주지를 선택해주세요",
                        "서울특별시",
                        "경기도",
                        "인천광역시",
                        "부산광역시",
                        "대구광역시",
                        "광주광역시",
                        "대전광역시",
                        "울산광역시",
                        "세종특별자치시",
                        "강원특별자치도",
                        "충청북도",
                        "충청남도",
                        "전북특별자치도",
                        "전라남도",
                        "경상북도",
                        "경상남도",
                        "제주특별자치도"
                }
        );

        setSpinner(
                spinnerJob,
                new String[]{
                        "재직 상태를 선택해주세요",
                        "재직자",
                        "미취업자",
                        "학생",
                        "자영업자",
                        "프리랜서",
                        "기타"
                }
        );

        setSpinner(
                spinnerFamily,
                new String[]{
                        "가구 특성을 선택해주세요",
                        "1인 가구",
                        "다인가구",
                        "한부모 가구",
                        "다문화 가구",
                        "해당 없음"
                }
        );

        setSpinner(
                spinnerWeak,
                new String[]{
                        "취약계층 여부를 선택해주세요",
                        "해당 없음",
                        "기초생활수급자",
                        "차상위계층",
                        "장애인",
                        "기타"
                }
        );

        setSpinner(
                spinnerMilitary,
                new String[]{
                        "병역 상태를 선택해주세요",
                        "해당 없음",
                        "미필",
                        "복무 중",
                        "군필",
                        "면제"
                }
        );

        setSpinner(
                spinnerIncome,
                new String[]{
                        "소득 현황을 선택해주세요",
                        "기준 중위소득 50% 이하",
                        "기준 중위소득 50~100%",
                        "기준 중위소득 100~150%",
                        "기준 중위소득 150% 초과",
                        "소득 정보 없음"
                }
        );

        // =========================
        // 성별 선택
        // =========================

        btnMale.setOnClickListener(view -> {

            btnMale.setBackgroundColor(
                    getColor(R.color.blue)
            );

            btnMale.setTextColor(
                    getColor(android.R.color.white)
            );

            btnFemale.setBackgroundColor(
                    getColor(android.R.color.darker_gray)
            );

            btnFemale.setTextColor(
                    getColor(android.R.color.black)
            );
        });

        btnFemale.setOnClickListener(view -> {

            btnFemale.setBackgroundColor(
                    getColor(R.color.blue)
            );

            btnFemale.setTextColor(
                    getColor(android.R.color.white)
            );

            btnMale.setBackgroundColor(
                    getColor(android.R.color.darker_gray)
            );

            btnMale.setTextColor(
                    getColor(android.R.color.black)
            );
        });

        // =========================
        // 매칭 결과 버튼
        // =========================

        btnMatching.setOnClickListener(view -> {

            // 다음 단계에서
            // 매칭 결과 화면으로 연결할 예정

        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        updateDrawerLoginState();
    }

    // 로그인 상태에 따라 햄버거 메뉴를 변경
    private void updateDrawerLoginState() {

        boolean isLoggedIn =
                loginPreferences.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {

            layoutLoggedOut.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);
            layoutMemberMenu.setVisibility(View.VISIBLE);

            String userName =
                    loginPreferences.getString(
                            "userName",
                            "사용자"
                    );

            tvUserName.setText(userName + "님");

        } else {

            layoutLoggedOut.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
            layoutMemberMenu.setVisibility(View.GONE);
        }
    }

    // Spinner에 목록을 넣는 공통 함수
    private void setSpinner(
            Spinner spinner,
            String[] items
    ) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        items
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

}