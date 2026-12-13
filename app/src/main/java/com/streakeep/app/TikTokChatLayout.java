package com.streakeep.app;

import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayDeque;
import java.util.regex.Pattern;

final class TikTokChatLayout {
    static final String PACKAGE = "com.ss.android.ugc.trill";
    static final long VERSION = 470903L;

    private static final Pattern HANDLE = Pattern.compile("@[A-Za-z0-9_.]{1,64}");

    record ChatScreen(AccessibilityNodeInfo profileButton, int errorMessage) {
    }

    private TikTokChatLayout() {
    }

    static boolean isTikTok(AccessibilityNodeInfo node) {
        return node != null && PACKAGE.equals(String.valueOf(node.getPackageName()));
    }

    static ChatScreen conversation(AccessibilityNodeInfo root) {
        AccessibilityNodeInfo header = unique(root, "e51");
        AccessibilityNodeInfo profileButton = unique(header, "ziu");
        AccessibilityNodeInfo name = unique(profileButton, "ioy");
        if (name == null || !hasClass(name, "android.widget.TextView")
                || name.getText() == null || name.getText().toString().isBlank()
                || !profileButton.isClickable() || !profileButton.isEnabled()) {
            return new ChatScreen(null, R.string.not_a_chat);
        }
        AccessibilityNodeInfo composer = unique(root, "ui_slot_input_layout_redesign");
        if (composer == null || editableCount(composer) != 1) {
            return new ChatScreen(null, R.string.composer_unavailable);
        }
        return new ChatScreen(profileButton, 0);
    }

    static String profileHandle(AccessibilityNodeInfo root) {
        AccessibilityNodeInfo handle = unique(unique(root, "view_profile"), "tg5");
        if (handle == null || !hasClass(handle, "android.widget.Button")
                || handle.getText() == null) {
            return null;
        }
        String value = handle.getText().toString().strip();
        return HANDLE.matcher(value).matches() ? value : null;
    }

    private static AccessibilityNodeInfo unique(AccessibilityNodeInfo root, String id) {
        if (!isTikTok(root)) {
            return null;
        }
        String viewId = PACKAGE + ":id/" + id;
        AccessibilityNodeInfo match = null;
        ArrayDeque<AccessibilityNodeInfo> nodes = new ArrayDeque<>();
        nodes.add(root);
        int examined = 0;
        while (!nodes.isEmpty() && examined++ < 300) {
            AccessibilityNodeInfo node = nodes.removeFirst();
            if (!isTikTok(node) || !node.isVisibleToUser()) {
                continue;
            }
            String nodeId = node.getViewIdResourceName();
            if (viewId.equals(nodeId)) {
                if (match != null) {
                    return null;
                }
                match = node;
            }
            if ((PACKAGE + ":id/uih").equals(nodeId) || (PACKAGE + ":id/vmm").equals(nodeId)) {
                continue;
            }
            for (int index = 0; index < node.getChildCount(); index++) {
                AccessibilityNodeInfo child = node.getChild(index);
                if (child != null) {
                    nodes.addLast(child);
                }
            }
        }
        return nodes.isEmpty() ? match : null;
    }

    private static int editableCount(AccessibilityNodeInfo node) {
        if (!isTikTok(node) || !node.isVisibleToUser()) {
            return 0;
        }
        int count = node.isEditable() && hasClass(node, "android.widget.EditText")
                ? 1 : 0;
        for (int index = 0; index < node.getChildCount() && count < 2; index++) {
            count += editableCount(node.getChild(index));
        }
        return count;
    }

    private static boolean hasClass(AccessibilityNodeInfo node, String className) {
        return className.equals(String.valueOf(node.getClassName()));
    }
}
