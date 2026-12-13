package com.streakeep.app;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.Insets;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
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
    private TextView chatStatus;
    private TextView chatResult;
    private Button registerChat;
    private Button checkChat;
    private Button saveChat;
    private SharedPreferences chats;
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
        chatStatus = findViewById(R.id.chat_status);
        chatResult = findViewById(R.id.chat_result);
        registerChat = findViewById(R.id.register_chat);
        checkChat = findViewById(R.id.check_chat);
        saveChat = findViewById(R.id.save_chat);
        chats = getSharedPreferences("registered_chat", MODE_PRIVATE);

        registerChat.setOnClickListener(view -> openChatCheck(StreakeepAccessibilityService.Request.REGISTER));
        checkChat.setOnClickListener(view -> openChatCheck(StreakeepAccessibilityService.Request.CHECK));
        saveChat.setOnClickListener(view -> saveChat());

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
        StreakeepAccessibilityService service = StreakeepAccessibilityService.connected();
        if (service != null) {
            service.cancel();
        }
        tiktokStatus.setText(isTiktokAvailable()
                ? R.string.tiktok_available : R.string.tiktok_unavailable);
        refreshAccessibilityStatus();
        refreshChat();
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

    private void openChatCheck(StreakeepAccessibilityService.Request request) {
        StreakeepAccessibilityService.clearResult();
        refreshChat();
        StreakeepAccessibilityService service = StreakeepAccessibilityService.connected();
        if (service == null) {
            showChatResult(getString(R.string.chat_service_unavailable));
            return;
        }
        PackageManager packages = getPackageManager();
        Intent launch = packages.getLaunchIntentForPackage(TikTokChatLayout.PACKAGE);
        try {
            if (launch == null || packages.getPackageInfo(TikTokChatLayout.PACKAGE, 0)
                    .getLongVersionCode() != TikTokChatLayout.VERSION) {
                showChatResult(getString(R.string.tiktok_chat_version));
                return;
            }
            service.begin(request);
            startActivity(launch);
        } catch (PackageManager.NameNotFoundException | ActivityNotFoundException exception) {
            service.cancel();
            showChatResult(getString(R.string.tiktok_chat_version));
        }
    }

    private void refreshChat() {
        String registered = chats.getString("handle", null);
        chatStatus.setText(registered == null ? getString(R.string.no_chat)
                : getString(R.string.registered_chat, registered));
        registerChat.setText(registered == null ? R.string.add_chat : R.string.replace_chat);
        checkChat.setEnabled(registered != null);
        saveChat.setVisibility(View.GONE);
        chatResult.setVisibility(View.GONE);
        StreakeepAccessibilityService.Result result = StreakeepAccessibilityService.result();
        if (result == null) {
            return;
        }
        if (result.errorMessage() != 0) {
            showChatResult(getString(result.errorMessage()));
        } else if (result.request() == StreakeepAccessibilityService.Request.REGISTER) {
            showChatResult(getString(R.string.confirm_chat, result.handle()));
            saveChat.setVisibility(View.VISIBLE);
        } else if (result.handle().equals(registered)) {
            showChatResult(getString(R.string.chat_recognized, registered));
        } else {
            showChatResult(getString(R.string.different_chat));
        }
    }

    private void saveChat() {
        StreakeepAccessibilityService.Result result = StreakeepAccessibilityService.result();
        if (result == null || result.request() != StreakeepAccessibilityService.Request.REGISTER
                || result.handle() == null) {
            return;
        }
        if (chats.edit().putString("handle", result.handle()).commit()) {
            StreakeepAccessibilityService.clearResult();
            refreshChat();
        } else {
            showChatResult(getString(R.string.chat_save_failed));
        }
    }

    private void showChatResult(String message) {
        chatResult.setText(message);
        chatResult.setVisibility(View.VISIBLE);
    }
}
