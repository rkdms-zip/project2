package com.example.cheongon.recommendation;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.FloatingChatbotHelper;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecommendationActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView txtSort;
    private TextView txtCount;
    private RecyclerView recyclerPolicy;

    private PolicyAdapter policyAdapter;

    private final List<Recommendation> recommendationList =
            new ArrayList<>();

    private final List<Bookmark> bookmarkList =
            new ArrayList<>();

    private SharedPreferences loginPreferences;

    private Hamburger hamburger;

    private int userId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        // 공통 메뉴
        hamburger = new Hamburger(this);
        new TopHeader(this);
        new BottomMenu(this);

        // 뷰 연결
        btnBack = findViewById(R.id.btnBack);
        txtSort = findViewById(R.id.txtSort);
        txtCount = findViewById(R.id.txtCount);
        recyclerPolicy = findViewById(R.id.recyclerPolicy);

        // 로그인 정보
        loginPreferences =
                getSharedPreferences("loginInfo", MODE_PRIVATE);

        userId = loginPreferences.getInt("id", -1);

        // RecyclerView 설정
        recyclerPolicy.setLayoutManager(
                new LinearLayoutManager(this)
        );

        policyAdapter = new PolicyAdapter(
                recommendationList,
                bookmarkList,
                userId
        );

        recyclerPolicy.setAdapter(policyAdapter);

        // 🐾 [여기 추가] 아이템 클릭 시 정책 상세 화면으로 이동
        policyAdapter.setOnItemClickListener(recommendation -> {
            Intent intent = new Intent(RecommendationActivity.this, PolicyDetailActivity.class);
            // 숫자를 문자열로 안전하게 변환해서 전달
            intent.putExtra("policy_id", String.valueOf(recommendation.getId()));
            startActivity(intent);
        });

        // 뒤로가기
        btnBack.setOnClickListener(view -> finish());

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

        // 정렬
        txtSort.setOnClickListener(view ->
                showSortDialog()
        );

        if (userId == -1) {

            Snackbar.make(
                    recyclerPolicy,
                    "로그인 정보가 없습니다.",
                    Snackbar.LENGTH_SHORT
            ).show();

            return;
        }

        // 추천 결과 조회
        loadRecommendations();

        // 현재 찜 상태 조회
        loadBookmarks();
    }

    // 추천 결과 조회
    private void loadRecommendations() {

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

        apiService.getRecommendations(userId)
                .enqueue(new Callback<List<Recommendation>>() {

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

                            sortScoreHigh();
                            updateCount();

                            txtSort.setText("점수 높은 순 ▼");

                        } else {

                            Snackbar.make(
                                    recyclerPolicy,
                                    "추천 정책을 불러오지 못했습니다.",
                                    Snackbar.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Recommendation>> call,
                            Throwable t
                    ) {

                        Snackbar.make(
                                recyclerPolicy,
                                "추천 정책 서버 연결 실패",
                                Snackbar.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // 현재 찜 목록 조회
    private void loadBookmarks() {

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

        apiService.getBookmarks(userId)
                .enqueue(new Callback<List<Bookmark>>() {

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

                            policyAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Bookmark>> call,
                            Throwable t
                    ) {
                        // 찜 조회 실패 시 추천 목록은 그대로 표시
                    }
                });
    }

    // 정렬 선택창
    private void showSortDialog() {

        PopupMenu popupMenu =
                new PopupMenu(this, txtSort);

        popupMenu.getMenu().add("점수 높은 순");
        popupMenu.getMenu().add("점수 낮은 순");
        popupMenu.getMenu().add("가나다순");

        popupMenu.setOnMenuItemClickListener(item -> {

            String selected =
                    item.getTitle().toString();

            switch (selected) {

                case "점수 높은 순":
                    sortScoreHigh();
                    txtSort.setText("점수 높은 순 ▼");
                    break;

                case "점수 낮은 순":
                    sortScoreLow();
                    txtSort.setText("점수 낮은 순 ▼");
                    break;

                case "가나다순":
                    sortTitle();
                    txtSort.setText("가나다순 ▼");
                    break;
            }

            return true;
        });

        popupMenu.show();
    }

    // 점수 높은 순
    private void sortScoreHigh() {

        recommendationList.sort(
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

        recommendationList.sort(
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

        recommendationList.sort(
                Comparator.comparing(
                        Recommendation::getTitle,
                        Comparator.nullsLast(
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
        );

        policyAdapter.notifyDataSetChanged();
    }

    // 추천 정책 개수 표시
    private void updateCount() {

        txtCount.setText(
                "추천 정책 목록 "
                        + recommendationList.size()
                        + "개"
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (hamburger != null) {
            hamburger.updateLoginState();
        }

        // 북마크 화면에서 찜 해제 후 돌아왔을 때 상태 갱신
        if (userId != -1 && policyAdapter != null) {
            loadBookmarks();
        }
    }

}