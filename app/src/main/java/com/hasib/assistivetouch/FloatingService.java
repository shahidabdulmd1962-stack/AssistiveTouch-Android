package com.hasib.assistivetouch;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;

public class FloatingService extends Service {

    private WindowManager windowManager;
    private TextView floatingButton;
    private WindowManager.LayoutParams params;

    private long lastTapTime = 0;

    private float downX, downY;
    private int initialX, initialY;

    private boolean moved = false;

    private final int NOTIFICATION_ID = 101;
    private final String CHANNEL_ID = "assistive_channel";

    @Override
    public void onCreate() {
        super.onCreate();

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());

        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }

        windowManager = (WindowManager)
                getSystemService(WINDOW_SERVICE);

        createFloatingButton();
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "AssistiveTouch",
                            NotificationManager.IMPORTANCE_LOW
                    );

            channel.setDescription(
                    "Keeps the floating AssistiveTouch button active."
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    private Notification createNotification() {

        Intent intent = new Intent(this, MainActivity.class);

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
                );

        return new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("AssistiveTouch is active")
                .setContentText("Double tap the floating button.")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    private void createFloatingButton() {

        floatingButton = new TextView(this);

        floatingButton.setText("✥");
        floatingButton.setTextSize(29);
        floatingButton.setTextColor(0xFFFFFFFF);
        floatingButton.setGravity(Gravity.CENTER);

        GradientDrawable background =
                new GradientDrawable();

        background.setShape(GradientDrawable.OVAL);
        background.setColor(0xCC252A35);
        background.setStroke(2, 0x66FFFFFF);

        floatingButton.setBackground(background);

        floatingButton.setAlpha(
                SettingsManager.getOpacity(this) / 100f
        );

        int size = (int) (
                SettingsManager.getButtonSize(this) *
                getResources().getDisplayMetrics().density
        );

        params = new WindowManager.LayoutParams(
                size,
                size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.LEFT;

        params.x = 0;
        params.y = 300;

        floatingButton.setOnTouchListener(
                new View.OnTouchListener() {

            @Override
            public boolean onTouch(View view, MotionEvent event) {

                switch (event.getAction()) {

                    case MotionEvent.ACTION_DOWN:

                        downX = event.getRawX();
                        downY = event.getRawY();

                        initialX = params.x;
                        initialY = params.y;

                        moved = false;

                        return true;

                    case MotionEvent.ACTION_MOVE:

                        float dx = event.getRawX() - downX;
                        float dy = event.getRawY() - downY;

                        float distance =
                                Math.abs(dx) + Math.abs(dy);

                        if (distance > 10) {
                            moved = true;
                        }

                        if (moved) {

                            params.x = initialX + (int) dx;
                            params.y = initialY + (int) dy;

                            windowManager.updateViewLayout(
                                    floatingButton, params
                            );
                        }

                        return true;

                    case MotionEvent.ACTION_UP:

                        if (!moved) {

                            long currentTime =
                                    SystemClock.elapsedRealtime();

                            if (currentTime - lastTapTime < 350) {

                                lastTapTime = 0;

                                TouchAccessibilityService.triggerMenu();

                            } else {

                                lastTapTime = currentTime;
                            }
                        }

                        return true;
                }

                return false;
            }
        });

        windowManager.addView(floatingButton, params);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {

        if (floatingButton != null && windowManager != null) {

            try {
                windowManager.removeView(floatingButton);
            } catch (Exception ignored) {
            }
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
