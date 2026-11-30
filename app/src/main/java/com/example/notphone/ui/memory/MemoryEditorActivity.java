package com.example.notphone.ui.memory;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;
import androidx.appcompat.app.AlertDialog;
import com.example.notphone.R;
import com.example.notphone.data.MemoryEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.data.Reaction;
import com.example.notphone.logic.Keys;
import com.example.notphone.ui.choice.ChoiceEditorActivity;
import com.example.notphone.ui.system.BaseActivity;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class MemoryEditorActivity extends BaseActivity {
    public static final String EXTRA_ID = "memory_id", EXTRA_SHARED_TEXT = "shared_text";
    private EditText title, content;
    private Spinner reaction;
    private Button capsule;
    private ToggleButton floatToggle;
    private FrameLayout overlay;
    private NotPhoneRepository repository;
    private long id, createdAt, unlockAt, originalUnlockAt;
    private final List<ObjectAnimator> running = new ArrayList<>();
    private final Random random = new Random();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_memory_editor);
        SafeArea.apply(findViewById(R.id.memory_editor_root));
        repository = new NotPhoneRepository(this);
        title = findViewById(R.id.memory_title); content = findViewById(R.id.memory_content);
        reaction = findViewById(R.id.memory_reaction); capsule = findViewById(R.id.memory_capsule);
        floatToggle = findViewById(R.id.memory_float_toggle); overlay = findViewById(R.id.memory_float_overlay);
        reaction.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ReactionBank.all()));
        id = getIntent().getLongExtra(EXTRA_ID, 0); createdAt = System.currentTimeMillis();
        if (id != 0) {
            MemoryEntity item = repository.getMemory(id);
            if (item != null) {
                if (item.unlockAt > System.currentTimeMillis()) { // sealed: do not reveal the text
                    Toast.makeText(this, "Nice try. This time capsule is sealed until " + DateFormat.getDateTimeInstance().format(new Date(item.unlockAt)) + ".", Toast.LENGTH_LONG).show();
                    finish(); return;
                }
                title.setText(item.title); content.setText(item.content);
                createdAt = item.createdAt; unlockAt = item.unlockAt; originalUnlockAt = item.unlockAt;
                int pos = ReactionBank.all().indexOf(item.reaction); if (pos >= 0) reaction.setSelection(pos);
            }
        }
        String shared = getIntent().getStringExtra(EXTRA_SHARED_TEXT);
        if (id == 0 && shared != null && state == null) {
            content.setText(shared);
            Reaction r = ReactionBank.find(shared);          // the phone reacts to what was shared
            if (r != null) Toast.makeText(this, r.reply, Toast.LENGTH_LONG).show();
        }
        content.addTextChangedListener(new TextWatcher() {   // floating words: display only
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!floatToggle.isChecked() || s.length() == 0) return;
                char last = s.charAt(s.length() - 1);
                if (last == ' ' || last == '\n') launchWord(lastWord(s));
            }
        });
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

    // ---- floating words (ObjectAnimator), stopped in onPause
    private static String lastWord(CharSequence s) { String t = s.toString().trim(); int i = Math.max(t.lastIndexOf(' '), t.lastIndexOf('\n')); return t.substring(i + 1); }
    private void launchWord(String word) {
        if (word.isEmpty()) return;
        final TextView tv = new TextView(this); tv.setText(word); tv.setTextSize(22);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
        lp.leftMargin = random.nextInt(Math.max(1, overlay.getWidth() / 2)) + 16; lp.bottomMargin = 48;
        overlay.addView(tv, lp);
        float dist = Math.max(overlay.getHeight() * 0.6f, 300f);
        final ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(tv, PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, -dist), PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0f));
        a.setDuration(2500);
        running.add(a);
        a.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) { overlay.removeView(tv); running.remove(a); }
        });
        a.start();
    }
    @Override protected void onPause() {
        for (ObjectAnimator a : new ArrayList<>(running)) a.cancel();
        running.clear();
        super.onPause();
    }

    // ---- time capsule: pick date, then time
    private void chooseCapsuleDate() {
        Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_MONTH, 1);
        new DatePickerDialog(this, (picker, year, month, day) -> chooseCapsuleTime(year, month, day), c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void chooseCapsuleTime(final int year, final int month, final int day) {
        new TimePickerDialog(this, (picker, hour, minute) -> {
            Calendar s = Calendar.getInstance(); s.set(year, month, day, hour, minute, 0); s.set(Calendar.MILLISECOND, 0);
            unlockAt = s.getTimeInMillis(); refreshCapsule();
        }, 12, 0, true).show();
    }
    private void refreshCapsule() { capsule.setText(unlockAt == 0 ? "Set Time Capsule date" : "Unlocks: " + DateFormat.getDateTimeInstance().format(new Date(unlockAt))); }

    // ---- save + reaction + suggestion
    private void save() {
        final String name = title.getText().toString().trim(), text = content.getText().toString().trim();
        if (name.isEmpty()) { title.setError("Enter a title"); return; }
        if (text.isEmpty()) { content.setError("Enter a memory"); return; }
        // only reject a NEW date in the past; an already-opened capsule can still be edited
        if (unlockAt > 0 && unlockAt != originalUnlockAt && unlockAt <= System.currentTimeMillis()) { Toast.makeText(this, "Choose a future date for the Time Capsule", Toast.LENGTH_LONG).show(); return; }
        MemoryEntity item = new MemoryEntity(name, text, createdAt, unlockAt, ReactionBank.get(reaction.getSelectedItemPosition())); item.id = id;
        repository.saveMemory(item);
        Reaction r = ReactionBank.find(name + " " + text);
        if (r == null) { Toast.makeText(this, "Memory saved", Toast.LENGTH_SHORT).show(); finish(); return; }
        final boolean birthday = "birthday".equals(r.suggestion), exam = "exam".equals(r.suggestion);
        if (!birthday && !exam) { Toast.makeText(this, r.reply, Toast.LENGTH_LONG).show(); finish(); return; }
        new AlertDialog.Builder(this).setTitle("Memory saved")
                .setMessage(r.reply + "\n\n" + (birthday ? "Add it to your calendar?" : "Add a task for it?"))
                .setNegativeButton("No thanks", null)
                .setPositiveButton("Yes", (d, w) -> openSuggestion(birthday, name))
                .setOnDismissListener(d -> finish()).show();
    }
    private void openSuggestion(boolean birthday, String name) {
        Intent i = new Intent();
        try {
            if (birthday) { i.setClassName(this, "com.example.notphone.ui.time.EventEditorActivity"); i.putExtra(Keys.EXTRA_PREFILL_TEXT, name); }
            else { i.setClass(this, ChoiceEditorActivity.class); i.putExtra(Keys.EXTRA_TASK_TITLE, "Study: " + name); }
            startActivity(i);
        } catch (ActivityNotFoundException e) { Toast.makeText(this, "That screen is not available yet", Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onSaveInstanceState(Bundle out) { out.putLong("unlockAt", unlockAt); super.onSaveInstanceState(out); }
}
