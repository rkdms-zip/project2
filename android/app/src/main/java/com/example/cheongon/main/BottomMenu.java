package com.example.cheongon.main;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.example.cheongon.R;
import com.example.cheongon.recommendation.ConditionInputActivity;

public class BottomMenu {

    private final Activity activity;

    private final View btnHome;
    private final View btnPolicy;
    private final View btnCalendar;
    private final View btnMyPage;

    public BottomMenu(Activity activity) {

        this.activity = activity;

        btnHome = activity.findViewById(R.id.btnHome);
        btnPolicy = activity.findViewById(R.id.btnPolicy);
        btnCalendar = activity.findViewById(R.id.btnCalendar);
        btnMyPage = activity.findViewById(R.id.btnMyPage);

        setup();
    }

    private void setup() {

        // 홈
        if (btnHome != null) {
            btnHome.setOnClickListener(view -> {

                if (!(activity instanceof Main)) {
                    Intent intent = new Intent(activity, Main.class);
                    activity.startActivity(intent);
                    activity.finish();
                }
            });
        }

        // 정책 찾기
        if (btnPolicy != null) {
            btnPolicy.setOnClickListener(view -> {

                if (!(activity instanceof ConditionInputActivity)) {
                    Intent intent = new Intent(
                            activity,
                            ConditionInputActivity.class
                    );

                    activity.startActivity(intent);
                }
            });
        }

        // 취업 도구
        if (btnCalendar != null) {
            btnCalendar.setOnClickListener(view -> {

                // 취업 도구 Activity 만들어지면 연결
            });
        }

        // 커뮤니티
        if (btnMyPage != null) {
            btnMyPage.setOnClickListener(view -> {

                // 커뮤니티 Activity 만들어지면 연결
            });
        }
    }
}