package com.example.notphone.ui.memory;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.ui.system.BaseActivity;

/** Landscape / tablet: list + detail side by side. Portrait: detail replaces list, Back returns. */
public class NotesActivity extends BaseActivity implements MemoryListFragment.Listener {
    private boolean twoPane;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_notes);
        twoPane = findViewById(R.id.memory_detail_container) != null;
        FragmentManager fm = getSupportFragmentManager();
        if (state != null) fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE); // rebuild cleanly after rotation
        Fragment detail = fm.findFragmentById(R.id.memory_detail_container);
        FragmentTransaction t = fm.beginTransaction();
        if (fm.findFragmentById(R.id.memory_list_container) == null) t.add(R.id.memory_list_container, new MemoryListFragment());
        if (!twoPane && detail != null) t.remove(detail);
        if (twoPane && detail == null) t.add(R.id.memory_detail_container, new MemoryDetailFragment());
        t.commit();
    }

    @Override public void onMemorySelected(MemoryEntity memory) {
        if (memory == null) return;
        FragmentManager fm = getSupportFragmentManager();
        if (twoPane) {
            fm.beginTransaction().replace(R.id.memory_detail_container, MemoryDetailFragment.newInstance(memory.id)).commit();
        } else {
            fm.beginTransaction().replace(R.id.memory_list_container, MemoryDetailFragment.newInstance(memory.id)).addToBackStack("detail").commit();
        }
    }
}
