package com.example.notphone.ui.time;
import java.util.List;
public final class OverlapChecker {
    private OverlapChecker(){}
    public static List<TimeEvent> find(TimeStore store,TimeEvent event){return store.overlaps(event);}
    public static boolean overlaps(long aStart,long aEnd,long bStart,long bEnd){return aStart<bEnd && bStart<aEnd;}
}
