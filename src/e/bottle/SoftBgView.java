package e.bottle;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.RectF;
import android.view.View;

public class SoftBgView extends View {
    private final BlurMaskFilter blur;

    public SoftBgView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        blur = new BlurMaskFilter(Ui.dp(c, 44f), BlurMaskFilter.Blur.NORMAL);
    }

    public void shake() {
        animate().translationX(Ui.dp(getContext(), 7f)).setDuration(70).withEndAction(new Runnable() {
            @Override public void run() {
                animate().translationX(Ui.dp(getContext(), -7f)).setDuration(70).withEndAction(new Runnable() {
                    @Override public void run() { animate().translationX(0f).setDuration(90).start(); }
                }).start();
            }
        }).start();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float x0 = w * 0.58f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint seam = new Paint(Paint.ANTI_ALIAS_FLAG);
        seam.setShader(new LinearGradient(x0 - w * 0.14f, 0, x0 + w * 0.06f, 0, 0x0098C0AE, 0x1698C0AE, Shader.TileMode.CLAMP));
        c.drawRect(x0 - w * 0.14f, 0, w, h, seam);

        p.setMaskFilter(blur);
        p.setColor(0x3398C0AE);
        c.drawOval(new RectF(x0 - w * 0.06f, h * 0.10f, w * 1.05f, h * 0.34f), p);
        p.setColor(0x2A8FB3A4);
        c.drawOval(new RectF(x0 + w * 0.02f, h * 0.40f, w * 1.10f, h * 0.62f), p);
        p.setColor(0x2298C0AE);
        c.drawOval(new RectF(x0 - w * 0.10f, h * 0.66f, w * 0.98f, h * 0.92f), p);
        p.setColor(0x1F5E8577);
        p.setStrokeWidth(Ui.dp(getContext(), 10f));
        p.setStyle(Paint.Style.STROKE);
        c.drawLine(x0 + w * 0.03f, h * 0.92f, x0 + w * 0.16f, h * 0.30f, p);
    }
}
