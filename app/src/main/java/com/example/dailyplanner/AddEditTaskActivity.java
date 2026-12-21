package com.example.dailyplanner;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK = "extra_task";

    private TextView txtFormTitle;
    private TextInputEditText etTitle, etDescription;
    private MaterialButton btnPickDate, btnPickTime, btnSave;
    private CheckBox cbDone;
    private ImageButton btnBack;

    private DatabaseHelper dbHelper;
    private Task editingTask = null;

    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        dbHelper = new DatabaseHelper(this);
        initViews();

        // بررسی اینکه صفحه برای ویرایش باز شده یا افزودن جدید
        if (getIntent().hasExtra(EXTRA_TASK)) {
            editingTask = (Task) getIntent().getSerializableExtra(EXTRA_TASK);
        }

        if (editingTask != null) {
            setupEditMode();
        } else {
            setupDefaultDateTime();
        }

        setupListeners();
    }

    private void initViews() {
        txtFormTitle = findViewById(R.id.txtFormTitle);
        etTitle = findViewById(R.id.etTaskTitle);
        etDescription = findViewById(R.id.etTaskDescription);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnSave = findViewById(R.id.btnSaveTask);
        cbDone = findViewById(R.id.cbTaskDoneForm);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupEditMode() {
        txtFormTitle.setText("ویرایش فعالیت");
        btnSave.setText("ثبت تغییرات");

        etTitle.setText(editingTask.getTitle());
        etDescription.setText(editingTask.getDescription());
        selectedDate = editingTask.getDate();
        selectedTime = editingTask.getTime();
        cbDone.setChecked(editingTask.isDone());

        btnPickDate.setText(selectedDate);
        btnPickTime.setText(selectedTime);
    }

    private void setupDefaultDateTime() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        selectedDate = String.format(Locale.getDefault(), "%04d/%02d/%02d", year, month, day);
        selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);

        btnPickDate.setText(selectedDate);
        btnPickTime.setText(selectedTime);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnPickDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        selectedDate = String.format(Locale.getDefault(), "%04d/%02d/%02d",
                                year, month + 1, dayOfMonth);
                        btnPickDate.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        btnPickTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(
                    this,
                    (view, hourOfDay, minute) -> {
                        selectedTime = String.format(Locale.getDefault(), "%02d:%02d",
                                hourOfDay, minute);
                        btnPickTime.setText(selectedTime);
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            );
            dialog.show();
        });

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        boolean isDone = cbDone.isChecked();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("لطفاً عنوان فعالیت را وارد کنید");
            etTitle.requestFocus();
            return;
        }

        if (editingTask == null) {
            Task newTask = new Task(title, description, selectedDate, selectedTime, isDone);
            dbHelper.addTask(newTask);
            Toast.makeText(this, "فعالیت جدید ثبت شد", Toast.LENGTH_SHORT).show();
        } else {
            editingTask.setTitle(title);
            editingTask.setDescription(description);
            editingTask.setDate(selectedDate);
            editingTask.setTime(selectedTime);
            editingTask.setDone(isDone);
            dbHelper.updateTask(editingTask);
            Toast.makeText(this, "تغییرات با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}