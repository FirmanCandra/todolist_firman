package com.informatika.todolistfirman.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.informatika.todolistfirman.R;
import com.informatika.todolistfirman.model.Task;

public class MainActivity extends AppCompatActivity {

    private TaskViewModel vm;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vm = new ViewModelProvider(this).get(TaskViewModel.class);

        RecyclerView rv      = findViewById(R.id.rv);
        EditText etSearch    = findViewById(R.id.et_search);
        Spinner spStatus     = findViewById(R.id.sp_status);
        Spinner spSort       = findViewById(R.id.sp_sort);
        Button btnAdd        = findViewById(R.id.btn_add);
        Button btnClear      = findViewById(R.id.btn_clear_done);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(new TaskAdapter.Callbacks() {
            @Override public void onToggle(Task t) { vm.update(t); }
            @Override public void onClick(Task t) {
                Intent i = new Intent(MainActivity.this, AddTaskActivity.class);
                i.putExtra("task_id", t.id);
                startActivity(i);
            }
            @Override public void onDelete(Task t) {
                vm.delete(t);
                Snackbar.make(rv, getString(R.string.snack_deleted), Snackbar.LENGTH_LONG)
                        .setAction(getString(R.string.snack_undo), v -> vm.insert(t))
                        .show();
            }
        });
        rv.setAdapter(adapter);

        // swipe delete aman dari OOB
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder v, @NonNull RecyclerView.ViewHolder t) { return false; }
            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getAdapterPosition();
                if (pos >= 0 && pos < adapter.getItemCount()) {
                    Task t = adapter.getCurrentList().get(pos);
                    vm.delete(t);
                    Snackbar.make(rv, getString(R.string.snack_deleted), Snackbar.LENGTH_LONG)
                            .setAction(getString(R.string.snack_undo), v -> vm.insert(t))
                            .show();
                }
            }
        }).attachToRecyclerView(rv);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                vm.q.setValue(s == null ? "" : s.toString().trim());
                vm.refresh();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        spStatus.setOnItemSelectedListener(new SimpleItemSelected(pos -> {
            int statusVal = (pos == 0) ? -1 : (pos == 1 ? 0 : 1); // Semua / Aktif / Selesai
            vm.status.setValue(statusVal);
            vm.refresh();
        }));

        spSort.setOnItemSelectedListener(new SimpleItemSelected(pos -> {
            String[] arr = getResources().getStringArray(R.array.sort_array);
            String v = (pos >= 0 && pos < arr.length) ? arr[pos] : "created_desc";
            vm.sort.setValue(v);
            vm.refresh();
        }));

        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
        btnClear.setOnClickListener(v -> vm.clearCompleted());

        if (vm.q.getValue() == null)      vm.q.setValue("");
        if (vm.status.getValue() == null) vm.status.setValue(-1);
        if (vm.sort.getValue() == null)   vm.sort.setValue("created_desc");
        vm.refresh();

        vm.tasks.observe(this, list -> { if (list != null) adapter.submitList(list); });
    }
}
