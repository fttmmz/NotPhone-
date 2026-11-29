package com.example.notphone.ui.choice;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.notphone.R;
import com.example.notphone.data.ChoiceEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.logic.MoodManager;
import com.example.notphone.ui.system.BaseActivity;
import java.util.Calendar;

public class TaskListActivity extends BaseActivity {
    private NotPhoneRepository repository;
    private ChoiceAdapter adapter;
    private TextView summary;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_choices); repository = new NotPhoneRepository(this); summary = findViewById(R.id.choice_summary);
        findViewById(R.id.choice_add).setOnClickListener(v -> startActivity(new Intent(this, ChoiceEditorActivity.class)));
        ListView list = findViewById(R.id.choice_list);
        adapter = new ChoiceAdapter(this, repository.getChoices(), new ChoiceAdapter.Actions() {
            @Override public void postpone(ChoiceEntity item) {
                Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_MONTH, 1); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0);
                item.postponedUntil = c.getTimeInMillis(); item.postponeCount++;
                repository.saveChoice(item);
                MoodManager.onTaskPostponed(TaskListActivity.this);                      // Part A hook (already exists)
                String[] ladder = getResources().getStringArray(R.array.choice_sarcasm);   // sarcasm ladder
                Toast t = Toast.makeText(TaskListActivity.this, ladder[Math.min(item.postponeCount - 1, ladder.length - 1)], Toast.LENGTH_LONG);
                t.setGravity(Gravity.CENTER, 0, 0); t.show();
                refresh();
            }
            @Override public void complete(ChoiceEntity item) {
                item.completed = true; item.postponedUntil = 0; repository.saveChoice(item);
                MoodManager.onTaskCompleted(TaskListActivity.this);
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
        if (adapter != null) { adapter.clear(); adapter.addAll(repository.getChoices()); adapter.notifyDataSetChanged(); }
        if (summary != null) { int total = repository.getChoices().size(), postponed = repository.countPostponedChoices(); summary.setText(total + " choices  •  " + postponed + " postponements"); }
    }
    @Override protected void onResume() { super.onResume(); if (repository != null) refresh(); }
}
