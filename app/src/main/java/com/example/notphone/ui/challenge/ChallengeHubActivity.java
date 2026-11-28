package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import com.example.notphone.logic.Keys;
public class ChallengeHubActivity extends BaseActivity {
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_hub);TimeInsets.apply(findViewById(R.id.challenge_root));
 findViewById(R.id.challenge_hub_clock).setOnClickListener(v->startActivityForResult(new Intent(this,ClockActivity.class),Keys.REQ_ALARM));
 findViewById(R.id.challenge_hub_roulette).setOnClickListener(v->startActivityForResult(new Intent(this,RouletteActivity.class),Keys.REQ_ROULETTE));
 findViewById(R.id.challenge_hub_proof).setOnClickListener(v->startActivityForResult(new Intent(this,ProofActivity.class),Keys.REQ_PROOF));
 findViewById(R.id.challenge_hub_guilt).setOnClickListener(v->new GuiltDialogFragment().show(getSupportFragmentManager(),"guilt"));
 findViewById(R.id.challenge_hub_achievements).setOnClickListener(v->startActivity(new Intent(this,AchievementsActivity.class)));
 findViewById(R.id.challenge_hub_credits).setOnClickListener(v->startActivity(new Intent(this,CreditsActivity.class)));}
}
