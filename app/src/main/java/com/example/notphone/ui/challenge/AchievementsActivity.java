package com.example.notphone.ui.challenge;
import android.app.ListActivity;import android.os.Bundle;import android.widget.*;import android.view.View;import com.example.notphone.R;import com.example.notphone.logic.AchievementManager;import com.example.notphone.ui.time.TimeInsets;
public class AchievementsActivity extends ListActivity {
 @Override protected void onCreate(Bundle b) {
  setTheme(com.example.notphone.ui.system.Look.themeRes(this));   // same theme as the other screens
  super.onCreate(b);
  setContentView(R.layout.activity_challenge_achievements);
  TimeInsets.apply(findViewById(R.id.challenge_root));
 }

 public void goBack(View v) {
  com.example.notphone.logic.GlitchManager.chaoticBack(
      this, v, () -> finish());
 } // the top bar's back arrow
 @Override protected void onResume(){
  super.onResume();
  setListAdapter(new ArrayAdapter<String>(this,R.layout.challenge_achievement_row,AchievementManager.getAll(this)));
 }
 @Override protected void onListItemClick(ListView l,View v,int position,long id){
  Toast.makeText(this,getString(R.string.challenge_achievement_detail,l.getItemAtPosition(position)),Toast.LENGTH_SHORT).show();
 }
}
