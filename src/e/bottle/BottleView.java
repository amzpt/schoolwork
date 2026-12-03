package e.bottle;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

public class BottleView extends View {
    private String plantId = "";
    private float growth = 0f;
    private Bitmap bmp;
    private String loadedId = "";

    public BottleView(Context c) { super(c); }

    public void set(String id, float g) {
        plantId = id == null ? "" : id;
        growth = g;
        if (!plantId.equals(loadedId)) { bmp = loadPlant(plantId); loadedId = plantId; }
        invalidate();
    }

    private Bitmap loadPlant(String id) {
        if (id.isEmpty() || Store.SEED.equals(id)) return null;
        try {
            int res = getResources().getIdentifier("plant_" + id, "drawable", getContext().getPackageName());
            if (res == 0) return null;
            return BitmapFactory.decodeResource(getResources(), res);
        } catch (Throwable t) {
            return null;
        }
    }

    @Override protected void onDraw(Canvas c) {
        boolean night = Theme.night(getContext());
        float w = getWidth(), h = getHeight();
        float r = Math.min(w, h) * 0.415f;
        float cx = w / 2f, cy = h / 2f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 地面投影
        p.setColor(night ? 0x26000000 : 0x14000000);
        c.drawOval(new RectF(cx - r * 0.58f, cy + r * 0.94f, cx + r * 0.58f, cy + r * 0.94f + r * 0.075f), p);

        // 球体底光
        p.setShader(new RadialGradient(cx, cy + r * 0.25f, r * 1.15f,
            new int[]{night ? 0x1E7FB9A2 : 0x1498C0AE, 0x00000000}, null, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, p);
        p.setShader(null);

        c.save();
        Path clip = new Path();
        clip.addCircle(cx, cy, r, Path.Direction.CW);
        c.clipPath(clip);

        // 瓶内植株基线
        float baseY = cy + r * 0.70f;
        Paint wash = new Paint(Paint.ANTI_ALIAS_FLAG);
        wash.setShader(new LinearGradient(0, baseY - r * 1.1f, 0, baseY + r * 0.1f,
            night ? 0x1A6FA894 : 0x10FFFFFF, night ? 0x336FA894 : 0x1AFFFFFF, Shader.TileMode.CLAMP));
        c.drawRect(cx - r, cy - r, cx + r, cy + r, wash);

        if (bmp != null) {
            float targetH = (r * 1.30f) * (0.18f + 0.82f * growth);
            float scale = targetH / bmp.getHeight();
            float dw = bmp.getWidth() * scale;
            float maxW = r * 1.52f;
            if (dw > maxW) { dw = maxW; targetH = bmp.getHeight() * (maxW / bmp.getWidth()); }
            Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
            bp.setFilterBitmap(true);
            bp.setAlpha((int) (255 * (0.45f + 0.55f * growth)));
            c.drawBitmap(bmp, new Rect(0, 0, bmp.getWidth(), bmp.getHeight()),
                new RectF(cx - dw / 2f, baseY - targetH, cx + dw / 2f, baseY), bp);
        } else if (Store.SEED.equals(plantId)) {
            // 一小撮土 + 一根芽
            Paint soil = new Paint(Paint.ANTI_ALIAS_FLAG);
            soil.setColor(night ? 0x3A6B5A47 : 0x336B5A47);
            float mw = r * (0.38f + 0.10f * growth);
            c.drawOval(new RectF(cx - mw, baseY - r * 0.13f, cx + mw, baseY + r * 0.02f), soil);
            PlantPainter.draw(c, cx, baseY - r * 0.04f, r * (0.62f + 0.38f * growth), growth, night ? 0xFF8FB3A4 : 0xFF6F9C88);
        } else if (!plantId.isEmpty()) {
            PlantPainter.draw(c, cx, baseY, r * (0.46f + 0.54f * growth), growth, night ? 0xFF8FB3A4 : 0xFF6F9C88);
        } else {
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(night ? 0x33FFFFFF : 0x22000000);
            c.drawCircle(cx, baseY - r * 0.02f, r * 0.05f, dot);
        }
        c.restore();

        // 玻璃球轮廓
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(getContext(), 1.4f));
        p.setColor(night ? 0x3DFFFFFF : 0x2EFFFFFF);
        c.drawCircle(cx, cy, r, p);
        p.setStrokeWidth(Ui.dp(getContext(), 1f));
        p.setColor(Theme.line(getContext()));
        c.drawCircle(cx, cy, r, p);

        // 两条高光弧
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(night ? 0x66FFFFFF : 0x8CFFFFFF);
        p.setStrokeWidth(r * 0.052f);
        RectF big = new RectF(cx - r * 0.80f, cy - r * 0.80f, cx + r * 0.80f, cy + r * 0.80f);
        c.drawArc(big, 196f, 62f, false, p);

        p.setColor(night ? 0x3DFFFFFF : 0x5AFFFFFF);
        p.setStrokeWidth(r * 0.030f);
        RectF small = new RectF(cx - r * 0.66f, cy - r * 0.66f, cx + r * 0.66f, cy + r * 0.66f);
        c.drawArc(small, 24f, 34f, false, p);
    }
}
