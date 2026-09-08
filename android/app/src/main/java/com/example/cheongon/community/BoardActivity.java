package com.example.cheongon.community;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.BottomMenu;
import com.example.cheongon.main.Hamburger;
import com.example.cheongon.main.TopHeader;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BoardActivity extends AppCompatActivity {

    private RecyclerView recyclerBoard;
    private PostAdapter postAdapter;
    private List<Post> postList = new ArrayList<>();
    private Hamburger hamburger;
    private TextView txtCount;
    private TextView txtSort;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_board);

        // 상단, 하단, 햄버거 메뉴 세팅
        new TopHeader(this);
        new BottomMenu(this);
        hamburger = new Hamburger(this);

        // 뒤로가기 버튼
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(view -> finish());

        // 글쓰기 버튼 클릭 시 작성 화면(PostWriteActivity)으로 이동
        FloatingActionButton fabWrite = findViewById(R.id.fabWrite);
        if (fabWrite != null) {
            fabWrite.setOnClickListener(v -> {
                Intent intent = new Intent(BoardActivity.this, PostWriteActivity.class);
                startActivity(intent);
            });
        }

        txtCount = findViewById(R.id.txtCount);
        txtSort = findViewById(R.id.txtSort);
        recyclerBoard = findViewById(R.id.recyclerBoard);
        recyclerBoard.setLayoutManager(new LinearLayoutManager(this));

        postAdapter = new PostAdapter(postList);
        recyclerBoard.setAdapter(postAdapter);

        // 게시글 상세 이동 리스너
        postAdapter.setOnItemClickListener(post -> {
            Intent intent = new Intent(BoardActivity.this, PostDetailActivity.class);
            intent.putExtra("post_id", post.getPost_id());
            intent.putExtra("title", post.getTitle());
            intent.putExtra("content", post.getContent());
            intent.putExtra("users_id", post.getUsers_id());
            intent.putExtra("writer", post.getWriter());
            intent.putExtra("date", post.getDate());
            startActivityForResult(intent, 200);
        });

        // 좋아요 버튼(아이콘/영역) 클릭 리스너 연결
        postAdapter.setOnLikeClickListener((postId, position) -> {
            Log.d("LikeClickTest", "BoardActivity 리스너 탄다! postId: " + postId);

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
                    Log.d("LikeClickTest", "서버 응답 코드: " + response.code());
                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> result = response.body();
                        Log.d("LikeClickTest", "서버 응답 데이터 성공: " + result.toString());

                        Post post = postList.get(position);

                        // 서버 응답 반영 (liked)
                        if (result.containsKey("liked")) {
                            Object likedObj = result.get("liked");
                            boolean isLiked = (likedObj instanceof Boolean) ? (Boolean) likedObj : (((Number) likedObj).intValue() == 1);

                            boolean oldIsLiked = post.isLiked(); // 기존 좋아요 상태 저장
                            post.setLiked(isLiked);

                            // 서버가 likeCount를 안 주므로, 좋아요 상태 변화에 따라 숫자를 클라이언트에서 직접 증감
                            if (isLiked && !oldIsLiked) {
                                post.setLikeCount(post.getLikeCount() + 1); // 좋아요 추가됨 -> 숫자 증가
                            } else if (!isLiked && oldIsLiked) {
                                post.setLikeCount(Math.max(0, post.getLikeCount() - 1)); // 좋아요 취소됨 -> 숫자 감소
                            }
                        }

                        // 서버가 혹시라도 나중에 likeCount를 보내줄 경우를 대비한 코드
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

                        // 해당 아이템만 화면 갱신
                        postAdapter.notifyItemChanged(position);
                    } else {
                        Log.e("LikeClickTest", "서버 응답 실패 또는 바디 없음");
                        Snackbar.make(
                                findViewById(android.R.id.content),
                                "좋아요 처리 실패",
                                Snackbar.LENGTH_SHORT
                        ).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Log.e("LikeClickTest", "네트워크 통신 오류: " + t.getMessage());
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "네트워크 오류 발생",
                            Snackbar.LENGTH_SHORT
                    ).show();
                }
            });
        });

        // 정렬 버튼 클릭 이벤트 연결
        if (txtSort != null) {
            txtSort.setOnClickListener(view -> showSortDialog());
        }
    }

    private void loadPostsFromServer() {
        // 현재 로그인한 유저 ID 가져오기
        SharedPreferences prefs = getSharedPreferences("loginInfo", MODE_PRIVATE);
        int currentUserId = prefs.getInt("id", -1);

        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        apiService.getPosts(currentUserId).enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    postList.clear();
                    postList.addAll(response.body());
                    postAdapter.notifyDataSetChanged();

                    if (txtCount != null) {
                        txtCount.setText("전체 게시글 " + postList.size() + "개");
                    }
                } else {
                    Log.e("BoardActivity", "서버 응답 실패 코드: " + response.code());
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "게시판을 불러올 수 없습니다.",
                            Snackbar.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Log.e("BoardActivity", "통신/파싱 에러 원인: " + t.getMessage());
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "게시판을 불러올 수 없습니다.",
                        Snackbar.LENGTH_SHORT
                ).show();
            }
        });
    }

    // 정렬 선택 팝업창 띄우기
    private void showSortDialog() {
        PopupMenu popupMenu = new PopupMenu(this, txtSort);

        popupMenu.getMenu().add("최신순");
        popupMenu.getMenu().add("좋아요순");
        popupMenu.getMenu().add("가나다순");

        popupMenu.setOnMenuItemClickListener(item -> {
            String selected = item.getTitle().toString();

            switch (selected) {
                case "최신순":
                    sortLatest();
                    txtSort.setText("최신순 ▼");
                    break;

                case "좋아요순":
                    sortPopular();
                    txtSort.setText("좋아요순 ▼");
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

    // 최신순 정렬 (날짜 기준 내림차순)
    private void sortLatest() {
        postList.sort((a, b) -> {
            if (b.getDate() == null || a.getDate() == null) return 0;
            return b.getDate().compareTo(a.getDate());
        });
        postAdapter.notifyDataSetChanged();
    }

    // 인기순 정렬 (좋아요 개수 기준 내림차순)
    private void sortPopular() {
        postList.sort((a, b) -> Integer.compare(b.getLikeCount(), a.getLikeCount()));
        postAdapter.notifyDataSetChanged();
    }

    // 가나다순 정렬 (한글 우선, 그 다음 영어 및 기타 문자)
    private void sortTitle() {
        postList.sort((a, b) -> {
            String titleA = a.getTitle() != null ? a.getTitle() : "";
            String titleB = b.getTitle() != null ? b.getTitle() : "";

            if (titleA.isEmpty() && titleB.isEmpty()) return 0;
            if (titleA.isEmpty()) return 1;
            if (titleB.isEmpty()) return -1;

            boolean isAHangul = isKorean(titleA.charAt(0));
            boolean isBHangul = isKorean(titleB.charAt(0));

            // A는 한글이고 B는 한글이 아니면 A가 앞으로 (반환값 -1)
            if (isAHangul && !isBHangul) {
                return -1;
            }
            // A는 한글이 아니고 B는 한글이면 B가 앞으로 (반환값 1)
            if (!isAHangul && isBHangul) {
                return 1;
            }

            // 둘 다 한글이거나 둘 다 한글이 아니면 기존 가나다/ABC 순서로 정렬
            return titleA.compareToIgnoreCase(titleB);
        });
        postAdapter.notifyDataSetChanged();
    }

    // 문자의 첫 글자가 한글인지 판별하는 헬퍼 메서드
    private boolean isKorean(char c) {
        return c >= '\uAC00' && c <= '\uD7A3';
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK) {
            // 상세 화면에서 돌아왔을 때 목록 새로고침
            loadPostsFromServer();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) {
            hamburger.updateLoginState();
        }

        loadPostsFromServer();
    }
}