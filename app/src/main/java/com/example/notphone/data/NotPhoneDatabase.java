package com.example.notphone.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {MemoryEntity.class, ChoiceEntity.class, TimeEntity.class}, version = 2, exportSchema = false)
public abstract class NotPhoneDatabase extends RoomDatabase {
    private static volatile NotPhoneDatabase INSTANCE;
    public abstract NotPhoneDao dao();

    public static NotPhoneDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (NotPhoneDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), NotPhoneDatabase.class, "notphone.db")
                            .allowMainThreadQueries()
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
