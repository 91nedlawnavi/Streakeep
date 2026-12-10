package com.streakeep.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public final class StreakeepAccessibilityService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // The setup shell requests no Accessibility events.
    }

    @Override
    public void onInterrupt() {
    }
}
