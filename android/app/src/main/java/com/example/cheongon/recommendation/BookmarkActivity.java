package com.example.cheongon.recommendation;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;
import com.example.cheongon.main.TopHeader;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookmarkActivity extends AppCompatActivity {

    private RecyclerView recyclerBookmark;
    private BookmarkAdapter bookmarkAdapter;
    private List<Bookmark> bookmarkList = new ArrayList<>();

    // 임시 사용자 ID
    private int usersId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmark);

        new TopHeader(this);

        recyclerBookmark = findViewById(R.id.recyclerBookmark);

        recyclerBookmark.setLayoutManager(
                new LinearLayoutManager(this)
        );

        bookmarkAdapter = new BookmarkAdapter(bookmarkList);
        recyclerBookmark.setAdapter(bookmarkAdapter);

        loadBookmarks();
    }

    private void loadBookmarks() {

        ApiService apiService =
                ApiClient.getClient().create(ApiService.class);

        apiService.getBookmarks(usersId).enqueue(new Callback<List<Bookmark>>() {

            @Override
            public void onResponse(
                    Call<List<Bookmark>> call,
                    Response<List<Bookmark>> response
            ) {

                if (response.isSuccessful() && response.body() != null) {

                    bookmarkList.clear();
                    bookmarkList.addAll(response.body());

                    bookmarkAdapter.notifyDataSetChanged();

                    Log.d("BOOKMARK", "찜 목록 개수: " + bookmarkList.size());

                } else {
                    Log.e("BOOKMARK", "찜 목록 조회 실패: " + response.code());
                }
            }

            @Override
            public void onFailure(
                    Call<List<Bookmark>> call,
                    Throwable t
            ) {
                Log.e("BOOKMARK", "서버 연결 실패", t);
            }
        });
    }
}