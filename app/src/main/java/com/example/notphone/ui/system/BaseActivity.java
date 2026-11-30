package com.example.notphone.ui.system;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.notphone.R;

public abstract class BaseActivity extends AppCompatActivity {
    protected final String TAG = getClass().getSimpleName();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Look.themeRes(this));   // must come BEFORE super.onCreate
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
    }
    @Override protected void onStart()   { super.onStart();   Log.d(TAG, "onStart"); }
    @Override protected void onResume()  { super.onResume();  Log.d(TAG, "onResume"); }
    @Override protected void onPause()   { super.onPause();   Log.d(TAG, "onPause"); }
    @Override protected void onStop()    { super.onStop();    Log.d(TAG, "onStop"); }
    @Override protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy"); }
    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        if (autoSkin()) Look.skin(findViewById(android.R.id.content));
    }

    // Screens that style themselves (Setup, Home, Secret) turn this off
    protected boolean autoSkin() { return true; }
    // Used by the top bar's back arrow (android:onClick="goBack" in the layouts)
    public void goBack(View v) {
        com.example.notphone.logic.GlitchManager.chaoticBack(
            this, v, () -> getOnBackPressedDispatcher().onBackPressed());   // same as the system Back button
    }
}
