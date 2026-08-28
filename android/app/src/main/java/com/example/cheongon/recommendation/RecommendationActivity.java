package com.example.cheongon.recommendation;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;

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

    private SharedPreferences loginPreferences;

    private Hamburger hamburger;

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

        // RecyclerView 설정
        recyclerPolicy.setLayoutManager(
                new LinearLayoutManager(this)
        );

        policyAdapter = new PolicyAdapter(recommendationList);
        recyclerPolicy.setAdapter(policyAdapter);

        // 뒤로가기
        btnBack.setOnClickListener(view -> finish());

        // 정렬
        txtSort.setOnClickListener(view ->
                showSortDialog()
        );

        // 추천 결과 불러오기
        loadRecommendations();
    }

    // 추천 결과 조회
    private void loadRecommendations() {

        int userId =
                loginPreferences.getInt("id", -1);

        if (userId == -1) {
            Toast.makeText(
                    this,
                    "로그인 정보가 없습니다.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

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

                            // 기본 정렬
                            sortScoreHigh();

                            // 추천 개수 표시
                            updateCount();

                            txtSort.setText("점수 높은 순 ▼");

                        } else {

                            Toast.makeText(
                                    RecommendationActivity.this,
                                    "추천 정책을 불러오지 못했습니다.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Recommendation>> call,
                            Throwable t
                    ) {

                        Toast.makeText(
                                RecommendationActivity.this,
                                "서버 연결 실패: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // 정렬 선택창
    private void showSortDialog() {

        String[] options = {
                "점수 높은 순",
                "점수 낮은 순",
                "가나다순"
        };

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("정렬");

        builder.setItems(options, (dialog, which) -> {

            switch (which) {

                case 0:
                    sortScoreHigh();
                    txtSort.setText("점수 높은 순 ▼");
                    break;

                case 1:
                    sortScoreLow();
                    txtSort.setText("점수 낮은 순 ▼");
                    break;

                case 2:
                    sortTitle();
                    txtSort.setText("가나다순 ▼");
                    break;
            }
        });

        builder.show();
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
    }
}