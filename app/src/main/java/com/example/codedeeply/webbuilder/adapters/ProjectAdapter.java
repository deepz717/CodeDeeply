package com.example.codedeeply.webbuilder.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.webbuilder.models.Project;
import java.util.ArrayList;
import java.util.List;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    private List<Project> projects = new ArrayList<>();
    private OnProjectClickListener listener;

    public interface OnProjectClickListener {
        void onProjectClick(Project project);
        void onProjectDelete(Project project);
        void onProjectRename(Project project);
        void onProjectDuplicate(Project project);
        void onProjectShare(Project project);
    }

    public ProjectAdapter(OnProjectClickListener listener) {
        this.listener = listener;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
        notifyDataSetChanged();
    }

    public void addProject(Project project) {
        this.projects.add(project);
        notifyItemInserted(projects.size() - 1);
    }

    public void removeProject(int position) {
        this.projects.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project project = projects.get(position);
        holder.bind(project, listener);
    }

    @Override
    public int getItemCount() {
        return projects.size();
    }

    static class ProjectViewHolder extends RecyclerView.ViewHolder {
        private TextView tvProjectName, tvProjectInfo, tvFileCount;
        private ImageView ivProjectIcon, ivMenu;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProjectName = itemView.findViewById(R.id.tvProjectName);
            tvProjectInfo = itemView.findViewById(R.id.tvProjectInfo);
            tvFileCount = itemView.findViewById(R.id.tvFileCount);
            ivProjectIcon = itemView.findViewById(R.id.ivProjectIcon);
            ivMenu = itemView.findViewById(R.id.ivMenu);
        }

        public void bind(Project project, OnProjectClickListener listener) {
            tvProjectName.setText(project.getName());
            tvProjectInfo.setText(project.getFormattedDate() + " • " + project.getFormattedSize());
            tvFileCount.setText(project.getFileCount() + " items");

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProjectClick(project);
                }
            });

            ivMenu.setOnClickListener(v -> {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(itemView.getContext());
                String[] options = {"Rename", "Duplicate", "Share", "Delete"};
                builder.setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            if (listener != null) listener.onProjectRename(project);
                            break;
                        case 1:
                            if (listener != null) listener.onProjectDuplicate(project);
                            break;
                        case 2:
                            if (listener != null) listener.onProjectShare(project);
                            break;
                        case 3:
                            if (listener != null) listener.onProjectDelete(project);
                            break;
                    }
                }).show();
            });
        }
    }
}
