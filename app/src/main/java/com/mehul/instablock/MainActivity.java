package com.mehul.instablock;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Setup screen: shows status and walks through turning the blocker on. */
public class MainActivity extends Activity {

    private TextView status;
    private Button uninstallButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(20), dp(48), dp(20), dp(32));

        TextView title = text("InstaBlock", 28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);
        col.addView(text("Blocks the Instagram app, installing it from the Play Store, "
                + "and instagram.com in your browsers.", 15));

        status = text("", 16);
        status.setPadding(0, dp(20), 0, dp(12));
        col.addView(status);

        uninstallButton = button("Uninstall Instagram now", v -> {
            String pkg = Blocklist.findInstalledBlockedApp(getPackageManager());
            if (pkg != null) {
                startActivity(new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg)));
            }
        });
        col.addView(uninstallButton);

        col.addView(button("1. Turn on the blocker", v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        col.addView(hint("Open \"Downloaded apps\" (or \"Installed apps\") \u2192 InstaBlock \u2192 "
                + "turn it on \u2192 Allow. If the switch is greyed out, do step 2 first."));

        col.addView(button("2. Allow restricted settings (only if step 1 is greyed out)", v ->
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())))));
        col.addView(hint("On the App info page tap \u22EE (top-right) \u2192 \"Allow restricted "
                + "settings\", then go back to step 1."));

        col.addView(button("3. Make it harder to uninstall", v -> {
            Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent());
            i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "Stops InstaBlock from being uninstalled in a weak moment. You can turn this "
                            + "off later in Settings \u2192 Security \u2192 Device admin apps.");
            startActivity(i);
        }));
        col.addView(hint("Optional. To remove InstaBlock later, first turn it off in "
                + "Settings \u2192 Security & privacy \u2192 More \u2192 Device admin apps."));

        col.addView(button("4. Keep it running (battery)", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            }
        }));
        col.addView(hint("Stops Motorola's battery saver from killing the blocker."));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(col);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean serviceOn = isServiceEnabled();
        boolean adminOn = ((DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE))
                .isAdminActive(adminComponent());
        boolean batteryOk = ((PowerManager) getSystemService(POWER_SERVICE))
                .isIgnoringBatteryOptimizations(getPackageName());
        String instagram = Blocklist.findInstalledBlockedApp(getPackageManager());

        StringBuilder sb = new StringBuilder();
        sb.append(serviceOn ? "\u2705 Blocker is ON" : "\u274C Blocker is OFF \u2014 do step 1");
        sb.append('\n').append(adminOn ? "\u2705 Uninstall protection on" : "\u2B1C Uninstall protection off");
        sb.append('\n').append(batteryOk ? "\u2705 Battery saver won't stop it" : "\u2B1C Battery saver may stop it");
        sb.append('\n').append(instagram == null ? "\u2705 Instagram not installed" : "\u274C Instagram is installed");
        status.setText(sb);
        uninstallButton.setVisibility(instagram == null ? View.GONE : View.VISIBLE);
    }

    private boolean isServiceEnabled() {
        String enabled = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        ComponentName cn = new ComponentName(this, BlockerService.class);
        return enabled.contains(cn.flattenToString()) || enabled.contains(cn.flattenToShortString());
    }

    private ComponentName adminComponent() {
        return new ComponentName(this, AdminReceiver.class);
    }

    private TextView text(String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        return t;
    }

    private TextView hint(String s) {
        TextView t = text(s, 13);
        t.setAlpha(0.7f);
        t.setPadding(dp(4), 0, dp(4), dp(16));
        return t;
    }

    private Button button(String label, View.OnClickListener onClick) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(onClick);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
