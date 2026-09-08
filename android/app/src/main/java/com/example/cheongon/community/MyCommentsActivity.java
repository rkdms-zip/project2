package com.example.cheongon.community;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.cheongon.main.FloatingChatbotHelper;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyCommentsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView txtCount;
    private TextView txtEmpty;
    private Hamburger hamburger;
    private RecyclerView recyclerMyComments;
    private MyCommentAdapter commentAdapter;
    private List<Comment> commentList = new ArrayList<>();

    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_comments);

        // 챗봇 플로팅 버튼 동작 활성화
        FloatingChatbotHelper.init(this);

        new TopHeader(this);
        new BottomMenu(this);
        hamburger = new Hamburger(this);

        btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // 개수 텍스트뷰 초기화
        txtCount = findViewById(R.id.txtCount);
        txtEmpty = findViewById(R.id.txtEmpty);

        recyclerMyComments = findViewById(R.id.recyclerMyComments);
        recyclerMyComments.setLayoutManager(new LinearLayoutManager(this));

        // 어댑터 생성 및 클릭 리스너 정의 (수정/삭제 처리)
        commentAdapter = new MyCommentAdapter(this, commentList, new MyCommentAdapter.OnCommentClickListener() {
            @Override
            public void onEditClick(Comment comment, int position) {
                showEditCommentDialog(comment, position);
            }

            @Override
            public void onDeleteClick(int commentId, int position) {
                deleteCommentFromServer(commentId, position);
            }


        });

        recyclerMyComments.setAdapter(commentAdapter);

        // 로그인된 유저 ID 가져오기
        SharedPreferences prefs = getSharedPreferences("loginInfo", MODE_PRIVATE);
        currentUserId = prefs.getInt("id", -1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hamburger != null) {
            hamburger.updateLoginState();
        }
        if (currentUserId != -1) {
            fetchMyComments(currentUserId);
        } else {
            Snackbar.make(
                    findViewById(android.R.id.content),
                    "로그인 정보가 없습니다.",
                    Snackbar.LENGTH_SHORT
            ).show();
        }
    }

    // 개수 갱신 및 빈 화면 가시성을 함께 처리하는 메서드
    private void updateUI() {
        if (txtCount != null) {
            txtCount.setText("내 댓글 " + commentList.size() + "개");
        }

        if (txtEmpty != null) {
            if (commentList.isEmpty()) {
                txtEmpty.setVisibility(View.VISIBLE);    // 댓글이 없으면 안내 문구 표시
                recyclerMyComments.setVisibility(View.GONE);
            } else {
                txtEmpty.setVisibility(View.GONE);       // 댓글이 있으면 안내 문구 숨김
                recyclerMyComments.setVisibility(View.VISIBLE);
            }
        }
    }

    // 서버에서 내가 쓴 댓글 목록 불러오기
    private void fetchMyComments(int userId) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.getMyComments(userId).enqueue(new Callback<List<Comment>>() {
            @Override
            public void onResponse(Call<List<Comment>> call, Response<List<Comment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    commentList.clear();
                    commentList.addAll(response.body());
                    commentAdapter.notifyDataSetChanged();

                    // 목록 불러온 후 UI 갱신 호출
                    updateUI();
                }
            }

            @Override
            public void onFailure(Call<List<Comment>> call, Throwable t) {
                Log.e("MyCommentsActivity", "내 댓글 조회 실패: " + t.getMessage());
            }
        });
    }

    // 댓글 수정 다이얼로그 띄우기 (커스텀 레이아웃 적용)
    private void showEditCommentDialog(Comment comment, int position) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_comment, null);
        EditText edtInput = dialogView.findViewById(R.id.edtEditInput);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnConfirm = dialogView.findViewById(R.id.btnConfirm);

        edtInput.setText(comment.getComment_text());
        edtInput.setSelection(edtInput.getText().length());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String newText = edtInput.getText().toString().trim();
            if (newText.isEmpty()) {
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "내용을 입력해주세요.",
                        Snackbar.LENGTH_SHORT
                ).show();
                return;
            }
            updateCommentOnServer(comment.getComment_id(), newText, position);
            dialog.dismiss();
        });

        dialog.show();
    }

    // 서버로 댓글 수정 요청
    private void updateCommentOnServer(int commentId, String newText, int position) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("comment_text", newText);

        apiService.updateComment(commentId, updateData).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "댓글이 수정되었습니다.",
                            Snackbar.LENGTH_SHORT
                    ).show();
                    commentList.get(position).setComment_text(newText);
                    commentAdapter.notifyItemChanged(position);
                } else {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "댓글 수정 실패",
                            Snackbar.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "네트워크 오류",
                        Snackbar.LENGTH_SHORT
                ).show();
            }
        });
    }

    // 서버로 댓글 삭제 요청
    private void deleteCommentFromServer(int commentId, int position) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.deleteComment(commentId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "댓글이 삭제되었습니다.",
                            Snackbar.LENGTH_SHORT
                    ).show();
                    commentList.remove(position);
                    commentAdapter.notifyItemRemoved(position);

                    // 댓글 삭제 시에도 UI(개수 및 빈 화면 상태) 갱신 호출
                    updateUI();
                } else {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "댓글 삭제 실패",
                            Snackbar.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Snackbar.make(
                        findViewById(android.R.id.content),
                        "네트워크 오류",
                        Snackbar.LENGTH_SHORT
                ).show();
            }
        });
    }
}