package e.bottle;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class CodexActivity extends Activity {
    @Override protected void onDestroy() {
        Theme.setForceLight(false);
        super.onDestroy();
    }

    @Override protected void onPause() {
        Theme.setForceLight(false);
        super.onPause();
    }

    @Override protected void onResume() {
        Theme.setForceLight(true);
        super.onResume();
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Theme.setForceLight(true);
        Ui.lightBars(this);
        boolean night = false;
        FrameLayout shell = new FrameLayout(this);
        shell.setBackgroundColor(Theme.bg(this));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 30));
        sc.addView(col);

        TextView title = Ui.label(this, "植株图鉴", 22f, Theme.ink(this));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.statusBar(this) + Ui.dp(this, 16);
        tlp.leftMargin = Ui.dp(this, 46);
        col.addView(title, tlp);

        int got = Store.unlocked(this).size();
        TextView sub = Ui.label(this, got + " / " + Plants.ALL.length + " 已收集", 12f, Theme.muted(this));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(this, 6);
        slp.leftMargin = Ui.dp(this, 46);
        col.addView(sub, slp);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        glp.topMargin = Ui.dp(this, 16);
        col.addView(grid, glp);

        int wpx = (Ui.w(this) - Ui.dp(this, 32) - Ui.dp(this, 14)) / 2;
        for (final Plants p : Plants.ALL) {
            boolean locked = !Store.isUnlocked(this, p.id);
            View card = Cards.plantCard(this, p.id, locked, wpx);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = wpx;
            lp.setMargins(0, 0, Ui.dp(this, 7), Ui.dp(this, 14));
            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent i = new Intent(CodexActivity.this, PlantDetailActivity.class);
                    i.putExtra("id", p.id);
                    startActivity(i);
                }
            });
            grid.addView(card, lp);
        }

        shell.addView(sc, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        Ui.addBack(this, shell);

        setContentView(shell);
    }
}
