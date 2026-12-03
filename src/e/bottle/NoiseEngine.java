package e.bottle;

import android.content.Context;
import android.media.MediaPlayer;

public final class NoiseEngine {
    public static final String[] KEYS = new String[] {"", "rain", "water", "fire"};
    public static final String[] NAMES = new String[] {"关", "雨声", "水流", "篝火"};
    private static final int[] RAW = new int[] {0, R.raw.rain, R.raw.water, R.raw.fire};

    private static MediaPlayer mp;
    private static int playingRaw = 0;

    private NoiseEngine() {}

    public static void play(Context c, String key) {
        int idx = 0;
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) idx = i;
        if (idx == 0) { stop(); return; }
        if (mp != null && playingRaw == RAW[idx] && mp.isPlaying()) return;
        stop();
        try {
            mp = MediaPlayer.create(c, RAW[idx]);
            if (mp != null) {
                mp.setLooping(true);
                float v = Store.volume(c) / 100f;
                mp.setVolume(v, v);
                mp.start();
                playingRaw = RAW[idx];
            }
        } catch (Throwable t) {
            mp = null;
        }
    }

    public static void stop() {
        if (mp != null) {
            try { mp.stop(); } catch (Throwable ignored) {}
            try { mp.release(); } catch (Throwable ignored) {}
            mp = null;
            playingRaw = 0;
        }
    }
}
