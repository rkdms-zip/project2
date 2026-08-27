package com.example.cheongon.main;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cheongon.R;
import com.example.cheongon.login.LoginActivity;
import com.example.cheongon.login.SignupActivity;
import com.example.cheongon.mypage.MyPageActivity;
import com.example.cheongon.recommendation.ConditionInputActivity;

public class Hamburger {

    private final Activity activity;
    private final DrawerLayout drawerLayout;

    private final LinearLayout layoutLoggedOut;
    private final LinearLayout layoutLoggedIn;
    private final LinearLayout layoutMemberMenu;

    private final TextView tvUserName;
    private final TextView btnLogin;
    private final TextView btnSignUp;
    private final TextView btnLogout;

    private final TextView btnMenu;
    private final TextView drawerHome;
    private final TextView drawerPolicy;

    private final SharedPreferences loginPreferences;

    public Hamburger(Activity activity) {

        this.activity = activity;

        drawerLayout = activity.findViewById(R.id.drawerLayout);

        layoutLoggedOut = activity.findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = activity.findViewById(R.id.layoutLoggedIn);
        layoutMemberMenu = activity.findViewById(R.id.layoutMemberMenu);

        tvUserName = activity.findViewById(R.id.tvUserName);
        btnLogin = activity.findViewById(R.id.btnLogin);
        btnSignUp = activity.findViewById(R.id.btnSignUp);
        btnLogout = activity.findViewById(R.id.btnLogout);

        btnMenu = activity.findViewById(R.id.btnMenu);
        drawerHome = activity.findViewById(R.id.drawerHome);
        drawerPolicy = activity.findViewById(R.id.drawerPolicy);

        loginPreferences =
                activity.getSharedPreferences(
                        "loginInfo",
                        Activity.MODE_PRIVATE
                );

        setup();
        updateLoginState();
    }

    private void setup() {

        // 햄버거 열기
        if (btnMenu != null) {
            btnMenu.setOnClickListener(view ->
                    drawerLayout.openDrawer(GravityCompat.START)
            );
        }

        // 로그인
        btnLogin.setOnClickListener(view ->
                activity.startActivity(
                        new Intent(activity, LoginActivity.class)
                )
        );

        // 회원가입
        btnSignUp.setOnClickListener(view ->
                activity.startActivity(
                        new Intent(activity, SignupActivity.class)
                )
        );

        // 홈
        drawerHome.setOnClickListener(view -> {

            if (!(activity instanceof Main)) {
                activity.startActivity(
                        new Intent(activity, Main.class)
                );
            }

            drawerLayout.closeDrawers();
        });

        // 정책 찾기
        drawerPolicy.setOnClickListener(view -> {

            activity.startActivity(
                    new Intent(
                            activity,
                            ConditionInputActivity.class
                    )
            );

            drawerLayout.closeDrawers();
        });

        // 마이페이지
        layoutLoggedIn.setOnClickListener(view -> {

            activity.startActivity(
                    new Intent(
                            activity,
                            MyPageActivity.class
                    )
            );

            drawerLayout.closeDrawers();
        });

        // 로그아웃
        btnLogout.setOnClickListener(view -> {

            loginPreferences.edit()
                    .clear()
                    .apply();

            updateLoginState();
            drawerLayout.closeDrawers();
        });
    }

    public void updateLoginState() {

        boolean isLoggedIn =
                loginPreferences.getBoolean(
                        "isLoggedIn",
                        false
                );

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
}