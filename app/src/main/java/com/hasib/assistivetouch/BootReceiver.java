package com.hasib.assistivetouch;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {

            boolean autoStart =
                    SettingsManager.isAutoStartEnabled(context);

            boolean overlay =
                    Settings.canDrawOverlays(context);

            if (autoStart && overlay) {

                Intent service = new Intent(
                        context,
                        FloatingService.class
                );

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                    context.startForegroundService(service);

                } else {

                    context.startService(service);
                }
            }
        }
    }
}
