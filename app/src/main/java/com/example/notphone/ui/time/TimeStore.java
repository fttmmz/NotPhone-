package com.example.notphone.ui.time;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

// Temporary TIME-only storage. Replace with Member B's repository after integration.
public class TimeStore extends SQLiteOpenHelper {
    public TimeStore(Context c) { super(c, "notphone_time.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, start_ms INTEGER NOT NULL, end_ms INTEGER NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) { }
    public List<TimeEvent> all() { return query(null,null); }
    public List<TimeEvent> forDay(long start,long end) {
        return query("start_ms < ? AND end_ms > ?",new String[]{String.valueOf(end),String.valueOf(start)});
    }
    public List<TimeEvent> overlaps(TimeEvent e) {
        return query("id != ? AND start_ms < ? AND end_ms > ?", new String[]{String.valueOf(e.id),String.valueOf(e.end),String.valueOf(e.start)});
    }
    public TimeEvent get(long id) {
        List<TimeEvent> rows=query("id = ?",new String[]{String.valueOf(id)}); return rows.isEmpty()?null:rows.get(0);
    }
    private List<TimeEvent> query(String where,String[] args) {
        List<TimeEvent> rows=new ArrayList<>();
        try(Cursor c=getReadableDatabase().query("events",new String[]{"id","title","start_ms","end_ms"},where,args,null,null,"start_ms ASC")) {
            while(c.moveToNext()) rows.add(new TimeEvent(c.getLong(0),c.getString(1),c.getLong(2),c.getLong(3)));
        }
        return rows;
    }
    public long save(TimeEvent e) {
        ContentValues v=new ContentValues(); v.put("title",e.title); v.put("start_ms",e.start); v.put("end_ms",e.end);
        if(e.id==0) return getWritableDatabase().insertOrThrow("events",null,v);
        getWritableDatabase().update("events",v,"id = ?",new String[]{String.valueOf(e.id)}); return e.id;
    }
    public void delete(long id) {getWritableDatabase().delete("events","id = ?",new String[]{String.valueOf(id)});}
}
