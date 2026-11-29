package com.example.notphone.ui.choice;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.notphone.R;
import com.example.notphone.data.ChoiceEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.logic.Keys;
import com.example.notphone.ui.memory.SafeArea;
import com.example.notphone.ui.system.BaseActivity;

public class ChoiceEditorActivity extends BaseActivity {
    public static final String EXTRA_ID = "choice_id";
    private EditText title, description;
    private NotPhoneRepository repository;
    private long id, createdAt, postponedUntil;
    private int postponeCount;
    private boolean completed;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_choice_editor);
        SafeArea.apply(findViewById(R.id.choice_editor_root));
        repository = new NotPhoneRepository(this);
        title = findViewById(R.id.choice_title); description = findViewById(R.id.choice_description);
        id = getIntent().getLongExtra(EXTRA_ID, 0); createdAt = System.currentTimeMillis();
        if (id != 0) {
            ChoiceEntity item = repository.getChoice(id);
            if (item != null) { title.setText(item.title); description.setText(item.description); createdAt = item.createdAt; completed = item.completed; postponedUntil = item.postponedUntil; postponeCount = item.postponeCount; }
        } else if (state == null) {                       // prefilled by a suggestion (e.g. exam in MEMORY)
            String prefill = getIntent().getStringExtra(Keys.EXTRA_TASK_TITLE);
            if (prefill != null) title.setText(prefill);
        }
        View notToday = findViewById(R.id.choice_not_today), delete = findViewById(R.id.choice_delete);
        notToday.setVisibility(id == 0 || completed ? View.GONE : View.VISIBLE);
        delete.setVisibility(id == 0 ? View.GONE : View.VISIBLE);
        notToday.setOnClickListener(v -> { ChoiceEntity item = repository.getChoice(id); if (item != null) ChoicePostponer.postpone(this, repository, item); finish(); });
        delete.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("Delete this choice?").setNegativeButton("Cancel", null).setPositiveButton("Delete", (d, w) -> { repository.deleteChoice(id); finish(); }).show());
        findViewById(R.id.choice_save).setOnClickListener(v -> save()); findViewById(R.id.choice_cancel).setOnClickListener(v -> finish());
    }
    private void save() {
        String name = title.getText().toString().trim();
        if (name.isEmpty()) { title.setError("Enter a choice"); return; }
        ChoiceEntity item = new ChoiceEntity(name, description.getText().toString().trim(), createdAt, postponedUntil, completed);
        item.id = id; item.postponeCount = postponeCount;
        repository.saveChoice(item); Toast.makeText(this, "Choice saved", Toast.LENGTH_SHORT).show(); finish();
    }
}
