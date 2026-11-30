package com.example.notphone.logic;
import android.content.Context;import android.content.SharedPreferences;import com.example.notphone.R;import java.util.ArrayList;import java.util.Collections;import java.util.List;
public final class AchievementManager {
 private AchievementManager(){}
 private static SharedPreferences prefs(Context c){return c.getSharedPreferences("notphone_achievements",Context.MODE_PRIVATE);}
 public static void unlock(Context c,String id,String title){if(prefs(c).contains(id))return;prefs(c).edit().putString(id,title).apply();NotificationHelper.show(c,c.getString(R.string.challenge_achievement_notice),title);}
 public static void onTaskCompleted(Context c){MoodManager.onTaskCompleted(c);unlock(c,"first_task",c.getString(R.string.challenge_achievement_first));}
 public static List<String> getAll(Context c){List<String> rows=new ArrayList<>();for(Object value:prefs(c).getAll().values())if(value instanceof String)rows.add((String)value);Collections.sort(rows);return rows;}
}
