package com.example.notphone.ui.time;
import android.view.View;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
public final class TimeInsets {
    private TimeInsets(){}
    public static void apply(View v){int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();ViewCompat.setOnApplyWindowInsetsListener(v,(view,insets)->{Insets i=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout()|WindowInsetsCompat.Type.ime());view.setPadding(l+i.left,t+i.top,r+i.right,b+i.bottom);return insets;});ViewCompat.requestApplyInsets(v);}
}
