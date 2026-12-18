package com.mehul.instablock;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runs in the background as an Accessibility service and:
 *  - sends you home and asks to uninstall if an Instagram app opens or gets installed,
 *  - leaves the Play Store page if it shows Instagram with an Install button,
 *  - leaves any browser page whose address contains instagram.com.
 */
public class BlockerService extends AccessibilityService {

    private static final String PLAY_STORE = "com.android.vending";
    private static final long COOLDOWN_MS = 1500;
    private static final long SCAN_INTERVAL_MS = 300;

    private final Set<String> browsers = new HashSet<>();
    private BroadcastReceiver packageReceiver;
    private long lastBlockAt;
    private long lastScanAt;
    private String lastScanPkg;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        refreshBrowsers();

        packageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Uri data = intent.getData();
                String pkg = data == null ? null : data.getSchemeSpecificPart();
                if (Blocklist.isBlockedApp(pkg)) promptUninstall(pkg);
                refreshBrowsers();
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addDataScheme("package");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(packageReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(packageReceiver, filter);
        }

        String installed = Blocklist.findInstalledBlockedApp(getPackageManager());
        if (installed != null) promptUninstall(installed);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        if (pkg.equals(getPackageName())) return;

        // 1) Instagram app opened -> home screen + uninstall prompt
        if (Blocklist.isBlockedApp(pkg)) {
            if (cooldownOver()) {
                performGlobalAction(GLOBAL_ACTION_HOME);
                promptUninstall(pkg);
            }
            return;
        }

        boolean isStore = PLAY_STORE.equals(pkg);
        boolean isBrowser = browsers.contains(pkg);
        if (!isStore && !isBrowser) return;

        // Browsers fire lots of events; don't scan the screen more than ~3x a second.
        long now = SystemClock.elapsedRealtime();
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                && pkg.equals(lastScanPkg) && now - lastScanAt < SCAN_INTERVAL_MS) {
            return;
        }
        lastScanAt = now;
        lastScanPkg = pkg;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        // 2) Play Store showing Instagram with an Install button
        if (isStore) {
            if (Blocklist.isInstagramStorePage(root)) block("Installing Instagram is blocked.");
            return;
        }

        // 3) Browser address bar contains instagram.com
        if (Blocklist.browserShowsInstagram(root)) block("instagram.com is blocked.");
    }

    @Override
    public void onInterrupt() {
        // nothing to do
    }

    @Override
    public void onDestroy() {
        if (packageReceiver != null) {
            try {
                unregisterReceiver(packageReceiver);
            } catch (IllegalArgumentException ignored) {
                // already unregistered
            }
        }
        super.onDestroy();
    }

    private void block(String reason) {
        if (!cooldownOver()) return;
        performGlobalAction(GLOBAL_ACTION_BACK);
        Intent i = new Intent(this, BlockedActivity.class)
                .putExtra(BlockedActivity.EXTRA_REASON, reason)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
    }

    private boolean cooldownOver() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastBlockAt < COOLDOWN_MS) return false;
        lastBlockAt = now;
        return true;
    }

    private void promptUninstall(String pkg) {
        try {
            Intent i = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception ignored) {
            // uninstall screen not available
        }
    }

    @SuppressWarnings("deprecation")
    private void refreshBrowsers() {
        browsers.clear();
        browsers.addAll(Arrays.asList(Blocklist.KNOWN_BROWSERS));
        Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.example.com"))
                .addCategory(Intent.CATEGORY_BROWSABLE);
        List<ResolveInfo> handlers =
                getPackageManager().queryIntentActivities(web, PackageManager.MATCH_ALL);
        for (ResolveInfo ri : handlers) {
            if (ri.activityInfo != null) browsers.add(ri.activityInfo.packageName);
        }
        browsers.remove(getPackageName());
    }
}
