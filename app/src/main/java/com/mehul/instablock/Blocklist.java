package com.mehul.instablock;

import android.content.pm.PackageManager;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/** What gets blocked, and how screens are checked for it. */
final class Blocklist {

    /** Instagram apps that may not be opened or kept installed. */
    static final String[] BLOCKED_APPS = {
            "com.instagram.android",
            "com.instagram.lite",
    };

    /** Anything in a browser address bar containing one of these is blocked. */
    private static final String[] BLOCKED_URL_PARTS = {
            "instagram.com",
            "instagr.am",
            "id=com.instagram.", // Play Store web page for Instagram (remote install)
    };

    /** Browsers checked even if Android doesn't list them as able to open links. */
    static final String[] KNOWN_BROWSERS = {
            "com.android.chrome", "com.chrome.beta", "com.chrome.dev", "com.chrome.canary",
            "org.mozilla.firefox", "org.mozilla.firefox_beta", "org.mozilla.focus",
            "com.microsoft.emmx", "com.brave.browser", "com.opera.browser",
            "com.opera.mini.native", "com.opera.gx", "com.sec.android.app.sbrowser",
            "com.duckduckgo.mobile.android", "com.vivaldi.browser", "com.kiwibrowser.browser",
            "com.UCMobile.intl", "com.google.android.googlequicksearchbox",
    };

    private Blocklist() {}

    static boolean isBlockedApp(String pkg) {
        if (pkg == null) return false;
        for (String p : BLOCKED_APPS) if (p.equals(pkg)) return true;
        return false;
    }

    static boolean isBlockedUrl(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        String t = text.toString().toLowerCase(Locale.ROOT);
        for (String part : BLOCKED_URL_PARTS) if (t.contains(part)) return true;
        return false;
    }

    /** Returns the package name of an installed Instagram app, or null. */
    static String findInstalledBlockedApp(PackageManager pm) {
        for (String pkg : BLOCKED_APPS) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (PackageManager.NameNotFoundException ignored) {
                // not installed
            }
        }
        return null;
    }

    /** True when a browser's address bar (or a field being typed in) shows instagram.com. */
    static boolean browserShowsInstagram(AccessibilityNodeInfo root) {
        Deque<AccessibilityNodeInfo> stack = new ArrayDeque<>();
        stack.push(root);
        int visited = 0;
        while (!stack.isEmpty() && visited++ < 1000) {
            AccessibilityNodeInfo node = stack.pop();
            if (looksLikeAddressBar(node) && isBlockedUrl(node.getText())) return true;
            for (int i = node.getChildCount() - 1; i >= 0; i--) {
                AccessibilityNodeInfo child = node.getChild(i);
                if (child != null) stack.push(child);
            }
        }
        return false;
    }

    private static boolean looksLikeAddressBar(AccessibilityNodeInfo node) {
        if (node.isEditable()) return true;
        String id = node.getViewIdResourceName();
        if (id == null) return false;
        id = id.toLowerCase(Locale.ROOT);
        return id.contains("url") || id.contains("omnibar") || id.contains("omnibox")
                || id.contains("location_bar") || id.contains("address");
    }

    /** True when the Play Store is showing Instagram with an Install/Update button. */
    static boolean isInstagramStorePage(AccessibilityNodeInfo root) {
        if (!hasExactText(root, "Instagram")) return false;
        for (String label : new String[]{"Install", "Update", "Pre-register", "Enable"}) {
            if (hasExactText(root, label)) return true;
        }
        return false;
    }

    private static boolean hasExactText(AccessibilityNodeInfo root, String wanted) {
        List<AccessibilityNodeInfo> found = root.findAccessibilityNodeInfosByText(wanted);
        if (found == null) return false;
        for (AccessibilityNodeInfo n : found) {
            if (same(n.getText(), wanted) || same(n.getContentDescription(), wanted)) return true;
        }
        return false;
    }

    private static boolean same(CharSequence text, String wanted) {
        return text != null && text.toString().trim().equalsIgnoreCase(wanted);
    }
}
