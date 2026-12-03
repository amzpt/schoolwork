package e.bottle;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class Store {
    private static final String P = "ebottle";

    private Store() {}

    public static SharedPreferences prefs(Context c) { return c.getSharedPreferences(P, Context.MODE_PRIVATE); }

    public static void init(Context c) {
        if (!prefs(c).getBoolean("inited2", false)) {
            prefs(c).edit().putBoolean("inited2", true)
                .putInt("points", 120).putInt("seeds", 1).putInt("minutes", 25).apply();
        }
        if (BuildCfg.DEBUG) {
            prefs(c).edit().putInt("points", 999999).putInt("seeds", 9).apply();
        }
    }

    public static int points(Context c) { return prefs(c).getInt("points", 0); }
    public static void addPoints(Context c, int d) {
        int v = prefs(c).getInt("points", 0) + d;
        prefs(c).edit().putInt("points", Math.max(0, v)).apply();
    }
    public static boolean spend(Context c, int d) {
        int v = prefs(c).getInt("points", 0);
        if (v < d) return false;
        prefs(c).edit().putInt("points", v - d).apply();
        return true;
    }

    public static int seeds(Context c) { return prefs(c).getInt("seeds", 0); }
    public static void setSeeds(Context c, int v) { prefs(c).edit().putInt("seeds", Math.max(0, v)).apply(); }

    public static String current(Context c) { return prefs(c).getString("current", ""); }
    public static void setCurrent(Context c, String id) { prefs(c).edit().putString("current", id == null ? "" : id).apply(); }

    public static float growth(Context c) { return prefs(c).getFloat("growth", 0f); }
    public static void setGrowth(Context c, float g) {
        float v = g < 0f ? 0f : (g > 1f ? 1f : g);
        prefs(c).edit().putFloat("growth", v).apply();
    }

    public static int minutes(Context c) { return prefs(c).getInt("minutes", 25); }
    public static void setMinutes(Context c, int m) { prefs(c).edit().putInt("minutes", m).apply(); }

    public static long endAt(Context c) { return prefs(c).getLong("endAt", 0L); }
    public static void setEndAt(Context c, long v) { prefs(c).edit().putLong("endAt", v).apply(); }

    public static String noise(Context c) {
        try {
            Object o = prefs(c).getAll().get("noiseKey");
            return o instanceof String ? (String) o : "";
        } catch (Throwable t) {
            return "";
        }
    }

    public static void setNoise(Context c, String v) { prefs(c).edit().putString("noiseKey", v == null ? "" : v).apply(); }

    public static int accent(Context c) { return prefs(c).getInt("accent", 0); }
    public static void setAccent(Context c, int v) { prefs(c).edit().putInt("accent", v).apply(); }

    public static int volume(Context c) { return prefs(c).getInt("volume", 70); }
    public static void setVolume(Context c, int v) { prefs(c).edit().putInt("volume", Math.max(0, Math.min(100, v))).apply(); }

    public static final String SEED = "seed";

    public static String pendingReveal(Context c) { return prefs(c).getString("pendingReveal", ""); }
    public static void setPendingReveal(Context c, String id) { prefs(c).edit().putString("pendingReveal", id == null ? "" : id).apply(); }

    public static boolean freeSeedPending(Context c) { return prefs(c).getBoolean("freeSeedPending", false); }
    public static void setFreeSeedPending(Context c, boolean v) { prefs(c).edit().putBoolean("freeSeedPending", v).apply(); }

    public static boolean seedFree(Context c) { return prefs(c).getBoolean("seedFree", false); }
    public static void setSeedFree(Context c, boolean v) { prefs(c).edit().putBoolean("seedFree", v).apply(); }

    public static boolean pendingNew(Context c) { return prefs(c).getBoolean("pendingNew", true); }

    public static String finishCurrent(Context c) {
        String cur = current(c);
        boolean night = Theme.night(c);
        boolean wasNew;
        String pick;
        if (SEED.equals(cur)) {
            java.util.List<String> have = unlocked(c);
            pick = Plants.randomFor(night, have, seedFree(c));
            wasNew = !have.contains(pick);
        } else {
            pick = cur;
            wasNew = !unlocked(c).contains(pick);
        }
        unlock(c, pick);
        setCurrent(c, "");
        setGrowth(c, 0f);
        setSeedFree(c, false);
        prefs(c).edit().putBoolean("pendingNew", wasNew).apply();
        setPendingReveal(c, pick);
        return pick;
    }

    public static int nightMode(Context c) { return prefs(c).getInt("nightMode", -1); }
    public static void setNightMode(Context c, int v) { prefs(c).edit().putInt("nightMode", v).apply(); }

    public static List<String> unlocked(Context c) {
        String s = prefs(c).getString("unlocked", "");
        List<String> out = new ArrayList<>();
        if (s == null || s.isEmpty()) return out;
        for (String t : s.split(",")) if (!t.isEmpty()) out.add(t);
        return out;
    }

    public static boolean isUnlocked(Context c, String id) { return unlocked(c).contains(id); }

    public static void unlock(Context c, String id) {
        if (isUnlocked(c, id)) return;
        List<String> l = unlocked(c);
        l.add(id);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < l.size(); i++) { if (i > 0) b.append(','); b.append(l.get(i)); }
        prefs(c).edit().putString("unlocked", b.toString()).apply();
    }
}
