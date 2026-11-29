package com.example.notphone.ui.choice;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.example.notphone.R;
import com.example.notphone.data.ChoiceEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.logic.AchievementManager;
import com.example.notphone.ui.memory.SafeArea;
import com.example.notphone.ui.system.BaseActivity;

public class TaskListActivity extends BaseActivity {
    private NotPhoneRepository repository;
    private ChoiceAdapter adapter;
    private TextView summary;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_choices);
        SafeArea.apply(findViewById(R.id.choice_root));
        repository = new NotPhoneRepository(this); summary = findViewById(R.id.choice_summary);
        findViewById(R.id.choice_add).setOnClickListener(v -> startActivity(new Intent(this, ChoiceEditorActivity.class)));
        ListView list = findViewById(R.id.choice_list);
        adapter = new ChoiceAdapter(this, repository.getChoices(), new ChoiceAdapter.Actions() {
            @Override public void postpone(ChoiceEntity item) { ChoicePostponer.postpone(TaskListActivity.this, repository, item); refresh(); }
            @Override public void toggleDone(ChoiceEntity item) {
                item.completed = !item.completed; if (item.completed) item.postponedUntil = 0;
                repository.saveChoice(item);
                if (item.completed) AchievementManager.onTaskCompleted(TaskListActivity.this);
                refresh();
            }
        });
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.choice_empty));
        list.setOnItemClickListener((p, v, position, id) -> { ChoiceEntity item = adapter.getItem(position); Intent i = new Intent(this, ChoiceEditorActivity.class); i.putExtra(ChoiceEditorActivity.EXTRA_ID, item.id); startActivity(i); });
        list.setOnItemLongClickListener((p, v, position, id) -> { ChoiceEntity item = adapter.getItem(position); new AlertDialog.Builder(this).setMessage("Delete this choice?").setNegativeButton("Cancel", null).setPositiveButton("Delete", (d, w) -> { repository.deleteChoice(item.id); refresh(); }).show(); return true; });
        refresh();
    }
    private void refresh() {
        adapter.clear(); adapter.addAll(repository.getChoices()); adapter.notifyDataSetChanged();
        summary.setText(adapter.getCount() + " choices  •  " + repository.countPostponedChoices() + " postponements");
    }
    @Override protected void onResume() { super.onResume(); if (repository != null) refresh(); }
}
