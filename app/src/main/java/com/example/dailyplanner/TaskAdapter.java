package com.example.dailyplanner;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskClick(Task task);
        void onEditClick(Task task);
        void onDeleteClick(Task task);
        void onStatusChanged(Task task, boolean isDone);
    }

    private List<Task> taskList;
    private final OnTaskActionListener listener;

    public TaskAdapter(List<Task> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public void updateList(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.txtTitle.setText(task.getTitle());
        holder.txtDate.setText(task.getDate());
        holder.txtTime.setText(task.getTime());

        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.isDone());

        if (task.isDone()) {
            holder.txtTitle.setPaintFlags(holder.txtTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.txtTitle.setTextColor(Color.parseColor("#94A3B8"));
            holder.txtStatus.setText("انجام شده");
            holder.txtStatus.setTextColor(Color.parseColor("#166534"));
            holder.txtStatus.setBackgroundResource(R.drawable.bg_badge_done);
            holder.viewStatusBar.setBackgroundColor(Color.parseColor("#22C55E"));
        } else {
            holder.txtTitle.setPaintFlags(holder.txtTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.txtTitle.setTextColor(Color.parseColor("#0F172A"));
            holder.txtStatus.setText("انجام نشده");
            holder.txtStatus.setTextColor(Color.parseColor("#D97706"));
            holder.txtStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            holder.viewStatusBar.setBackgroundColor(Color.parseColor("#F59E0B"));
        }

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(task));
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onStatusChanged(task, isChecked));
    }

    @Override
    public int getItemCount() {
        return taskList == null ? 0 : taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        View viewStatusBar;
        CheckBox cbDone;
        TextView txtTitle, txtDate, txtTime, txtStatus;
        ImageButton btnEdit, btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            viewStatusBar = itemView.findViewById(R.id.viewStatusBar);
            cbDone = itemView.findViewById(R.id.cbTaskDone);
            txtTitle = itemView.findViewById(R.id.txtTaskTitle);
            txtDate = itemView.findViewById(R.id.txtTaskDate);
            txtTime = itemView.findViewById(R.id.txtTaskTime);
            txtStatus = itemView.findViewById(R.id.txtTaskStatus);
            btnEdit = itemView.findViewById(R.id.btnEditTask);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}