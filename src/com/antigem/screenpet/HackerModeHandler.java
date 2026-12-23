package com.antigem.screenpet;

import android.app.Activity;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

public class HackerModeHandler {
    private static final long HOLD_TIME = 800; // 800ms hold to trigger
    private final View petView;
    private final Context context;
    private long holdStart = 0;
    private final Runnable holdRunnable = new Runnable() {
        @Override public void run() {
            if (petView == null) return;
            // Show the hacker mode dialog
            ((MainActivity)context).openHackerDialog();
        }
    };

    public HackerModeHandler(View petView, Context context) {
        this.petView = petView;
        this.context = context;
    }

    public boolean onTouch(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                holdStart = System.currentTimeMillis();
                petView.removeCallbacks(holdRunnable);
                petView.postDelayed(holdRunnable, HOLD_TIME);
                return true;
            case MotionEvent.ACTION_UP:
                petView.removeCallbacks(holdRunnable);
                long held = System.currentTimeMillis() - holdStart;
                if (held < HOLD_TIME) {
                    // Treat as tap (existing behavior)
                    // already handled elsewhere
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                petView.removeCallbacks(holdRunnable);
                return true;
        }
        return false;
    }
}
