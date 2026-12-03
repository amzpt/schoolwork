package e.bottle;

import android.app.Activity;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private LinearLayout col;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        render();
    }

    @Override protected void onPause() {
        Theme.setForceLight(false);
        super.onPause();
    }

    private void render() {
        Theme.setForceLight(true);
        Ui.lightBars(this);
        boolean night = false;
        FrameLayout shell = new FrameLayout(this);
        shell.setBackgroundColor(Theme.bg(this));

        ScrollView sc = new ScrollView(this);
        col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), Ui.dp(this, 40));
        sc.addView(col);

        TextView title = Ui.label(this, "设置", 22f, Theme.ink(this));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.statusBar(this) + Ui.dp(this, 16);
        col.addView(title, tlp);

        section("主题色");
        LinearLayout sw = new LinearLayout(this);
        sw.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams swlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swlp.topMargin = Ui.dp(this, 12);
        col.addView(sw, swlp);
        int cur = Theme.accentIndex(this);
        for (int i = 0; i < Theme.PAL_DAY.length; i++) {
            final int idx = i;
            FrameLayout wrap = new FrameLayout(this);
            View dot = new View(this);
            int size = Ui.dp(this, 44);
            int color = night ? Theme.PAL_NIGHT[i] : Theme.PAL_DAY[i];
            dot.setBackground(Ui.round(color, size / 2f, cur == i ? Ui.dp(this, 2) : 0, night ? 0xFFFFFFFF : 0xFF33443F));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(size - (cur == i ? Ui.dp(this, 8) : 0), size - (cur == i ? Ui.dp(this, 8) : 0), Gravity.CENTER);
            if (cur == i) dlp.setMargins(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
            wrap.addView(dot, dlp);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(size + Ui.dp(this, 10), size + Ui.dp(this, 10));
            if (i > 0) wlp.leftMargin = Ui.dp(this, 6);
            sw.addView(wrap, wlp);
            wrap.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Store.setAccent(SettingsActivity.this, idx);
                    render();
                }
            });
        }
        LinearLayout nameRow = new LinearLayout(this);
        LinearLayout.LayoutParams nrlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nrlp.topMargin = Ui.dp(this, 8);
        col.addView(nameRow, nrlp);
        for (int i = 0; i < Theme.PAL_NAMES.length; i++) {
            TextView t = Ui.label(this, Theme.PAL_NAMES[i], 11f, cur == i ? Theme.ink(this) : Theme.muted(this));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.dp(this, 54), LinearLayout.LayoutParams.WRAP_CONTENT);
            nameRow.addView(t, lp);
        }

        section("程序音量");
        final TextView vol = Ui.label(this, Store.volume(this) + "", 12f, Theme.muted(this));
        LinearLayout volRow = new LinearLayout(this);
        volRow.setOrientation(LinearLayout.HORIZONTAL);
        volRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams vrlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vrlp.topMargin = Ui.dp(this, 10);
        col.addView(volRow, vrlp);
        SeekBar sb = new SeekBar(this);
        sb.setMax(100);
        sb.setProgress(Store.volume(this));
        volRow.addView(sb, new LinearLayout.LayoutParams(0, Ui.dp(this, 42), 1f));
        volRow.addView(vol, new LinearLayout.LayoutParams(Ui.dp(this, 40), LinearLayout.LayoutParams.WRAP_CONTENT));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                Store.setVolume(SettingsActivity.this, p);
                vol.setText(p + "");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        section("权限");
        permRow("通知权限", hasNotif() ? "已允许" : "未允许", hasNotif(), new View.OnClickListener() {
            @Override public void onClick(View v) { askNotif(); }
        });
        permRow("闹钟与提醒", canExact() ? "已允许" : "未允许", canExact(), new View.OnClickListener() {
            @Override public void onClick(View v) { askExact(); }
        });



        shell.addView(sc, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        TextView back = Ui.pill(this, "返回", 14f, Theme.ink(this), 0x00000000);
        back.setBackground(Ui.round(night ? 0x22FFFFFF : 0x14000000, Ui.dp(this, 18), 0, 0));
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(Ui.dp(this, 84), Ui.dp(this, 36), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        blp.bottomMargin = Ui.dp(this, 22);
        shell.addView(back, blp);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        setContentView(shell);
    }

    private void section(String name) {
        TextView t = Ui.label(this, name, 12f, Theme.muted(this));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 26);
        col.addView(t, lp);
    }

    private void permRow(String name, String state, boolean ok, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        row.setBackground(Ui.round(Theme.card(this), Ui.dp(this, 14), Ui.dp(this, 1), Theme.line(this)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        row.setLayoutParams(lp);

        TextView n = Ui.label(this, name, 14f, Theme.ink(this));
        row.addView(n, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView s = Ui.label(this, state, 12f, ok ? Theme.accent(this) : Theme.muted(this));
        row.addView(s);
        if (!ok) {
            TextView go = Ui.label(this, "去开启", 12f, Theme.accent(this));
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            glp.leftMargin = Ui.dp(this, 12);
            row.addView(go, glp);
        }
        row.setOnClickListener(click);
        col.addView(row);
    }

    private boolean hasNotif() {
        if (Build.VERSION.SDK_INT < 33) return true;
        return checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
    }

    private void askNotif() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 21);
        }
    }

    private boolean canExact() {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    private void askExact() {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + getPackageName())));
            } catch (Throwable t) {
                Toast.makeText(this, "系统设置里没有这个入口", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] granted) {
        super.onRequestPermissionsResult(code, perms, granted);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }
}
