package com.example.notphone.ui.system;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.notphone.R;
import com.example.notphone.logic.MoodManager;

import java.util.Locale;
import java.util.Random;

public class SetupActivity extends BaseActivity {

    // Index 0..3 = Cheerful, Grumpy, Sleepy, Chaotic (same order as MoodManager)
    private static final int[] MOOD_PANEL = {R.color.mood_cheerful, R.color.mood_grumpy,
            R.color.mood_sleepy, R.color.mood_chaotic};
    private static final int[] MOOD_ON = {R.color.mood_cheerful_on, R.color.mood_grumpy_on,
            R.color.mood_sleepy_on, R.color.mood_chaotic_on};
    private static final int[] MOOD_FACE = {R.drawable.face_cheerful, R.drawable.face_grumpy,
            R.drawable.face_sleepy, R.drawable.face_chaotic};
    private static final int[] MOOD_DOT_FACE = {R.drawable.face_dot_cheerful, R.drawable.face_dot_grumpy,
            R.drawable.face_dot_sleepy, R.drawable.face_dot_chaotic};

    private final Random random = new Random();
    private boolean nokia;
    private int theme;
    private int mood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("notphone", MODE_PRIVATE);

        if (prefs.getBoolean("setup_done", false)) {      // already set up: skip this screen
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_setup);

        nokia = prefs.getBoolean("interface_nokia", false);
        theme = Math.max(0, prefs.getInt("theme", Look.GREEN));
        mood = random.nextInt(4);                          // the phone picks its own mood

        EditText name = findViewById(R.id.setupName);
        Look.input(name);

        Look.panel(findViewById(R.id.thumbNokia), ContextCompat.getColor(this, R.color.lcd_green));
        Look.panel(findViewById(R.id.thumbAndroid), ContextCompat.getColor(this, R.color.mood_grumpy));
        findViewById(R.id.swatchGreen).setBackgroundColor(ContextCompat.getColor(this, R.color.lcd_green));
        findViewById(R.id.swatchPink).setBackgroundColor(ContextCompat.getColor(this, R.color.lcd_pink));
        findViewById(R.id.swatchBlue).setBackgroundColor(ContextCompat.getColor(this, R.color.lcd_blue));

        findViewById(R.id.optNokia).setOnClickListener(v -> { nokia = true; paint(); });
        findViewById(R.id.optAndroid).setOnClickListener(v -> { nokia = false; paint(); });
        findViewById(R.id.optGreen).setOnClickListener(v -> { theme = Look.GREEN; paint(); });
        findViewById(R.id.optPink).setOnClickListener(v -> { theme = Look.PINK; paint(); });
        findViewById(R.id.optBlue).setOnClickListener(v -> { theme = Look.BLUE; paint(); });

        findViewById(R.id.reroll).setOnClickListener(v -> {
            mood = (mood + 1 + random.nextInt(3)) % 4;     // always a different mood
            showMood();
        });

        TextView start = findViewById(R.id.start);
        Look.primary(start);
        start.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            if (n.isEmpty()) {
                name.setError(getString(R.string.system_error_no_name));
                Look.inputError(name, true);
                return;                                    // stop here, nothing saved
            }
            MoodManager.setMood(this, mood);
            prefs.edit()
                    .putString("username", n)
                    .putBoolean("interface_nokia", nokia)
                    .putInt("theme", theme)
                    .putBoolean("setup_done", true)
                    .apply();
            startActivity(new Intent(this, HomeActivity.class));
            finish();                                      // Back will not return to Setup
        });

        paint();
        showMood();
    }

    // Highlights the selected interface card and theme card
    private void paint() {
        int surface = Look.color(this, R.attr.np_surface);
        option(R.id.optNokia, surface, nokia, "Nokia interface");
        option(R.id.optAndroid, surface, !nokia, "Android interface");
        option(R.id.optGreen, surface, theme == Look.GREEN, "Green LCD theme");
        option(R.id.optPink, surface, theme == Look.PINK, "Hot Pink Glitch theme");
        option(R.id.optBlue, surface, theme == Look.BLUE, "Sleepy Blue theme");
    }

    private void option(int id, int fill, boolean on, String label) {
        View v = findViewById(id);
        Look.select(v, Look.Role.CARD, fill, on);
        v.setContentDescription(label + (on ? ", selected" : ""));
    }

    // Shows the mood banner: coloured panel, face and "Woke up grumpy."
    private void showMood() {
        int on = ContextCompat.getColor(this, MOOD_ON[mood]);
        Look.panel(findViewById(R.id.moodBanner), ContextCompat.getColor(this, MOOD_PANEL[mood]));

        ImageView face = findViewById(R.id.bannerFace);
        face.setImageResource(Look.shape(this) == Look.BLUE ? MOOD_DOT_FACE[mood] : MOOD_FACE[mood]);
        face.setImageTintList(ColorStateList.valueOf(on));

        String moodName = getResources().getStringArray(R.array.system_moods)[mood];
        TextView text = findViewById(R.id.bannerText);
        text.setText(getString(R.string.system_woke_up, moodName.toLowerCase(Locale.ROOT)));
        text.setTextColor(on);
        ((TextView) findViewById(R.id.bannerSub)).setTextColor(on);

        TextView reroll = findViewById(R.id.reroll);
        reroll.setBackground(Look.make(this, Look.Role.TAG, 0x00000000, on));
        reroll.setTextColor(on);
        reroll.setTypeface(Look.display(this));
    }
    @Override
    protected boolean autoSkin() { return false; }
}