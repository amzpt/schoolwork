package e.bottle;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class PlantDetailActivity extends Activity {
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
        final String id = getIntent().getStringExtra("id");
        Plants p = Plants.byId(id);
        boolean unlocked = Store.isUnlocked(this, id) || id.equals(Store.current(this));

        FrameLayout shell = new FrameLayout(this);
        shell.setBackgroundColor(Theme.bg(this));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), Ui.dp(this, 40));
        sc.addView(col);

        if (unlocked && p != null) {
            ImageView img = new ImageView(this);
            img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams((int) (Ui.w(this) * 0.74f), (int) (Ui.w(this) * 0.88f));
            ilp.topMargin = Ui.statusBar(this) + Ui.dp(this, 28);
            col.addView(img, ilp);
            Bitmap bm = PlantArt.bitmap(this, id);
            if (bm != null) img.setImageDrawable(new BitmapDrawable(getResources(), bm));

            TextView cn = Ui.label(this, p.cn, 24f, Theme.ink(this));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.topMargin = Ui.dp(this, 10);
            col.addView(cn, clp);

            TextView lat = Ui.label(this, p.latin, 12f, Theme.muted(this));
            col.addView(lat);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams ilp2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            ilp2.topMargin = Ui.dp(this, 22);
            col.addView(info, ilp2);

            row(info, "科", p.family);
            row(info, "习性", p.light + "·" + p.water);
            row(info, "花期", p.bloom);
            row(info, "原产", p.origin);

            TextView note = Ui.label(this, p.note, 13f, Theme.muted(this));
            note.setLineSpacing(Ui.dp(this, 5), 1f);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = Ui.dp(this, 22);
            col.addView(note, nlp);
        } else {
            TextView q = Ui.label(this, "？", 64f, Theme.muted(this));
            q.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            qlp.topMargin = (int) (Ui.h(this) * 0.30f);
            col.addView(q, qlp);

            TextView tip = Ui.label(this, "还没养出来过 它是什么都还不知道", 13f, Theme.muted(this));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = Ui.dp(this, 14);
            col.addView(tip, tlp);
        }

        shell.addView(sc, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        Ui.addBack(this, shell);
        setContentView(shell);
    }

    private void row(LinearLayout parent, String k, String v) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));
        TextView kk = Ui.label(this, k, 12f, Theme.muted(this));
        TextView vv = Ui.label(this, v, 13f, Theme.ink(this));
        r.addView(kk, new LinearLayout.LayoutParams(Ui.dp(this, 46), LinearLayout.LayoutParams.WRAP_CONTENT));
        r.addView(vv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        parent.addView(r);
    }
}
