package com.informatika.todolistfirman.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public boolean done;

    public Task(String title, boolean done) {
        this.title = title;
        this.done = done;
    }
}
