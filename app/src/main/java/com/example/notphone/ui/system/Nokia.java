package com.example.notphone.ui.system;

import com.example.notphone.R;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;

/** Shared styling for Nokia-mode screens: housing, LCD, soft keys and soft-key labels. */
public final class Nokia {
    private Nokia() {}

    public static void style(Activity a) {
        View housing = a.findViewById(R.id.housing);
        if (housing != null) Look.housing(housing);
        View lcd = a.findViewById(R.id.lcd);
        if (lcd != null) Look.panel(lcd, Look.color(a, R.attr.np_lcd));
        TextView left = a.findViewById(R.id.softLeft);
        if (left != null) Look.primary(left);
        TextView right = a.findViewById(R.id.softRight);
        if (right != null) Look.key(right);
        View nav = a.findViewById(R.id.nav);
        if (nav != null) nav.setBackground(Look.make(a, Look.Role.KEY, Look.color(a, R.attr.np_surface), 0));
    }

    /** The visible labels sit on the LCD; the blank hardware keys carry the same words for TalkBack. */
    public static void softKeys(Activity a, String left, String right) {
        TextView l = a.findViewById(R.id.softLabelLeft);
        TextView r = a.findViewById(R.id.softLabelRight);
        if (l != null) l.setText(Look.t(a, left));
        if (r != null) r.setText(Look.t(a, right));
        View kl = a.findViewById(R.id.softLeft);
        View kr = a.findViewById(R.id.softRight);
        if (kl != null) kl.setContentDescription(left);
        if (kr != null) kr.setContentDescription(right);
    }

    /** Selected LCD rows invert: ink fill, LCD-coloured text. */
    public static void row(View row, TextView[] texts, boolean selected) {
        int lcd = Look.color(row.getContext(), R.attr.np_lcd);
        int ink = Look.color(row.getContext(), R.attr.np_lcdInk);
        row.setBackgroundColor(selected ? ink : 0);
        for (TextView t : texts) if (t != null) t.setTextColor(selected ? lcd : ink);
    }
}