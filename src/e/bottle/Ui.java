package e.bottle;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;

public final class Ui {
    private Ui() {}

    public static int dp(Context c, float v) {
        return (int) (TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()) + 0.5f);
    }

    public static int w(Context c) { return c.getResources().getDisplayMetrics().widthPixels; }
    public static int h(Context c) { return c.getResources().getDisplayMetrics().heightPixels; }

    public static void addBack(final android.app.Activity a, android.widget.FrameLayout shell) {
        Context c = a;
        TextView b = label(c, "\u2039", 24f, Theme.ink(c));
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(Theme.card(c), dp(c, 20), dp(c, 1), Theme.line(c)));
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(dp(c, 40), dp(c, 40), Gravity.TOP | Gravity.LEFT);
        lp.topMargin = statusBar(c) + dp(c, 16);
        lp.leftMargin = dp(c, 16);
        shell.addView(b, lp);
        b.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { a.finish(); }
        });
    }

    public static android.app.AlertDialog.Builder dialog(Context c) {
        int style = Theme.night(c)
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        return new android.app.AlertDialog.Builder(c, style);
    }

    public static void lightBars(android.app.Activity a) {
        int f = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (android.os.Build.VERSION.SDK_INT >= 26) f |= android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        a.getWindow().getDecorView().setSystemUiVisibility(f);
    }

    public static int tint(int base, int accent, float t) {
        int r = (int) (((base >> 16) & 0xFF) * (1 - t) + ((accent >> 16) & 0xFF) * t);
        int g = (int) (((base >> 8) & 0xFF) * (1 - t) + ((accent >> 8) & 0xFF) * t);
        int b = (int) ((base & 0xFF) * (1 - t) + (accent & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int onAccent(Context c) { return Theme.night(c) ? 0xFF14202C : 0xFFFFFFFF; }

    public static int statusBar(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? c.getResources().getDimensionPixelSize(id) : dp(c, 24);
    }

    public static GradientDrawable round(int fill, float radiusPx, int strokePx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0) d.setStroke(strokePx, strokeColor);
        return d;
    }

    public static TextView label(Context c, String text, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static TextView pill(Context c, String text, float sp, int textColor, int bg) {
        TextView t = label(c, text, sp, textColor);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(bg, dp(c, 26), 0, 0));
        return t;
    }

    public static TextView button(Context c, String text, float sp, int textColor, int bg, int strokeColor) {
        TextView t = pill(c, text, sp, textColor, bg);
        if (strokeColor != 0) t.setBackground(round(bg, dp(c, 26), dp(c, 1), strokeColor));
        return t;
    }
}
