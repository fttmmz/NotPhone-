package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import android.os.Handler;import android.os.Looper;import java.util.Random;import com.example.notphone.logic.AchievementManager;
public class RouletteActivity extends BaseActivity {
 public static final String TASK_IDS="com.example.notphone.PENDING_TASK_IDS", TASK_TITLES="com.example.notphone.PENDING_TASK_TITLES", RESULT_ID="com.example.notphone.TASK_ID";
 private long[] ids;private String[] titles;private int selected=-1,steps;private boolean demo;private final Random random=new Random();private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable roll=new Runnable(){public void run(){selected=random.nextInt(titles.length);((TextView)findViewById(R.id.challenge_roulette_value)).setText(titles[selected]);if(--steps>0)handler.postDelayed(this,100);else{findViewById(R.id.challenge_spin).setEnabled(true);findViewById(R.id.challenge_roulette_accept).setEnabled(true);}}};
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_roulette);TimeInsets.apply(findViewById(R.id.challenge_root));ids=getIntent().getLongArrayExtra(TASK_IDS);titles=getIntent().getStringArrayExtra(TASK_TITLES);demo=ids==null&&titles==null;if(demo){ids=new long[]{-1,-2,-3};titles=getResources().getStringArray(R.array.challenge_demo_tasks);((TextView)findViewById(R.id.challenge_roulette_title)).setText(R.string.challenge_roulette_demo);}boolean valid=ids!=null&&titles!=null&&ids.length==titles.length&&ids.length>0;findViewById(R.id.challenge_spin).setEnabled(valid);findViewById(R.id.challenge_roulette_accept).setEnabled(false);if(!valid)((TextView)findViewById(R.id.challenge_roulette_value)).setText(R.string.challenge_roulette_empty);
 if(valid&&b!=null){selected=b.getInt("selected",-1);if(selected>=0&&selected<titles.length){((TextView)findViewById(R.id.challenge_roulette_value)).setText(titles[selected]);findViewById(R.id.challenge_roulette_accept).setEnabled(true);}}
 findViewById(R.id.challenge_spin).setOnClickListener(v->{v.setEnabled(false);findViewById(R.id.challenge_roulette_accept).setEnabled(false);steps=15;handler.post(roll);});
 findViewById(R.id.challenge_roulette_accept).setOnClickListener(v->{if(selected<0)return;if(!demo)AchievementManager.unlock(this,"roulette",getString(R.string.challenge_roulette_win));setResult(RESULT_OK,new Intent().putExtra(RESULT_ID,ids[selected]));finish();});}
 @Override protected void onPause(){handler.removeCallbacks(roll);findViewById(R.id.challenge_spin).setEnabled(ids!=null&&titles!=null&&ids.length==titles.length&&ids.length>0);if(selected>=0)findViewById(R.id.challenge_roulette_accept).setEnabled(true);super.onPause();}
 @Override protected void onSaveInstanceState(Bundle b){b.putInt("selected",selected);super.onSaveInstanceState(b);}
}
