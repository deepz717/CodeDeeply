package com.example.codedeeply.webbuilder.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.webbuilder.models.ProjectFile;
import java.util.ArrayList;
import java.util.List;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.FileViewHolder> {

    private List<ProjectFile> files = new ArrayList<>();
    private OnFileClickListener listener;

    public interface OnFileClickListener {
        void onFileClick(ProjectFile file);
        void onFileEdit(ProjectFile file);
        void onFileDelete(ProjectFile file);
        void onFileRename(ProjectFile file);
        void onFileCopy(ProjectFile file);
    }

    public FileAdapter(OnFileClickListener listener) {
        this.listener = listener;
    }

    public void setFiles(List<ProjectFile> files) {
        this.files = files;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_file, parent, false);
        return new FileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FileViewHolder holder, int position) {
        ProjectFile file = files.get(position);
        holder.bind(file, listener);
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    static class FileViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivFileIcon, ivMore;
        private TextView tvFileName, tvFileInfo;

        public FileViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFileIcon = itemView.findViewById(R.id.ivFileIcon);
            tvFileName = itemView.findViewById(R.id.tvFileName);
            tvFileInfo = itemView.findViewById(R.id.tvFileInfo);
            ivMore = itemView.findViewById(R.id.ivMore);
        }

        public void bind(ProjectFile file, OnFileClickListener listener) {
            tvFileName.setText(file.getName());

            if (file.isDirectory()) {
                tvFileInfo.setText("Folder");
                ivFileIcon.setImageResource(R.drawable.ic_menu_folder);
            } else {
                tvFileInfo.setText(file.getFormattedSize() + " • " + file.getFormattedDate());
                ivFileIcon.setImageResource(file.getIconResource());
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFileClick(file);
                }
            });

            ivMore.setOnClickListener(v -> {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(itemView.getContext());
                String[] options;
                if (file.isDirectory()) {
                    options = new String[]{"Rename", "Delete"};
                } else {
                    options = new String[]{"Edit", "Rename", "Copy", "Delete"};
                }
                builder.setItems(options, (dialog, which) -> {
                    if (listener != null) {
                        if (file.isDirectory()) {
                            switch (which) {
                                case 0:
                                    listener.onFileRename(file);
                                    break;
                                case 1:
                                    listener.onFileDelete(file);
                                    break;
                            }
                        } else {
                            switch (which) {
                                case 0:
                                    listener.onFileEdit(file);
                                    break;
                                case 1:
                                    listener.onFileRename(file);
                                    break;
                                case 2:
                                    listener.onFileCopy(file);
                                    break;
                                case 3:
                                    listener.onFileDelete(file);
                                    break;
                            }
                        }
                    }
                }).show();
            });
        }
    }
}