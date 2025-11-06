package com.informatika.todolistfirman.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.informatika.todolistfirman.model.Task;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert long insert(Task t);
    @Update void update(Task t);
    @Delete void delete(Task t);

    @Query("DELETE FROM tasks WHERE done = 1")
    void clearCompleted();

    @Query("SELECT * FROM tasks ORDER BY id DESC")
    LiveData<List<Task>> getAll();

    // q: keyword (boleh ""), status: -1=all, 0=active, 1=done
    @Query("" +
            "SELECT * FROM tasks " +
            "WHERE (:q = '' OR title LIKE '%'||:q||'%') " +
            "AND ( " +
            "   :status = -1 OR " +
            "   (:status = 0 AND done = 0) OR " +
            "   (:status = 1 AND done = 1) " +
            ") " +
            "ORDER BY " +
            "CASE WHEN :sort = 'deadline_asc'  THEN deadline END ASC, " +
            "CASE WHEN :sort = 'deadline_desc' THEN deadline END DESC, " +
            "CASE WHEN :sort = 'created_asc'   THEN id END ASC, " +
            "CASE WHEN :sort = 'created_desc'  THEN id END DESC"
    )
    LiveData<List<Task>> query(String q, int status, String sort);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    Task getByIdOnce(long id);
}
