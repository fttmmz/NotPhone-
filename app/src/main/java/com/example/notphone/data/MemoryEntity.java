package com.example.notphone.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "memories")
public class MemoryEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public String title;
    public String content;
    public long createdAt;
    public long unlockAt;
    public String reaction;

    public MemoryEntity() { }

    @Ignore
    public MemoryEntity(String title, String content, long createdAt, long unlockAt, String reaction) {
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.unlockAt = unlockAt;
        this.reaction = reaction;
    }
}
