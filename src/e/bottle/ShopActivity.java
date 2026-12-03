package e.bottle;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class ShopActivity extends Activity {
    private TextView pts;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        boolean night = Theme.night(this);
        FrameLayout shell = new FrameLayout(this);
        shell.setBackgroundColor(Theme.bg(this));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);

        TextView title = Ui.label(this, "商店", 22f, Theme.ink(this));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.statusBar(this) + Ui.dp(this, 16);
        tlp.leftMargin = Ui.dp(this, 44);
        col.addView(title, tlp);

        pts = Ui.label(this, "", 13f, Theme.accent(this));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plp.topMargin = Ui.dp(this, 8);
        plp.leftMargin = Ui.dp(this, 46);
        col.addView(pts, plp);

        col.addView(item("肥料", "直接给当前这株加 25% 生长度。", "30 积分", 30, "fert"));
        col.addView(item("种子", "买来的种子必定长出一株你还没有的。白天空手开始会白送一颗，那颗大概率是重复的，但一样不会长成反习性的东西。", "80 积分", 80, "seed"));

        TextView note = Ui.label(this, "积分只在完成专注时发放，每专注一分钟一点，收获一株额外加 30。", 12f, Theme.muted(this));
        note.setLineSpacing(Ui.dp(this, 4), 1f);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = Ui.dp(this, 18);
        col.addView(note, nlp);

        shell.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        Ui.addBack(this, shell);

        setContentView(shell);
        refresh();
    }

    private View item(String name, String desc, String price, final int cost, final String kind) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(Ui.round(Theme.card(this), Ui.dp(this, 18), Ui.dp(this, 1), Theme.line(this)));
        box.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        blp.topMargin = Ui.dp(this, 16);
        box.setLayoutParams(blp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView n = Ui.label(this, name, 17f, Theme.ink(this));
        head.addView(n, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView p = Ui.label(this, price, 13f, Theme.accent(this));
        head.addView(p);
        box.addView(head);

        TextView d = Ui.label(this, desc, 12f, Theme.muted(this));
        d.setLineSpacing(Ui.dp(this, 4), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = Ui.dp(this, 8);
        box.addView(d, dlp);

        TextView buy = Ui.button(this, kind.equals("fert") ? "换肥料" : "买种子", 14f, 0xFFFFFFFF, Theme.accent(this), 0);
        buy.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bplp = new LinearLayout.LayoutParams(Ui.dp(this, 110), Ui.dp(this, 40));
        bplp.topMargin = Ui.dp(this, 12);
        box.addView(buy, bplp);
        buy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { buy(kind, cost); }
        });
        return box;
    }

    private void buy(String kind, int cost) {
        if (kind.equals("fert")) {
            if (Store.current(this).isEmpty()) {
                Toast.makeText(this, "现在瓶里没有植株", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!Store.spend(this, cost)) {
                Toast.makeText(this, "积分不够", Toast.LENGTH_SHORT).show();
                return;
            }
            Store.setGrowth(this, Store.growth(this) + 0.25f);
            if (Store.growth(this) >= 1f) {
                Store.finishCurrent(this);
                Store.addPoints(this, Store.pendingNew(this) ? 30 : 10);
                Toast.makeText(this, "长成了，回主界面看看", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "生长到 " + Math.round(Store.growth(this) * 100) + "%", Toast.LENGTH_SHORT).show();
            }
        } else {
            int left = Plants.ALL.length - Store.unlocked(this).size();
            if (left <= 0) {
                Toast.makeText(this, "图鉴已经集齐了", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!Store.spend(this, cost)) {
                Toast.makeText(this, "积分不够", Toast.LENGTH_SHORT).show();
                return;
            }
            Store.setSeeds(this, Store.seeds(this) + 1);
            Store.setFreeSeedPending(this, false);
            Toast.makeText(this, "种子入库，回主界面播下", Toast.LENGTH_SHORT).show();
        }
        refresh();
    }

    private void refresh() { pts.setText("积分 " + Store.points(this)); }
}
