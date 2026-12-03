package e.bottle;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class MainActivity extends Activity {
    private BottleView bottle;
    private RingView ring;
    private TextView name, status, points, primary;
    private IconView gear;
    private boolean builtNight;
    private int builtAccent = -1;
    private TextView nightToggle;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Store.init(this);
        build();
    }

    private void build() {
        final boolean night = Theme.night(this);
        final FrameLayout shell = new FrameLayout(this);
        android.graphics.drawable.GradientDrawable bgg = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Theme.bg(this), Ui.tint(Theme.bg(this), Theme.accent(this), night ? 0.14f : 0.26f)});
        shell.setBackground(bgg);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        col.setPadding(0, 0, 0, Ui.dp(this, 62));
        shell.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        points = Ui.label(this, "积分 " + Store.points(this), 13f, Theme.muted(this));
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        plp.topMargin = Ui.statusBar(this) + Ui.dp(this, 18);
        shell.addView(points, plp);

        int size = (int) (Ui.w(this) * 0.88f);
        FrameLayout stage = new FrameLayout(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(size, size);
        slp.topMargin = Ui.dp(this, 6);
        col.addView(stage, slp);

        ring = new RingView(this);
        ring.setTicks(false);
        ring.setStrokeDp(5f);
        ring.setColors(night ? 0x33FFFFFF : 0x1F33443F, Theme.accent(this));
        FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams((int) (size * 0.97f), (int) (size * 0.97f), Gravity.CENTER);
        stage.addView(ring, rlp);

        int inset = (int) (size * 0.05f);
        bottle = new BottleView(this);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(size - inset * 2, size - inset * 2, Gravity.CENTER);
        stage.addView(bottle, blp);

        name = Ui.label(this, "", 20f, Theme.ink(this));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 18);
        col.addView(name, nlp);

        status = Ui.label(this, "", 13f, Theme.muted(this));
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = Ui.dp(this, 6);
        col.addView(status, stlp);

        primary = Ui.button(this, "开始专注", 16f, Ui.onAccent(this), Theme.accent(this), 0);
        primary.setElevation(Ui.dp(this, 6));
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(Ui.dp(this, 190), Ui.dp(this, 50));
        prlp.topMargin = Ui.dp(this, 22);
        col.addView(primary, prlp);
        primary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onPrimary(); }
        });

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setBackgroundColor(Ui.tint(Theme.bg(this), Theme.accent(this), 0.06f));
        FrameLayout.LayoutParams nvlp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 62), Gravity.BOTTOM);
        shell.addView(nav, nvlp);
        addTab(nav, IconView.JAR, "生态瓶", true, null);
        addTab(nav, IconView.BOOK, "图鉴", false, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, CodexActivity.class)); }
        });
        addTab(nav, IconView.SHOP, "商店", false, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, ShopActivity.class)); }
        });

        nightToggle = Ui.label(this, night ? "\uD83C\uDF19" : "\u2600", 20f, Theme.ink(this));
        nightToggle.setBackground(Ui.round(Theme.card(this), Ui.dp(this, 20), Ui.dp(this, 1), Theme.line(this)));
        nightToggle.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams ntlp = new FrameLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40), Gravity.TOP | Gravity.RIGHT);
        ntlp.topMargin = Ui.statusBar(this) + Ui.dp(this, 8);
        ntlp.rightMargin = Ui.dp(this, 62);
        shell.addView(nightToggle, ntlp);
        nightToggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Store.setNightMode(MainActivity.this, Theme.night(MainActivity.this) ? 0 : 1);
                recreate();
            }
        });

        gear = new IconView(this, IconView.GEAR);
        gear.setColor(Theme.ink(this));
        FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 28), Gravity.TOP | Gravity.RIGHT);
        glp.topMargin = Ui.statusBar(this) + Ui.dp(this, 14);
        glp.rightMargin = Ui.dp(this, 22);
        shell.addView(gear, glp);
        gear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });

        setContentView(shell);
        builtNight = night;
        builtAccent = Theme.accentIndex(this);
        refresh();
    }

    private void refresh() {
        boolean night = Theme.night(this);
        String cur = Store.current(this);
        float g = Store.growth(this);
        bottle.set(cur, g);
        ring.setProgress(cur.isEmpty() ? 0f : g);
        ring.setColors(night ? 0x33FFFFFF : 0x1F33443F, Theme.accent(this));
        points.setText("积分 " + Store.points(this));

        if (cur.isEmpty()) {
            name.setText("空瓶");
            status.setText(Store.seeds(this) > 0 ? "手上有 " + Store.seeds(this) + " 颗种子" : "还没有种子 白领一颗先用");
            primary.setText(Store.seeds(this) > 0 ? "开始专注" : "获取免费种子");
        } else if (Store.SEED.equals(cur)) {
            name.setText("无名之种");
            status.setText("长成什么 要到它长完那天才知道");
            primary.setText("开始专注");
        } else {
            Plants sp = Plants.byId(cur);
            name.setText(sp == null ? cur : sp.cn);
            String habit = sp == null ? "" : sp.light;
            boolean match = Plants.isSun(cur) ? !night : night;
            status.setText(habit + (sp == null ? "" : " · " + sp.family) + (match ? " · 正合时" : " · 时机不对"));
            primary.setText("开始专注");
        }
        boolean plain = cur.isEmpty() || Store.SEED.equals(cur);
        status.setTextColor(plain ? Theme.muted(this) : (matchColor(cur) ? Theme.accent(this) : Theme.muted(this)));
        boolean can = !cur.isEmpty() || Store.seeds(this) > 0;
        primary.setAlpha(can ? 1f : 0.55f);
        if (nightToggle != null) nightToggle.setText(Theme.night(this) ? "\uD83C\uDF19" : "\u2600");
    }

    private boolean matchColor(String cur) {
        boolean night = Theme.night(this);
        return Plants.isSun(cur) ? !night : night;
    }

    private void onPrimary() {
        String cur = Store.current(this);
        if (cur.isEmpty()) {
            if (Store.seeds(this) <= 0) {
                Store.setSeeds(this, Store.seeds(this) + 1);
                Store.setFreeSeedPending(this, true);
                android.widget.Toast.makeText(this, "白领了一颗，种下去多半是重复的", android.widget.Toast.LENGTH_SHORT).show();
                refresh();
                return;
            }
            plantSeed();
            askDuration();
            return;
        }
        long now = System.currentTimeMillis();
        if (Store.endAt(this) > now) {
            startActivity(new Intent(this, FocusActivity.class));
            return;
        }
        askDuration();
    }

    private void plantSeed() {
        boolean night = Theme.night(this);
        List<String> un = Store.unlocked(this);
        java.util.List<String> pool = new java.util.ArrayList<>();
        for (Plants p : Plants.ALL) {
            if (un.contains(p.id)) continue;
            boolean sun = p.light.startsWith("喜阳");
            if (sun != night) pool.add(p.id);
        }
        if (pool.isEmpty()) {
            for (Plants p : Plants.ALL) if (!un.contains(p.id)) pool.add(p.id);
        }
        if (pool.isEmpty()) {
            for (Plants p : Plants.ALL) pool.add(p.id);
        }
        boolean free = Store.freeSeedPending(this) || Store.seeds(this) <= 0;
        if (Store.seeds(this) > 0) Store.setSeeds(this, Store.seeds(this) - 1);
        Store.setFreeSeedPending(this, false);
        Store.setSeedFree(this, free);
        Store.setCurrent(this, Store.SEED);
        Store.setGrowth(this, 0.08f);
        refresh();
    }

    private void showRevealIfAny() {
        final String id = Store.pendingReveal(this);
        if (id == null || id.isEmpty()) return;
        Store.setPendingReveal(this, "");
        Plants p = Plants.byId(id);
        String name = p == null ? id : p.cn;
        Ui.dialog(this)
            .setTitle("它长成了 " + name)
            .setMessage(p == null ? "" : (p.light + " · " + p.family
                + (Store.pendingNew(this) ? "，图鉴里已经记下了。" : "，这一株你之前就有过了。")))
            .setPositiveButton("去看看", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    Intent i = new Intent(MainActivity.this, PlantDetailActivity.class);
                    i.putExtra("id", id);
                    startActivity(i);
                }
            })
            .setNegativeButton("知道了", null)
            .show();
    }

    private void addTab(LinearLayout nav, int icon, String label, boolean active, View.OnClickListener click) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        nav.addView(box, lp);
        IconView ic = new IconView(this, icon);
        ic.setColor(active ? Theme.accent(this) : Theme.muted(this));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22));
        box.addView(ic, ilp);
        TextView t = Ui.label(this, label, 10f, active ? Theme.accent(this) : Theme.muted(this));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(this, 4);
        box.addView(t, tlp);
        if (click != null) box.setOnClickListener(click);
    }

    private void beginWith(int minutes) {
        Store.setMinutes(this, minutes);
        Store.setEndAt(this, System.currentTimeMillis() + minutes * 60000L);
        startActivity(new Intent(this, FocusActivity.class));
    }

    private void askCustom() {
        final android.widget.EditText et = new android.widget.EditText(this);
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        et.setHint("填分钟数 1 到 240");
        et.setText(String.valueOf(Store.minutes(this)));
        et.setSelection(et.getText().length());
        Ui.dialog(this)
            .setTitle("自己定多久")
            .setView(et)
            .setPositiveButton("开始", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    int v;
                    try { v = Integer.parseInt(et.getText().toString().trim()); } catch (Throwable t) { v = 25; }
                    if (v < 1) v = 1;
                    if (v > 240) v = 240;
                    beginWith(v);
                }
            })
            .setNegativeButton("取消", null)
            .show();
    }

    private void askDuration() {
        final int[] opts = {15, 25, 45, 60};
        String[] names = {"15 分钟", "25 分钟", "45 分钟", "60 分钟", "自己填一个…"};
        int cur = Store.minutes(this);
        int idx = 1;
        for (int i = 0; i < opts.length; i++) if (opts[i] == cur) idx = i;
        Ui.dialog(this)
            .setTitle("这一轮专注多久")
            .setSingleChoiceItems(names, idx, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int which) {
                    d.dismiss();
                    if (which >= opts.length) { askCustom(); return; }
                    beginWith(opts[which]);
                }
            })
            .setNegativeButton("取消", null)
            .show();
    }

    @Override protected void onResume() {
        super.onResume();
        if (builtNight != Theme.night(this) || builtAccent != Theme.accentIndex(this)) {
            recreate();
            return;
        }
        refresh();
        showRevealIfAny();
    }
}
