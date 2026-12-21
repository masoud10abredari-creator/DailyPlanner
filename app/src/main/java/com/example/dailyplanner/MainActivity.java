package com.example.dailyplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private List<Task> allTasks = new ArrayList<>();

    private TextView txtTaskCount, txtDoneCount, txtProgressPercent;
    private ProgressBar progressDaily;
    private ChipGroup chipGroupFilter;
    private RecyclerView recyclerViewTasks;
    private LinearLayout layoutEmptyState;
    private ExtendedFloatingActionButton fabAddTask;

    private int currentFilter = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupRecyclerView();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void initViews() {
        txtTaskCount = findViewById(R.id.txtTaskCount);
        txtDoneCount = findViewById(R.id.txtDoneCount);
        txtProgressPercent = findViewById(R.id.txtProgressPercent);
        progressDaily = findViewById(R.id.progressDaily);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        fabAddTask = findViewById(R.id.fabAddTask);
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(new ArrayList<>(), this);
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipAll) {
                currentFilter = 0;
            } else if (checkedId == R.id.chipPending) {
                currentFilter = 1;
            } else if (checkedId == R.id.chipDone) {
                currentFilter = 2;
            }
            applyFilter();
        });
    }

    private void loadTasks() {
        allTasks = dbHelper.getAllTasks();
        updateHeaderStats();
        applyFilter();
    }

    private void updateHeaderStats() {
        int total = allTasks.size();
        int done = 0;
        for (Task task : allTasks) {
            if (task.isDone()) {
                done++;
            }
        }
        int percent = (total == 0) ? 0 : (done * 100) / total;

        txtTaskCount.setText(total + " فعالیت ثبت شده");
        txtDoneCount.setText("انجام شده: " + done);
        txtProgressPercent.setText(percent + "%");
        progressDaily.setProgress(percent);
    }

    private void applyFilter() {
        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            if (currentFilter == 0) {
                filtered.add(task);
            } else if (currentFilter == 1 && !task.isDone()) {
                filtered.add(task);
            } else if (currentFilter == 2 && task.isDone()) {
                filtered.add(task);
            }
        }

        adapter.updateList(filtered);

        if (filtered.isEmpty()) {
            recyclerViewTasks.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerViewTasks.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(MainActivity.this, TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Task task) {
        Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK, task);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("حذف فعالیت")
                .setMessage("آیا از حذف «" + task.getTitle() + "» مطمئن هستید؟")
                .setPositiveButton("بله، حذف شود", (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    Toast.makeText(this, "فعالیت حذف شد", Toast.LENGTH_SHORT).show();
                    loadTasks();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    @Override
    public void onStatusChanged(Task task, boolean isDone) {
        task.setDone(isDone);
        dbHelper.updateTaskStatus(task.getId(), isDone);
        updateHeaderStats();
        applyFilter();
    }
}