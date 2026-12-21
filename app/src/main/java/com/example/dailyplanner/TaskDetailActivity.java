package com.example.dailyplanner;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private TextView txtTitle, txtDescription, txtDate, txtTime, txtStatus;
    private ImageButton btnBack;
    private MaterialButton btnEdit, btnDelete;

    private DatabaseHelper dbHelper;
    private int taskId = -1;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        dbHelper = new DatabaseHelper(this);
        initViews();

        if (getIntent().hasExtra(EXTRA_TASK_ID)) {
            taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        }

        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            if (currentTask != null) {
                Intent intent = new Intent(TaskDetailActivity.this, AddEditTaskActivity.class);
                intent.putExtra(AddEditTaskActivity.EXTRA_TASK, currentTask);
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(v -> showDeleteConfirmDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTaskDetails();
    }

    private void initViews() {
        txtTitle = findViewById(R.id.txtDetailTitle);
        txtDescription = findViewById(R.id.txtDetailDescription);
        txtDate = findViewById(R.id.txtDetailDate);
        txtTime = findViewById(R.id.txtDetailTime);
        txtStatus = findViewById(R.id.txtDetailStatus);
        btnBack = findViewById(R.id.btnDetailBack);
        btnEdit = findViewById(R.id.btnDetailEdit);
        btnDelete = findViewById(R.id.btnDetailDelete);
    }

    private void loadTaskDetails() {
        if (taskId == -1) {
            finish();
            return;
        }

        currentTask = null;
        for (Task t : dbHelper.getAllTasks()) {
            if (t.getId() == taskId) {
                currentTask = t;
                break;
            }
        }

        if (currentTask == null) {
            finish();
            return;
        }

        txtTitle.setText(currentTask.getTitle());
        txtDate.setText(currentTask.getDate());
        txtTime.setText(currentTask.getTime());

        if (TextUtils.isEmpty(currentTask.getDescription())) {
            txtDescription.setText("توضیحاتی برای این فعالیت ثبت نشده است.");
        } else {
            txtDescription.setText(currentTask.getDescription());
        }

        if (currentTask.isDone()) {
            txtStatus.setText("انجام شده");
            txtStatus.setTextColor(Color.parseColor("#166534"));
            txtStatus.setBackgroundResource(R.drawable.bg_badge_done);
        } else {
            txtStatus.setText("انجام نشده");
            txtStatus.setTextColor(Color.parseColor("#D97706"));
            txtStatus.setBackgroundResource(R.drawable.bg_badge_pending);
        }
    }

    private void showDeleteConfirmDialog() {
        if (currentTask == null) return;
        new AlertDialog.Builder(this)
                .setTitle("حذف فعالیت")
                .setMessage("آیا از حذف «" + currentTask.getTitle() + "» مطمئن هستید؟")
                .setPositiveButton("بله، حذف شود", (dialog, which) -> {
                    dbHelper.deleteTask(currentTask.getId());
                    Toast.makeText(this, "فعالیت حذف شد", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }
}