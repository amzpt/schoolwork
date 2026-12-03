package e.bottle;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

public final class PlantPainter {
    private PlantPainter() {}

    public static void draw(Canvas c, float cx, float baseY, float height, float growth, int color) {
        float g = growth < 0f ? 0f : (growth > 1f ? 1f : growth);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStrokeCap(Paint.Cap.ROUND);

        float growH = height * (0.07f + 0.93f * g);
        float stemX = cx;

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.6f, height * 0.013f));
        Path stem = new Path();
        stem.moveTo(stemX, baseY);
        stem.quadTo(stemX + height * 0.05f, baseY - growH * 0.55f, stemX + height * 0.015f, baseY - growH);
        c.drawPath(stem, p);

        int leaves = (int) (g * 4.0f) + 1;
        if (leaves > 4) leaves = 4;
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < leaves; i++) {
            float t = 0.30f + 0.17f * i;
            float y = baseY - growH * t;
            float side = (i % 2 == 0) ? 1f : -1f;
            float lw = height * (0.15f + 0.10f * g);
            float lh = lw * 0.46f;
            Path leaf = new Path();
            leaf.moveTo(cx, y);
            leaf.quadTo(cx + side * lw * 0.65f, y - lh * 1.9f, cx + side * lw, y - lh * 0.35f);
            leaf.quadTo(cx + side * lw * 0.55f, y + lh * 0.75f, cx, y);
            c.drawPath(leaf, p);
        }

        if (g > 0.88f) {
            float f = height * 0.075f * ((g - 0.88f) / 0.12f);
            float fx = cx + height * 0.015f;
            float fy = baseY - growH - f * 0.5f;
            for (int i = 0; i < 5; i++) {
                float a = (float) (Math.PI * 2 * i / 5.0);
                c.drawCircle(fx + (float) Math.cos(a) * f, fy + (float) Math.sin(a) * f, f * 0.62f, p);
            }
            c.drawCircle(fx, fy, f * 0.5f, p);
        } else if (g <= 0.02f) {
            c.drawCircle(cx, baseY - height * 0.02f, height * 0.022f, p);
        }
    }
}
