package com.example.codedeeply.home;

import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.util.AccountPreferences;
import com.example.codedeeply.model.Language;
import java.util.*;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder> {

    public interface LanguageClickListener {
        void onLanguageClick(Language language);
    }

    private final List<Language> languageList;
    private final List<Language> allLanguages;
    private LanguageClickListener clickListener;
    private SharedPreferences favorites;

    public LanguageAdapter(List<Language> languageList, LanguageClickListener clickListener) {
        this.languageList = new ArrayList<>(languageList);
        this.allLanguages = new ArrayList<>(languageList);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public LanguageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_language_card, parent, false);
        if (favorites == null) favorites = AccountPreferences.get(parent.getContext(), "language_favorites");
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
            favorites.edit().putBoolean(language.getName().toLowerCase(Locale.ROOT), language.isFavorite()).apply();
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
                ContextCompat.getColor(imageView.getContext(), R.color.text_secondary)
        );
    }

    @Override
    public int getItemCount() {
        return languageList.size();
    }

    public void setLanguages(List<Language> languages) {
        allLanguages.clear();
        allLanguages.addAll(languages);
        languageList.clear();
        languageList.addAll(languages);
        notifyDataSetChanged();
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
            if (favorites != null) language.setFavorite(
                    favorites.getBoolean(language.getName().toLowerCase(Locale.ROOT), language.isFavorite()));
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

            // The app has no persisted per-language progress yet; avoid displaying invented data.
            progressBar.setVisibility(View.GONE);
            progressTextView.setVisibility(View.GONE);

            // Set difficulty
            difficultyTextView.setText(language.getDifficultyText());

            setCardBackground();
        }

        private void setCardBackground() {
            GradientDrawable background = new GradientDrawable();
            background.setColor(ContextCompat.getColor(itemView.getContext(), R.color.surface));
            background.setCornerRadius(18f);
            background.setStroke(1, ContextCompat.getColor(itemView.getContext(), R.color.divider));
            gradientLayout.setBackground(background);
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

    public void filter(String query) {
        // Filter from the unchanged source list so clearing search restores every language.
        languageList.clear();
        if (query == null || query.trim().isEmpty()) {
            languageList.addAll(allLanguages);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (Language language : allLanguages) {
                if (language.getName().toLowerCase().contains(lowerCaseQuery)
                        || language.getDescription().toLowerCase().contains(lowerCaseQuery)) {
                    languageList.add(language);
                }
            }
        }
        notifyDataSetChanged();
    }
}
