package com.example.notphone.ui.choice;

import android.content.Context;
import android.view.Gravity;
import android.widget.Toast;
import com.example.notphone.R;
import com.example.notphone.data.ChoiceEntity;
import com.example.notphone.data.NotPhoneRepository;
import com.example.notphone.logic.MoodManager;
import java.util.Calendar;

/** One place for "Not Today": push to tomorrow, count it, grumpy mood, sarcastic Toast. */
public final class ChoicePostponer {
    private ChoicePostponer() { }
    public static void postpone(Context c, NotPhoneRepository repository, ChoiceEntity item) {
        Calendar cal = Calendar.getInstance(); cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
        item.postponedUntil = cal.getTimeInMillis(); item.postponeCount++;
        repository.saveChoice(item);
        MoodManager.onTaskPostponed(c);
        String[] ladder = c.getResources().getStringArray(R.array.choice_sarcasm);
        Toast t = Toast.makeText(c, ladder[Math.min(item.postponeCount - 1, ladder.length - 1)], Toast.LENGTH_LONG);
        t.setGravity(Gravity.CENTER, 0, 0);
        t.show();
    }
}
