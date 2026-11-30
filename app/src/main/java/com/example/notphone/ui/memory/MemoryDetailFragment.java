package com.example.notphone.ui.memory;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.ui.system.Look;

import java.text.DateFormat;
import java.util.Date;

public class MemoryDetailFragment extends Fragment {
    private static final String ARG_ID = "memory_id";
    public static MemoryDetailFragment newInstance(long id) { MemoryDetailFragment f = new MemoryDetailFragment(); Bundle b = new Bundle(); b.putLong(ARG_ID, id); f.setArguments(b); return f; }
    public long getMemoryId() { return getArguments() == null ? 0 : getArguments().getLong(ARG_ID); }

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state)
    { View v = inflater.inflate(R.layout.fragment_memory_detail, container, false);
        Look.skin(v);
        if (requireActivity().findViewById(R.id.memory_detail_container) != null) {
            v.findViewById(R.id.memory_detail_back).setVisibility(View.GONE);
        }

        return v;}

    /** Reload every time we come back (e.g. after editing), so the pane never shows old text. */
    @Override public void onResume() { super.onResume(); bind(); }

    private void bind() {
        View view = getView();
        if (view == null) return;
        MemoryEntity item = getMemoryId() == 0 ? null : new NotPhoneRepository(requireContext()).getMemory(getMemoryId());
        TextView title = view.findViewById(R.id.memory_detail_title), body = view.findViewById(R.id.memory_detail_body), reaction = view.findViewById(R.id.memory_detail_reaction);
        View edit = view.findViewById(R.id.memory_detail_edit);
        if (item == null) { title.setText("Select a memory"); body.setText("Your saved memories will appear here."); reaction.setText(""); edit.setVisibility(View.GONE); return; }
        title.setText(item.title);
        if (item.unlockAt > System.currentTimeMillis()) {
            body.setText("🔒 This memory is sealed. It will unlock on " + DateFormat.getDateTimeInstance().format(new Date(item.unlockAt)) + ".");
        } else body.setText(item.content);
        reaction.setText(item.reaction == null ? "" : "Reaction: " + item.reaction);
        edit.setVisibility(View.VISIBLE);
        final long id = item.id;
        edit.setOnClickListener(v -> { Intent i = new Intent(requireContext(), MemoryEditorActivity.class); i.putExtra(MemoryEditorActivity.EXTRA_ID, id); startActivity(i); });
    }
}
