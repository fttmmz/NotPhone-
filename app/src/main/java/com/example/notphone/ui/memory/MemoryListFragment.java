package com.example.notphone.ui.memory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SearchView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.ui.system.Look;

public class MemoryListFragment extends Fragment {
    /** The hosting activity implements this (fragment -> activity callback). */
    public interface Listener { void onMemorySelected(MemoryEntity memory); void onMemoryDeleted(long id); }
    private static final int MENU_EDIT = 1, MENU_DELETE = 2;
    private Listener listener;
    private NotPhoneRepository repository;
    private NoteAdapter adapter;
    private String query = "";

    @Override public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) listener = (Listener) context;
    }
    @Override public void onDetach() { super.onDetach(); listener = null; }

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View view = inflater.inflate(R.layout.fragment_memory_list, container, false);
        Look.skin(view);
        repository = new NotPhoneRepository(requireContext());
        ListView list = view.findViewById(R.id.memory_list);
        adapter = new NoteAdapter(requireContext(), repository.getMemories());
        list.setAdapter(adapter);
        list.setEmptyView(view.findViewById(R.id.memory_empty));
        list.setOnItemClickListener((parent, row, position, id) -> { if (listener != null) listener.onMemorySelected(adapter.getItem(position)); });
        registerForContextMenu(list);   // long-press a row -> Edit / Delete
        SearchView search = view.findViewById(R.id.memory_search);
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { return false; }
            @Override public boolean onQueryTextChange(String q) { query = q == null ? "" : q; adapter.getFilter().filter(query); return true; }
        });
        view.findViewById(R.id.memory_add).setOnClickListener(v -> startActivity(new Intent(requireContext(), MemoryEditorActivity.class)));
        return view;
    }

    @Override public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        menu.add(0, MENU_EDIT, 0, "Edit");
        menu.add(0, MENU_DELETE, 1, "Delete");
    }

    @Override public boolean onContextItemSelected(@NonNull MenuItem item) {
        ContextMenu.ContextMenuInfo info = item.getMenuInfo();
        if (!(info instanceof AdapterView.AdapterContextMenuInfo) || adapter == null) return false;
        final MemoryEntity memory = adapter.getItem(((AdapterView.AdapterContextMenuInfo) info).position);
        if (memory == null) return false;
        if (item.getItemId() == MENU_EDIT) {
            Intent i = new Intent(requireContext(), MemoryEditorActivity.class); i.putExtra(MemoryEditorActivity.EXTRA_ID, memory.id); startActivity(i);
            return true;
        }
        if (item.getItemId() == MENU_DELETE) {
            new AlertDialog.Builder(requireContext()).setMessage("Delete this memory?").setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (d, w) -> { repository.deleteMemory(memory.id); refresh(); if (listener != null) listener.onMemoryDeleted(memory.id); }).show();
            return true;
        }
        return false;
    }

    @Override public void onResume() { super.onResume(); refresh(); }
    public void refresh() {
        if (adapter == null || repository == null) return;
        adapter.clear(); adapter.addAll(repository.getMemories()); adapter.notifyDataSetChanged();
        adapter.getFilter().filter(query);   // keep the search text applied after a reload
    }
}
