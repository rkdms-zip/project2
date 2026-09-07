package com.example.cheongon.main;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;

import com.example.cheongon.R;
import com.example.cheongon.community.BoardActivity;
import com.example.cheongon.mypage.CalendarActivity;
import com.example.cheongon.mypage.MyPageActivity;
import com.example.cheongon.recommendation.ConditionInputActivity;

public class BottomMenu {

    private final Activity activity;

    public BottomMenu(Activity activity) {
        this.activity = activity;

        // 기존 메뉴 이동 동작
        bind(R.id.btnHome, view -> open(Main.class, true));

        bind(R.id.btnPolicy,
                view -> open(ConditionInputActivity.class, false));

        bind(R.id.btnCommunity,
                view -> open(BoardActivity.class, false));

        // btnCalendar는 현재 취업 도구 버튼의 ID입니다.
        bind(R.id.btnCalendar, view ->
                new AlertDialog.Builder(activity)
                        .setTitle("취업 도구")
                        .setMessage("이력서 및 면접 도구는 준비 중입니다.")
                        .setPositiveButton("확인", null)
                        .show()
        );

        // 현재 화면에 맞는 메뉴를 채움형으로 표시
        updateSelectedMenu();
    }

    private void updateSelectedMenu() {
        String className = activity.getClass().getName();

        if (activity instanceof Main) {
            setSelectedMenu(R.id.btnHome);

        } else if (activity instanceof CalendarActivity) {
            // 정책 캘린더는 정책 찾기의 하위 화면
            setSelectedMenu(R.id.btnPolicy);

        } else if (className.startsWith(
                "com.example.cheongon.recommendation.")) {
            // 조건 설정, 추천 정책, 정책 상세, 찜, 소득 계산
            setSelectedMenu(R.id.btnPolicy);

        } else if (className.startsWith(
                "com.example.cheongon.jobtool.")) {
            // 자소서 첨삭, 면접 질문
            setSelectedMenu(R.id.btnCalendar);

        } else if (className.startsWith(
                "com.example.cheongon.community.")) {
            // 게시판, 글쓰기, 게시글 상세, 내 글, 내 댓글
            setSelectedMenu(R.id.btnCommunity);

        } else if (activity instanceof MyPageActivity) {
            setSelectedMenu(R.id.btnMyPage);

        } else {
            // 알림·챗봇 등은 모든 메뉴를 테두리형으로 표시
            setSelectedMenu(View.NO_ID);
        }
    }

    public void setSelectedMenu(int selectedId) {
        updateIcon(
                R.id.btnHome,
                selectedId,
                R.drawable.home_w,
                R.drawable.home_b
        );

        updateIcon(
                R.id.btnPolicy,
                selectedId,
                R.drawable.search_w,
                R.drawable.search_b
        );

        updateIcon(
                R.id.btnCalendar,
                selectedId,
                R.drawable.tool_w,
                R.drawable.tool_b
        );

        updateIcon(
                R.id.btnCommunity,
                selectedId,
                R.drawable.community_w,
                R.drawable.community_b
        );

        updateIcon(
                R.id.btnMyPage,
                selectedId,
                R.drawable.my_w,
                R.drawable.my_b
        );
    }

    private void updateIcon(
            int viewId,
            int selectedId,
            int outlineIcon,
            int filledIcon) {

        ImageView icon = activity.findViewById(viewId);

        if (icon == null) {
            return;
        }

        // 원본 PNG의 검정색을 그대로 사용
        androidx.core.widget.ImageViewCompat.setImageTintList(
                icon, null
        );
        icon.clearColorFilter();

        icon.setImageResource(
                viewId == selectedId ? filledIcon : outlineIcon
        );
    }

    private void bind(int iconId, View.OnClickListener listener) {
        View icon = activity.findViewById(iconId);

        if (icon == null) {
            return;
        }

        icon.setOnClickListener(listener);

        // 아이콘뿐 아니라 메뉴 이름과 주변 영역도 터치 가능
        if (icon.getParent() instanceof View) {
            ((View) icon.getParent()).setOnClickListener(listener);
        }
    }

    private void open(
            Class<? extends Activity> destination,
            boolean finishCurrent) {

        if (destination.isInstance(activity)) {
            return;
        }

        activity.startActivity(new Intent(activity, destination));

        if (finishCurrent) {
            activity.finish();
        }
    }
}