package com.example.codedeeply.home;

import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.model.Language;
import java.util.*;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder> {

    public interface LanguageClickListener {
        void onLanguageClick(Language language);
    }

    private List<Language> languageList;
    private LanguageClickListener clickListener;
    private int[][] gradientColors;

    public LanguageAdapter(List<Language> languageList, LanguageClickListener clickListener) {
        this.languageList = languageList;
        this.clickListener = clickListener;
        initializeGradients();
    }

    private void initializeGradients() {
        // Define gradient pairs for each language
        gradientColors = new int[][] {
            // Python: Blue to Teal
            {R.color.gradient_python_start, R.color.gradient_python_end},
            // Java: Dark Blue to Orange
            {R.color.gradient_java_start, R.color.gradient_java_end},
            // JavaScript: Yellow to Gold
            {R.color.gradient_javascript_start, R.color.gradient_javascript_end},
            // C++: Blue to Purple
            {R.color.gradient_cpp_start, R.color.gradient_cpp_end},
            // C: Gray to Dark Gray
            {R.color.gradient_c_start, R.color.gradient_c_end},
            // HTML: Orange to Red
            {R.color.gradient_html_start, R.color.gradient_html_end},
            // CSS: Blue to Light Blue
            {R.color.gradient_css_start, R.color.gradient_css_end},
            // SQL: Teal to Blue
            {R.color.gradient_sql_start, R.color.gradient_sql_end}
        };
    }

    @NonNull
    @Override
    public LanguageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_language_card, parent, false);
        return new LanguageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LanguageViewHolder holder, int position) {
        Language language = languageList.get(position);
        holder.bind(language, position);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onLanguageClick(language);
            }
        });

        // Favorite button click
        holder.ivFavorite.setOnClickListener(v -> {
            language.setFavorite(!language.isFavorite());
            updateFavoriteIcon(holder.ivFavorite, language.isFavorite());
        });
    }

    private void updateFavoriteIcon(ImageView imageView, boolean isFavorite) {
        imageView.setImageResource(
            isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border
        );
        imageView.setColorFilter(
            isFavorite ?
                ContextCompat.getColor(imageView.getContext(), R.color.error) :
                android.graphics.Color.WHITE
        );
    }

    @Override
    public int getItemCount() {
        return languageList.size();
    }

    class LanguageViewHolder extends RecyclerView.ViewHolder {
        private TextView nameTextView, descriptionTextView, ratingTextView;
        private TextView progressTextView, difficultyTextView;
        private ImageView iconImageView, ivFavorite;
        private ProgressBar progressBar;
        private LinearLayout gradientLayout;

        LanguageViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.tvLanguageName);
            descriptionTextView = itemView.findViewById(R.id.tvLanguageDescription);
            ratingTextView = itemView.findViewById(R.id.tvLanguageRating);
            progressTextView = itemView.findViewById(R.id.tvProgressPercent);
            difficultyTextView = itemView.findViewById(R.id.tvDifficulty);
            iconImageView = itemView.findViewById(R.id.imgLanguageIcon);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            progressBar = itemView.findViewById(R.id.progressLanguage);
            gradientLayout = itemView.findViewById(R.id.layoutGradient);
        }

        void bind(Language language, int position) {
            nameTextView.setText(language.getName());
            descriptionTextView.setText(language.getDescription());

            // Set rating
            if (language.getRating() > 0) {
                ratingTextView.setText(String.format("★ %.1f", language.getRating()));
                ratingTextView.setVisibility(View.VISIBLE);
            } else {
                ratingTextView.setVisibility(View.GONE);
            }

            // Set icon based on language
            int iconResId = getLanguageIcon(language.getName());
            iconImageView.setImageResource(iconResId);

            // Set favorite icon
            updateFavoriteIcon(ivFavorite, language.isFavorite());

            // Set progress
            int progress = getDemoProgress(language.getName());
            progressBar.setProgress(progress);
            progressTextView.setText(progress + "%");

            // Set difficulty
            difficultyTextView.setText(language.getDifficultyText());

            // Set gradient background
            setGradientBackground(position, language.getName());
        }

        private void setGradientBackground(int position, String languageName) {
            int[] colors = getGradientForLanguage(languageName, position);

            GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                colors
            );
            gradient.setCornerRadius(12f);

            gradientLayout.setBackground(gradient);
        }

        private int[] getGradientForLanguage(String languageName, int position) {
            switch (languageName.toLowerCase()) {
                case "python":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_python_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_python_end)
                    };
                case "java":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_java_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_java_end)
                    };
                case "javascript":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_javascript_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_javascript_end)
                    };
                case "c++":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_cpp_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_cpp_end)
                    };
                case "c":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_c_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_c_end)
                    };
                case "html":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_html_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_html_end)
                    };
                case "css":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_css_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_css_end)
                    };
                case "sql":
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_sql_start),
                        ContextCompat.getColor(itemView.getContext(), R.color.gradient_sql_end)
                    };
                default:
                    // Use position-based gradient for unknown languages
                    int colorIndex = position % gradientColors.length;
                    return new int[] {
                        ContextCompat.getColor(itemView.getContext(), gradientColors[colorIndex][0]),
                        ContextCompat.getColor(itemView.getContext(), gradientColors[colorIndex][1])
                    };
            }
        }
    }

    private int getLanguageIcon(String languageName) {
        switch (languageName.toLowerCase()) {
            case "python": return R.drawable.ic_python;
            case "java": return R.drawable.ic_java;
            case "javascript": return R.drawable.ic_javascript;
            case "c++": return R.drawable.ic_cpp;
            case "c": return R.drawable.ic_c;
            case "html": return R.drawable.ic_html;
            case "css": return R.drawable.ic_css;
            case "sql": return R.drawable.ic_sql;
            default: return R.drawable.ic_code_generic;
        }
    }

    private int getDemoProgress(String languageName) {
        switch (languageName.toLowerCase()) {
            case "python": return 85;
            case "java": return 65;
            case "javascript": return 75;
            case "c++": return 45;
            case "c": return 40;
            case "html": return 95;
            case "css": return 90;
            case "sql": return 70;
            default: return (int) (Math.random() * 100);
        }
    }

    public void filter(String query) {
        List<Language> filteredList = new ArrayList<>();
        if (query == null || query.isEmpty()) {
            filteredList.addAll(languageList);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (Language language : languageList) {
                if (language.getName().toLowerCase().contains(lowerCaseQuery) ||
                    language.getDescription().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(language);
                }
            }
        }

        // Update the list
        languageList.clear();
        languageList.addAll(filteredList);
        notifyDataSetChanged();
    }
}
