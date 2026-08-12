package com.example.cheongon.recommendation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cheongon.R;

import java.util.List;

public class PolicyAdapter
        extends RecyclerView.Adapter<PolicyAdapter.PolicyViewHolder> {

    private List<Recommendation> policyList;

    public PolicyAdapter(List<Recommendation> policyList) {
        this.policyList = policyList;
    }

    @NonNull
    @Override
    public PolicyViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recommendation, parent, false);

        return new PolicyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PolicyViewHolder holder,
            int position
    ) {

        Recommendation policy = policyList.get(position);

        holder.txtCategory.setText(policy.getCategory());
        holder.txtTitle.setText(policy.getTitle());
        holder.txtDescription.setText(policy.getDescription());

        int score = (int) Math.round(policy.getScore());
        holder.txtScore.setText(score + "점");
    }

    @Override
    public int getItemCount() {
        return policyList.size();
    }

    static class PolicyViewHolder extends RecyclerView.ViewHolder {

        TextView txtCategory;
        TextView txtTitle;
        TextView txtDescription;
        TextView txtScore;
        ImageView imgBookmark;

        public PolicyViewHolder(@NonNull View itemView) {
            super(itemView);

            txtCategory =
                    itemView.findViewById(R.id.txtCategory);

            txtTitle =
                    itemView.findViewById(R.id.txtTitle);

            txtDescription =
                    itemView.findViewById(R.id.txtDescription);

            txtScore =
                    itemView.findViewById(R.id.txtScore);

            imgBookmark =
                    itemView.findViewById(R.id.imgBookmark);
        }
    }
}