package com.example.notphone.ui.memory;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/** Receives text shared from other apps (ACTION_SEND, text/plain) and opens the Memory editor. */
public class MemoryShareReceiverActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent incoming = getIntent();
        CharSequence shared = null;
        if (incoming != null && Intent.ACTION_SEND.equals(incoming.getAction())) shared = incoming.getCharSequenceExtra(Intent.EXTRA_TEXT);
        Intent editor = new Intent(this, MemoryEditorActivity.class);
        if (shared != null) editor.putExtra(MemoryEditorActivity.EXTRA_SHARED_TEXT, shared.toString());
        startActivity(editor);
        finish();
    }
}
