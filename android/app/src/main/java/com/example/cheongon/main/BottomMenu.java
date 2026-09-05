package com.example.cheongon.main;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import androidx.appcompat.app.AlertDialog;

import com.example.cheongon.R;
import com.example.cheongon.community.BoardActivity;
import com.example.cheongon.recommendation.ConditionInputActivity;

public class BottomMenu {

    private final Activity activity;

    public BottomMenu(Activity activity) {
        this.activity = activity;
        bind(R.id.btnHome, view -> open(Main.class, true));
        bind(R.id.btnPolicy, view -> open(ConditionInputActivity.class, false));
        bind(R.id.btnCommunity, view -> open(BoardActivity.class, false));
        bind(R.id.btnCalendar, view -> new AlertDialog.Builder(activity)
                .setTitle("취업 도구")
                .setMessage("이력서 및 면접 도구는 준비 중입니다.")
                .setPositiveButton("확인", null)
                .show());
    }

    private void bind(int iconId, View.OnClickListener listener) {
        View icon = activity.findViewById(iconId);
        if (icon == null) {
            return;
        }
        icon.setOnClickListener(listener);
        // 아이콘뿐 아니라 메뉴 이름과 주변 영역도 터치할 수 있게 연결합니다.
        if (icon.getParent() instanceof View) {
            ((View) icon.getParent()).setOnClickListener(listener);
        }
    }

    private void open(Class<? extends Activity> destination, boolean finishCurrent) {
        if (destination.isInstance(activity)) {
            return;
        }
        activity.startActivity(new Intent(activity, destination));
        if (finishCurrent) {
            activity.finish();
        }
    }
}
