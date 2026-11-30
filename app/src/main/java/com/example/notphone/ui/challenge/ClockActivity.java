package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import android.os.Handler;import android.os.Looper;import java.text.SimpleDateFormat;import java.util.Date;import java.util.Locale;
public class ClockActivity extends BaseActivity {

    private final ActivityResultLauncher<Intent> alarmLauncher =
        registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Toast.makeText(this, R.string.challenge_alarm_done,
                        Toast.LENGTH_SHORT).show();
                }
            });

 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){((TextView)findViewById(R.id.challenge_clock_value)).setText(new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date()));handler.postDelayed(this,1000);}};
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_clock);TimeInsets.apply(findViewById(R.id.challenge_root));findViewById(R.id.challenge_clock_alarm).setOnClickListener(v->alarmLauncher.launch(new Intent(this,AlarmChallengeActivity.class)));}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);handler.post(tick);}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}

}
