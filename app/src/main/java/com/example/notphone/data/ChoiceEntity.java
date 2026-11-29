package com.example.notphone.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "choices")
public class ChoiceEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public String title;
    public String description;
    public long createdAt;
    public long postponedUntil;
    public boolean completed;
    public int postponeCount;   // NEW: how many times "Not Today" was pressed

    public ChoiceEntity() { }

    @Ignore
    public ChoiceEntity(String title, String description, long createdAt, long postponedUntil, boolean completed) {
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.postponedUntil = postponedUntil;
        this.completed = completed;
    }
}
