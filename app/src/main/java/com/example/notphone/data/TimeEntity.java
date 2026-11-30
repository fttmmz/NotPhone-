package com.example.notphone.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "time_events")
public class TimeEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public String title;
    public long startMs;
    public long endMs;

    public TimeEntity() { }

    public TimeEntity(String title, long startMs, long endMs) {
        this.title = title;
        this.startMs = startMs;
        this.endMs = endMs;
    }
}
