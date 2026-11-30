package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import android.os.Handler;import android.os.Looper;import java.text.SimpleDateFormat;import java.util.Date;import java.util.Locale;
import com.example.notphone.logic.Keys;
public class ClockActivity extends BaseActivity {
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){((TextView)findViewById(R.id.challenge_clock_value)).setText(new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date()));handler.postDelayed(this,1000);}};
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_clock);TimeInsets.apply(findViewById(R.id.challenge_root));findViewById(R.id.challenge_clock_alarm).setOnClickListener(v->startActivityForResult(new Intent(this,AlarmChallengeActivity.class),Keys.REQ_ALARM));}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);handler.post(tick);}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==Keys.REQ_ALARM&&c==RESULT_OK)Toast.makeText(this,R.string.challenge_alarm_done,Toast.LENGTH_SHORT).show();}
}
