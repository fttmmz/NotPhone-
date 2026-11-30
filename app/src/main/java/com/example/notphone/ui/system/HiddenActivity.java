package com.example.notphone.ui.system;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.notphone.R;
import com.example.notphone.logic.ChaosSettings;
import com.example.notphone.logic.GlitchManager;
import com.example.notphone.logic.MoodManager;

import java.util.ArrayList;
import java.util.List;

public class HiddenActivity extends BaseActivity {

    // PLACEHOLDERS until B's Repository exists. Later: ask B for real counts.
    private static final int PLACEHOLDER_NOTES = 12;
    private static final int PLACEHOLDER_POSTPONED = 5;

    private final List<View> rowViews = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hidden);

        Look.housing(findViewById(R.id.housing));                          // the phone body
        Look.panel(findViewById(R.id.lcd), Look.color(this, R.attr.np_lcd)); // the LCD screen
        TextView title = findViewById(R.id.secretTitle);
        title.setText(Look.t(this, getString(R.string.secret_title)));

        String name = getSharedPreferences("notphone", MODE_PRIVATE).getString("username", "");
        int mood = MoodManager.getMood(this);
        String[] chaosNames = getResources().getStringArray(R.array.system_chaos_levels);
        String[] verdicts = getResources().getStringArray(R.array.system_personalities);

        LinearLayout rows = findViewById(R.id.secretRows);
        addRow(rows, getString(R.string.system_secret_subject), name, false);
        addRow(rows, getString(R.string.system_secret_mood), MoodManager.getName(this), false);
        addRow(rows, getString(R.string.system_secret_chaos), chaosNames[ChaosSettings.getLevel(this)], false);
        addRow(rows, getString(R.string.system_secret_notes), String.valueOf(PLACEHOLDER_NOTES), false);
        addRow(rows, getString(R.string.system_secret_postponed), String.valueOf(PLACEHOLDER_POSTPONED), false);
        addRow(rows, getString(R.string.system_secret_verdict), verdicts[mood], true);   // highlighted row

        // The two labels at the bottom of the LCD act as buttons
        Nokia.softKeys(this, getString(R.string.back), getString(R.string.system_secret_forget));
        View left = findViewById(R.id.softLabelLeft);
        View right = findViewById(R.id.softLabelRight);
        left.setOnClickListener(v -> finish());
        right.setOnClickListener(v -> {
            Toast.makeText(this, R.string.system_secret_forgot, Toast.LENGTH_SHORT).show();
            finish();
        });
        left.setMinimumHeight((int) Look.dp(this, 48));     // big enough to tap
        right.setMinimumHeight((int) Look.dp(this, 48));

        glitchAll();
        title.setOnClickListener(v -> glitchAll());          // tap the title to glitch again
        Log.d(TAG, "Opened via: " + getIntent().getData());  // shows the deep link, if used
    }

    // One row of the LCD: key on the left, value on the right, a rule above it
    private void addRow(LinearLayout parent, String key, String value, boolean inverted) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = (int) Look.dp(this, 14);
        row.setPadding(pad, (int) Look.dp(this, 10), pad, (int) Look.dp(this, 10));

        TextView k = new TextView(this);
        TextView v = new TextView(this);
        k.setText(key);
        v.setText(value);
        v.setGravity(Gravity.END);
        for (TextView t : new TextView[]{k, v}) {
            t.setTypeface(Look.display(this));
            t.setTextSize(17);
        }
        k.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        v.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f));
        row.addView(k);
        row.addView(v);

        View rule = new View(this);
        rule.setBackgroundColor(Look.color(this, R.attr.np_lcdInk));
        parent.addView(rule, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) Look.dp(this, 2)));
        parent.addView(row);

        Nokia.row(row, new TextView[]{k, v}, inverted);      // inverted = dark row, light text
        rowViews.add(row);
    }

    private void glitchAll() {
        for (View row : rowViews) GlitchManager.glitch(row);
    }
    @Override
    protected boolean autoSkin() { return false; }
}