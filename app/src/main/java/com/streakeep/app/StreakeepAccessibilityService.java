package com.streakeep.app;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Button;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;

public final class StreakeepAccessibilityService extends AccessibilityService {
    enum Request { REGISTER, CHECK }

    record Result(Request request, String handle, int errorMessage) {
    }

    private static final long CHOOSE_CHAT_MS = 120_000;
    private static final long PROFILE_LOAD_MS = 6_000;
    private static final long POLL_MS = 250;

    private static WeakReference<StreakeepAccessibilityService> connected = new WeakReference<>(null);
    private static Result result;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable poll = this::pollScreen;
    private Request request;
    private long deadline;
    private Integer chatWindow;
    private LinearLayout overlay;

    static StreakeepAccessibilityService connected() {
        return connected.get();
    }

    static Result result() {
        return result;
    }

    static void clearResult() {
        result = null;
    }

    void begin(Request newRequest) {
        cancel();
        clearResult();
        request = newRequest;
        deadline = SystemClock.uptimeMillis() + CHOOSE_CHAT_MS;
        handler.post(poll);
    }

    void cancel() {
        request = null;
        chatWindow = null;
        handler.removeCallbacks(poll);
        removeOverlay();
    }

    @Override
    protected void onServiceConnected() {
        connected = new WeakReference<>(this);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
        if (request != null) {
            finish(null, R.string.chat_interrupted, false);
        }
    }

    @Override
    public void onDestroy() {
        onInterrupt();
        if (connected() == this) {
            connected.clear();
        }
        super.onDestroy();
    }

    private void pollScreen() {
        if (request == null) {
            return;
        }
        if (getSystemService(KeyguardManager.class).isKeyguardLocked()) {
            finish(null, R.string.chat_interrupted, false);
            return;
        }

        if (chatWindow != null) {
            clearCache();
        }
        AccessibilityNodeInfo root = focusedApplicationRoot();
        boolean tiktok = TikTokChatLayout.isTikTok(root);
        if (SystemClock.uptimeMillis() >= deadline) {
            finish(null, chatWindow == null ? R.string.chat_timeout : R.string.profile_unavailable, tiktok);
            return;
        }

        if (chatWindow != null) {
            if (tiktok && root.getWindowId() != chatWindow) {
                String handle = TikTokChatLayout.profileHandle(root);
                if (handle != null) {
                    finish(handle, 0, true);
                    return;
                }
            } else if (root != null && !tiktok) {
                finish(null, R.string.chat_interrupted, false);
                return;
            }
        } else if (tiktok) {
            if (!showOverlay()) {
                finish(null, R.string.chat_interrupted, true);
                return;
            }
        } else {
            removeOverlay();
        }
        handler.postDelayed(poll, POLL_MS);
    }

    private AccessibilityNodeInfo focusedApplicationRoot() {
        for (AccessibilityWindowInfo window : getWindows()) {
            if (window.isFocused() && window.getType() == AccessibilityWindowInfo.TYPE_APPLICATION) {
                return window.getRoot(0);
            }
        }
        return null;
    }

    private void captureChat() {
        if (request == null || chatWindow != null) {
            return;
        }
        clearCache();
        AccessibilityNodeInfo root = focusedApplicationRoot();
        if (getSystemService(KeyguardManager.class).isKeyguardLocked()
                || !TikTokChatLayout.isTikTok(root)) {
            finish(null, R.string.chat_interrupted, false);
            return;
        }

        TikTokChatLayout.ChatScreen chat = TikTokChatLayout.conversation(root);
        if (chat.errorMessage() != 0) {
            finish(null, chat.errorMessage(), true);
            return;
        }
        chatWindow = root.getWindowId();
        deadline = SystemClock.uptimeMillis() + PROFILE_LOAD_MS;
        removeOverlay();
        if (!chat.profileButton().performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            finish(null, R.string.profile_unavailable, true);
        }
    }

    private boolean showOverlay() {
        if (overlay != null) {
            return true;
        }
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setBackgroundResource(R.drawable.setup_card);
        Button capture = overlayButton(R.string.inspect_chat, this::captureChat);
        Button stop = overlayButton(R.string.cancel_chat_check,
                () -> finish(null, R.string.chat_cancelled, true));
        controls.addView(capture);
        controls.addView(stop);

        WindowManager.LayoutParams layout = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        layout.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        layout.y = Math.round(112 * getResources().getDisplayMetrics().density);
        try {
            getSystemService(WindowManager.class).addView(controls, layout);
        } catch (WindowManager.BadTokenException exception) {
            return false;
        }
        overlay = controls;
        return true;
    }

    private Button overlayButton(int label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void removeOverlay() {
        if (overlay != null) {
            getSystemService(WindowManager.class).removeView(overlay);
            overlay = null;
        }
    }

    private void finish(String handle, int error, boolean returnToApp) {
        result = new Result(request, handle, error);
        cancel();
        if (returnToApp) {
            Intent setup = new Intent(this, SetupActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(setup);
        }
    }
}
