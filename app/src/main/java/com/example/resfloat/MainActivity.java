package com.example.resfloat;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this); l.setOrientation(1); l.setPadding(28,36,28,28); l.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = new TextView(this); title.setText("CatRes Float\nResolution & DPI overlay"); title.setTextSize(22); title.setGravity(Gravity.CENTER); l.addView(title);
        TextView info = new TextView(this); info.setText("Root (KernelSU/SU) diperlukan. Beri izin tampil di atas aplikasi lain agar panel bisa digunakan di dalam game."); info.setTextSize(16); info.setPadding(0,24,0,24); l.addView(info);
        Button permission = new Button(this); permission.setText("Izinkan floating window"); permission.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())))); l.addView(permission);
        Button start = new Button(this); start.setText("Tampilkan panel floating"); start.setOnClickListener(v -> { if (Settings.canDrawOverlays(this)) startService(new Intent(this, FloatService.class)); else permission.performClick(); }); l.addView(start);
        Button stop = new Button(this); stop.setText("Tutup panel"); stop.setOnClickListener(v -> stopService(new Intent(this, FloatService.class))); l.addView(stop);
        setContentView(l);
    }
}
