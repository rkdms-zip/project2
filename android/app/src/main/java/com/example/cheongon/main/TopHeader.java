package com.example.cheongon.main;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.example.cheongon.R;

public class TopHeader {

    private final Activity activity;

    public TopHeader(Activity activity) {
        this.activity = activity;

        initHeader();
    }

    private void initHeader() {
        View notification = activity.findViewById(R.id.btnNotification);
        if (notification != null) {
            notification.setOnClickListener(v ->
                    new androidx.appcompat.app.AlertDialog.Builder(activity)
                            .setTitle("알림")
                            .setMessage("알림 기능은 준비 중입니다.")
                            .setPositiveButton("확인", null)
                            .show());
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
