package com.example.codedeeply.dsa.adapters;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.models.DSATopic;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import java.util.ArrayList;
import java.util.List;

public class DSATopicAdapter extends RecyclerView.Adapter<DSATopicAdapter.TopicViewHolder> {

    public interface TopicClickListener {
        void onTopicClick(DSATopic topic);
        void onTopicBookmarkClick(DSATopic topic, boolean isBookmarked);
        void onTopicPracticeClick(DSATopic topic);
    }

    private List<DSATopic> topics;
    private TopicClickListener clickListener;
    private boolean showBookmarks = true;

    public DSATopicAdapter(List<DSATopic> topics, TopicClickListener clickListener) {
        this.topics = topics;
        this.clickListener = clickListener;
    }

    public void setShowBookmarks(boolean show) {
        this.showBookmarks = show;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TopicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_dsa_topic, parent, false);
        return new TopicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopicViewHolder holder, int position) {
        DSATopic topic = topics.get(position);
        holder.bind(topic);

        // Click listeners
        holder.cardView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onTopicClick(topic);
            }
        });

        holder.btnPractice.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onTopicPracticeClick(topic);
            }
        });

        holder.btnLearn.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onTopicClick(topic);
            }
        });

        holder.ivBookmark.setOnClickListener(v -> {
            boolean isBookmarked = holder.ivBookmark.getTag() != null &&
                (boolean) holder.ivBookmark.getTag();
            isBookmarked = !isBookmarked;

            holder.updateBookmarkIcon(isBookmarked);
            holder.ivBookmark.setTag(isBookmarked);

            if (clickListener != null) {
                clickListener.onTopicBookmarkClick(topic, isBookmarked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return topics.size();
    }

    public void updateTopics(List<DSATopic> newTopics) {
        // The DSA home screen passes its backing filtered list here. Snapshot first so
        // clearing the adapter list cannot also clear the source when both are aliased.
        List<DSATopic> updatedTopics = new ArrayList<>(newTopics);
        topics.clear();
        topics.addAll(updatedTopics);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        // Filtering would be handled by the activity
        // This method is for future implementation
    }

    static class TopicViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvDescription, tvCategory, tvDifficulty, tvProgressText, tvProblemCount;
        ImageView ivIcon, ivBookmark, ivCompleted;
        CircularProgressIndicator progressIndicator;
        Button btnPractice, btnLearn;
        LinearLayout layoutDifficulty;

        public TopicViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.cardView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
            tvProgressText = itemView.findViewById(R.id.tvProgressText);
            tvProblemCount = itemView.findViewById(R.id.tvProblemCount);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            ivBookmark = itemView.findViewById(R.id.ivBookmark);
            ivCompleted = itemView.findViewById(R.id.ivCompleted);
            progressIndicator = itemView.findViewById(R.id.progressIndicator);
            btnPractice = itemView.findViewById(R.id.btnPractice);
            btnLearn = itemView.findViewById(R.id.btnLearn);
            layoutDifficulty = itemView.findViewById(R.id.layoutDifficulty);
        }

        void bind(DSATopic topic) {
            // Set basic info
            tvTitle.setText(topic.getTitle());
            tvDescription.setText(topic.getDescription());
            tvCategory.setText(topic.getCategory());
            tvDifficulty.setText(topic.getDifficulty());

            // Set icon based on category
            int iconResId = getIconForCategory(topic.getCategory());
            ivIcon.setImageResource(iconResId);

            // Set progress
            int progress = (int) (topic.getCompletionRate() * 100);
            progressIndicator.setProgress(progress);
            tvProgressText.setText(topic.getFormattedCompletion());

            // Set problem count
            tvProblemCount.setText(topic.getProblemCount() + " problems");

            // Set difficulty color
            int difficultyColor = topic.getDifficultyColor();
            tvDifficulty.setTextColor(difficultyColor);
            layoutDifficulty.setBackgroundColor(applyAlpha(difficultyColor, 0.2f));

            // Set completion icon
            ivCompleted.setVisibility(topic.isCompleted() ? View.VISIBLE : View.GONE);

            // Set bookmark icon (default to false for now)
            updateBookmarkIcon(false);

            // Set gradient background based on category
            setGradientBackground(topic.getCategory());
        }

        void updateBookmarkIcon(boolean isBookmarked) {
            int iconRes = isBookmarked ?
                R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline;
            ivBookmark.setImageResource(iconRes);

            int color = isBookmarked ?
                ContextCompat.getColor(itemView.getContext(), R.color.primary) :
                ContextCompat.getColor(itemView.getContext(), R.color.text_secondary);
            ivBookmark.setColorFilter(color);
        }

        private int getIconForCategory(String category) {
            switch (category.toLowerCase()) {
                case "arrays":
                    return R.drawable.ic_array;
                case "linked lists":
                    return R.drawable.ic_linked_list;
                case "stacks & queues":
                    return R.drawable.ic_stack;
                case "trees":
                    return R.drawable.ic_tree;
                case "graphs":
                    return R.drawable.ic_graph;
                case "dynamic programming":
                    return R.drawable.ic_dp;
                case "sorting":
                    return R.drawable.ic_sort;
                case "searching":
                    return R.drawable.ic_search;
                case "hashing":
                    return R.drawable.ic_hash;
                case "strings":
                    return R.drawable.ic_string;
                case "recursion":
                    return R.drawable.ic_recursion;
                default:
                    return R.drawable.ic_dsa;
            }
        }

        private void setGradientBackground(String category) {
            int[] colors = getGradientColorsForCategory(category);

            GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                colors
            );
            gradient.setCornerRadius(16f);

            // Apply gradient to a view in your layout
            View gradientView = itemView.findViewById(R.id.layoutGradient);
            if (gradientView != null) {
                gradientView.setBackground(gradient);
            }
        }

        private int[] getGradientColorsForCategory(String category) {
            int startColor, endColor;

            switch (category.toLowerCase()) {
                case "arrays":
                    startColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_array_start);
                    endColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_array_end);
                    break;
                case "linked lists":
                    startColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_linked_list_start);
                    endColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_linked_list_end);
                    break;
                case "trees":
                    startColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_tree_start);
                    endColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_tree_end);
                    break;
                case "graphs":
                    startColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_graph_start);
                    endColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_graph_end);
                    break;
                case "dynamic programming":
                    startColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_dp_start);
                    endColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_dp_end);
                    break;
                default:
                    startColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_default_start);
                    endColor = ContextCompat.getColor(itemView.getContext(), R.color.gradient_default_end);
            }

            return new int[]{startColor, endColor};
        }

        private int applyAlpha(int color, float alpha) {
            int alphaValue = (int) (alpha * 255);
            return (alphaValue << 24) | (color & 0x00FFFFFF);
        }
    }
}
