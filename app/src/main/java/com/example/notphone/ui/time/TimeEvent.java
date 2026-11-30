package com.example.notphone.ui.time;

public class TimeEvent {
    public long id, start, end;
    public String title;
    public TimeEvent(long id, String title, long start, long end) {
        this.id=id; this.title=title; this.start=start; this.end=end;
    }
}
