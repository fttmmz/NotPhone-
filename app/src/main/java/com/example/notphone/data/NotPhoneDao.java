package com.example.notphone.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface NotPhoneDao {
    @Query("SELECT * FROM memories ORDER BY createdAt DESC") List<MemoryEntity> getMemories();
    @Query("SELECT * FROM memories WHERE id = :id LIMIT 1") MemoryEntity getMemory(long id);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long insertMemory(MemoryEntity memory);
    @Update void updateMemory(MemoryEntity memory);
    @Query("DELETE FROM memories WHERE id = :id") void deleteMemory(long id);
    @Query("SELECT COUNT(*) FROM memories") int countMemories();

    @Query("SELECT * FROM choices ORDER BY completed ASC, createdAt DESC") List<ChoiceEntity> getChoices();
    @Query("SELECT * FROM choices WHERE id = :id LIMIT 1") ChoiceEntity getChoice(long id);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long insertChoice(ChoiceEntity choice);
    @Update void updateChoice(ChoiceEntity choice);
    @Query("DELETE FROM choices WHERE id = :id") void deleteChoice(long id);
    @Query("SELECT COALESCE(SUM(postponeCount), 0) FROM choices") int countPostponed();

    @Query("SELECT * FROM time_events ORDER BY startMs ASC") List<TimeEntity> getTimeEvents();
    @Query("SELECT * FROM time_events WHERE startMs < :end AND endMs > :start ORDER BY startMs ASC") List<TimeEntity> getTimeEventsForDay(long start, long end);
    @Query("SELECT * FROM time_events WHERE id = :id LIMIT 1") TimeEntity getTimeEvent(long id);
    @Query("SELECT * FROM time_events WHERE id != :id AND startMs < :end AND endMs > :start ORDER BY startMs ASC") List<TimeEntity> getOverlappingTimeEvents(long id, long start, long end);
    @Insert(onConflict = OnConflictStrategy.REPLACE) long insertTimeEvent(TimeEntity event);
    @Update void updateTimeEvent(TimeEntity event);
    @Query("DELETE FROM time_events WHERE id = :id") void deleteTimeEvent(long id);
}
