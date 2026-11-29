package com.example.notphone.ui.memory;

import com.example.notphone.data.Reaction;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ReactionBank {
    // Labels for the editor spinner (the user's own reaction)
    private static final List<String> REACTIONS = Arrays.asList("❤️ Love", "😂 Funny", "🥹 Emotional", "⭐ Favorite", "👍 Like");
    // Keyword bank (the phone's reaction to what you wrote)
    private static final Reaction[] BANK = {
            new Reaction("birthday", "A birthday? Wow, you remembered one.", "birthday"),
            new Reaction("exam", "An exam. Fun. Should I schedule your panic?", "exam"),
            new Reaction("love", "Aww. Saved. Gross.", "none"),
            new Reaction("sad", "Sending a digital hug. It is not very good.", "none")
    };
    private ReactionBank() { }
    public static List<String> all() { return REACTIONS; }
    public static String get(int index) { return REACTIONS.get(Math.max(0, Math.min(index, REACTIONS.size() - 1))); }

    /** Contract from the plan: returns a Reaction or null. */
    public static Reaction find(String text) {
        if (text == null) return null;
        String t = text.toLowerCase(Locale.ROOT);
        for (Reaction r : BANK) if (t.contains(r.keyword)) return r;
        return null;
    }
}
