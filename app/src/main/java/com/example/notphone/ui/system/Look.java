package com.example.notphone.ui.system;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.notphone.R;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.RelativeCornerSize;
import com.google.android.material.shape.ShapeAppearanceModel;

import java.util.Locale;

/**
 * Shape language per theme, built from standard Material shape drawables:
 * Green = square panels and pill keys; Pink = rounded, with a hard offset shadow;
 * Blue = cut corners with a bevelled edge.
 */
public final class Look {
    private Look() {}

    public static final int GREEN = 0, PINK = 1, BLUE = 2;

    public enum Role { PANEL, HOUSING, CARD, KEY, BUTTON, INPUT, TAG }

    public static int themeRes(Context c) {
        int saved = c.getSharedPreferences("notphone", Context.MODE_PRIVATE).getInt("theme", GREEN);
        switch (saved) {
            case PINK: return R.style.Theme_NotPhone_Pink;
            case BLUE: return R.style.Theme_NotPhone_Blue;
            default: return R.style.Theme_NotPhone_Green;
        }
    }

    public static int color(Context c, int attr) {
        TypedValue tv = new TypedValue();
        c.getTheme().resolveAttribute(attr, tv, true);
        if (tv.resourceId != 0) return ContextCompat.getColor(c, tv.resourceId);
        return tv.data;
    }

    public static int res(Context c, int attr) {
        TypedValue tv = new TypedValue();
        c.getTheme().resolveAttribute(attr, tv, true);
        return tv.resourceId;
    }

    public static int shape(Context c) {
        TypedValue tv = new TypedValue();
        c.getTheme().resolveAttribute(R.attr.np_shape, tv, true);
        return tv.data;
    }

    public static boolean lowercase(Context c) {
        TypedValue tv = new TypedValue();
        c.getTheme().resolveAttribute(R.attr.np_lowercase, tv, true);
        return tv.data != 0;
    }

    /** Sleepy Blue writes its titles in lowercase. */
    public static String t(Context c, String s) {
        return lowercase(c) ? s.toLowerCase(Locale.ROOT) : s;
    }

    public static Typeface display(Context c) {
        return ResourcesCompat.getFont(c, res(c, R.attr.np_displayFont));
    }

    public static float dp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    public static Drawable make(Context c, Role role, int fill, int stroke) {
        int s = shape(c);
        ShapeAppearanceModel.Builder b = ShapeAppearanceModel.builder();
        boolean pill = role == Role.KEY || role == Role.BUTTON || role == Role.TAG;

        if (s == BLUE) {
            float cut = dp(c, role == Role.INPUT || role == Role.TAG ? 6 : role == Role.HOUSING ? 14 : 10);
            b.setAllCorners(CornerFamily.CUT, cut);
        } else if (pill) {
            b.setAllCorners(CornerFamily.ROUNDED, 0).setAllCornerSizes(new RelativeCornerSize(0.5f));
        } else if (s == PINK) {
            float r = role == Role.PANEL ? 18 : role == Role.HOUSING ? 40 : role == Role.INPUT ? 16 : 28;
            b.setAllCorners(CornerFamily.ROUNDED, dp(c, r));
        } else {
            float r = role == Role.INPUT ? 8 : role == Role.HOUSING ? 24 : 0;
            b.setAllCorners(CornerFamily.ROUNDED, dp(c, r));
        }
        ShapeAppearanceModel m = b.build();

        MaterialShapeDrawable top = new MaterialShapeDrawable(m);
        top.setFillColor(ColorStateList.valueOf(fill));
        if (stroke != 0) top.setStroke(dp(c, 2), stroke);

        boolean edge = role != Role.TAG && role != Role.INPUT;
        if (s == PINK && edge) {
            int off = (int) dp(c, role == Role.PANEL || role == Role.HOUSING ? 6 : 4);
            return offset(m, color(c, R.attr.np_edge), top, off);
        }
        if (s == BLUE && edge) {
            if (stroke == 0) top.setStroke(dp(c, 1), lighten(fill));
            return offset(m, color(c, R.attr.np_edge), top, (int) dp(c, 3));
        }
        return top;
    }

    private static Drawable offset(ShapeAppearanceModel m, int edgeColor, Drawable top, int off) {
        MaterialShapeDrawable sh = new MaterialShapeDrawable(m);
        sh.setFillColor(ColorStateList.valueOf(edgeColor));
        LayerDrawable ld = new LayerDrawable(new Drawable[]{sh, top});
        ld.setLayerInset(0, off, off, 0, 0);
        ld.setLayerInset(1, 0, 0, off, off);
        return ld;
    }

    private static int lighten(int color) {
        int r = Math.min(255, ((color >> 16) & 0xFF) + 40);
        int g = Math.min(255, ((color >> 8) & 0xFF) + 40);
        int b = Math.min(255, (color & 0xFF) + 60);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    // ----- Convenience -----

    public static void panel(View v, int fill) { v.setBackground(make(v.getContext(), Role.PANEL, fill, 0)); }

    public static void housing(View v) {
        Context c = v.getContext();
        v.setBackground(make(c, Role.HOUSING, color(c, R.attr.np_housing), 0));
    }

    public static void card(View v) {
        Context c = v.getContext();
        v.setBackground(make(c, Role.CARD, color(c, R.attr.np_surface), 0));
    }

    public static void key(TextView v) {
        Context c = v.getContext();
        v.setBackground(make(c, Role.KEY, color(c, R.attr.np_surface), 0));
        v.setTextColor(color(c, R.attr.np_text));
    }

    /** The one main action on a screen. */
    public static void primary(TextView v) {
        Context c = v.getContext();
        v.setBackground(make(c, Role.BUTTON, color(c, R.attr.np_primary), 0));
        v.setTextColor(color(c, R.attr.np_onPrimary));
        v.setTypeface(display(c));
    }

    /** Every other action: neutral raised surface. */
    public static void raised(TextView v) {
        Context c = v.getContext();
        v.setBackground(make(c, Role.BUTTON, color(c, R.attr.np_raised), 0));
        v.setTextColor(color(c, R.attr.np_text));
        v.setTypeface(display(c));
    }

    public static void input(TextView v) {
        Context c = v.getContext();
        int fill = color(c, R.attr.np_surface);
        int focus = color(c, R.attr.np_secondary);
        v.setBackground(make(c, Role.INPUT, fill, v.hasFocus() ? focus : 0));
        v.setOnFocusChangeListener((view, has) ->
                view.setBackground(make(c, Role.INPUT, fill, has ? focus : 0)));
    }

    public static void inputError(TextView v, boolean error) {
        Context c = v.getContext();
        int stroke = error ? color(c, R.attr.np_error) : v.hasFocus() ? color(c, R.attr.np_secondary) : 0;
        v.setBackground(make(c, Role.INPUT, color(c, R.attr.np_surface), stroke));
    }

    /** Selection: a 2dp stroke in the state colour. */
    public static void select(View v, Role role, int fill, boolean on) {
        Context c = v.getContext();
        v.setBackground(make(c, role, fill, on ? color(c, R.attr.np_secondary) : 0));
        v.setSelected(on);
    }

    /** Checked: filled with the state colour (segmented controls). */
    public static StateListDrawable segment(Context c) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_checked}, make(c, Role.TAG, color(c, R.attr.np_secondary), 0));
        s.addState(new int[]{}, make(c, Role.TAG, color(c, R.attr.np_surface), 0));
        return s;
    }

    public static ColorStateList segmentText(Context c) {
        return new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{color(c, R.attr.np_onSecondary), color(c, R.attr.np_text)});
    }

    public static void setEnabled(View v, boolean on) {
        v.setEnabled(on);
        v.setAlpha(on ? 1f : 0.38f);
    }
    // ----- Auto-skin: restyle a whole screen in one call -----

    /** Walks a view tree and gives every standard widget the current theme's look. */
    public static void skin(View v) {
        if (v == null) return;
        if (v instanceof Spinner || v instanceof SearchView) return;   // leave these as they are
        Context c = v.getContext();

        if (v instanceof Button && !(v instanceof CompoundButton)) {   // CompoundButton = checkbox, toggle
            Button b = (Button) v;
            String name = idName(b);
            if (name.contains("save") || name.contains("add") || name.contains("accept")
                    || name.contains("spin") || name.contains("take")
                    || name.contains("submit") || name.contains("alarm")) {
                primary(b);                                            // the main action
            } else {
                raised(b);                                             // everything else
            }
            if (name.contains("delete") || name.contains("logout")) b.setTextColor(color(c, R.attr.np_error));
            b.setAllCaps(false);
            b.setStateListAnimator(null);
        } else if (v instanceof EditText) {
            EditText e = (EditText) v;
            input(e);
            int side = (int) dp(c, 16);
            int top = (int) dp(c, 12);
            e.setPadding(side, top, side, top);
        } else if (v instanceof TextView) {
            TextView tv = (TextView) v;
            float titleSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 22,
                    c.getResources().getDisplayMetrics());
            if (tv.getTextSize() >= titleSize) tv.setTypeface(display(c));   // big text = a title
        }

        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) skin(group.getChildAt(i));
        }
    }

    private static String idName(View v) {
        if (v.getId() == View.NO_ID) return "";
        try {
            return v.getResources().getResourceEntryName(v.getId());
        } catch (Resources.NotFoundException e) {
            return "";
        }
    }
}