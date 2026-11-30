package com.example.notphone.data;

import android.content.Context;
import java.util.List;

/** Single data-access point shared by MEMORY, CHOICE and TIME. */
public class NotPhoneRepository {
    private final NotPhoneDao dao;
    public NotPhoneRepository(Context context) { dao = NotPhoneDatabase.getInstance(context).dao(); }
    public NotPhoneDao dao() { return dao; }

    public List<MemoryEntity> getMemories() { return dao.getMemories(); }
    public MemoryEntity getMemory(long id) { return dao.getMemory(id); }
    public long saveMemory(MemoryEntity item) { if (item.id == 0) return dao.insertMemory(item); dao.updateMemory(item); return item.id; }
    public void deleteMemory(long id) { dao.deleteMemory(id); }
    public int countMemories() { return dao.countMemories(); }

    public List<ChoiceEntity> getChoices() { return dao.getChoices(); }
    public ChoiceEntity getChoice(long id) { return dao.getChoice(id); }
    public long saveChoice(ChoiceEntity item) { if (item.id == 0) return dao.insertChoice(item); dao.updateChoice(item); return item.id; }
    public void deleteChoice(long id) { dao.deleteChoice(id); }
    public int countPostponedChoices() { return dao.countPostponed(); }

    public List<TimeEntity> getTimeEvents() { return dao.getTimeEvents(); }
    public List<TimeEntity> getTimeEventsForDay(long start, long end) { return dao.getTimeEventsForDay(start, end); }
    public List<TimeEntity> getOverlappingTimeEvents(long id, long start, long end) { return dao.getOverlappingTimeEvents(id, start, end); }
    public TimeEntity getTimeEvent(long id) { return dao.getTimeEvent(id); }
    public long saveTimeEvent(TimeEntity item) { if (item.id == 0) return dao.insertTimeEvent(item); dao.updateTimeEvent(item); return item.id; }
    public void deleteTimeEvent(long id) { dao.deleteTimeEvent(id); }
}
