package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import android.app.SearchManager;import android.hardware.*;import android.net.ConnectivityManager;import android.net.NetworkCapabilities;import android.os.SystemClock;import android.content.Context;import android.content.ActivityNotFoundException;import android.view.View;import com.example.notphone.logic.ChaosSettings;import com.example.notphone.logic.AchievementManager;
public class AlarmChallengeActivity extends BaseActivity implements SensorEventListener {
 private SensorManager sensors;private Sensor accelerometer;private int shakes;private long lastShake;private boolean high;
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_alarm);TimeInsets.apply(findViewById(R.id.challenge_root));shakes=b==null?0:b.getInt("shakes");sensors=(SensorManager)getSystemService(SENSOR_SERVICE);accelerometer=sensors==null?null:sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);update();
 if(accelerometer==null)((TextView)findViewById(R.id.challenge_alarm_hint)).setText(R.string.challenge_no_sensor);
 findViewById(R.id.challenge_answer_submit).setOnClickListener(v->{EditText e=findViewById(R.id.challenge_answer);if(e.getText().toString().trim().matches("(?i)(a )?(clock|watch)"))win();else e.setError(getString(R.string.challenge_wrong));});
 findViewById(R.id.challenge_riddle_search).setOnClickListener(v->search());
 View snooze=findViewById(R.id.challenge_snooze);snooze.setOnClickListener(v->{if(!ChaosSettings.isOn(this)){Toast.makeText(this,R.string.challenge_snoozed,Toast.LENGTH_SHORT).show();setResult(RESULT_CANCELED);finish();}else{float distance=32*getResources().getDisplayMetrics().density;v.animate().translationY(v.getTranslationY()==0?distance:0).setDuration(250).start();}});
 }
 private void update(){((TextView)findViewById(R.id.challenge_alarm_progress)).setText(getString(R.string.challenge_shake_count,shakes));}
 private void win(){AchievementManager.unlock(this,"alarm",getString(R.string.challenge_alarm_win));setResult(RESULT_OK);finish();}
 private void search(){ConnectivityManager cm=(ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);NetworkCapabilities caps=cm==null?null:cm.getNetworkCapabilities(cm.getActiveNetwork());if(caps==null||!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)){Toast.makeText(this,R.string.challenge_offline,Toast.LENGTH_SHORT).show();return;}try{Intent i=new Intent(Intent.ACTION_WEB_SEARCH);i.putExtra(SearchManager.QUERY,getString(R.string.challenge_riddle));startActivity(i);}catch(ActivityNotFoundException e){Toast.makeText(this,R.string.challenge_offline,Toast.LENGTH_SHORT).show();}}
 @Override public void onSensorChanged(SensorEvent e){float[] v=e.values;double magnitude=Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2]);long now=SystemClock.elapsedRealtime();if(magnitude>20&&!high&&now-lastShake>450){lastShake=now;shakes++;update();if(shakes>=3)win();}high=magnitude>20;}
 @Override public void onAccuracyChanged(Sensor s,int a){}
 @Override protected void onResume(){super.onResume();if(accelerometer!=null)sensors.registerListener(this,accelerometer,SensorManager.SENSOR_DELAY_UI);}
 @Override protected void onPause(){if(sensors!=null)sensors.unregisterListener(this);super.onPause();}
 @Override protected void onSaveInstanceState(Bundle b){b.putInt("shakes",shakes);super.onSaveInstanceState(b);}
}
