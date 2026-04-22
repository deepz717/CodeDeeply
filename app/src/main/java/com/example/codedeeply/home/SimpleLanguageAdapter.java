package com.example.codedeeply.home;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.model.Language;
import java.util.List;

// Simple adapter for the basic item_language.xml
public class SimpleLanguageAdapter extends RecyclerView.Adapter<SimpleLanguageAdapter.ViewHolder> {

    public interface ClickListener {
        void onClick(String languageName);
    }

    private List<Language> languages;
    private ClickListener clickListener;

    public SimpleLanguageAdapter(List<Language> languages, ClickListener clickListener) {
        this.languages = languages;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_language, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Language language = languages.get(position);
        holder.tvLanguageName.setText(language.getName());

        // Set icon based on language
        int iconResId = getLanguageIcon(language.getName());
        holder.imgLanguageIcon.setImageResource(iconResId);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onClick(language.getName());
            }
        });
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
            default: return R.drawable.ic_code_generic;
        }
    }

    @Override
    public int getItemCount() {
        return languages.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgLanguageIcon;
        TextView tvLanguageName;

        ViewHolder(View itemView) {
            super(itemView);
            imgLanguageIcon = itemView.findViewById(R.id.imgLanguageIcon);
            tvLanguageName = itemView.findViewById(R.id.tvLanguageName);
        }
    }
}
