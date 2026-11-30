package com.example.notphone.logic;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;

import com.example.notphone.R;

import java.util.Random;
import android.app.Activity;
import android.content.Intent;


public final class GlitchManager {
    private GlitchManager() {}
    private static final Random RANDOM = new Random();
    // Makes a view shake, tilt and flicker for 0.4 seconds, then return to normal.
    public static void glitch(View view) {
        if (ChaosSettings.getLevel(view.getContext()) == ChaosSettings.OFF) return;  // respect the setting

        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX", 0f, 25f, -25f, 15f, -15f, 0f);
        ObjectAnimator tilt = ObjectAnimator.ofFloat(view, "rotation", 0f, 3f, -3f, 0f);
        ObjectAnimator flicker = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.3f, 1f, 0.5f, 1f);




        AnimatorSet set = new AnimatorSet();
        set.playTogether(shake, tilt, flicker);   // all three at the same time
        set.setDuration(400);
        set.start();

    }

    public static void startActivity(Activity from, Intent intent) {
        from.startActivity(intent);
        int chaos = ChaosSettings.getLevel(from);
        if (chaos == ChaosSettings.OFF) return;               // normal transition
        if (chaos == ChaosSettings.UNHINGED && RANDOM.nextBoolean()) {
            from.overridePendingTransition(R.anim.spin_in, R.anim.spin_out);
        } else {
            from.overridePendingTransition(R.anim.glitch_in, R.anim.glitch_out);
        }
    }


    public static void chaoticBack(Activity from, View button,
                                   Runnable navigate) {
        int chaos = ChaosSettings.getLevel(from);

        if (chaos == ChaosSettings.OFF) {
            navigate.run();
            return;
        }

        if (!button.isEnabled()) return;
        button.setEnabled(false);

        boolean wild = chaos == ChaosSettings.UNHINGED;
        float dp = from.getResources().getDisplayMetrics().density;
        float distance = (wild ? 20f : 10f) * dp;

        View screen = from.findViewById(android.R.id.content);

        ObjectAnimator shake = ObjectAnimator.ofFloat(
            screen, "translationX", 0f, distance,
            -distance, distance / 2, -distance / 2, 0f);

        ObjectAnimator turn = ObjectAnimator.ofFloat(
            button, "rotation", 0f, wild ? 360f : 15f,
            wild ? 360f : -15f, wild ? 360f : 0f);

        AnimatorSet animation = new AnimatorSet();
        animation.playTogether(shake, turn);
        animation.setDuration(wild ? 550 : 350);

        animation.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                screen.setTranslationX(0f);
                button.setRotation(0f);
                button.setEnabled(true);

                if (from.isFinishing() || from.isDestroyed()
                        || !button.isAttachedToWindow()) return;

                if (wild) {
                    android.widget.Toast.makeText(
                        from, R.string.chaos_back_message,
                        android.widget.Toast.LENGTH_SHORT
                    ).show();
                }

                navigate.run();
            }
        });

        animation.start();
    }

}
