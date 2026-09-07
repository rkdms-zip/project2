package com.example.cheongon.main;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.example.cheongon.R;
import com.example.cheongon.mypage.NotificationActivity;

public class TopHeader {

    private final Activity activity;

    public TopHeader(Activity activity) {
        this.activity = activity;

        initHeader();
    }

    private void initHeader() {
        View notification = activity.findViewById(R.id.btnNotification);
        if (notification != null) {
            notification.setOnClickListener(v -> {
                if (!(activity instanceof NotificationActivity)) {
                    activity.startActivity(new Intent(activity, NotificationActivity.class));
                }
            });
        }

        // 로고 + 청온 클릭
        View headerHome = activity.findViewById(R.id.headerHome);

        if (headerHome != null) {
            headerHome.setOnClickListener(v -> {

                // 이미 메인 화면이면 다시 실행하지 않음
                if (activity instanceof Main) {
                    return;
                }

                Intent intent = new Intent(activity, Main.class);
                activity.startActivity(intent);
            });
        }
    }
}
