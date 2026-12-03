package e.bottle;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.BitmapDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Cards {
    private Cards() {}

    public static View plantCard(Context c, final String id, boolean locked, int widthPx) {
        boolean night = Theme.night(c);
        Plants p = Plants.byId(id);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(Ui.round(Theme.card(c), Ui.dp(c, 18), Ui.dp(c, 1), Theme.line(c)));
        box.setPadding(Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12));

        FrameLayout pic = new FrameLayout(c);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (widthPx * 0.74f));
        box.addView(pic, ilp);

        Bitmap b = locked ? null : PlantArt.bitmap(c, id);
        if (b == null) {
            pic.setBackgroundColor(0xFFFFFFFF);
            if (locked) {
                TextView q = Ui.label(c, "？", 44f, Theme.muted(c));
                q.setGravity(Gravity.CENTER);
                pic.addView(q, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            }
        } else {
            ImageView img = new ImageView(c);
            img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            img.setBackgroundColor(0xFFFFFFFF);
            img.setImageDrawable(new BitmapDrawable(c.getResources(), b));
            pic.addView(img, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }

        TextView t = Ui.label(c, locked ? " " : (p == null ? id : p.cn), 14f, locked ? Theme.muted(c) : Theme.ink(c));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(c, 8);
        box.addView(t, tlp);

        TextView l = Ui.label(c, locked ? " " : (p == null ? "" : p.latin), 9.5f, Theme.muted(c));
        l.setSingleLine(true);
        l.setEllipsize(TextUtils.TruncateAt.END);
        l.setMaxWidth(widthPx - Ui.dp(c, 20));
        box.addView(l);
        return box;
    }
}
