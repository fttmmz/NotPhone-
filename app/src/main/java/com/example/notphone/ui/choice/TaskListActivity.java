package com.example.notphone.ui.choice;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.os.Bundle;
import com.example.notphone.ui.challenge.ProofActivity;
import com.example.notphone.ui.challenge.GuiltDialogFragment;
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

    private final ActivityResultLauncher<Intent> proofLauncher =
        registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> handleProofResult(result.getResultCode(), result.getData()));

    private NotPhoneRepository repository;
    private ChoiceAdapter adapter;
    private TextView summary;
    private long pendingTaskId = -1;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_choices);
        SafeArea.apply(findViewById(R.id.choice_root));
        if (state != null) pendingTaskId = state.getLong("pendingTaskId", -1);
        repository = new NotPhoneRepository(this); summary = findViewById(R.id.choice_summary);
        findViewById(R.id.choice_add).setOnClickListener(v -> startActivity(new Intent(this, ChoiceEditorActivity.class)));
        ListView list = findViewById(R.id.choice_list);
        adapter = new ChoiceAdapter(this, repository.getChoices(), new ChoiceAdapter.Actions() {
            @Override public void postpone(ChoiceEntity item) { ChoicePostponer.postpone(TaskListActivity.this, repository, item); refresh(); }
            @Override public void toggleDone(ChoiceEntity item) {
                if (item.completed) {
                    item.completed = false;
                    repository.saveChoice(item);
                    refresh();
                } else {
                    refresh();
                    new AlertDialog.Builder(TaskListActivity.this)
                        .setTitle("Actually finished?")
                        .setMessage("NotPhone wants proof.")
                        .setPositiveButton("Photo proof", (d,w) -> {
                            pendingTaskId = item.id;
                            proofLauncher.launch(
                                new Intent(TaskListActivity.this, ProofActivity.class));
                        })
                        .setNeutralButton("Complete normally", (d,w) -> completeTask(item))
                        .setNegativeButton("Cancel", null)
                        .show();
                }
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

    private void completeTask(ChoiceEntity item) {
        boolean overdue = item.postponedUntil > 0
            && item.postponedUntil < System.currentTimeMillis();

        item.completed = true;
        item.postponedUntil = 0;
        repository.saveChoice(item);
        AchievementManager.onTaskCompleted(this);
        refresh();

        if (overdue) {
            new GuiltDialogFragment().show(
                getSupportFragmentManager(), "overdue_guilt");
        }
    }

    private void handleProofResult(int result, Intent data) {

        if (result == RESULT_OK && data != null) {
            for (ChoiceEntity item : repository.getChoices()) {
                if (item.id == pendingTaskId && !item.completed) {
                    String file = data.getStringExtra(ProofActivity.RESULT_FILE);
                    if (file != null) {
                        getSharedPreferences("notphone_task_proofs", MODE_PRIVATE)
                            .edit().putString(String.valueOf(item.id), file).apply();
                    }
                    completeTask(item);
                    break;
                }
            }
        }
        pendingTaskId = -1;
        refresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putLong("pendingTaskId", pendingTaskId);
        super.onSaveInstanceState(state);
    }

}
