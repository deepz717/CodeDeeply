package com.example.codedeeply.dsa.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.models.ComplexityItem;
import java.util.ArrayList;
import java.util.List;

public class ComplexityAdapter extends RecyclerView.Adapter<ComplexityAdapter.ViewHolder> {

    private List<ComplexityItem> complexities;

    public ComplexityAdapter(List<ComplexityItem> complexities) {
        this.complexities = complexities;
    }

    public void updateList(List<ComplexityItem> newList) {
        List<ComplexityItem> updatedItems = new ArrayList<>(newList);
        complexities.clear();
        complexities.addAll(updatedItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_complexity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ComplexityItem item = complexities.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return complexities.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvCategory, tvComplexity, tvDescription;
        TextView tvAdvantages, tvDisadvantages;
        ImageView ivExpand;
        LinearLayout layoutDetails;

        boolean isExpanded = false;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.cardView);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvComplexity = itemView.findViewById(R.id.tvComplexity);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvAdvantages = itemView.findViewById(R.id.tvAdvantages);
            tvDisadvantages = itemView.findViewById(R.id.tvDisadvantages);
            ivExpand = itemView.findViewById(R.id.ivExpand);
            layoutDetails = itemView.findViewById(R.id.layoutDetails);

            // Toggle expand/collapse
            cardView.setOnClickListener(v -> toggleExpand());
        }

        void bind(ComplexityItem item) {
            tvName.setText(item.getName());
            tvCategory.setText(item.getCategory());
            tvComplexity.setText(item.getComplexity());
            tvDescription.setText(item.getDescription());
            tvAdvantages.setText(item.getAdvantages());
            tvDisadvantages.setText(item.getDisadvantages());

            // Set initial state
            layoutDetails.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            ivExpand.setRotation(isExpanded ? 180 : 0);
        }

        private void toggleExpand() {
            isExpanded = !isExpanded;
            if (isExpanded) {
                layoutDetails.setVisibility(View.VISIBLE);
                ivExpand.animate().rotation(180).setDuration(200).start();
            } else {
                layoutDetails.setVisibility(View.GONE);
                ivExpand.animate().rotation(0).setDuration(200).start();
            }
        }
    }
}
