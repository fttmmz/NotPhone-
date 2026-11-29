package com.example.notphone.ui.memory;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.data.Reaction;
import com.example.notphone.ui.system.BaseActivity;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

public class MemoryEditorActivity extends BaseActivity {
    public static final String EXTRA_ID = "memory_id", EXTRA_SHARED_TEXT = "shared_text";
    private EditText title, content;
    private Spinner reaction;
    private Button capsule;
    private NotPhoneRepository repository;
    private long id, createdAt, unlockAt, originalUnlockAt;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_memory_editor);
        repository = new NotPhoneRepository(this);
        title = findViewById(R.id.memory_title); content = findViewById(R.id.memory_content);
        reaction = findViewById(R.id.memory_reaction); capsule = findViewById(R.id.memory_capsule);
        reaction.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ReactionBank.all()));
        id = getIntent().getLongExtra(EXTRA_ID, 0); createdAt = System.currentTimeMillis();
        if (id != 0) {
            MemoryEntity item = repository.getMemory(id);
            if (item != null) {
                if (item.unlockAt > System.currentTimeMillis()) { // sealed: do not reveal the text
                    Toast.makeText(this, "Nice try. This time capsule is sealed until " + DateFormat.getDateInstance().format(new Date(item.unlockAt)) + ".", Toast.LENGTH_LONG).show();
                    finish(); return;
                }
                title.setText(item.title); content.setText(item.content);
                createdAt = item.createdAt; unlockAt = item.unlockAt; originalUnlockAt = item.unlockAt;
                int pos = ReactionBank.all().indexOf(item.reaction); if (pos >= 0) reaction.setSelection(pos);
            }
        }
        String shared = getIntent().getStringExtra(EXTRA_SHARED_TEXT);
        if (id == 0 && shared != null) content.setText(shared);
        capsule.setOnClickListener(v -> chooseCapsuleDate());
        View delete = findViewById(R.id.memory_delete);
        delete.setVisibility(id == 0 ? View.GONE : View.VISIBLE);
        delete.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("Delete this memory?").setNegativeButton("Cancel", null).setPositiveButton("Delete", (dialog, which) -> { repository.deleteMemory(id); finish(); }).show());
        findViewById(R.id.memory_save).setOnClickListener(v -> save());
        findViewById(R.id.memory_cancel).setOnClickListener(v -> finish());
        findViewById(R.id.memory_clear_capsule).setOnClickListener(v -> { unlockAt = 0; refreshCapsule(); });
        if (state != null) unlockAt = state.getLong("unlockAt", unlockAt);
        refreshCapsule();
    }
    private void chooseCapsuleDate() {
        Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_MONTH, 1);
        new DatePickerDialog(this, (picker, year, month, day) -> {
            Calendar selected = Calendar.getInstance(); selected.set(year, month, day, 0, 0, 0); selected.set(Calendar.MILLISECOND, 0);
            unlockAt = selected.getTimeInMillis(); refreshCapsule();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void refreshCapsule() { capsule.setText(unlockAt == 0 ? "Set Time Capsule date" : "Unlocks: " + DateFormat.getDateInstance().format(new Date(unlockAt))); }
    private void save() {
        String name = title.getText().toString().trim(), text = content.getText().toString().trim();
        if (name.isEmpty()) { title.setError("Enter a title"); return; }
        if (text.isEmpty()) { content.setError("Enter a memory"); return; }
        // only reject a NEW date in the past; an already-opened capsule can still be edited
        if (unlockAt > 0 && unlockAt != originalUnlockAt && unlockAt <= System.currentTimeMillis()) { Toast.makeText(this, "Choose a future date for the Time Capsule", Toast.LENGTH_LONG).show(); return; }
        MemoryEntity item = new MemoryEntity(name, text, createdAt, unlockAt, ReactionBank.get(reaction.getSelectedItemPosition())); item.id = id;
        repository.saveMemory(item);
        Reaction r = ReactionBank.find(name + " " + text);
        Toast.makeText(this, r != null ? r.reply : "Memory saved", Toast.LENGTH_LONG).show();
        finish();
    }
    @Override protected void onSaveInstanceState(Bundle out) { out.putLong("unlockAt", unlockAt); super.onSaveInstanceState(out); }
}
