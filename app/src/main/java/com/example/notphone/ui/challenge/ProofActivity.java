package com.example.notphone.ui.challenge;
import android.os.Bundle;
import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.widget.*;
import com.example.notphone.R;
import com.example.notphone.ui.system.BaseActivity;
import com.example.notphone.ui.time.TimeInsets;
import android.graphics.Bitmap;import android.graphics.BitmapFactory;import android.provider.MediaStore;import android.content.ActivityNotFoundException;import android.view.View;import java.io.File;import java.io.FileOutputStream;import java.io.IOException;import com.example.notphone.logic.ChaosSettings;import com.example.notphone.logic.AchievementManager;
public class ProofActivity extends BaseActivity {

    private final ActivityResultLauncher<Intent> cameraLauncher =
        registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> handleCameraResult(result.getResultCode(), result.getData()));

 public static final String RESULT_FILE="com.example.notphone.PROOF_FILE";private String fileName;
 @Override protected void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_challenge_proof);TimeInsets.apply(findViewById(R.id.challenge_root));if(b!=null)fileName=b.getString("file");preview();findViewById(R.id.challenge_proof_skip).setVisibility(ChaosSettings.isOn(this)?View.GONE:View.VISIBLE);findViewById(R.id.challenge_take_photo).setOnClickListener(v->{try{cameraLauncher.launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE));}catch(ActivityNotFoundException|SecurityException e){Toast.makeText(this,R.string.challenge_no_camera,Toast.LENGTH_SHORT).show();}});
 findViewById(R.id.challenge_proof_accept).setOnClickListener(v->{if(fileName==null)return;AchievementManager.unlock(this,"photo",getString(R.string.challenge_photo_win));setResult(RESULT_OK,new Intent().putExtra(RESULT_FILE,fileName));finish();});findViewById(R.id.challenge_proof_skip).setOnClickListener(v->{setResult(RESULT_OK,new Intent().putExtra("com.example.notphone.PROOF_SKIPPED",true));finish();});}
 private void preview(){findViewById(R.id.challenge_proof_accept).setEnabled(fileName!=null);if(fileName!=null)((ImageView)findViewById(R.id.challenge_photo)).setImageBitmap(BitmapFactory.decodeFile(new File(getFilesDir(),fileName).getAbsolutePath()));}
 private void handleCameraResult(int c,Intent d){if(c!=RESULT_OK||d==null||d.getExtras()==null)return;Object value=d.getExtras().get("data");if(!(value instanceof Bitmap))return;String name="proof_"+System.currentTimeMillis()+".jpg";try(FileOutputStream out=openFileOutput(name,MODE_PRIVATE)){if(!((Bitmap)value).compress(Bitmap.CompressFormat.JPEG,90,out))throw new IOException();fileName=name;preview();}catch(IOException e){Toast.makeText(this,R.string.challenge_photo_error,Toast.LENGTH_SHORT).show();}}
 @Override protected void onSaveInstanceState(Bundle b){b.putString("file",fileName);super.onSaveInstanceState(b);}
}
