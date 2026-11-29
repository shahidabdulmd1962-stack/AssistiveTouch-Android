package com.hasib.assistivetouch;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {

    private static final String PREFS = "assistive_settings";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(
                PREFS, Context.MODE_PRIVATE
        );
    }

    public static boolean isAutoStartEnabled(Context context) {
        return getPrefs(context).getBoolean("auto_start", true);
    }

    public static void setAutoStart(Context context, boolean enabled) {
        getPrefs(context).edit()
                .putBoolean("auto_start", enabled)
                .apply();
    }

    public static int getButtonSize(Context context) {
        return getPrefs(context).getInt("button_size", 56);
    }

    public static int getOpacity(Context context) {
        return getPrefs(context).getInt("opacity", 75);
    }

    public static void setOpacity(Context context, int opacity) {
        getPrefs(context).edit()
                .putInt("opacity", opacity)
                .apply();
    }
}
