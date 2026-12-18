package com.mehul.instablock;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

/** Device admin: Android won't uninstall InstaBlock until this is turned off first. */
public class AdminReceiver extends DeviceAdminReceiver {
    @Override
    public CharSequence onDisableRequested(Context context, Intent intent) {
        return "Turning this off lets InstaBlock be uninstalled. Sure you want Instagram back?";
    }
}
