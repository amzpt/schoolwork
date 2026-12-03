package e.bottle;

import android.content.Context;

import java.util.Calendar;

public final class Theme {
    public static final int BG_DAY = 0xFFF6F2E9;
    public static final int BG_NIGHT = 0xFF111925;
    public static final int INK_DAY = 0xFF33443F;
    public static final int INK_NIGHT = 0xFFE7EEF4;
    public static final int MUTED_DAY = 0xFF97A39D;
    public static final int MUTED_NIGHT = 0xFF6E8296;
    public static final int LINE_DAY = 0xFFCED8D2;
    public static final int LINE_NIGHT = 0xFF2B3A4C;
    public static final int ACCENT_DAY = 0xFF6F9C88;
    public static final int ACCENT_NIGHT = 0xFF7FB9A2;
    public static final int CARD_DAY = 0xFFFFFFFF;
    public static final int CARD_NIGHT = 0xFF1A2432;

    private Theme() {}

    private static boolean forceLight = false;
    public static void setForceLight(boolean v) { forceLight = v; }

    public static boolean night(Context c) {
        if (forceLight) return false;
        int o = Store.nightMode(c);
        if (o == 1) return true;
        if (o == 0) return false;
        return nightNow();
    }

    public static boolean nightNow() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h < 6 || h >= 18;
    }

    public static int bg(Context c) { return night(c) ? BG_NIGHT : BG_DAY; }
    public static int ink(Context c) { return night(c) ? INK_NIGHT : INK_DAY; }
    public static int muted(Context c) { return night(c) ? MUTED_NIGHT : MUTED_DAY; }
    public static int line(Context c) { return night(c) ? LINE_NIGHT : LINE_DAY; }
    public static final int[] PAL_DAY = {0xFF6F9C88, 0xFF5B84B1, 0xFFC08A5E, 0xFF8B6FA8};
    public static final int[] PAL_NIGHT = {0xFF7FB9A2, 0xFF7FA6D0, 0xFFD0A276, 0xFFA992C4};
    public static final String[] PAL_NAMES = {"松绿", "雾蓝", "陶土", "灰紫"};

    public static int accentIndex(Context c) {
        int i = Store.accent(c);
        return (i < 0 || i >= PAL_DAY.length) ? 0 : i;
    }

    public static int accent(Context c) { return night(c) ? PAL_NIGHT[accentIndex(c)] : PAL_DAY[accentIndex(c)]; }
    public static int card(Context c) { return night(c) ? CARD_NIGHT : CARD_DAY; }
}
