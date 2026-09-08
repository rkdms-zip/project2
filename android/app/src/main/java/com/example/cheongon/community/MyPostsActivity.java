package com.example.cheongon.community;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyPostsActivity extends AppCompatActivity {

    private RecyclerView recyclerMyPosts;
    private PostAdapter postAdapter;
    private List<Post> myPostList = new ArrayList<>();
    private Hamburger hamburger;
    private TextView txtCount, txtEmpty;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

        new TopHeader(this);
        new BottomMenu(this);
        hamburger = new Hamburger(this);

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        txtCount = findViewById(R.id.txtCount);
        txtEmpty = findViewById(R.id.txtEmpty);
        recyclerMyPosts = findViewById(R.id.recyclerMyPosts);
        recyclerMyPosts.setLayoutManager(new LinearLayoutManager(this));

        postAdapter = new PostAdapter(myPostList);
        recyclerMyPosts.setAdapter(postAdapter);

        SharedPreferences prefs = getSharedPreferences("loginInfo", MODE_PRIVATE);
        currentUserId = prefs.getInt("id", -1);

        postAdapter.setOnItemClickListener(post -> {
            Intent intent = new Intent(MyPostsActivity.this, PostDetailActivity.class);
            intent.putExtra("post_id", post.getPost_id());
            intent.putExtra("title", post.getTitle());
            intent.putExtra("content", post.getContent());
            intent.putExtra("users_id", post.getUsers_id());
            intent.putExtra("writer", post.getWriter());
            intent.putExtra("date", post.getDate());
            startActivity(intent);
        });

        // 좋아요 버튼(아이콘/영역) 클릭 리스너 연결
        postAdapter.setOnLikeClickListener((postId, position) -> {
            if (currentUserId == -1) {
                Snackbar.make(findViewById(android.R.id.content), "로그인 후 이용해주세요.", Snackbar.LENGTH_SHORT).show();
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
                        Post post = myPostList.get(position);

                        // 서버 응답 반영 (liked)
                        if (result.containsKey("liked")) {
                            Object likedObj = result.get("liked");
                            boolean isLiked = (likedObj instanceof Boolean) ? (Boolean) likedObj : (((Number) likedObj).intValue() == 1);

                            boolean oldIsLiked = post.isLiked();
                            post.setLiked(isLiked);

                            // 클라이언트 숫자 즉시 증감 처리
                            if (isLiked && !oldIsLiked) {
                                post.setLikeCount(post.getLikeCount() + 1);
                            } else if (!isLiked && oldIsLiked) {
                                post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
                            }
                        }

                        if (result.containsKey("likeCount")) {
                            Object countObj = result.get("likeCount");
                            if (countObj instanceof Number) {
                                post.setLikeCount(((Number) countObj).intValue());
                            } else if (countObj != null) {
                                try {
                                    post.setLikeCount(Integer.parseInt(countObj.toString().trim()));
                                } catch (NumberFormatException ignored) {}
                            }
                        }

                        postAdapter.notifyItemChanged(position);
                    } else {
                        Snackbar.make(findViewById(android.R.id.content), "좋아요 처리 실패", Snackbar.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Snackbar.make(findViewById(android.R.id.content), "네트워크 오류 발생", Snackbar.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void loadMyPosts() {
        if (currentUserId == -1) {
            Snackbar.make(findViewById(android.R.id.content), "로그인 정보가 없습니다.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getMyPosts(currentUserId).enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    myPostList.clear();
                    myPostList.addAll(response.body());
                    postAdapter.notifyDataSetChanged();

                    if (txtCount != null) {
                        txtCount.setText("내 게시글 " + myPostList.size() + "개");
                    }

                    // 게시글 유무에 따라 빈 화면 안내 텍스트와 리사이클러뷰 가시성 제어
                    if (myPostList.isEmpty()) {
                        if (txtEmpty != null) txtEmpty.setVisibility(View.VISIBLE);
                        recyclerMyPosts.setVisibility(View.GONE);
                    } else {
                        if (txtEmpty != null) txtEmpty.setVisibility(View.GONE);
                        recyclerMyPosts.setVisibility(View.VISIBLE);
                    }
                } else {
                    Snackbar.make(findViewById(android.R.id.content), "내 게시글을 불러오지 못했습니다.", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Log.e("MyPostsActivity", "통신 에러: " + t.getMessage());
                Snackbar.make(findViewById(android.R.id.content), "네트워크 오류가 발생했습니다.", Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) {
            hamburger.updateLoginState();
        }
        loadMyPosts();
    }

}