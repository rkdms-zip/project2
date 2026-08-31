package com.example.cheongon.recommendation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.API.ApiClient;
import com.example.cheongon.API.ApiService;
import com.example.cheongon.R;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookmarkAdapter
        extends RecyclerView.Adapter<BookmarkAdapter.BookmarkViewHolder> {

    private final List<Bookmark> bookmarkList;
    private final Runnable onBookmarkRemoved;

    public BookmarkAdapter(
            List<Bookmark> bookmarkList,
            Runnable onBookmarkRemoved
    ) {
        this.bookmarkList = bookmarkList;
        this.onBookmarkRemoved = onBookmarkRemoved;
    }

    @NonNull
    @Override
    public BookmarkViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_bookmark,
                        parent,
                        false
                );

        return new BookmarkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull BookmarkViewHolder holder,
            int position
    ) {

        Bookmark bookmark = bookmarkList.get(position);

        // 카테고리
        holder.txtCategory.setText(
                bookmark.getCategory() != null
                        ? bookmark.getCategory()
                        : ""
        );

        // 정책 제목
        holder.txtTitle.setText(
                bookmark.getTitle() != null
                        ? bookmark.getTitle()
                        : ""
        );

        // 정책 설명
        holder.txtDescription.setText(
                bookmark.getDescription() != null
                        ? bookmark.getDescription()
                        : ""
        );

        // 추천 점수
        holder.txtScore.setText(
                Math.round(bookmark.getScore()) + "점"
        );

        // 찜 목록이므로 항상 채워진 하트
        holder.imgBookmark.setImageResource(
                R.drawable.ic_favorite
        );

        // 찜 해제
        holder.imgBookmark.setOnClickListener(view ->
                deleteBookmark(
                        holder,
                        bookmark
                )
        );
    }

    private void deleteBookmark(
            BookmarkViewHolder holder,
            Bookmark bookmark
    ) {

        ApiService apiService = ApiClient
                .getClient()
                .create(ApiService.class);

        apiService.deleteBookmark(
                bookmark.getBookmark_id()
        ).enqueue(
                new Callback<Map<String, Object>>() {

                    @Override
                    public void onResponse(
                            Call<Map<String, Object>> call,
                            Response<Map<String, Object>> response
                    ) {

                        if (response.isSuccessful()) {

                            int currentPosition =
                                    holder.getBindingAdapterPosition();

                            if (currentPosition
                                    != RecyclerView.NO_POSITION) {

                                // 목록에서 삭제
                                bookmarkList.remove(
                                        currentPosition
                                );

                                notifyItemRemoved(
                                        currentPosition
                                );

                                // 목록 개수 갱신
                                if (onBookmarkRemoved != null) {
                                    onBookmarkRemoved.run();
                                }
                            }

                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "찜이 해제되었습니다.",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "찜 해제 실패",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Map<String, Object>> call,
                            Throwable t
                    ) {

                        Toast.makeText(
                                holder.itemView.getContext(),
                                "찜 해제 실패",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    @Override
    public int getItemCount() {
        return bookmarkList.size();
    }

    static class BookmarkViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtCategory;
        TextView txtTitle;
        TextView txtDescription;
        TextView txtScore;

        ImageView imgBookmark;

        public BookmarkViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            txtCategory =
                    itemView.findViewById(
                            R.id.txtCategory
                    );

            txtTitle =
                    itemView.findViewById(
                            R.id.txtTitle
                    );

            txtDescription =
                    itemView.findViewById(
                            R.id.txtDescription
                    );

            txtScore =
                    itemView.findViewById(
                            R.id.txtScore
                    );

            imgBookmark =
                    itemView.findViewById(
                            R.id.imgBookmark
                    );
        }
    }
}