package com.example.cheongon.mypage;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;
import com.example.cheongon.main.FloatingChatbotHelper;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class NotificationActivity extends AppCompatActivity {
    private final List<NotificationItem> items = new ArrayList<>();
    private NotificationItem.Category selected = null;
    private Hamburger hamburger;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.notification);
        hamburger = new Hamburger(this);
        new TopHeader(this);
        new BottomMenu(this);
        FloatingChatbotHelper.init(this);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        // 현재 MyPageActivity는 빈 클래스이므로 실행 대신 안내합니다.
        View myPage = findViewById(R.id.btnMyPage);
        View.OnClickListener unavailable = v -> showMessage("마이페이지는 준비 중입니다.");
        myPage.setOnClickListener(unavailable);
        if (myPage.getParent() instanceof View) ((View) myPage.getParent()).setOnClickListener(unavailable);
        findViewById(R.id.markAllRead).setOnClickListener(v -> {
            for (NotificationItem item : items) item.read = true;
            render();
            showMessage("모든 알림을 읽음으로 표시했어요.");
        });
        addFilter("전체", null);
        for (NotificationItem.Category category : NotificationItem.Category.values()) addFilter(category.label, category);
        render();
        // 알림 조회 API가 추가되면 성공 콜백에서 submitNotifications(목록)을 호출합니다.
        // 현재는 실제 알림을 임의 생성하지 않고 빈 화면을 표시합니다.
    }

    @Override protected void onResume() {
        super.onResume();
        if (hamburger != null) hamburger.updateLoginState();
    }

    private void addFilter(String label, NotificationItem.Category category) {
        Chip chip = new Chip(this);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        int[][] states = { new int[]{android.R.attr.state_checked}, new int[]{} };
        chip.setChipBackgroundColor(new ColorStateList(states, new int[]{Color.parseColor("#2563EB"), Color.WHITE}));
        chip.setTextColor(new ColorStateList(states, new int[]{Color.WHITE, Color.parseColor("#64748B")}));
        chip.setOnCheckedChangeListener((button, checked) -> {
            if (checked) { selected = category; render(); }
        });
        ((ChipGroup) findViewById(R.id.notificationFilters)).addView(chip);
        if (category == null) chip.setChecked(true);
    }

    /** UI 스레드에서 호출. 읽음 상태의 서버 저장은 API 연결 시 추가합니다. */
    public void submitNotifications(List<NotificationItem> incoming) {
        items.clear();
        if (incoming != null) items.addAll(incoming);
        items.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));
        render();
    }

    private void render() {
        LinearLayout list = findViewById(R.id.notificationList);
        list.removeAllViews();
        int unread = 0, visible = 0;
        String lastGroup = "";
        for (NotificationItem item : items) {
            if (!item.read) unread++;
            if (selected != null && selected != item.category) continue;
            visible++;
            String group = isToday(item.createdAt) ? "오늘" : "이전 알림";
            if (!group.equals(lastGroup)) {
                TextView heading = new TextView(this);
                heading.setText(group);
                heading.setTextColor(Color.parseColor("#64748B"));
                heading.setTextSize(13);
                heading.setPadding(0, dp(8), 0, dp(12));
                list.addView(heading);
                lastGroup = group;
            }
            MaterialCardView card = (MaterialCardView) getLayoutInflater().inflate(R.layout.item_notification, list, false);
            ((TextView) card.findViewById(R.id.notificationCategory)).setText(item.category.label);
            ((TextView) card.findViewById(R.id.notificationTitle)).setText(item.title);
            ((TextView) card.findViewById(R.id.notificationBody)).setText(item.body);
            ((TextView) card.findViewById(R.id.notificationTime)).setText(new SimpleDateFormat("MM.dd HH:mm", Locale.KOREA).format(item.createdAt));
            card.findViewById(R.id.notificationUnread).setVisibility(item.read ? View.GONE : View.VISIBLE);
            card.setCardBackgroundColor(Color.parseColor(item.read ? "#FFFFFF" : "#EFF4FF"));
            card.setOnClickListener(v -> { if (!item.read) { item.read = true; render(); showMessage("읽음으로 표시했어요."); } });
            list.addView(card);
        }
        findViewById(R.id.notificationEmpty).setVisibility(visible == 0 ? View.VISIBLE : View.GONE);
        TextView summary = findViewById(R.id.notificationSummary);
        summary.setText(unread > 0 ? "아직 읽지 않은 알림이 " + unread + "개 있어요." : "새로운 소식을 한곳에서 확인하세요.");
        View markAll = findViewById(R.id.markAllRead);
        markAll.setEnabled(unread > 0);
        markAll.setAlpha(unread > 0 ? 1f : 0.4f);
    }

    private boolean isToday(long time) {
        Calendar now = Calendar.getInstance(), date = Calendar.getInstance();
        date.setTimeInMillis(time);
        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) && now.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR);
    }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void showMessage(String text) {
        Snackbar.make(findViewById(R.id.notificationRoot), text, Snackbar.LENGTH_SHORT)
                .setAnchorView(findViewById(R.id.bottomMenu)).show();
    }
}
