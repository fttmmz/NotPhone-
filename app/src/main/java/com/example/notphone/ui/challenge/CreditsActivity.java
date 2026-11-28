package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import com.example.notphone.ui.system.SetupActivity;
public class CreditsActivity extends BaseActivity {
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_credits);TimeInsets.apply(findViewById(R.id.challenge_root));findViewById(R.id.challenge_logout).setOnClickListener(v->{getSharedPreferences("notphone",MODE_PRIVATE).edit().putBoolean("setup_done",false).apply();Intent i=new Intent(this,SetupActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();});}
}
