package com.example.notphone.ui.memory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.data.NotPhoneRepository;

public class MemoryListFragment extends Fragment {
    /** The hosting activity implements this (fragment -> activity callback). */
    public interface Listener { void onMemorySelected(MemoryEntity memory); }
    private Listener listener;
    private NotPhoneRepository repository;
    private NoteAdapter adapter;

    @Override public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) listener = (Listener) context;
    }
    @Override public void onDetach() { super.onDetach(); listener = null; }

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View view = inflater.inflate(R.layout.fragment_memory_list, container, false);
        repository = new NotPhoneRepository(requireContext());
        ListView list = view.findViewById(R.id.memory_list);
        adapter = new NoteAdapter(requireContext(), repository.getMemories());
        list.setAdapter(adapter);
        list.setEmptyView(view.findViewById(R.id.memory_empty));
        list.setOnItemClickListener((parent, row, position, id) -> { if (listener != null) listener.onMemorySelected(adapter.getItem(position)); });
        view.findViewById(R.id.memory_add).setOnClickListener(v -> startActivity(new Intent(requireContext(), MemoryEditorActivity.class)));
        return view;
    }
    @Override public void onResume() { super.onResume(); refresh(); }
    public void refresh() { if (adapter != null && repository != null) { adapter.clear(); adapter.addAll(repository.getMemories()); adapter.notifyDataSetChanged(); } }
}
