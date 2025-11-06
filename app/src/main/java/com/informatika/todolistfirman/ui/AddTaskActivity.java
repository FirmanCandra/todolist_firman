package com.informatika.todolistfirman.ui;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.informatika.todolistfirman.R;
import com.informatika.todolistfirman.model.Task;

import java.util.Calendar;
import java.util.concurrent.Executors;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle;
    private Button btnPickDate, btnSave, btnCancel;
    private Spinner spPriority;

    private long editingId = -1;
    private String chosenDeadline = "";

    private TaskViewModel vm;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_add_task);

        vm = new androidx.lifecycle.ViewModelProvider(this).get(TaskViewModel.class);

        etTitle = findViewById(R.id.et_title);
        btnPickDate = findViewById(R.id.btn_pick_date);
        spPriority = findViewById(R.id.sp_priority);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);

        editingId = getIntent().getLongExtra("task_id", -1);
        if (editingId > 0) {
            setTitle(getString(R.string.edit_task));
            Executors.newSingleThreadExecutor().execute(() -> {
                Task t = vm.repo().getByIdOnce(editingId);
                if (t != null) runOnUiThread(() -> {
                    etTitle.setText(t.title);
                    chosenDeadline = t.deadline;
                    spPriority.setSelection(t.priority);
                    if (!t.deadline.isEmpty()) btnPickDate.setText("Deadline: " + t.deadline);
                });
            });
        } else {
            setTitle(getString(R.string.add_task));
        }

        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, m, d) -> {
                String mm = String.format("%02d", m+1);
                String dd = String.format("%02d", d);
                chosenDeadline = y + "-" + mm + "-" + dd;
                btnPickDate.setText("Deadline: " + chosenDeadline);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (TextUtils.isEmpty(title)) {
                etTitle.setError("Wajib diisi");
                return;
            }
            int priority = spPriority.getSelectedItemPosition();
            long now = System.currentTimeMillis();

            Task t = new Task();
            t.title = title;
            t.deadline = chosenDeadline;
            t.priority = priority;
            t.updatedAt = now;

            if (editingId > 0) {
                t.id = editingId;
                vm.update(t);
            } else {
                t.createdAt = now;
                vm.insert(t);
            }
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
