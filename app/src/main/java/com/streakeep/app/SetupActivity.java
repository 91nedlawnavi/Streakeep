package com.streakeep.app;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.Insets;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;
import android.widget.Toast;

public final class SetupActivity extends Activity {
    private static final String[] TIKTOK_PACKAGES = {
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically"
    };

    private AccessibilityManager accessibilityManager;
    private ComponentName streakeepService;
    private TextView tiktokStatus;
    private TextView accessibilityStatus;
    private final AccessibilityManager.AccessibilityServicesStateChangeListener
            serviceStateListener = manager -> refreshAccessibilityStatus();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        accessibilityManager = getSystemService(AccessibilityManager.class);
        streakeepService = new ComponentName(this, StreakeepAccessibilityService.class);
        tiktokStatus = findViewById(R.id.tiktok_status);
        accessibilityStatus = findViewById(R.id.accessibility_status);

        findViewById(R.id.setup_scroll).setOnApplyWindowInsetsListener((view, windowInsets) -> {
            Insets safeArea = windowInsets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom);
            return windowInsets;
        });
        findViewById(R.id.accessibility_settings).setOnClickListener(view -> {
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(this, R.string.open_settings_manually, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        accessibilityManager.addAccessibilityServicesStateChangeListener(serviceStateListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        tiktokStatus.setText(isTiktokAvailable()
                ? R.string.tiktok_available : R.string.tiktok_unavailable);
        refreshAccessibilityStatus();
    }

    @Override
    protected void onStop() {
        accessibilityManager.removeAccessibilityServicesStateChangeListener(serviceStateListener);
        super.onStop();
    }

    private boolean isTiktokAvailable() {
        PackageManager packages = getPackageManager();
        for (String packageName : TIKTOK_PACKAGES) {
            if (packages.getLaunchIntentForPackage(packageName) != null) {
                return true;
            }
        }
        return false;
    }

    private void refreshAccessibilityStatus() {
        accessibilityStatus.setText(isStreakeepServiceEnabled()
                ? R.string.accessibility_on : R.string.accessibility_off);
    }

    private boolean isStreakeepServiceEnabled() {
        for (AccessibilityServiceInfo enabledService : accessibilityManager
                .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            ServiceInfo service = enabledService.getResolveInfo().serviceInfo;
            if (streakeepService.getPackageName().equals(service.packageName)
                    && streakeepService.getClassName().equals(service.name)) {
                return true;
            }
        }
        return false;
    }
}
