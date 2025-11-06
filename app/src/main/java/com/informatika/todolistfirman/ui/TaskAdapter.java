package com.informatika.todolistfirman.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.informatika.todolistfirman.R;
import com.informatika.todolistfirman.model.Task;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.VH> {

    interface Callbacks {
        void onToggle(Task t);
        void onClick(Task t);
        void onDelete(Task t);
    }

    private final Callbacks cb;

    public TaskAdapter(Callbacks cb) {
        super(DIFF);
        this.cb = cb;
    }

    static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<Task>() {
        @Override public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.title.equals(b.title) && a.deadline.equals(b.deadline)
                    && a.priority==b.priority && a.done==b.done;
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Task t = getItem(pos);

        // set checkbox + strike-through judul
        h.cb.setOnCheckedChangeListener(null);
        h.cb.setChecked(t.done);
        h.title.setText(t.title);
        h.title.setPaintFlags(
                t.done
                        ? (h.title.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)
                        : (h.title.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)
        );

        // meta (prioritas + tenggat) pakai string indo
        String prText = (t.priority==2 ? h.itemView.getContext().getString(R.string.priority_high)
                : t.priority==1 ? h.itemView.getContext().getString(R.string.priority_medium)
                : h.itemView.getContext().getString(R.string.priority_low));

        String meta = h.itemView.getContext().getString(R.string.meta_priority, prText);
        if (!t.deadline.isEmpty()) {
            meta += h.itemView.getContext().getString(R.string.meta_deadline, t.deadline);
        }
        h.meta.setText(meta);

        // badge tipis warna prioritas
        int tint = (t.priority==2 ? R.color.chipHigh : t.priority==1 ? R.color.chipMed : R.color.chipLow);
        h.meta.setBackgroundColor(h.itemView.getResources().getColor(tint));
        h.meta.setPadding(8, 2, 8, 2);

        h.cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                t.done = isChecked;
                t.updatedAt = System.currentTimeMillis();
                cb.onToggle(t);
            }
        });

        h.itemView.setOnClickListener(v -> cb.onClick(t));
        h.btnDelete.setOnClickListener(v -> cb.onDelete(t));
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox cb; TextView title; TextView meta; Button btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            cb = itemView.findViewById(R.id.cb_done);
            title = itemView.findViewById(R.id.tv_title);
            meta = itemView.findViewById(R.id.tv_meta);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
