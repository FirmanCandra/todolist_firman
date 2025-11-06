package com.informatika.todolistfirman.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.informatika.todolistfirman.model.Task;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {
    private final TaskDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public TaskRepository(Application app) {
        dao = AppDatabase.get(app).taskDao();
    }

    public LiveData<List<Task>> query(String q, int status, String sort) {
        return dao.query(q, status, sort);
    }

    public void insert(Task t) { io.execute(() -> dao.insert(t)); }
    public void update(Task t) { io.execute(() -> dao.update(t)); }
    public void delete(Task t) { io.execute(() -> dao.delete(t)); }
    public void clearCompleted() { io.execute(dao::clearCompleted); }

    public Task getByIdOnce(long id) { return dao.getByIdOnce(id); } // panggil di thread IO
}
