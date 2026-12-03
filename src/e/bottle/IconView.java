package e.bottle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public class IconView extends View {
    public static final int BAG = 0;
    public static final int GEAR = 1;
    public static final int BOOK = 2;
    public static final int SHOP = 3;
    public static final int JAR = 4;

    private int type = BAG;
    private int color = 0xFF33443F;

    public IconView(Context c, int type) {
        super(c);
        this.type = type;
    }

    public void setColor(int col) { color = col; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float s = Math.min(w, h);
        float ox = (w - s) / 2f, oy = (h - s) / 2f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.5f, s * 0.07f));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        if (type == BAG) {
            Path handle = new Path();
            handle.moveTo(ox + s * 0.36f, oy + s * 0.38f);
            handle.quadTo(ox + s * 0.50f, oy + s * 0.16f, ox + s * 0.64f, oy + s * 0.38f);
            c.drawPath(handle, p);
            c.drawRoundRect(new RectF(ox + s * 0.18f, oy + s * 0.38f, ox + s * 0.82f, oy + s * 0.86f), s * 0.12f, s * 0.12f, p);
            c.drawLine(ox + s * 0.18f, oy + s * 0.58f, ox + s * 0.82f, oy + s * 0.58f, p);
        } else if (type == GEAR) {
            float cx = ox + s / 2f, cy = oy + s / 2f;
            float rOut = s * 0.30f, rIn = s * 0.115f;
            for (int i = 0; i < 8; i++) {
                double a = Math.PI / 4.0 * i;
                c.drawLine(cx + (float) Math.cos(a) * rOut, cy + (float) Math.sin(a) * rOut,
                           cx + (float) Math.cos(a) * (rOut + s * 0.11f), cy + (float) Math.sin(a) * (rOut + s * 0.11f), p);
            }
            c.drawCircle(cx, cy, rOut, p);
            c.drawCircle(cx, cy, rIn, p);
        } else if (type == BOOK) {
            c.drawRoundRect(new RectF(ox + s * 0.20f, oy + s * 0.18f, ox + s * 0.80f, oy + s * 0.84f), s * 0.08f, s * 0.08f, p);
            c.drawLine(ox + s * 0.35f, oy + s * 0.18f, ox + s * 0.35f, oy + s * 0.84f, p);
            c.drawLine(ox + s * 0.46f, oy + s * 0.38f, ox + s * 0.70f, oy + s * 0.38f, p);
            c.drawLine(ox + s * 0.46f, oy + s * 0.52f, ox + s * 0.70f, oy + s * 0.52f, p);
        } else if (type == JAR) {
            c.drawRoundRect(new RectF(ox + s * 0.30f, oy + s * 0.14f, ox + s * 0.70f, oy + s * 0.26f), s * 0.05f, s * 0.05f, p);
            Path jar = new Path();
            jar.moveTo(ox + s * 0.34f, oy + s * 0.24f);
            jar.lineTo(ox + s * 0.30f, oy + s * 0.34f);
            jar.lineTo(ox + s * 0.24f, oy + s * 0.46f);
            jar.lineTo(ox + s * 0.22f, oy + s * 0.80f);
            jar.quadTo(ox + s * 0.50f, oy + s * 0.90f, ox + s * 0.78f, oy + s * 0.80f);
            jar.lineTo(ox + s * 0.76f, oy + s * 0.46f);
            jar.lineTo(ox + s * 0.70f, oy + s * 0.34f);
            jar.lineTo(ox + s * 0.66f, oy + s * 0.24f);
            c.drawPath(jar, p);
            c.drawLine(ox + s * 0.30f, oy + s * 0.66f, ox + s * 0.70f, oy + s * 0.66f, p);
        } else {
            Path tag = new Path();
            tag.moveTo(ox + s * 0.24f, oy + s * 0.24f);
            tag.lineTo(ox + s * 0.56f, oy + s * 0.24f);
            tag.lineTo(ox + s * 0.80f, oy + s * 0.50f);
            tag.lineTo(ox + s * 0.52f, oy + s * 0.78f);
            tag.lineTo(ox + s * 0.24f, oy + s * 0.50f);
            tag.close();
            c.drawPath(tag, p);
            c.drawCircle(ox + s * 0.40f, oy + s * 0.40f, s * 0.05f, p);
        }
    }
}
