package com.example.cheongon.community;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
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
import java.util.List;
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

        // 정렬 버튼 클릭 이벤트 연결
        if (txtSort != null) {
            txtSort.setOnClickListener(view -> showSortDialog());
        }
    }

    private void loadPostsFromServer() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        apiService.getPosts().enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    postList.clear();
                    postList.addAll(response.body());

                    // 기본 로드 시 최신순 정렬 적용
                    sortLatest();

                    // 실제 불러온 개수
                    txtCount.setText("전체 게시글 " + postList.size() + "개");
                } else {
                    txtCount.setText("전체 게시글 0개");
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Log.e("BoardActivity", "서버 통신 실패: " + t.getMessage());
                txtCount.setText("게시글을 불러올 수 없습니다.");
                Toast.makeText(BoardActivity.this, "게시글을 불러오지 못했습니다.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 정렬 선택 팝업창 띄우기
    private void showSortDialog() {
        PopupMenu popupMenu = new PopupMenu(this, txtSort);

        popupMenu.getMenu().add("최신순");
        popupMenu.getMenu().add("인기순");
        popupMenu.getMenu().add("가나다순");

        popupMenu.setOnMenuItemClickListener(item -> {
            String selected = item.getTitle().toString();

            switch (selected) {
                case "최신순":
                    sortLatest();
                    txtSort.setText("최신순 ▼");
                    break;

                case "인기순":
                    sortPopular();
                    txtSort.setText("인기순 ▼");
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

    // 가나다순 정렬 (제목 기준)
    private void sortTitle() {
        postList.sort(Comparator.comparing(Post::getTitle, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        postAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) {
            hamburger.updateLoginState();
        }

        // 화면으로 돌아올 때마다 서버에서 최신 글 목록과 개수를 다시 로드
        loadPostsFromServer();
    }
}