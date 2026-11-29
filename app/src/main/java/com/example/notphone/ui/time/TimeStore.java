package com.example.notphone.ui.time;

import android.content.Context;
import com.example.notphone.data.TimeEntity;
import java.util.ArrayList;
import java.util.List;

/** Compatibility facade: TIME keeps its existing API but now uses the shared Room database. */
public class TimeStore {
    private final com.example.notphone.data.NotPhoneRepository repository;
    public TimeStore(Context context) { repository = new com.example.notphone.data.NotPhoneRepository(context); }
    public List<TimeEvent> all() { return convert(repository.getTimeEvents()); }
    public List<TimeEvent> forDay(long start, long end) { return convert(repository.getTimeEventsForDay(start, end)); }
    public List<TimeEvent> overlaps(TimeEvent e) { return convert(repository.getOverlappingTimeEvents(e.id, e.start, e.end)); }
    public TimeEvent get(long id) { TimeEntity e = repository.getTimeEvent(id); return e == null ? null : convert(e); }
    public long save(TimeEvent e) {
        TimeEntity row = new TimeEntity(e.title, e.start, e.end);
        row.id = e.id;
        return repository.saveTimeEvent(row);
    }
    public void delete(long id) { repository.deleteTimeEvent(id); }
    public void close() { /* Room database is application-scoped. */ }
    private List<TimeEvent> convert(List<TimeEntity> rows) {
        List<TimeEvent> result = new ArrayList<>();
        for (TimeEntity row : rows) result.add(convert(row));
        return result;
    }
    private TimeEvent convert(TimeEntity row) { return new TimeEvent(row.id, row.title, row.startMs, row.endMs); }
}
