package io.github.lililihe.litecar;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements LocationListener {
    private final Handler handler = new Handler();
    private TextView clockView;
    private TextView dateView;
    private TextView speedView;
    private LinearLayout root;
    private boolean night;
    private float brightness = 0.8f;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            Date now = new Date();
            clockView.setText(new SimpleDateFormat("HH:mm", Locale.CHINA).format(now));
            dateView.setText(new SimpleDateFormat("yyyy年M月d日 EEEE", Locale.CHINA).format(now));
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        SharedPreferences prefs = getSharedPreferences("litecar", MODE_PRIVATE);
        night = prefs.getBoolean("night", true);
        brightness = prefs.getFloat("brightness", 0.8f);
        applyBrightness();
        buildUi();
        applyTheme();
        startLocation();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private Button bigButton(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(24);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(92), 1);
        params.setMargins(dp(6), dp(6), dp(6), dp(6));
        button.setLayoutParams(params);
        return button;
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout timeBox = new LinearLayout(this);
        timeBox.setOrientation(LinearLayout.VERTICAL);
        clockView = new TextView(this);
        clockView.setTextSize(72);
        clockView.setGravity(Gravity.CENTER);
        dateView = new TextView(this);
        dateView.setTextSize(20);
        dateView.setGravity(Gravity.CENTER);
        timeBox.addView(clockView);
        timeBox.addView(dateView);
        top.addView(timeBox, new LinearLayout.LayoutParams(0, -2, 1.35f));

        LinearLayout speedBox = new LinearLayout(this);
        speedBox.setOrientation(LinearLayout.VERTICAL);
        speedBox.setGravity(Gravity.CENTER);
        speedView = new TextView(this);
        speedView.setText("--");
        speedView.setTextSize(72);
        speedView.setGravity(Gravity.CENTER);
        TextView unit = new TextView(this);
        unit.setText("km/h  GPS车速");
        unit.setTextSize(18);
        unit.setGravity(Gravity.CENTER);
        speedBox.addView(speedView);
        speedBox.addView(unit);
        top.addView(speedBox, new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(top, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout row1 = new LinearLayout(this);
        row1.addView(bigButton("导航", new View.OnClickListener() {
            @Override public void onClick(View v) { openFirst(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")), "未找到导航应用"); }
        }));
        row1.addView(bigButton("音乐", new View.OnClickListener() {
            @Override public void onClick(View v) { openFirst(new Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER), "未找到音乐应用"); }
        }));
        row1.addView(bigButton("电话", new View.OnClickListener() {
            @Override public void onClick(View v) { openFirst(new Intent(Intent.ACTION_DIAL), "未找到电话应用"); }
        }));
        row1.addView(bigButton("全部应用", new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, AppsActivity.class)); }
        }));
        root.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.addView(bigButton("亮度 −", new View.OnClickListener() {
            @Override public void onClick(View v) { changeBrightness(-0.15f); }
        }));
        row2.addView(bigButton("亮度 +", new View.OnClickListener() {
            @Override public void onClick(View v) { changeBrightness(0.15f); }
        }));
        row2.addView(bigButton("日间 / 夜间", new View.OnClickListener() {
            @Override public void onClick(View v) {
                night = !night;
                getSharedPreferences("litecar", MODE_PRIVATE).edit().putBoolean("night", night).apply();
                applyTheme();
            }
        }));
        row2.addView(bigButton("系统设置", new View.OnClickListener() {
            @Override public void onClick(View v) { openFirst(new Intent(Settings.ACTION_SETTINGS), "无法打开系统设置"); }
        }));
        root.addView(row2);
        setContentView(root);
    }

    private void applyTheme() {
        int bg = night ? Color.rgb(8, 15, 24) : Color.rgb(238, 243, 247);
        int fg = night ? Color.WHITE : Color.rgb(18, 32, 45);
        root.setBackgroundColor(bg);
        setTextColor(root, fg);
    }

    private void setTextColor(View view, int color) {
        if (view instanceof TextView && !(view instanceof Button)) {
            ((TextView) view).setTextColor(color);
        }
        if (view instanceof LinearLayout) {
            LinearLayout layout = (LinearLayout) view;
            for (int i = 0; i < layout.getChildCount(); i++) setTextColor(layout.getChildAt(i), color);
        }
    }

    private void openFirst(Intent intent, String error) {
        try {
            if (intent.resolveActivity(getPackageManager()) == null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            } else {
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        }
    }

    private void changeBrightness(float delta) {
        brightness = Math.max(0.1f, Math.min(1f, brightness + delta));
        getSharedPreferences("litecar", MODE_PRIVATE).edit().putFloat("brightness", brightness).apply();
        applyBrightness();
    }

    private void applyBrightness() {
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.screenBrightness = brightness;
        getWindow().setAttributes(params);
    }

    private void startLocation() {
        if (Build.VERSION.SDK_INT >= 23 &&
                checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 7);
            return;
        }
        try {
            LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (manager != null && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this);
            }
        } catch (Exception ignored) {
            speedView.setText("--");
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 7 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startLocation();
    }

    @Override protected void onResume() {
        super.onResume();
        handler.post(ticker);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }

    @Override protected void onDestroy() {
        try {
            LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (manager != null) manager.removeUpdates(this);
        } catch (Exception ignored) { }
        super.onDestroy();
    }

    @Override public void onLocationChanged(Location location) {
        if (location != null && location.hasSpeed()) {
            speedView.setText(String.valueOf(Math.round(location.getSpeed() * 3.6f)));
        }
    }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) { speedView.setText("--"); }
    @Override public void onBackPressed() { /* Launcher: stay on home screen. */ }
}
