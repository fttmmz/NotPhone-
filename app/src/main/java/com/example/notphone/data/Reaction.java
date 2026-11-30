package com.example.notphone.data;

/** Model for MVC: one keyword -> reply line + suggestion type (like GeoQuiz's Question). */
public class Reaction {
    public final String keyword, reply, suggestion;
    public Reaction(String keyword, String reply, String suggestion) {
        this.keyword = keyword; this.reply = reply; this.suggestion = suggestion;
    }
}
