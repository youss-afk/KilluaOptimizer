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
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "killua_opt_prefs";
    private static final String KEY_PROFILE = "profile";
    private static final String PKG_FF = "com.dts.freefireth";
    private static final String PKG_FF_MAX = "com.dts.freefiremax";

    private int selectedProfile = 0; // 0 = Godspeed, 1 = Balanced, 2 = Safe
    private TextView tvRamStats, tvRamPercent, tvLog, tvBoostBtn, tvPlayBtn, tvPlayMaxBtn;
    private TextView[] profileCards = new TextView[3];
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

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        selectedProfile = prefs.getInt(KEY_PROFILE, 0);

        buildUi();
        updateProfileUi();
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

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#080D1A"));
        root.setPadding(dp(20), dp(14), dp(20), dp(14));

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleCol.setLayoutParams(tcLp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("⚡ S O KILLUA OPTIMIZER");
        tvTitle.setTextColor(Color.parseColor("#E6F4FF"));
        tvTitle.setTextSize(22);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);

        TextView tvSub = new TextView(this);
        tvSub.setText("GODSPEED EDITION  •  FREE FIRE BOOSTER");
        tvSub.setTextColor(Color.parseColor("#38BDF8"));
        tvSub.setTextSize(12);
        tvSub.setTypeface(Typeface.DEFAULT_BOLD);

        titleCol.addView(tvTitle);
        titleCol.addView(tvSub);
        header.addView(titleCol);
        root.addView(header);

        // Main 2-column body
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        );
        bodyLp.topMargin = dp(12);
        body.setLayoutParams(bodyLp);

        // Left column: RAM Monitor + Profiles
        LinearLayout leftCol = new LinearLayout(this);
        leftCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.15f);
        leftLp.rightMargin = dp(14);
        leftCol.setLayoutParams(leftLp);

        // RAM Card
        LinearLayout ramCard = new LinearLayout(this);
        ramCard.setOrientation(LinearLayout.VERTICAL);
        ramCard.setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#1E3A5F"), 12));
        ramCard.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout ramTop = new LinearLayout(this);
        ramTop.setOrientation(LinearLayout.HORIZONTAL);
        tvRamStats = new TextView(this);
        tvRamStats.setTextColor(Color.parseColor("#E2E8F0"));
        tvRamStats.setTextSize(13);
        tvRamStats.setTypeface(Typeface.DEFAULT_BOLD);
        tvRamStats.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvRamPercent = new TextView(this);
        tvRamPercent.setTextColor(Color.parseColor("#38BDF8"));
        tvRamPercent.setTextSize(14);
        tvRamPercent.setTypeface(Typeface.DEFAULT_BOLD);

        ramTop.addView(tvRamStats);
        ramTop.addView(tvRamPercent);
        ramCard.addView(ramTop);

        ramBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        ramBar.setMax(100);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(10)
        );
        barLp.topMargin = dp(8);
        ramBar.setLayoutParams(barLp);
        ramCard.addView(ramBar);
        leftCol.addView(ramCard);

        // Profile Label
        TextView tvProfLbl = new TextView(this);
        tvProfLbl.setText("PERFORMANCE PROFILE");
        tvProfLbl.setTextColor(Color.parseColor("#94A3B8"));
        tvProfLbl.setTextSize(11);
        tvProfLbl.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        plLp.topMargin = dp(12);
        plLp.bottomMargin = dp(6);
        tvProfLbl.setLayoutParams(plLp);
        leftCol.addView(tvProfLbl);

        // Profiles Row
        LinearLayout profRow = new LinearLayout(this);
        profRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] titles = {
                "⚡ GODSPEED\nMax FPS • 0x Anim",
                "⚖ BALANCED\nSmooth • 0.5x Anim",
                "🛡 SAFE\nLight Clean • 1x"
        };
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView card = new TextView(this);
            card.setText(titles[i]);
            card.setTextColor(Color.WHITE);
            card.setTextSize(12);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(8), dp(12), dp(8), dp(12));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) cLp.rightMargin = dp(8);
            card.setLayoutParams(cLp);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedProfile = idx;
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                            .edit().putInt(KEY_PROFILE, idx).apply();
                    updateProfileUi();
                }
            });
            profileCards[i] = card;
            profRow.addView(card);
        }
        leftCol.addView(profRow);

        // Log Box
        ScrollView logScroll = new ScrollView(this);
        LinearLayout.LayoutParams lsLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        );
        lsLp.topMargin = dp(12);
        logScroll.setLayoutParams(lsLp);
        logScroll.setBackground(cardBg(Color.parseColor("#0B1120"), Color.parseColor("#1E293B"), 10));
        logScroll.setPadding(dp(12), dp(10), dp(12), dp(10));

        tvLog = new TextView(this);
        tvLog.setText("Ready. Select a profile and tap Boost or Play Free Fire.");
        tvLog.setTextColor(Color.parseColor("#94A3B8"));
        tvLog.setTextSize(12);
        logScroll.addView(tvLog);
        leftCol.addView(logScroll);

        body.addView(leftCol);

        // Right column: Action Buttons
        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        rightCol.setGravity(Gravity.CENTER_VERTICAL);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.85f));

        tvBoostBtn = new TextView(this);
        tvBoostBtn.setText("⚡  BOOST RAM & SYSTEM");
        tvBoostBtn.setTextColor(Color.WHITE);
        tvBoostBtn.setTextSize(15);
        tvBoostBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tvBoostBtn.setGravity(Gravity.CENTER);
        tvBoostBtn.setBackground(cardBg(Color.parseColor("#0284C7"), Color.parseColor("#38BDF8"), 14));
        tvBoostBtn.setPadding(dp(16), dp(20), dp(16), dp(20));
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        bbLp.bottomMargin = dp(12);
        tvBoostBtn.setLayoutParams(bbLp);
        tvBoostBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runOptimization(null);
            }
        });
        rightCol.addView(tvBoostBtn);

        tvPlayBtn = new TextView(this);
        tvPlayBtn.setText("🔥  BOOST & PLAY FREE FIRE");
        tvPlayBtn.setTextColor(Color.WHITE);
        tvPlayBtn.setTextSize(15);
        tvPlayBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tvPlayBtn.setGravity(Gravity.CENTER);
        tvPlayBtn.setBackground(cardBg(Color.parseColor("#1D4ED8"), Color.parseColor("#60A5FA"), 14));
        tvPlayBtn.setPadding(dp(16), dp(20), dp(16), dp(20));
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        pbLp.bottomMargin = dp(10);
        tvPlayBtn.setLayoutParams(pbLp);
        tvPlayBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runOptimization(PKG_FF);
            }
        });
        rightCol.addView(tvPlayBtn);

        tvPlayMaxBtn = new TextView(this);
        tvPlayMaxBtn.setText("⚡  BOOST & PLAY FREE FIRE MAX");
        tvPlayMaxBtn.setTextColor(Color.parseColor("#E0F2FE"));
        tvPlayMaxBtn.setTextSize(13);
        tvPlayMaxBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tvPlayMaxBtn.setGravity(Gravity.CENTER);
        tvPlayMaxBtn.setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#38BDF8"), 12));
        tvPlayMaxBtn.setPadding(dp(14), dp(14), dp(14), dp(14));
        tvPlayMaxBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runOptimization(PKG_FF_MAX);
            }
        });
        rightCol.addView(tvPlayMaxBtn);

        body.addView(rightCol);
        root.addView(body);
        setContentView(root);
    }

    private void updateProfileUi() {
        for (int i = 0; i < 3; i++) {
            if (i == selectedProfile) {
                profileCards[i].setBackground(cardBg(Color.parseColor("#0369A1"), Color.parseColor("#38BDF8"), 10));
                profileCards[i].setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                profileCards[i].setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#1E293B"), 10));
                profileCards[i].setTypeface(Typeface.DEFAULT);
            }
        }
    }

    private void updateRamStats() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long totalMb = mi.totalMem / (1024L * 1024L);
        long availMb = mi.availMem / (1024L * 1024L);
        long usedMb = totalMb - availMb;
        int pct = totalMb > 0 ? (int) ((usedMb * 100L) / totalMb) : 0;

        tvRamStats.setText(String.format(Locale.US, "RAM: %d MB / %d MB (Free: %d MB)", usedMb, totalMb, availMb));
        tvRamPercent.setText(pct + "%");
        ramBar.setProgress(pct);
    }

    private void runOptimization(final String targetPkg) {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo before = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(before);

        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(0);
        int killedCount = 0;

        if (selectedProfile != 2) { // Godspeed or Balanced
            for (ApplicationInfo app : apps) {
                String p = app.packageName;
                if (p.equals(getPackageName())
                        || p.equals("com.killua.launcher")
                        || p.equals("com.android.systemui")
                        || p.equals(PKG_FF)
                        || p.equals(PKG_FF_MAX)) {
                    continue;
                }
                if ((app.flags & ApplicationInfo.FLAG_SYSTEM) == 0 || selectedProfile == 0) {
                    try {
                        am.killBackgroundProcesses(p);
                        killedCount++;
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        // Clear own cache
        clearDir(getCacheDir());
        System.gc();

        // Apply animation scale if WRITE_SECURE_SETTINGS is available
        String animStatus = "Skipped (no permission)";
        float scale = selectedProfile == 0 ? 0.0f : (selectedProfile == 1 ? 0.5f : 1.0f);
        try {
            Settings.Global.putFloat(getContentResolver(), Settings.Global.WINDOW_ANIMATION_SCALE, scale);
            Settings.Global.putFloat(getContentResolver(), Settings.Global.TRANSITION_ANIMATION_SCALE, scale);
            Settings.Global.putFloat(getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, scale);
            animStatus = scale + "x";
        } catch (Throwable ignored) {
        }

        ActivityManager.MemoryInfo after = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(after);
        long freedMb = Math.max(0L, (after.availMem - before.availMem) / (1024L * 1024L));
        updateRamStats();

        String profileName = selectedProfile == 0 ? "GODSPEED" : (selectedProfile == 1 ? "BALANCED" : "SAFE");
        StringBuilder sb = new StringBuilder();
        sb.append("[✓] Profile: ").append(profileName).append("\n");
        sb.append("[✓] Background processes cleared: ").append(killedCount).append("\n");
        sb.append("[✓] RAM Freed: +").append(freedMb).append(" MB\n");
        sb.append("[✓] System Animation Scale: ").append(animStatus).append("\n");

        if (targetPkg != null) {
            Intent launch = pm.getLaunchIntentForPackage(targetPkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                sb.append("[✓] Launching ").append(targetPkg.equals(PKG_FF_MAX) ? "Free Fire MAX..." : "Free Fire...");
                tvLog.setText(sb.toString());
                tvLog.setTextColor(Color.parseColor("#38BDF8"));
                startActivity(launch);
            } else {
                sb.append("[!] Game not installed yet (").append(targetPkg).append(")");
                tvLog.setText(sb.toString());
                tvLog.setTextColor(Color.parseColor("#FBBF24"));
                Toast.makeText(this, "Free Fire is not installed yet!", Toast.LENGTH_SHORT).show();
            }
        } else {
            tvLog.setText(sb.toString());
            tvLog.setTextColor(Color.parseColor("#38BDF8"));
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
