package com.informatika.todolistfirman.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DataManager {
    public static final List<Task> taskList = new ArrayList<>();

    static {
        taskList.add(new Task("Belajar RecyclerView", "2025-11-09", 1, false));
        taskList.add(new Task("Backup laptop", "", 2, true));
        taskList.add(new Task("Kerjain laporan", "2025-11-12", 3, false));
    }

    // contoh filter: 0=All, 1=Active, 2=Done
    public static List<Task> filter(int statusIndex) {
        List<Task> out = new ArrayList<>();
        for (Task t : taskList) {
            if (statusIndex == 0) out.add(t);
            else if (statusIndex == 1 && !t.done) out.add(t);
            else if (statusIndex == 2 &&  t.done) out.add(t);
        }
        return out;
    }

    // contoh sort: "created_desc","created_asc","deadline_desc","deadline_asc"
    public static void sort(String key) {
        switch (key) {
            case "deadline_asc":
                Collections.sort(taskList, deadlineComparator(true));
                break;
            case "deadline_desc":
                Collections.sort(taskList, deadlineComparator(false));
                break;
            case "created_asc":
                // biarkan urutan deklarasi (anggap “created” = insertion order)
                break;
            case "created_desc":
                Collections.reverse(taskList);
                break;
        }
    }

    private static Comparator<Task> deadlineComparator(boolean asc) {
        return (a, b) -> {
            String da = (a.deadline == null) ? "" : a.deadline;
            String db = (b.deadline == null) ? "" : b.deadline;

            // Kosong kita taruh paling belakang
            boolean aEmpty = da.isEmpty();
            boolean bEmpty = db.isEmpty();
            if (aEmpty && bEmpty) return 0;
            if (aEmpty) return  1;
            if (bEmpty) return -1;

            int cmp = da.compareTo(db); // format YYYY-MM-DD aman buat string compare
            return asc ? cmp : -cmp;
        };
    }
}
