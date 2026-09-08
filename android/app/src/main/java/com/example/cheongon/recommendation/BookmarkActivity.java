package com.example.cheongon.recommendation;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.FloatingChatbotHelper;
import com.example.cheongon.main.TopHeader;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookmarkActivity extends AppCompatActivity {

    private RecyclerView recyclerBookmark;

    private PolicyAdapter policyAdapter;

    // DB에서 가져온 찜 목록
    private final List<Bookmark> bookmarkList =
            new ArrayList<>();

    // 서버에서 가져온 전체 추천 결과
    private final List<Recommendation> recommendationList =
            new ArrayList<>();

    // 실제 찜 화면에 보여줄 추천 정책
    private final List<Recommendation> bookmarkedPolicyList =
            new ArrayList<>();

    private TextView txtCount;
    private TextView txtSort;

    private int usersId = -1;

    private Hamburger hamburger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmark);

        usersId = getSharedPreferences("loginInfo", MODE_PRIVATE)
                .getInt("id", -1);

        if (usersId <= 0) {

            Snackbar.make(
                    findViewById(android.R.id.content),
                    "로그인 정보가 없습니다.",
                    Snackbar.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        new TopHeader(this);
        new BottomMenu(this);
        FloatingChatbotHelper.init(this);

        hamburger = new Hamburger(this);

        initViews();
        setupRecyclerView();
        setupListeners();

        updateCount();

        loadBookmarks();
    }

    private void initViews() {

        recyclerBookmark =
                findViewById(R.id.recyclerBookmark);

        txtCount =
                findViewById(R.id.txtCount);

        txtSort =
                findViewById(R.id.txtSort);
    }

    private void setupRecyclerView() {

        recyclerBookmark.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // 찜 화면 모드
        policyAdapter =
                new PolicyAdapter(
                        bookmarkedPolicyList,
                        bookmarkList,
                        usersId,
                        true,
                        this::updateCount
                );

        recyclerBookmark.setAdapter(
                policyAdapter
        );
    }

    private void setupListeners() {

        findViewById(R.id.btnBack)
                .setOnClickListener(view -> finish());

        txtSort.setOnClickListener(view ->
                showSortMenu()
        );
    }

    // 찜 목록 조회
    private void loadBookmarks() {

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        apiService.getBookmarks(usersId)
                .enqueue(
                        new Callback<List<Bookmark>>() {

                            @Override
                            public void onResponse(
                                    Call<List<Bookmark>> call,
                                    Response<List<Bookmark>> response
                            ) {

                                if (response.isSuccessful()
                                        && response.body() != null) {

                                    bookmarkList.clear();

                                    bookmarkList.addAll(
                                            response.body()
                                    );

                                    Log.d(
                                            "BOOKMARK",
                                            "찜 목록 개수: "
                                                    + bookmarkList.size()
                                    );

                                    // 찜 목록을 받은 다음
                                    // 추천 결과 조회
                                    loadRecommendations();

                                } else {

                                    Log.e(
                                            "BOOKMARK",
                                            "찜 목록 조회 실패: "
                                                    + response.code()
                                    );
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<List<Bookmark>> call,
                                    Throwable t
                            ) {

                                Log.e(
                                        "BOOKMARK",
                                        "찜 목록 서버 연결 실패",
                                        t
                                );
                            }
                        }
                );
    }

    // 추천 결과 조회
    private void loadRecommendations() {

        ApiService apiService =
                ApiClient.getClient()
                        .create(ApiService.class);

        apiService.getRecommendations(usersId)
                .enqueue(
                        new Callback<List<Recommendation>>() {

                            @Override
                            public void onResponse(
                                    Call<List<Recommendation>> call,
                                    Response<List<Recommendation>> response
                            ) {

                                if (response.isSuccessful()
                                        && response.body() != null) {

                                    recommendationList.clear();

                                    recommendationList.addAll(
                                            response.body()
                                    );

                                    // 점수 확인
                                    for (Recommendation recommendation
                                            : recommendationList) {

                                        Log.d(
                                                "BOOKMARK_SCORE",
                                                "id="
                                                        + recommendation.getId()
                                                        + " / title="
                                                        + recommendation.getTitle()
                                                        + " / score="
                                                        + recommendation.getScore()
                                        );
                                    }

                                    // 찜과 추천 결과 매칭
                                    matchBookmarks();

                                } else {

                                    Log.e(
                                            "BOOKMARK",
                                            "추천 결과 조회 실패: "
                                                    + response.code()
                                    );
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<List<Recommendation>> call,
                                    Throwable t
                            ) {

                                Log.e(
                                        "BOOKMARK",
                                        "추천 결과 서버 연결 실패",
                                        t
                                );
                            }
                        }
                );
    }

    // 추천 결과 중 찜한 정책만 추출
    private void matchBookmarks() {

        bookmarkedPolicyList.clear();

        for (Recommendation recommendation
                : recommendationList) {

            for (Bookmark bookmark
                    : bookmarkList) {

                if (recommendation.getId() != null
                        && recommendation.getId().equals(
                        bookmark.getPolicy_id()
                )) {

                    bookmarkedPolicyList.add(
                            recommendation
                    );

                    Log.d(
                            "BOOKMARK_MATCH",
                            "매칭 성공: "
                                    + recommendation.getId()
                                    + " / "
                                    + recommendation.getTitle()
                                    + " / "
                                    + recommendation.getScore()
                                    + "점"
                    );

                    break;
                }
            }
        }

        policyAdapter.notifyDataSetChanged();

        updateCount();

        Log.d(
                "BOOKMARK",
                "최종 찜 정책 개수: "
                        + bookmarkedPolicyList.size()
        );
    }

    private void updateCount() {

        txtCount.setText(
                "찜한 정책 목록 "
                        + bookmarkedPolicyList.size()
                        + "개"
        );
    }

    // 정렬 메뉴
    private void showSortMenu() {

        // 메뉴 전체 레이아웃
        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(
                LinearLayout.VERTICAL
        );

        layout.setPadding(
                0,
                dpToPx(4),
                0,
                dpToPx(4)
        );

        // 흰색 배경
        layout.setBackgroundColor(
                Color.WHITE
        );

        // 메뉴 항목
        TextView scoreHigh =
                createSortItem("점수 높은 순");

        TextView scoreLow =
                createSortItem("점수 낮은 순");

        TextView title =
                createSortItem("가나다순");

        layout.addView(scoreHigh);
        layout.addView(scoreLow);
        layout.addView(title);

        // PopupWindow
        final PopupWindow popupWindow =
                new PopupWindow(
                        layout,
                        dpToPx(140),
                        dpToPx(144),
                        true
                );

        // 흰색 직사각형 배경
        popupWindow.setBackgroundDrawable(
                new ColorDrawable(Color.WHITE)
        );

        // 그림자
        popupWindow.setElevation(
                dpToPx(8)
        );

        // 점수 높은 순
        scoreHigh.setOnClickListener(v -> {

            sortScoreHigh();

            txtSort.setText(
                    "점수 높은 순 ▼"
            );

            popupWindow.dismiss();
        });

        // 점수 낮은 순
        scoreLow.setOnClickListener(v -> {

            sortScoreLow();

            txtSort.setText(
                    "점수 낮은 순 ▼"
            );

            popupWindow.dismiss();
        });

        // 가나다순
        title.setOnClickListener(v -> {

            sortTitle();

            txtSort.setText(
                    "가나다순 ▼"
            );

            popupWindow.dismiss();
        });

        // 정렬 버튼 아래에 표시
        popupWindow.showAsDropDown(
                txtSort,
                -dpToPx(90),
                dpToPx(4)
        );
    }

    // 정렬 메뉴 항목 생성
    private TextView createSortItem(String text) {

        TextView item = new TextView(this);

        item.setText(text);
        item.setTextSize(14);
        item.setTextColor(Color.DKGRAY);

        item.setGravity(
                Gravity.CENTER_VERTICAL
        );

        item.setPadding(
                dpToPx(16),
                0,
                dpToPx(16),
                0
        );

        item.setBackgroundResource(
                android.R.drawable.list_selector_background
        );

        item.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(44)
                )
        );

        return item;
    }

    // dp → px 변환
    private int dpToPx(int dp) {

        return (int) (
                dp * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    // 점수 높은 순
    private void sortScoreHigh() {

        Collections.sort(
                bookmarkedPolicyList,
                (a, b) ->
                        Double.compare(
                                b.getScore(),
                                a.getScore()
                        )
        );

        policyAdapter.notifyDataSetChanged();
    }

    // 점수 낮은 순
    private void sortScoreLow() {

        Collections.sort(
                bookmarkedPolicyList,
                (a, b) ->
                        Double.compare(
                                a.getScore(),
                                b.getScore()
                        )
        );

        policyAdapter.notifyDataSetChanged();
    }

    // 가나다순
    private void sortTitle() {

        Collections.sort(
                bookmarkedPolicyList,
                (a, b) -> {

                    String titleA =
                            a.getTitle() == null
                                    ? ""
                                    : a.getTitle();

                    String titleB =
                            b.getTitle() == null
                                    ? ""
                                    : b.getTitle();

                    return titleA.compareTo(
                            titleB
                    );
                }
        );

        policyAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (hamburger != null) {
            hamburger.updateLoginState();
        }
    }
}