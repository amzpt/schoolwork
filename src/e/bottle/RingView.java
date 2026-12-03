package e.bottle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public class RingView extends View {
    private float progress = 0f;
    private int trackColor = 0x22888C8C;
    private int barColor = 0xFF6F9C88;
    private float strokeDp = 4f;
    private boolean showTicks = false;

    public RingView(Context c) { super(c); }

    public void setProgress(float v) {
        progress = v < 0f ? 0f : (v > 1f ? 1f : v);
        invalidate();
    }

    public void setColors(int track, int bar) { trackColor = track; barColor = bar; invalidate(); }
    public void setStrokeDp(float v) { strokeDp = v; invalidate(); }
    public void setTicks(boolean v) { showTicks = v; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float sw = Ui.dp(getContext(), strokeDp);
        float inset = sw / 2f + Ui.dp(getContext(), 1f);
        RectF oval = new RectF(inset, inset, w - inset, h - inset);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setStrokeCap(Paint.Cap.ROUND);

        p.setColor(trackColor);
        c.drawArc(oval, -90f, 360f, false, p);

        if (showTicks) {
            p.setStrokeWidth(sw * 0.42f);
            p.setColor(trackColor);
            float rMid = Math.min(w, h) / 2f - inset;
            float cx = w / 2f, cy = h / 2f;
            for (int i = 0; i < 12; i++) {
                double a = Math.toRadians(-90 + i * 30);
                float x1 = cx + (float) Math.cos(a) * (rMid - Ui.dp(getContext(), 5f));
                float y1 = cy + (float) Math.sin(a) * (rMid - Ui.dp(getContext(), 5f));
                float x2 = cx + (float) Math.cos(a) * (rMid - Ui.dp(getContext(), 1f));
                float y2 = cy + (float) Math.sin(a) * (rMid - Ui.dp(getContext(), 1f));
                c.drawLine(x1, y1, x2, y2, p);
            }
        }

        if (progress > 0.001f) {
            p.setStrokeWidth(sw);
            p.setColor(barColor);
            c.drawArc(oval, -90f, 360f * progress, false, p);

            double a = Math.toRadians(-90 + 360 * progress);
            float cx = w / 2f, cy = h / 2f;
            float rMid = Math.min(w, h) / 2f - inset;
            float dx = cx + (float) Math.cos(a) * rMid;
            float dy = cy + (float) Math.sin(a) * rMid;
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(barColor);
            c.drawCircle(dx, dy, sw * 1.15f, dot);
            dot.setColor(0xFFFFFFFF);
            c.drawCircle(dx, dy, sw * 0.52f, dot);
        }
    }
}
