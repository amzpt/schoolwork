package e.bottle;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class FocusActivity extends Activity {
    private CountDownTimer timer;
    private BottleView bottle;
    private RingView ring;
    private TextView count, hint;
    private TextView[] chips = new TextView[NoiseEngine.KEYS.length];
    private long total = 1;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        boolean night = Theme.night(this);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Theme.bg(this));

        String cur = Store.current(this);
        float g = Store.growth(this);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        root.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        int size = (int) (Ui.w(this) * 0.76f);
        FrameLayout stage = new FrameLayout(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(size, size);
        slp.topMargin = Ui.dp(this, 18);
        col.addView(stage, slp);

        ring = new RingView(this);
        ring.setStrokeDp(6f);
        ring.setColors(night ? 0x33FFFFFF : 0x1F33443F, Theme.accent(this));
        stage.addView(ring, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        int inset = (int) (size * 0.11f);
        bottle = new BottleView(this);
        bottle.set(cur, g);
        stage.addView(bottle, new FrameLayout.LayoutParams(size - inset * 2, size - inset * 2, Gravity.CENTER));

        count = Ui.label(this, "0:00", 40f, Theme.ink(this));
        count.setLetterSpacing(0.09f);
        col.addView(count, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        hint = Ui.label(this, "", 12f, Theme.muted(this));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Ui.dp(this, 8);
        col.addView(hint, hlp);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 14);
        col.addView(bar, blp);

        String sel = Store.noise(this);
        for (int i = 0; i < chips.length; i++) {
            final String key = NoiseEngine.KEYS[i];
            chips[i] = Ui.pill(this, NoiseEngine.NAMES[i], 12f, Theme.ink(this), 0);
            chips[i].setBackground(Ui.round(Theme.card(this), Ui.dp(this, 20), Ui.dp(this, 1), Theme.line(this)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 38));
            lp.leftMargin = i == 0 ? 0 : Ui.dp(this, 7);
            lp.rightMargin = i == chips.length - 1 ? 0 : 0;
            chips[i].setPadding(Ui.dp(this, 9), 0, Ui.dp(this, 9), 0);
            bar.addView(chips[i], lp);
            chips[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String now = Store.noise(FocusActivity.this);
                    String next = now.equals(key) ? "" : key;
                    Store.setNoise(FocusActivity.this, next);
                    NoiseEngine.play(FocusActivity.this, next);
                    paintChips();
                }
            });
        }
        paintChips();

        setContentView(root);
        NoiseEngine.play(this, Store.noise(this));
        startTimer(cur);
    }

    private void paintChips() {
        String sel = Store.noise(this);
        for (int i = 0; i < chips.length; i++) {
            boolean on = NoiseEngine.KEYS[i].equals(sel);
            chips[i].setTextColor(on ? Ui.onAccent(this) : Theme.ink(this));
            chips[i].setBackground(on
                ? Ui.round(Theme.accent(this), Ui.dp(this, 20), 0, 0)
                : Ui.round(Theme.card(this), Ui.dp(this, 20), Ui.dp(this, 1), Theme.line(this)));
        }
    }

    private void startTimer(String cur) {
        boolean night = Theme.night(this);
        if (Store.SEED.equals(cur)) {
            hint.setText(night ? "夜里长成的东西 多半爱阴" : "白天长成的东西 多半爱阳");
        } else {
            boolean match = cur.isEmpty() ? false : (Plants.isSun(cur) ? !night : night);
            hint.setText(match ? "正合它的时令" : "不是它的时令 会慢一点");
        }

        long now = System.currentTimeMillis();
        long end = Store.endAt(this);
        if (end <= now) {
            end = now + Store.minutes(this) * 60000L;
            Store.setEndAt(this, end);
        }
        final long rem0 = end - now;
        total = Math.max(1, Store.minutes(this) * 60000L);
        count.setText(fmt(rem0));
        ring.setProgress(rem0 / (float) total);
        timer = new CountDownTimer(rem0, 250) {
            @Override public void onTick(long ms) {
                count.setText(fmt(ms));
                ring.setProgress(ms / (float) total);
            }
            @Override public void onFinish() {
                count.setText("0:00");
                complete();
            }
        }.start();
    }

    private String fmt(long ms) {
        long sec = (ms + 999) / 1000;
        return String.format(Locale.US, "%d:%02d", sec / 60, sec % 60);
    }

    private void complete() {
        String cur = Store.current(this);
        boolean night = Theme.night(this);
        boolean seed = Store.SEED.equals(cur);
        boolean match = !seed && (Plants.isSun(cur) ? !night : night);
        float add = Store.minutes(this) / 60f * ((seed || match) ? 1.0f : 0.7f);
        float before = Store.growth(this);
        Store.setGrowth(this, before + add);
        Store.addPoints(this, Store.minutes(this));
        Store.setEndAt(this, 0);
        float after = Store.growth(this);
        if (after >= 1f) {
            Store.finishCurrent(this);
            Store.addPoints(this, Store.pendingNew(this) ? 30 : 10);
            Toast.makeText(this, "长成了，回主界面看看", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "专注完成 生长到 " + Math.round(after * 100) + "%，积分加 " + Store.minutes(this), Toast.LENGTH_SHORT).show();
        }
        NoiseEngine.stop();
        finish();
    }

    @Override public void onBackPressed() {
        Ui.dialog(this)
            .setTitle("要放下这一株吗")
            .setMessage("现在退出，这一轮攒下的生长度会全部作废，计时也要从头开始。")
            .setPositiveButton("继续专注", null)
            .setNegativeButton("仍然退出", new android.content.DialogInterface.OnClickListener() {
                @Override public void onClick(android.content.DialogInterface d, int w) {
                    Store.setEndAt(FocusActivity.this, 0);
                    NoiseEngine.stop();
                    Toast.makeText(FocusActivity.this, "这一轮作废了", Toast.LENGTH_SHORT).show();
                    finish();
                }
            })
            .show();
    }

    @Override protected void onPause() {
        super.onPause();
        if (isFinishing()) NoiseEngine.stop();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (timer != null) { timer.cancel(); timer = null; }
        NoiseEngine.stop();
    }
}
