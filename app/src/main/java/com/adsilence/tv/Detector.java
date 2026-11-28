package com.adsilence.tv;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.util.Log;

public class Detector extends AccessibilityService {

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.i("AdSilence", "Accessibility connected");
        getSharedPreferences("state", 0)
            .edit()
            .putString("log", "SUCCESS: Accessibility service connected.")
            .apply();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Commercial scanning temporarily disabled.
    }

    @Override
    public void onInterrupt() {
        Log.i("AdSilence", "Service interrupted");
    }

    @Override
    public void onDestroy() {
        getSharedPreferences("state", 0)
            .edit()
            .putString("log", "Accessibility service disconnected.")
            .apply();
        super.onDestroy();
    }
}
