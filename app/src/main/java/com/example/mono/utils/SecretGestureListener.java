package com.example.mono.utils;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

public class SecretGestureListener implements View.OnTouchListener {
    private int tapCount = 0;
    private long lastTapTime = 0;
    private final Runnable callback;
    private static final int REQUIRED_TAPS = 5;
    private static final long MAX_TAP_INTERVAL = 500; // 0.5 seconds

    public SecretGestureListener(Context context, Runnable callback) {
        this.callback = callback;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastTapTime > MAX_TAP_INTERVAL) {
                tapCount = 1; // Reset if too much time has passed
            } else {
                tapCount++;
            }
            lastTapTime = currentTime;

            if (tapCount == REQUIRED_TAPS) {
                tapCount = 0; // Reset after successful gesture
                if (callback != null) {
                    callback.run();
                }
            }
        }
        return true; // Consume the event
    }
}
