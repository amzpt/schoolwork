package e.bottle;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.util.HashMap;

public final class PlantArt {
    private static final HashMap<String, Bitmap> CACHE = new HashMap<>();

    private PlantArt() {}

    public static Bitmap bitmap(Context c, String id) {
        if (id == null || id.isEmpty()) return null;
        if (CACHE.containsKey(id)) return CACHE.get(id);
        Bitmap b = null;
        try {
            int res = c.getResources().getIdentifier("plant_" + id, "drawable", c.getPackageName());
            if (res != 0) b = BitmapFactory.decodeResource(c.getResources(), res);
        } catch (Throwable ignored) {}
        CACHE.put(id, b);
        return b;
    }

    public static boolean has(Context c, String id) { return bitmap(c, id) != null; }
}
