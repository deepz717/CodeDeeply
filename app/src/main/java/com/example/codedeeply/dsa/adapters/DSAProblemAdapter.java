package com.example.codedeeply.dsa.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.execution.DsaProgressStore;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.example.codedeeply.util.AccountPreferences;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import java.util.List;

public class DSAProblemAdapter extends RecyclerView.Adapter<DSAProblemAdapter.ProblemViewHolder> {

    public interface ProblemClickListener {
        void onProblemClick(DSAProblem problem);
        void onSolveClick(DSAProblem problem);
        void onBookmarkClick(DSAProblem problem, boolean isBookmarked);
        void onSolutionClick(DSAProblem problem);
    }

    private List<DSAProblem> problems;
    private ProblemClickListener listener;
    private String currentTopic;
    private SharedPreferences progressPrefs;

    public DSAProblemAdapter(List<DSAProblem> problems, ProblemClickListener listener) {
        this.problems = problems;
        this.listener = listener;
    }

    public void setCurrentTopic(String topic) {
        this.currentTopic = topic;
    }

    @NonNull
    @Override
    public ProblemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_dsa_problem, parent, false);

        // Initialize shared preferences for storing progress
        if (progressPrefs == null) {
            progressPrefs = AccountPreferences.get(parent.getContext(), "dsa_progress");
        }

        return new ProblemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProblemViewHolder holder, int position) {
        DSAProblem problem = problems.get(position);
        holder.bind(problem);

        // Click listeners
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) listener.onProblemClick(problem);
        });

        holder.btnSolve.setOnClickListener(v -> {
            if (listener != null) listener.onSolveClick(problem);
        });

        holder.ivBookmark.setOnClickListener(v -> {
            boolean isBookmarked = holder.ivBookmark.getTag() != null &&
                (boolean) holder.ivBookmark.getTag();
            isBookmarked = !isBookmarked;

            holder.updateBookmarkIcon(isBookmarked);
            holder.ivBookmark.setTag(isBookmarked);

            // Save bookmark state
            saveBookmarkState(problem.getId(), isBookmarked);

            if (listener != null) listener.onBookmarkClick(problem, isBookmarked);
        });

        holder.ivSolution.setOnClickListener(v -> {
            if (listener != null) listener.onSolutionClick(problem);
        });
    }

    @Override
    public int getItemCount() {
        return problems.size();
    }

    public void updateList(List<DSAProblem> newList) {
        // Screens pass this adapter's backing list after repopulating it. Copy first to
        // avoid clearing the source when newList and problems reference the same object.
        List<DSAProblem> updatedProblems = new ArrayList<>(newList);
        problems.clear();
        problems.addAll(updatedProblems);
        notifyDataSetChanged();
    }

    public void setBookmarkState(String problemId, boolean bookmarked) {
        if (progressPrefs != null) {
            progressPrefs.edit().putBoolean(problemId + "_bookmarked", bookmarked).apply();
        }
        notifyDataSetChanged();
    }

    public void filter(String query, String difficulty) {
        // Filtering logic would be implemented in activity
        notifyDataSetChanged();
    }

    private void saveBookmarkState(String problemId, boolean isBookmarked) {
        if (progressPrefs != null) {
            SharedPreferences.Editor editor = progressPrefs.edit();
            editor.putBoolean(problemId + "_bookmarked", isBookmarked);
            editor.apply();
        }
    }

    private boolean getBookmarkState(String problemId) {
        if (progressPrefs != null) {
            return progressPrefs.getBoolean(problemId + "_bookmarked", false);
        }
        return false;
    }

    private boolean getSolvedState(String problemId) {
        if (progressPrefs != null) {
            return progressPrefs.getBoolean(problemId + "_solved", false);
        }
        return false;
    }

    static class ProblemViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvProblemNumber, tvTitle, tvDifficulty, tvTags, tvCompanies, tvAcceptance;
        TextView tvSuccessRate, tvFrequency;
        ImageView ivSolved, ivPremium, ivBookmark, ivSolution;
        MaterialButton btnSolve;
        LinearProgressIndicator progressBar;
        LinearLayout layoutStats;
        Context context;
        SharedPreferences progressPrefs;

        public ProblemViewHolder(@NonNull View itemView) {
            super(itemView);

            context = itemView.getContext();
            progressPrefs = AccountPreferences.get(context, "dsa_progress");

            cardView = itemView.findViewById(R.id.cardView);
            tvProblemNumber = itemView.findViewById(R.id.tvProblemNumber);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
            tvTags = itemView.findViewById(R.id.tvTags);
            tvCompanies = itemView.findViewById(R.id.tvCompanies);
            tvAcceptance = itemView.findViewById(R.id.tvAcceptance);
            tvSuccessRate = itemView.findViewById(R.id.tvSuccessRate);
            tvFrequency = itemView.findViewById(R.id.tvFrequency);
            ivSolved = itemView.findViewById(R.id.ivSolved);
            ivPremium = itemView.findViewById(R.id.ivPremium);
            ivBookmark = itemView.findViewById(R.id.ivBookmark);
            ivSolution = itemView.findViewById(R.id.ivSolution);
            btnSolve = itemView.findViewById(R.id.btnSolve);
            progressBar = itemView.findViewById(R.id.progressBar);
            layoutStats = itemView.findViewById(R.id.layoutStats);
        }

        void bind(DSAProblem problem) {
            // Problem number
            tvProblemNumber.setText(String.valueOf(getAdapterPosition() + 1));

            // Title
            tvTitle.setText(problem.getTitle());

            // Difficulty
            tvDifficulty.setText(problem.getDifficulty());
            int difficultyColor = problem.getDifficultyColor();
            tvDifficulty.setBackgroundColor(difficultyColor);

            // Set difficulty text color for better contrast
            if (problem.getDifficulty().equalsIgnoreCase("Easy")) {
                tvDifficulty.setTextColor(Color.WHITE);
            } else if (problem.getDifficulty().equalsIgnoreCase("Medium")) {
                tvDifficulty.setTextColor(Color.WHITE);
            } else if (problem.getDifficulty().equalsIgnoreCase("Hard")) {
                tvDifficulty.setTextColor(Color.WHITE);
            }

            // Tags - display all tags from Striver's database
            String tags = problem.getTagsString();
            tvTags.setText(tags);
            tvTags.setVisibility(tags.isEmpty() ? View.GONE : View.VISIBLE);

            // Companies (if available)
            String companies = problem.getCompaniesString();
            if (companies != null && !companies.isEmpty()) {
                tvCompanies.setText(companies);
                layoutStats.setVisibility(View.VISIBLE);
            } else {
                layoutStats.setVisibility(View.GONE);
            }

            // Acceptance rate - use Striver's acceptance rate if available
            double acceptance = problem.getAcceptanceRate();
            tvAcceptance.setText(String.format("%.1f%%", acceptance));
            progressBar.setProgress((int) acceptance);

            // Set progress bar color based on acceptance rate
            if (acceptance >= 70) {
                progressBar.setIndicatorColor(Color.parseColor("#4CAF50")); // Green
            } else if (acceptance >= 40) {
                progressBar.setIndicatorColor(Color.parseColor("#FF9800")); // Orange
            } else {
                progressBar.setIndicatorColor(Color.parseColor("#F44336")); // Red
            }

            // Success rate (load from shared preferences)
            int totalAttempts = DsaProgressStore.getAttempts(context, problem.getId());
            int successfulAttempts = DsaProgressStore.getSuccessfulAttempts(context, problem.getId());
            String successRate = calculateSuccessRate(totalAttempts, successfulAttempts);
            tvSuccessRate.setText("Success: " + successRate);

            // Frequency stars (from Striver's database)
            double frequency = problem.getFrequency();
            tvFrequency.setText(getFrequencyStars(frequency));

            // Set frequency text color
            if (frequency >= 0.8) {
                tvFrequency.setTextColor(Color.parseColor("#FFD700")); // Gold
            } else if (frequency >= 0.6) {
                tvFrequency.setTextColor(Color.parseColor("#C0C0C0")); // Silver
            } else {
                tvFrequency.setTextColor(Color.parseColor("#CD7F32")); // Bronze
            }

            // Premium indicator - hide for Striver problems (they're all free)
            ivPremium.setVisibility(View.GONE);

            // Solved indicator (load from shared preferences)
            boolean isSolved = DsaProgressStore.isSolved(context, problem.getId())
                    || progressPrefs.getBoolean(problem.getId() + "_solved", false);
            ivSolved.setVisibility(isSolved ? View.VISIBLE : View.GONE);

            // If solved, show checkmark with green color
            if (isSolved) {
                ivSolved.setColorFilter(Color.parseColor("#4CAF50"));
            }

            // Bookmark state (load from shared preferences)
            boolean isBookmarked = progressPrefs.getBoolean(problem.getId() + "_bookmarked", false);
            updateBookmarkIcon(isBookmarked);
            ivBookmark.setTag(isBookmarked);

            // Solve button state
            btnSolve.setText(isSolved ? "Solved ✓" : "Solve");
            btnSolve.setEnabled(!isSolved);

            // Set button color based on solved state
            if (isSolved) {
                btnSolve.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
                btnSolve.setTextColor(Color.WHITE);
            } else {
                btnSolve.setBackgroundColor(Color.parseColor("#2196F3")); // Blue
                btnSolve.setTextColor(Color.WHITE);
            }

            // Solution icon - always show for Striver problems
            ivSolution.setVisibility(View.VISIBLE);
            ivSolution.setColorFilter(Color.parseColor("#757575"));

            // Add problem topic badge if available
            String topic = problem.getTopicId();
            if (topic != null && !topic.isEmpty()) {
                // You can add a small badge here if needed
                // For example, set a tag with topic name
            }
        }

        void updateBookmarkIcon(boolean isBookmarked) {
            int iconRes = isBookmarked ?
                R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline;
            ivBookmark.setImageResource(iconRes);

            int color = isBookmarked ?
                Color.parseColor("#FFD700") : // Gold for bookmarked
                Color.parseColor("#757575");  // Gray for not bookmarked
            ivBookmark.setColorFilter(color);
        }

        private String calculateSuccessRate(int totalAttempts, int successfulAttempts) {
            if (totalAttempts == 0) return "0%";
            double rate = (double) successfulAttempts / totalAttempts * 100;
            return String.format("%.1f%%", rate);
        }

        private String getFrequencyStars(double frequency) {
            if (frequency >= 0.8) return "★★★★★";
            if (frequency >= 0.6) return "★★★★☆";
            if (frequency >= 0.4) return "★★★☆☆";
            if (frequency >= 0.2) return "★★☆☆☆";
            return "★☆☆☆☆";
        }

        // Helper method to get difficulty value for sorting
        public int getDifficultyValue(String difficulty) {
            if (difficulty == null) return 0;
            switch (difficulty.toLowerCase()) {
                case "easy": return 1;
                case "medium": return 2;
                case "hard": return 3;
                default: return 0;
            }
        }
    }

    // Helper methods for saving and loading progress
    public void markProblemAsSolved(String problemId, boolean solved) {
        if (progressPrefs != null) {
            SharedPreferences.Editor editor = progressPrefs.edit();
            editor.putBoolean(problemId + "_solved", solved);

            // Update attempts
            int totalAttempts = progressPrefs.getInt(problemId + "_attempts", 0);
            int successfulAttempts = progressPrefs.getInt(problemId + "_successful", 0);

            editor.putInt(problemId + "_attempts", totalAttempts + 1);
            if (solved) {
                editor.putInt(problemId + "_successful", successfulAttempts + 1);
            }

            editor.apply();
        }
    }

    public void updateProblemAttempt(String problemId, boolean successful) {
        if (progressPrefs != null) {
            SharedPreferences.Editor editor = progressPrefs.edit();

            int totalAttempts = progressPrefs.getInt(problemId + "_attempts", 0);
            int successfulAttempts = progressPrefs.getInt(problemId + "_successful", 0);

            editor.putInt(problemId + "_attempts", totalAttempts + 1);
            if (successful) {
                editor.putInt(problemId + "_successful", successfulAttempts + 1);
            }

            editor.apply();
        }
    }

    public boolean isProblemSolved(String problemId) {
        if (progressPrefs != null) {
            return progressPrefs.getBoolean(problemId + "_solved", false);
        }
        return false;
    }

    public boolean isProblemBookmarked(String problemId) {
        if (progressPrefs != null) {
            return progressPrefs.getBoolean(problemId + "_bookmarked", false);
        }
        return false;
    }

    public String getProblemStats(String problemId) {
        if (progressPrefs != null) {
            int totalAttempts = progressPrefs.getInt(problemId + "_attempts", 0);
            int successfulAttempts = progressPrefs.getInt(problemId + "_successful", 0);

            if (totalAttempts == 0) return "No attempts yet";

            double successRate = (double) successfulAttempts / totalAttempts * 100;
            return String.format("Attempts: %d, Success: %.1f%%", totalAttempts, successRate);
        }
        return "No data";
    }
}
