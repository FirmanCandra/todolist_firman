package com.informatika.todolistfirman.ui;

import android.view.View;
import android.widget.AdapterView;

public class SimpleItemSelected implements AdapterView.OnItemSelectedListener {
    public interface OnSelect { void onSelect(int position); }
    private final OnSelect cb;
    public SimpleItemSelected(OnSelect cb){ this.cb = cb; }
    @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id){ cb.onSelect(pos); }
    @Override public void onNothingSelected(AdapterView<?> parent) {}
}
