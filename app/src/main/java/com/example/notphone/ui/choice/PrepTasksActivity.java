package com.example.notphone.ui.choice;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import com.example.notphone.data.ChoiceEntity;
import com.example.notphone.data.NotPhoneRepository;

/**
 * Started FOR A RESULT by TIME (request code Keys.REQ_PREP_TASKS) when a new event is created.
 * Creates preparation tasks in CHOICE and returns how many with setResult.
 * Extras in:  EXTRA_EVENT_TITLE (String).   Result out:  EXTRA_COUNT (int).
 */
public class PrepTasksActivity extends Activity {
    public static final String EXTRA_EVENT_TITLE = "com.example.notphone.EVENT_TITLE";
    public static final String EXTRA_COUNT = "com.example.notphone.PREP_COUNT";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String event = getIntent().getStringExtra(EXTRA_EVENT_TITLE);
        if (event == null || event.trim().isEmpty()) event = "your event";
        String[] steps = {"Prepare for ", "Decide what to wear for ", "Set a reminder for "};
        NotPhoneRepository repository = new NotPhoneRepository(this);
        long now = System.currentTimeMillis();
        for (String step : steps) repository.saveChoice(new ChoiceEntity(step + event, "Preparation task", now, 0, false));
        setResult(RESULT_OK, new Intent().putExtra(EXTRA_COUNT, steps.length));
        finish();
    }
}
