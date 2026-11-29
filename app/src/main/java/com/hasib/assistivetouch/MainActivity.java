package com.hasib.assistivetouch;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    private LinearLayout root;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        buildInterface();
    }

    private void buildInterface() {

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);

        root.setBackgroundColor(0xFFF5F6FA);

        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("AssistiveTouch");
        title.setTextSize(28);
        title.setTextColor(0xFF172033);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 8);

        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Android, made easier.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF777777);
        subtitle.setGravity(Gravity.CENTER);

        root.addView(subtitle);

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(0xFF333333);
        status.setPadding(0, 28, 0, 20);

        root.addView(status);

        addButton("Grant Overlay Permission", () -> {

            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );

            startActivity(intent);
        });

        addButton("Enable Accessibility Service", () -> {

            Intent intent = new Intent(
                    Settings.ACTION_ACCESSIBILITY_SETTINGS
            );

            startActivity(intent);
        });

        Switch autoStart = new Switch(this);
        autoStart.setText("Start automatically after reboot");
        autoStart.setTextColor(0xFF222222);
        autoStart.setTextSize(15);
        autoStart.setChecked(
                SettingsManager.isAutoStartEnabled(this)
        );

        autoStart.setPadding(0, 20, 0, 20);

        autoStart.setOnCheckedChangeListener((button, checked) ->
                SettingsManager.setAutoStart(this, checked)
        );

        root.addView(autoStart);

        addButton("Start AssistiveTouch", () -> startAssistive());

        addButton("Stop AssistiveTouch", () -> {

            stopService(new Intent(
                    this, FloatingService.class
            ));

            updateStatus();
        });

        TextView info = new TextView(this);

        info.setText(
                "\nHow to use:\n\n" +
                "1. Grant overlay permission.\n" +
                "2. Enable Accessibility Service.\n" +
                "3. Start AssistiveTouch.\n" +
                "4. Double tap the floating button.\n\n" +
                "The Accessibility Menu will be triggered " +
                "using a two-finger upward gesture."
        );

        info.setTextSize(14);
        info.setTextColor(0xFF666666);
        info.setPadding(0, 28, 0, 20);

        root.addView(info);

        setContentView(scroll);

        updateStatus();
    }

    private void addButton(String text, Runnable action) {

        Button button = new Button(this);

        button.setText(text);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1, -2
                );

        params.setMargins(0, 10, 0, 10);

        root.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    private void startAssistive() {

        if (!Settings.canDrawOverlays(this)) {

            Toast.makeText(
                    this,
                    "Please grant overlay permission first.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Intent service = new Intent(
                this, FloatingService.class
        );

        startForegroundService(service);

        Toast.makeText(
                this,
                "AssistiveTouch started.",
                Toast.LENGTH_SHORT
        ).show();

        updateStatus();
    }

    private void updateStatus() {

        boolean overlay = Settings.canDrawOverlays(this);

        boolean accessibility =
                TouchAccessibilityService.isEnabled(this);

        String message =
                "Overlay permission: " +
                (overlay ? "Granted" : "Not granted") +
                "\nAccessibility Service: " +
                (accessibility ? "Enabled" : "Disabled");

        status.setText(message);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (status != null) {
            updateStatus();
        }
    }
}
