package com.hasib.assistivetouch;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Toast;

public class TouchAccessibilityService
        extends AccessibilityService {

    private static TouchAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(
            android.view.accessibility.AccessibilityEvent event
    ) {
        // No screen content is collected.
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    public static boolean isEnabled(Context context) {

        String enabledServices = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );

        if (enabledServices == null) {
            return false;
        }

        android.content.ComponentName component =
                new android.content.ComponentName(
                        context,
                        TouchAccessibilityService.class
                );

        return enabledServices.contains(
                component.flattenToString()
        );
    }

    public static void triggerMenu() {

        if (instance == null) {
            return;
        }

        instance.performMenuGesture();
    }

    private void performMenuGesture() {

        final float density = getResources()
                .getDisplayMetrics().density;

        final int width = getResources()
                .getDisplayMetrics().widthPixels;

        final int height = getResources()
                .getDisplayMetrics().heightPixels;

        float startY = height - (2 * density);
        float endY = height * 0.68f;

        Path leftFinger = new Path();

        leftFinger.moveTo(width * 0.40f, startY);
        leftFinger.lineTo(width * 0.40f, endY);

        Path rightFinger = new Path();

        rightFinger.moveTo(width * 0.60f, startY);
        rightFinger.lineTo(width * 0.60f, endY);

        GestureDescription.StrokeDescription leftStroke =
                new GestureDescription.StrokeDescription(
                        leftFinger, 0, 400
                );

        GestureDescription.StrokeDescription rightStroke =
                new GestureDescription.StrokeDescription(
                        rightFinger, 0, 400
                );

        GestureDescription gesture =
                new GestureDescription.Builder()
                        .addStroke(leftStroke)
                        .addStroke(rightStroke)
                        .build();

        boolean dispatched = dispatchGesture(
                gesture,
                new GestureDescription.GestureResultCallback() {

                    @Override
                    public void onCompleted(
                            GestureDescription gestureDescription
                    ) {
                        super.onCompleted(gestureDescription);
                    }

                    @Override
                    public void onCancelled(
                            GestureDescription gestureDescription
                    ) {
                        super.onCancelled(gestureDescription);

                        Toast.makeText(
                                TouchAccessibilityService.this,
                                "Gesture was cancelled.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                new Handler(Looper.getMainLooper())
        );

        if (!dispatched) {

            Toast.makeText(
                    this,
                    "Unable to dispatch gesture.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
