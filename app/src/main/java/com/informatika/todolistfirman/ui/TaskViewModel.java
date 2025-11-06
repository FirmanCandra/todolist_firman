package com.informatika.todolistfirman.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import com.informatika.todolistfirman.data.TaskRepository;
import com.informatika.todolistfirman.model.Task;
import java.util.List;

public class TaskViewModel extends AndroidViewModel {
    private final TaskRepository repo;

    public final MutableLiveData<String> q = new MutableLiveData<>("");
    public final MutableLiveData<Integer> status = new MutableLiveData<>(-1);
    public final MutableLiveData<String> sort = new MutableLiveData<>("created_desc");

    private final MediatorLiveData<List<Task>> _tasks = new MediatorLiveData<>();
    public LiveData<List<Task>> tasks = _tasks;

    public TaskViewModel(@NonNull Application app) {
        super(app);
        repo = new TaskRepository(app);
        refresh();
    }

    public void refresh() {
        LiveData<List<Task>> source = repo.query(
                q.getValue() == null ? "" : q.getValue(),
                status.getValue() == null ? -1 : status.getValue(),
                sort.getValue() == null ? "created_desc" : sort.getValue()
        );
        _tasks.addSource(source, list -> {
            _tasks.setValue(list);
            _tasks.removeSource(source);
        });
    }

    public void insert(Task t) { repo.insert(t); refresh(); }
    public void update(Task t) { repo.update(t); refresh(); }
    public void delete(Task t) { repo.delete(t); refresh(); }
    public void clearCompleted() { repo.clearCompleted(); refresh(); }
    public TaskRepository repo() { return repo; }
}
