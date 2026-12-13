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

    private int selectedProfile = 0; // 0 = Godspeed, 1 = Equilibrado, 2 = Seguro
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
        // Centered dark backdrop
        LinearLayout backdrop = new LinearLayout(this);
        backdrop.setOrientation(LinearLayout.VERTICAL);
        backdrop.setGravity(Gravity.CENTER);
        backdrop.setBackgroundColor(Color.parseColor("#050811"));
        backdrop.setPadding(dp(16), dp(12), dp(16), dp(12));

        // Compact floating panel (~410dp wide, wrap_content height)
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(cardBg(Color.parseColor("#0B1120"), Color.parseColor("#1E40AF"), 16));
        panel.setPadding(dp(18), dp(14), dp(18), dp(14));
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                dp(410), LinearLayout.LayoutParams.WRAP_CONTENT
        );
        panel.setLayoutParams(panelLp);

        // Header
        TextView tvTitle = new TextView(this);
        tvTitle.setText("⚡ S O KILLUA OPTIMIZER");
        tvTitle.setTextColor(Color.parseColor("#E6F4FF"));
        tvTitle.setTextSize(17);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        panel.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText("EDIÇÃO GODSPEED  •  FREE FIRE");
        tvSub.setTextColor(Color.parseColor("#38BDF8"));
        tvSub.setTextSize(10);
        tvSub.setTypeface(Typeface.DEFAULT_BOLD);
        tvSub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subLp.bottomMargin = dp(10);
        tvSub.setLayoutParams(subLp);
        panel.addView(tvSub);

        // RAM Card
        LinearLayout ramCard = new LinearLayout(this);
        ramCard.setOrientation(LinearLayout.VERTICAL);
        ramCard.setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#1E3A5F"), 10));
        ramCard.setPadding(dp(12), dp(8), dp(12), dp(8));

        LinearLayout ramTop = new LinearLayout(this);
        ramTop.setOrientation(LinearLayout.HORIZONTAL);
        tvRamStats = new TextView(this);
        tvRamStats.setTextColor(Color.parseColor("#E2E8F0"));
        tvRamStats.setTextSize(11);
        tvRamStats.setTypeface(Typeface.DEFAULT_BOLD);
        tvRamStats.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvRamPercent = new TextView(this);
        tvRamPercent.setTextColor(Color.parseColor("#38BDF8"));
        tvRamPercent.setTextSize(12);
        tvRamPercent.setTypeface(Typeface.DEFAULT_BOLD);

        ramTop.addView(tvRamStats);
        ramTop.addView(tvRamPercent);
        ramCard.addView(ramTop);

        ramBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        ramBar.setMax(100);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(7)
        );
        barLp.topMargin = dp(5);
        ramBar.setLayoutParams(barLp);
        ramCard.addView(ramBar);
        panel.addView(ramCard);

        // Profile Label
        TextView tvProfLbl = new TextView(this);
        tvProfLbl.setText("PERFIL DE DESEMPENHO");
        tvProfLbl.setTextColor(Color.parseColor("#94A3B8"));
        tvProfLbl.setTextSize(10);
        tvProfLbl.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        plLp.topMargin = dp(10);
        plLp.bottomMargin = dp(5);
        tvProfLbl.setLayoutParams(plLp);
        panel.addView(tvProfLbl);

        // Profiles Row
        LinearLayout profRow = new LinearLayout(this);
        profRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] titles = {
                "⚡ GODSPEED\nFPS Máx • 0x",
                "⚖ EQUILIBRADO\nSuave • 0.5x",
                "🛡 SEGURO\nLeve • 1x"
        };
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView card = new TextView(this);
            card.setText(titles[i]);
            card.setTextColor(Color.WHITE);
            card.setTextSize(10);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(6), dp(8), dp(6), dp(8));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) cLp.rightMargin = dp(6);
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
        panel.addView(profRow);

        // Action Buttons
        tvBoostBtn = new TextView(this);
        tvBoostBtn.setText("⚡  OTIMIZAR RAM E SISTEMA");
        tvBoostBtn.setTextColor(Color.WHITE);
        tvBoostBtn.setTextSize(12);
        tvBoostBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tvBoostBtn.setGravity(Gravity.CENTER);
        tvBoostBtn.setBackground(cardBg(Color.parseColor("#0284C7"), Color.parseColor("#38BDF8"), 10));
        tvBoostBtn.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        bbLp.topMargin = dp(10);
        tvBoostBtn.setLayoutParams(bbLp);
        tvBoostBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runOptimization(null);
            }
        });
        panel.addView(tvBoostBtn);

        // Play Free Fire + FF Max side by side to keep height compact
        LinearLayout playRow = new LinearLayout(this);
        playRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        prLp.topMargin = dp(7);
        playRow.setLayoutParams(prLp);

        tvPlayBtn = new TextView(this);
        tvPlayBtn.setText("🔥 JOGAR FREE FIRE");
        tvPlayBtn.setTextColor(Color.WHITE);
        tvPlayBtn.setTextSize(11);
        tvPlayBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tvPlayBtn.setGravity(Gravity.CENTER);
        tvPlayBtn.setBackground(cardBg(Color.parseColor("#1D4ED8"), Color.parseColor("#60A5FA"), 10));
        tvPlayBtn.setPadding(dp(8), dp(10), dp(8), dp(10));
        LinearLayout.LayoutParams p1Lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p1Lp.rightMargin = dp(6);
        tvPlayBtn.setLayoutParams(p1Lp);
        tvPlayBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runOptimization(PKG_FF);
            }
        });

        tvPlayMaxBtn = new TextView(this);
        tvPlayMaxBtn.setText("⚡ JOGAR FF MAX");
        tvPlayMaxBtn.setTextColor(Color.parseColor("#E0F2FE"));
        tvPlayMaxBtn.setTextSize(11);
        tvPlayMaxBtn.setTypeface(Typeface.DEFAULT_BOLD);
        tvPlayMaxBtn.setGravity(Gravity.CENTER);
        tvPlayMaxBtn.setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#38BDF8"), 10));
        tvPlayMaxBtn.setPadding(dp(8), dp(10), dp(8), dp(10));
        tvPlayMaxBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvPlayMaxBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runOptimization(PKG_FF_MAX);
            }
        });

        playRow.addView(tvPlayBtn);
        playRow.addView(tvPlayMaxBtn);
        panel.addView(playRow);

        // Compact Status Footer
        tvLog = new TextView(this);
        tvLog.setText("Pronto. Escolha um perfil e toque em Otimizar ou Jogar.");
        tvLog.setTextColor(Color.parseColor("#94A3B8"));
        tvLog.setTextSize(10);
        tvLog.setBackground(cardBg(Color.parseColor("#070B14"), Color.parseColor("#1E293B"), 8));
        tvLog.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        logLp.topMargin = dp(9);
        tvLog.setLayoutParams(logLp);
        panel.addView(tvLog);

        backdrop.addView(panel);
        setContentView(backdrop);
    }

    private void updateProfileUi() {
        for (int i = 0; i < 3; i++) {
            if (i == selectedProfile) {
                profileCards[i].setBackground(cardBg(Color.parseColor("#0369A1"), Color.parseColor("#38BDF8"), 8));
                profileCards[i].setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                profileCards[i].setBackground(cardBg(Color.parseColor("#0F172A"), Color.parseColor("#1E293B"), 8));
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

        tvRamStats.setText(String.format(Locale.US, "RAM: %d / %d MB (Livre: %d MB)", usedMb, totalMb, availMb));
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

        if (selectedProfile != 2) {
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

        clearDir(getCacheDir());
        System.gc();

        String animStatus = "Sem permissão";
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

        String profileName = selectedProfile == 0 ? "GODSPEED" : (selectedProfile == 1 ? "EQUILIBRADO" : "SEGURO");
        StringBuilder sb = new StringBuilder();
        sb.append("[✓] Perfil: ").append(profileName)
                .append("  |  Animação: ").append(animStatus).append("\n");
        sb.append("[✓] Processos encerrados: ").append(killedCount)
                .append("  |  RAM liberada: +").append(freedMb).append(" MB");

        if (targetPkg != null) {
            Intent launch = pm.getLaunchIntentForPackage(targetPkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                sb.append("\n[✓] Abrindo ").append(targetPkg.equals(PKG_FF_MAX) ? "Free Fire MAX..." : "Free Fire...");
                tvLog.setText(sb.toString());
                tvLog.setTextColor(Color.parseColor("#38BDF8"));
                startActivity(launch);
            } else {
                sb.append("\n[!] Jogo não instalado ainda (").append(targetPkg).append(")");
                tvLog.setText(sb.toString());
                tvLog.setTextColor(Color.parseColor("#FBBF24"));
                Toast.makeText(this, "Free Fire ainda não está instalado!", Toast.LENGTH_SHORT).show();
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