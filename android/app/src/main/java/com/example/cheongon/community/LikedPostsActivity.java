package com.example.cheongon.community;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.android.material.snackbar.Snackbar;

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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LikedPostsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView txtCount, txtEmpty;
    private RecyclerView recyclerLikedPosts;
    private Hamburger hamburger;

    private PostAdapter postAdapter;
    private List<Post> likedPostList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_posts);

        // 상단, 하단, 햄버거 메뉴 세팅 추가
        new TopHeader(this);
        new BottomMenu(this);
        hamburger = new Hamburger(this);

        // 뷰 초기화
        btnBack = findViewById(R.id.btnBack);
        txtCount = findViewById(R.id.txtCount);
        txtEmpty = findViewById(R.id.txtEmpty);
        recyclerLikedPosts = findViewById(R.id.recyclerLikedPosts);

        // 뒤로가기 버튼
        btnBack.setOnClickListener(v -> finish());

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

        // 리사이클러뷰 설정
        recyclerLikedPosts.setLayoutManager(new LinearLayoutManager(this));
        postAdapter = new PostAdapter(likedPostList);
        recyclerLikedPosts.setAdapter(postAdapter);

        // 아이템 클릭 시 상세 화면으로 이동
        postAdapter.setOnItemClickListener(post -> {
            Intent intent = new Intent(LikedPostsActivity.this, PostDetailActivity.class);
            intent.putExtra("post_id", post.getPost_id());
            intent.putExtra("title", post.getTitle());
            intent.putExtra("content", post.getContent());
            intent.putExtra("users_id", post.getUsers_id());
            intent.putExtra("writer", post.getWriter());
            intent.putExtra("date", post.getDate());
            startActivity(intent);
        });

        // 좋아요 아이콘/영역 클릭 시 토글 및 목록에서 제거 처리
        postAdapter.setOnLikeClickListener((postId, position) -> {
            SharedPreferences prefs = getSharedPreferences("loginInfo", MODE_PRIVATE);
            int currentUserId = prefs.getInt("id", -1);

            if (currentUserId == -1) {
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "로그인 후 이용해주세요.",
                        Snackbar.LENGTH_SHORT
                ).show();
                return;
            }

            Map<String, Object> likeData = new HashMap<>();
            likeData.put("post_id", postId);
            likeData.put("users_id", currentUserId);

            ApiService apiService = ApiClient.getClient().create(ApiService.class);
            apiService.toggleLike(likeData).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> result = response.body();

                        // 서버 응답에서 liked 상태 파싱
                        boolean isLiked = false;
                        String key = result.containsKey("liked") ? "liked" : (result.containsKey("isLiked") ? "isLiked" : null);
                        if (key != null) {
                            Object likedObj = result.get(key);
                            if (likedObj instanceof Boolean) {
                                isLiked = (Boolean) likedObj;
                            } else if (likedObj instanceof Number) {
                                isLiked = (((Number) likedObj).intValue() == 1);
                            } else if (likedObj instanceof String) {
                                String strVal = ((String) likedObj).toLowerCase();
                                isLiked = strVal.equals("true") || strVal.equals("1");
                            }
                        }

                        // '좋아요 누른 글' 화면이므로 하트를 눌러 취소(false)하면 목록에서 즉시 제거
                        if (!isLiked) {
                            if (position >= 0 && position < likedPostList.size()) {
                                likedPostList.remove(position);
                                postAdapter.notifyItemRemoved(position);
                                postAdapter.notifyItemRangeChanged(position, likedPostList.size());

                                // 개수 및 빈 화면 상태 갱신
                                updateEmptyAndCountState();
                                Snackbar.make(
                                        findViewById(android.R.id.content),
                                        "좋아요 목록에서 제외되었습니다.",
                                        Snackbar.LENGTH_SHORT
                                ).show();
                            }
                        } else {
                            // 혹시 상태가 유지되어야 한다면 갱신
                            postAdapter.notifyItemChanged(position);
                        }
                    } else {
                        Snackbar.make(
                                findViewById(android.R.id.content),
                                "좋아요 처리 실패",
                                Snackbar.LENGTH_SHORT
                        ).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "네트워크 오류 발생",
                            Snackbar.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 햄버거 로그인 상태 갱신
        if (hamburger != null) {
            hamburger.updateLoginState();
        }
        // 화면에 들어올 때마다 최신 좋아요 목록 불러오기
        loadLikedPosts();
    }

    private void loadLikedPosts() {
        SharedPreferences prefs = getSharedPreferences("loginInfo", MODE_PRIVATE);
        int currentUserId = prefs.getInt("id", -1);

        if (currentUserId == -1) {
            Snackbar.make(
                    findViewById(android.R.id.content),
                    "로그인 정보가 없습니다.",
                    Snackbar.LENGTH_SHORT
            ).show();
            showEmptyState();
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getLikedPosts(currentUserId).enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    likedPostList.clear();
                    likedPostList.addAll(response.body());
                    postAdapter.notifyDataSetChanged();

                    updateEmptyAndCountState();
                } else {
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "데이터를 불러오지 못했습니다.",
                        Snackbar.LENGTH_SHORT
                ).show();
                showEmptyState();
            }
        });
    }

    private void updateEmptyAndCountState() {
        int count = likedPostList.size();
        txtCount.setText("내가 누른 좋아요 " + count + "개");

        if (count == 0) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerLikedPosts.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerLikedPosts.setVisibility(View.VISIBLE);
        }
    }

    private void showEmptyState() {
        likedPostList.clear();
        postAdapter.notifyDataSetChanged();
        updateEmptyAndCountState();
    }
}