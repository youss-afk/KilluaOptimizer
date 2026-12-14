package com.killua.optimizer;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "killua_opt_prefs";
    private static final String KEY_RAM = "sw_ram";
    private static final String KEY_ANIM = "sw_anim";
    private static final String KEY_GPU = "sw_gpu";
    private static final String KEY_TOUCH = "sw_touch";
    private static final String PKG_FF = "com.dts.freefireth";
    private static final String PKG_FF_MAX = "com.dts.freefiremax";

    private Switch swRam, swAnim, swGpu, swTouch;
    private TextView tvRamStats, tvRamPercent, tvStatus;
    private ProgressBar ramBar;
    private Handler handler;
    private Runnable ramUpdater;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        buildUi();
        loadPrefs();
        updateRamStats();

        handler = new Handler(Looper.getMainLooper());
        ramUpdater = new Runnable() {
            @Override
            public void run() {
                updateRamStats();
                handler.postDelayed(this, 2000);
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (handler != null && ramUpdater != null) {
            handler.post(ramUpdater);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (handler != null && ramUpdater != null) {
            handler.removeCallbacks(ramUpdater);
        }
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()
        );
    }

    private GradientDrawable cardBg(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(radiusDp));
        gd.setStroke(dp(1), strokeColor);
        return gd;
    }

    private Switch createToggleRow(LinearLayout parent, String label, String prefKey) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#1E293B"), 10));
        row.setPadding(dp(16), dp(9), dp(14), dp(9));
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rLp.topMargin = dp(8);
        row.setLayoutParams(rLp);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.parseColor("#E2E8F0"));
        tv.setTextSize(15);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(this);
        sw.setScaleX(1.15f);
        sw.setScaleY(1.15f);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                        .edit().putBoolean(prefKey, isChecked).apply();
            }
        });

        row.addView(tv);
        row.addView(sw);
        parent.addView(row);
        return sw;
    }

    private void buildUi() {
        LinearLayout backdrop = new LinearLayout(this);
        backdrop.setOrientation(LinearLayout.VERTICAL);
        backdrop.setGravity(Gravity.CENTER);
        backdrop.setBackgroundColor(Color.parseColor("#050811"));
        backdrop.setPadding(dp(12), dp(10), dp(12), dp(10));

        // Fullscreen panel with tight grouped content inside
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setBackground(cardBg(Color.parseColor("#0B1120"), Color.parseColor("#1E40AF"), 16));
        panel.setPadding(dp(36), dp(16), dp(36), dp(16));
        panel.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT
        ));

        // Header
        TextView tvTitle = new TextView(this);
        tvTitle.setText("⚡ S O KILLUA OPTIMIZER");
        tvTitle.setTextColor(Color.parseColor("#E6F4FF"));
        tvTitle.setTextSize(22);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        panel.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText("PAINEL GODSPEED  •  FREE FIRE");
        tvSub.setTextColor(Color.parseColor("#38BDF8"));
        tvSub.setTextSize(12);
        tvSub.setTypeface(Typeface.DEFAULT_BOLD);
        tvSub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subLp.bottomMargin = dp(10);
        tvSub.setLayoutParams(subLp);
        panel.addView(tvSub);

        // RAM Bar
        LinearLayout ramCard = new LinearLayout(this);
        ramCard.setOrientation(LinearLayout.VERTICAL);
        ramCard.setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#1E3A5F"), 10));
        ramCard.setPadding(dp(14), dp(9), dp(14), dp(9));

        LinearLayout ramTop = new LinearLayout(this);
        ramTop.setOrientation(LinearLayout.HORIZONTAL);
        tvRamStats = new TextView(this);
        tvRamStats.setTextColor(Color.parseColor("#CBD5E1"));
        tvRamStats.setTextSize(13);
        tvRamStats.setTypeface(Typeface.DEFAULT_BOLD);
        tvRamStats.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvRamPercent = new TextView(this);
        tvRamPercent.setTextColor(Color.parseColor("#38BDF8"));
        tvRamPercent.setTextSize(13);
        tvRamPercent.setTypeface(Typeface.DEFAULT_BOLD);

        ramTop.addView(tvRamStats);
        ramTop.addView(tvRamPercent);
        ramCard.addView(ramTop);

        ramBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        ramBar.setMax(100);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(8)
        );
        barLp.topMargin = dp(5);
        ramBar.setLayoutParams(barLp);
        ramCard.addView(ramBar);
        panel.addView(ramCard);

        // 4 Portuguese Toggles (tightly grouped)
        swRam = createToggleRow(panel, "  Limpar RAM", KEY_RAM);
        swAnim = createToggleRow(panel, "  Animação 0x", KEY_ANIM);
        swGpu = createToggleRow(panel, "  Forçar GPU / Desempenho", KEY_GPU);
        swTouch = createToggleRow(panel, "  Resposta de Toque", KEY_TOUCH);

        // Action Buttons Row
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        brLp.topMargin = dp(12);
        btnRow.setLayoutParams(brLp);

        TextView btnOpt = new TextView(this);
        btnOpt.setText("⚡ OTIMIZAR");
        btnOpt.setTextColor(Color.WHITE);
        btnOpt.setTextSize(15);
        btnOpt.setTypeface(Typeface.DEFAULT_BOLD);
        btnOpt.setGravity(Gravity.CENTER);
        btnOpt.setBackground(cardBg(Color.parseColor("#0284C7"), Color.parseColor("#38BDF8"), 12));
        btnOpt.setPadding(dp(12), dp(13), dp(12), dp(13));
        LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        oLp.rightMargin = dp(10);
        btnOpt.setLayoutParams(oLp);
        btnOpt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyAndLaunch(false);
            }
        });

        TextView btnPlay = new TextView(this);
        btnPlay.setText("🔥 ABRIR FREE FIRE");
        btnPlay.setTextColor(Color.WHITE);
        btnPlay.setTextSize(15);
        btnPlay.setTypeface(Typeface.DEFAULT_BOLD);
        btnPlay.setGravity(Gravity.CENTER);
        btnPlay.setBackground(cardBg(Color.parseColor("#1D4ED8"), Color.parseColor("#60A5FA"), 12));
        btnPlay.setPadding(dp(12), dp(13), dp(12), dp(13));
        btnPlay.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.15f));
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyAndLaunch(true);
            }
        });

        btnRow.addView(btnOpt);
        btnRow.addView(btnPlay);
        panel.addView(btnRow);

        // Compact Status Line
        tvStatus = new TextView(this);
        tvStatus.setText("Pronto para otimizar.");
        tvStatus.setTextColor(Color.parseColor("#94A3B8"));
        tvStatus.setTextSize(12);
        tvStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        stLp.topMargin = dp(10);
        tvStatus.setLayoutParams(stLp);
        panel.addView(tvStatus);

        backdrop.addView(panel);
        setContentView(backdrop);
    }

    private void loadPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        swRam.setChecked(prefs.getBoolean(KEY_RAM, true));
        swAnim.setChecked(prefs.getBoolean(KEY_ANIM, true));
        swGpu.setChecked(prefs.getBoolean(KEY_GPU, true));
        swTouch.setChecked(prefs.getBoolean(KEY_TOUCH, true));
    }

    private void updateRamStats() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long totalMb = mi.totalMem / (1024L * 1024L);
        long availMb = mi.availMem / (1024L * 1024L);
        long usedMb = totalMb - availMb;
        int pct = totalMb > 0 ? (int) ((usedMb * 100L) / totalMb) : 0;

        tvRamStats.setText(String.format(Locale.US, "RAM: %d / %d MB (Livre: %d MB)", usedMb, totalMb, availMb));
        tvRamPercent.setText(pct + "%");
        ramBar.setProgress(pct);
    }

    private void applyAndLaunch(boolean launchGame) {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo before = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(before);

        PackageManager pm = getPackageManager();
        int killed = 0;

        // 1. Limpar RAM
        if (swRam.isChecked()) {
            List<ApplicationInfo> apps = pm.getInstalledApplications(0);
            for (ApplicationInfo app : apps) {
                String p = app.packageName;
                if (p.equals(getPackageName())
                        || p.equals("com.killua.launcher")
                        || p.equals("com.android.systemui")
                        || p.equals(PKG_FF)
                        || p.equals(PKG_FF_MAX)) {
                    continue;
                }
                try {
                    am.killBackgroundProcesses(p);
                    killed++;
                } catch (Throwable ignored) {
                }
            }
            clearDir(getCacheDir());
            System.gc();
        }

        // 2. Animação 0x
        float animScale = swAnim.isChecked() ? 0.0f : 1.0f;
        try {
            Settings.Global.putFloat(getContentResolver(), Settings.Global.WINDOW_ANIMATION_SCALE, animScale);
            Settings.Global.putFloat(getContentResolver(), Settings.Global.TRANSITION_ANIMATION_SCALE, animScale);
            Settings.Global.putFloat(getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, animScale);
        } catch (Throwable ignored) {
        }

        // 3. Forçar GPU / Desempenho
        if (swGpu.isChecked()) {
            try {
                Settings.Global.putInt(getContentResolver(), "force_gpu_rendering", 1);
            } catch (Throwable ignored) {
            }
        }

        // 4. Resposta de Toque
        if (swTouch.isChecked()) {
            try {
                Settings.Secure.putInt(getContentResolver(), "long_press_timeout", 250);
            } catch (Throwable ignored) {
            }
        }

        ActivityManager.MemoryInfo after = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(after);
        long freedMb = Math.max(0L, (after.availMem - before.availMem) / (1024L * 1024L));
        updateRamStats();

        tvStatus.setText(String.format(Locale.US,
                "✓ Otimizado! +%d MB livres • %d processos encerrados", freedMb, killed));
        tvStatus.setTextColor(Color.parseColor("#38BDF8"));

        if (launchGame) {
            Intent launch = pm.getLaunchIntentForPackage(PKG_FF);
            if (launch == null) {
                launch = pm.getLaunchIntentForPackage(PKG_FF_MAX);
            }
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            } else {
                Toast.makeText(this, "Free Fire não está instalado ainda!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void clearDir(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (f.isDirectory()) clearDir(f);
            f.delete();
        }
    }
}
