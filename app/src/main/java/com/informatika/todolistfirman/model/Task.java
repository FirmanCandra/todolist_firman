package com.informatika.todolistfirman.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String title = "";
    /** Simpan deadline sebagai "YYYY-MM-DD" untuk kemudahan sort/string compare */
    @NonNull public String deadline = "";
    /** 0=Low,1=Medium,2=High */
    public int priority = 0;
    public boolean done = false;

    public long createdAt = 0L;
    public long updatedAt = 0L;

    public Task() {}

    @Ignore
    public Task(@NonNull String title, @NonNull String deadline, int priority, boolean done) {
        this.title = title;
        this.deadline = deadline;
        this.priority = priority;
        this.done = done;
    }
}
