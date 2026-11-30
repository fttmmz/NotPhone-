package com.example.notphone.ui.system;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.notphone.R;
import com.example.notphone.logic.ChaosSettings;
import com.example.notphone.logic.GlitchManager;
import com.example.notphone.logic.MoodManager;
import com.example.notphone.logic.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import com.example.notphone.data.TimeEntity;
import com.example.notphone.data.NotPhoneRepository;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class HomeActivity extends BaseActivity {
    private TextView tvMood;
    private TextView tvGreeting;
    private final Random random = new Random();
    private int lastDodged = -1;   // which icon dodged last time (-1 = none)
    private final List<AppEntry> apps = new ArrayList<>();
    private boolean nokiaMode;
    private IconAdapter adapter;
    private static final String LABEL_PREFIX = "label_";
    private int secretTaps = 0;
    private long lastTapTime = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Setup saved the user's interface choice; pick the matching layout
        nokiaMode = getSharedPreferences("notphone", MODE_PRIVATE).getBoolean("interface_nokia", false);
        if (nokiaMode) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        setContentView(nokiaMode ? R.layout.activity_home_nokia : R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        String name = getSharedPreferences("notphone", MODE_PRIVATE).getString("username", "friend");
        tvGreeting = findViewById(R.id.tvGreeting);
        tvMood = findViewById(R.id.tvMood);
        View chaosRow = findViewById(R.id.chaosRow);
        if (chaosRow != null) chaosRow.setOnClickListener(v -> showChaosDialog());   // null in the Nokia layout for now
        NotificationHelper.requestPermissionIfNeeded(this);


        // TEMPORARY: long-press the mood text to cycle moods
        tvMood.setOnLongClickListener(v -> {
            MoodManager.setMood(this, (MoodManager.getMood(this) + 1) % 4);
            applyMood();
            return true;   // true = "I used up this long-press"
        });
        // Secret: tap the greeting 7 times quickly to open the hidden screen
        tvGreeting.setOnClickListener(v -> {
            long now = SystemClock.elapsedRealtime();
            if (now - lastTapTime > 1500) secretTaps = 0;   // too slow, start counting again
            lastTapTime = now;
            secretTaps++;
            if (secretTaps == 4) {
                Toast.makeText(this, R.string.system_poke, Toast.LENGTH_SHORT).show();   // a hint
            }
            if (secretTaps >= 7) {
                secretTaps = 0;
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("notphone://hidden"));
                try {
                    GlitchManager.startActivity(this, intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, R.string.system_hidden_missing, Toast.LENGTH_SHORT).show();
                }            }
        });

        buildAppList();
        loadSavedLabels();
        if (nokiaMode) setUpKeypad(); else setUpGrid();
        applyMood();
    }

    private void buildAppList() {
        apps.add(new AppEntry(getString(R.string.system_app_memory), Look.res(this, R.attr.np_iconNotes),
                com.example.notphone.ui.memory.NotesActivity.class));
        apps.add(new AppEntry(getString(R.string.system_app_choice), Look.res(this, R.attr.np_iconTasks),
                com.example.notphone.ui.choice.TaskListActivity.class));
        apps.add(new AppEntry(getString(R.string.system_app_time), Look.res(this, R.attr.np_iconClock),
                com.example.notphone.ui.time.CalendarActivity.class));
    }

    private void setUpGrid() {
        GridView grid = findViewById(R.id.gvApps);
        adapter = new IconAdapter(this, apps);
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((parent, view, position, id) -> {
            if (position != lastDodged && shouldDodge()) {
                lastDodged = position;                       // this icon dodged, so next tap works
                dodge(view);                                 // "view" is the tapped icon
                Toast.makeText(this, R.string.system_dodge_hint, Toast.LENGTH_SHORT).show();
            } else {
                lastDodged = -1;
                openApp(position);
            }
        });
        grid.setOnItemLongClickListener((parent, view, position, id) -> {
            showRenameDialog(position);
            return true;   // true = "handled", so the normal tap doesn't also fire
        });
    }

    private void setUpKeypad() {
        Nokia.style(this);                                   // housing, LCD and soft key looks
        updateNokiaSoftKeys();

        findViewById(R.id.softLeft).setOnClickListener(v -> showNokiaMenu());
        findViewById(R.id.softRight).setOnClickListener(v -> showChaosDialog());
        findViewById(R.id.navUp).setOnClickListener(v -> openApp(1));     // shortcut: Choice
        findViewById(R.id.navDown).setOnClickListener(v -> openApp(0));   // shortcut: Memory

        String[][] keys = {{"1", ""}, {"2", "ABC"}, {"3", "DEF"}, {"4", "GHI"}, {"5", "JKL"}, {"6", "MNO"},
                {"7", "PQRS"}, {"8", "TUV"}, {"9", "WXYZ"}, {"*", ""}, {"0", "+"}, {"#", ""}};
        TableLayout pad = findViewById(R.id.keypad);
        TableRow row = null;
        for (int i = 0; i < keys.length; i++) {
            if (i % 3 == 0) {                                // start a new row every 3 keys
                row = new TableRow(this);
                pad.addView(row);
            }
            String digit = keys[i][0];
            String letters = keys[i][1];

            TextView key = new TextView(this);
            TableRow.LayoutParams lp = new TableRow.LayoutParams(0, (int) Look.dp(this, 56), 1f);
            lp.setMargins((int) Look.dp(this, 6), (int) Look.dp(this, 4),
                    (int) Look.dp(this, 6), (int) Look.dp(this, 4));
            key.setLayoutParams(lp);
            key.setGravity(Gravity.CENTER);
            key.setTypeface(Look.display(this));
            key.setTextSize(26);
            key.setClickable(true);
            key.setFocusable(true);
            key.setContentDescription(digit);
            Look.key(key);                                   // themed key shape and colour

            SpannableString label = new SpannableString(letters.isEmpty() ? digit : digit + " " + letters);
            if (!letters.isEmpty()) {                        // make the letters small
                label.setSpan(new AbsoluteSizeSpan(14, true), digit.length() + 1, label.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            key.setText(label);

            key.setOnClickListener(v -> {
                if (Character.isDigit(digit.charAt(0))) {
                    pressKey(Integer.parseInt(digit));       // 1..3 open apps, others show the Toast
                } else {
                    Toast.makeText(this, R.string.system_key_symbol, Toast.LENGTH_SHORT).show();
                }
            });
            row.addView(key);
        }
    }

    private void showNokiaMenu() {
        String[] items = new String[apps.size()];
        for (int i = 0; i < items.length; i++) items[i] = (i + 1) + "  " + apps.get(i).label;
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu)
                .setItems(items, (dialog, which) -> openApp(which))
                .show();
    }

    private void updateNokiaSoftKeys() {
        int level = ChaosSettings.getLevel(this);
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < 4; i++) dots.append(i < level * 2 ? "●" : "○");
        Nokia.softKeys(this, getString(R.string.menu), getString(R.string.chaos) + " " + dots);
    }

    private void pressKey(int number) {
        if (number >= 1 && number <= apps.size()) {
            openApp(number - 1);                        // key 1 = first app, key 2 = second...
        } else {
            Toast.makeText(this, getString(R.string.system_key_empty, number), Toast.LENGTH_SHORT).show();
        }
    }

    // Typing a digit on a real or emulator keyboard works like pressing the on-screen key
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (nokiaMode && keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9) {
            pressKey(keyCode - KeyEvent.KEYCODE_0);
            return true;                                // true = "I handled this key"
        }
        return super.onKeyDown(keyCode, event);         // everything else, like Back, behaves normally
    }

    private void openApp(int index) {
        AppEntry app = apps.get(index);
        if (app.target == null) {
            Toast.makeText(this, R.string.system_coming_soon, Toast.LENGTH_SHORT).show();
        }  else {
            GlitchManager.startActivity(this, new Intent(this, app.target));
    }
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvMood.setText(getString(R.string.system_mood_label, MoodManager.getName(this)));
        applyMood();
        refreshWeeklyEvents();
        scheduleNag();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);   // turns the XML into real menu items
        return true;                                          // true = "yes, show the menu"
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_chaos) {
            showChaosDialog();
            return true;                                      // true = "I handled this tap"
        }
        return super.onOptionsItemSelected(item);
    }

    private void showChaosDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_chaos, null);
        SeekBar seek = view.findViewById(R.id.seekChaos);
        TextView label = view.findViewById(R.id.tvChaosLabel);
        String[] names = getResources().getStringArray(R.array.system_chaos_levels);

        seek.setProgress(ChaosSettings.getLevel(this));       // start at the saved level
        label.setText(names[seek.getProgress()]);

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                label.setText(names[progress]);               // label follows the slider live
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        new AlertDialog.Builder(this)
                .setTitle(R.string.system_chaos_title)
                .setView(view)
                .setPositiveButton(R.string.system_save, (dialog, which) -> {
                    ChaosSettings.setLevel(this, seek.getProgress());
                    scheduleNag();
                    Toast.makeText(this,
                            getString(R.string.system_chaos_saved, names[seek.getProgress()]),
                            Toast.LENGTH_SHORT).show();

                })
                .setNegativeButton(R.string.system_cancel, null)
                .show();
    }
    // One colour per mood: Cheerful, Grumpy, Sleepy, Chaotic
    private static final int[] MOOD_PANEL = {R.color.mood_cheerful, R.color.mood_grumpy,
            R.color.mood_sleepy, R.color.mood_chaotic};
    private static final int[] MOOD_ON = {R.color.mood_cheerful_on, R.color.mood_grumpy_on,
            R.color.mood_sleepy_on, R.color.mood_chaotic_on};
    private static final int[] MOOD_FACE = {R.drawable.face_cheerful, R.drawable.face_grumpy,
            R.drawable.face_sleepy, R.drawable.face_chaotic};
    private static final int[] MOOD_DOT_FACE = {R.drawable.face_dot_cheerful, R.drawable.face_dot_grumpy,
            R.drawable.face_dot_sleepy, R.drawable.face_dot_chaotic};

    private void applyMood() {
        int mood = MoodManager.getMood(this);
        String name = getSharedPreferences("notphone", MODE_PRIVATE).getString("username", "");
        String[] greetings = getResources().getStringArray(R.array.system_mood_greetings);

        tvGreeting.setText(String.format(greetings[mood], name));
        tvMood.setText(getString(R.string.system_mood_label, MoodManager.getName(this)));


        if (nokiaMode) {
            ((TextView) findViewById(R.id.lcdDate)).setText(Look.t(this,
                    new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(new Date())));
            ((TextView) findViewById(R.id.lcdClock)).setTypeface(Look.display(this));
            ImageView lcdFace = findViewById(R.id.lcdFace);
            lcdFace.setImageResource(Look.shape(this) == Look.BLUE ? MOOD_DOT_FACE[mood] : MOOD_FACE[mood]);
            lcdFace.setImageTintList(ColorStateList.valueOf(Look.color(this, R.attr.np_lcdInk)));
            return;
        }
        View panel = findViewById(R.id.moodPanel);

        int fill = ContextCompat.getColor(this, MOOD_PANEL[mood]);
        int ink = ContextCompat.getColor(this, MOOD_ON[mood]);
        int chaos = ChaosSettings.getLevel(this);
        if (chaos == ChaosSettings.UNHINGED
                || (chaos == ChaosSettings.MILD && random.nextInt(100) < 30)) {
            fill = Color.HSVToColor(new float[]{random.nextInt(360), 0.25f, 1f});   // random pastel
            ink = 0xFF1A1A1A;                            // dark text stays readable on any pastel
        }
        Look.panel(panel, fill);

        TextView date = findViewById(R.id.moodDate);
        date.setText(new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(new Date()));
        tvMood.setTextColor(ink);
        tvGreeting.setTextColor(ink);
        date.setTextColor(ink);

        ImageView face = findViewById(R.id.moodFace);
        face.setImageResource(Look.shape(this) == Look.BLUE ? MOOD_DOT_FACE[mood] : MOOD_FACE[mood]);
        face.setImageTintList(ColorStateList.valueOf(ink));
    }
    private void refreshChaos() {
        if (nokiaMode) {
            updateNokiaSoftKeys();
            return;
        }
        TextView label = findViewById(R.id.chaosLabel);
        TextView pips = findViewById(R.id.chaosPips);

        int level = ChaosSettings.getLevel(this);        // 0 = Off, 1 = Mild, 2 = Unhinged
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < 4; i++) dots.append(i < level * 2 ? "●" : "○");
        pips.setText(dots);
        label.setText(getResources().getStringArray(R.array.system_chaos_levels)[level]);
    }
    private boolean shouldDodge() {
        int chaos = ChaosSettings.getLevel(this);
        int chance = 0;
        if (chaos == ChaosSettings.MILD) chance = 25;
        if (chaos == ChaosSettings.UNHINGED) chance = 60;
        return random.nextInt(100) < chance;
    }

    private void dodge(View icon) {
        ObjectAnimator animator;
        if (random.nextBoolean()) {
            // slide sideways (left or right, 250 pixels)
            float dx = random.nextBoolean() ? 250f : -250f;
            animator = ObjectAnimator.ofFloat(icon, "translationX", 0f, dx);
        } else {
            // blink out
            animator = ObjectAnimator.ofFloat(icon, "alpha", 1f, 0f);
        }
        animator.setDuration(250);
        animator.setRepeatCount(1);                      // play once more...
        animator.setRepeatMode(ValueAnimator.REVERSE);   // ...backwards, so it returns
        animator.start();
    }
    private void loadSavedLabels() {
        SharedPreferences prefs = getSharedPreferences("notphone", MODE_PRIVATE);
        for (int i = 0; i < apps.size(); i++) {
            apps.get(i).label = prefs.getString(LABEL_PREFIX + i, apps.get(i).label);
        }
    }
    private String defaultLabel(int position) {
        int[] res = {R.string.system_app_memory, R.string.system_app_choice, R.string.system_app_time};
        return getString(res[position]);
    }

    private void showRenameDialog(int position) {
        View view = getLayoutInflater().inflate(R.layout.dialog_rename, null);
        EditText input = view.findViewById(R.id.etRename);
        input.setText(apps.get(position).label);
        input.setSelectAllOnFocus(true);

        new AlertDialog.Builder(this)
                .setTitle(R.string.system_rename_title)
                .setView(view)
                .setPositiveButton(R.string.system_save, (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    SharedPreferences prefs = getSharedPreferences("notphone", MODE_PRIVATE);
                    if (text.isEmpty()) {
                        prefs.edit().remove(LABEL_PREFIX + position).apply();
                        apps.get(position).label = defaultLabel(position);
                        Toast.makeText(this, R.string.system_restored, Toast.LENGTH_SHORT).show();
                    } else {
                        prefs.edit().putString(LABEL_PREFIX + position, text).apply();
                        apps.get(position).label = text;
                        Toast.makeText(this, R.string.system_renamed, Toast.LENGTH_SHORT).show();
                    }
                    adapter.notifyDataSetChanged();   // tells the grid "redraw yourself"
                })
                .setNegativeButton(R.string.system_cancel, null)
                .show();
    }
    private final Runnable nagRunnable = new Runnable() {
        @Override
        public void run() {
            sendNag();
            scheduleNag();          // schedule the next one, so it repeats
        }
    };

    private void scheduleNag() {
        handler.removeCallbacks(nagRunnable);   // never have two timers at once
        int chaos = ChaosSettings.getLevel(this);
        if (chaos == ChaosSettings.OFF) return;
        long delay = (chaos == ChaosSettings.UNHINGED) ? 10000 : 30000;   // milliseconds
        handler.postDelayed(nagRunnable, delay);
    }

    private void sendNag() {
        String[] titles = getResources().getStringArray(R.array.system_nag_titles);
        String[] texts = getResources().getStringArray(R.array.system_nag_texts);
        int i = random.nextInt(titles.length);
        NotificationHelper.show(this, titles[i], texts[i]);
    }
    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(nagRunnable);   // stop the timer when Home is not visible
    }

    private void refreshWeeklyEvents() {
        TextView value = findViewById(R.id.tickerValue);
        TextView next = findViewById(R.id.tickerNext);

        if (value == null || next == null) return;

        long now = System.currentTimeMillis();

        Calendar end = Calendar.getInstance();
        end.set(Calendar.HOUR_OF_DAY, 0);
        end.set(Calendar.MINUTE, 0);
        end.set(Calendar.SECOND, 0);
        end.set(Calendar.MILLISECOND, 0);

        int days = (Calendar.MONDAY -
            end.get(Calendar.DAY_OF_WEEK) + 7) % 7;
        end.add(Calendar.DAY_OF_MONTH, days == 0 ? 7 : days);

        List<TimeEntity> events =
            new NotPhoneRepository(this).getTimeEvents();

        int count = 0;
        TimeEntity upcoming = null;

        for (TimeEntity event : events) {
            if (event.endMs > now
                    && event.startMs < end.getTimeInMillis()) {
                count++;
                if (upcoming == null ||
                        event.startMs < upcoming.startMs) {
                    upcoming = event;
                }
            }
        }

        if (count == 0) {
            value.setText(R.string.system_ticker_value);
            next.setText(R.string.system_ticker_next);
        } else {
            value.setText(count + (count == 1
                ? " event planned." : " events planned."));
            next.setText("Next: " + upcoming.title);
        }
    }
    @Override
    protected boolean autoSkin() { return false; }

}
