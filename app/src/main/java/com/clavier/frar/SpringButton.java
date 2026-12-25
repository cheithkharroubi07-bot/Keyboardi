package com.clavier.frar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

public class SpringButton extends View {
    public String label = "";
    public String code = "";
    private boolean isSpecial = false;
    private boolean isAccent = false;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderBottomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private static class Spring {
        float at = 0, to = 0, speed = 0;
        void step() {
            speed += (to - at) * 0.005f - speed * 0.06f;
            at += speed;
        }
    }

    private final Spring press = new Spring();
    private final Spring sx = new Spring();
    private final Spring sy = new Spring();

    private float startX = 0, startY = 0;
    private float touchX = 0, touchY = 0;
    private boolean isTouching = false;
    private long lastTime = System.nanoTime();
    private OnKeyPressListener listener;

    public interface OnKeyPressListener {
        void onPress(String code);
    }

    public SpringButton(Context context, String label, String code, boolean isSpecial, boolean isAccent) {
        super(context);
        this.label = label;
        this.code = code;
        this.isSpecial = isSpecial;
        this.isAccent = isAccent;

        borderBottomPaint.setStyle(Paint.Style.STROKE);
        borderBottomPaint.setStrokeWidth(1.5f);
        borderBottomPaint.setColor(isAccent ? Color.parseColor("#A9C8F5") : Color.parseColor("#C8CDD4"));

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(isAccent);
        textPaint.setColor(isAccent ? Color.WHITE : Color.parseColor("#1C1C1E"));
    }

    public void setOnKeyPressListener(OnKeyPressListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                isTouching = true;
                startX = event.getX();
                startY = event.getY();
                touchX = startX;
                touchY = startY;
                press.to = 1f;
                lastTime = System.nanoTime();
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                touchX = event.getX();
                touchY = event.getY();
                float density = getResources().getDisplayMetrics().density;
                sx.to = (float) (8.0 * Math.tanh((touchX - startX) / 90.0)) * density;
                sy.to = (float) (8.0 * Math.tanh((touchY - startY) / 90.0)) * density;
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
                if (listener != null) listener.onPress(code);
            case MotionEvent.ACTION_CANCEL:
                isTouching = false;
                press.to = sx.to = sy.to = 0f;
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = System.nanoTime();
        float elapsedMs = (now - lastTime) / 1_000_000f;
        if (elapsedMs > 50) elapsedMs = 50;

        int steps = (int) (elapsedMs / 4f);
        if (steps > 0) {
            for (int i = 0; i < steps; i++) {
                press.step();
                sx.step();
                sy.step();
            }
            lastTime = now;
        }

        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float density = getResources().getDisplayMetrics().density;
        float margin = 3f * density;
        float grow = 1f + (press.at * 20f) / w;
        float far = Math.abs(sx.at) - Math.abs(sy.at);
        float elong = 1f + (far * 1.2f) / w;

        canvas.save();
        canvas.translate(sx.at, sy.at);
        canvas.scale(grow * elong, grow / elong, w / 2f, h / 2f);

        rect.set(margin, margin, w - margin, h - margin);
        float radius = isAccent ? (h / 2f) : (10f * density);

        if (isAccent) {
            bgPaint.setColor(Color.parseColor("#2F74E6"));
        } else if (isSpecial) {
            bgPaint.setColor(Color.parseColor("#D5D8DC"));
        } else {
            bgPaint.setColor(Color.WHITE);
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        if (press.at > 0.01f) {
            int alpha = (int) (Math.min(1f, press.at * 0.25f) * 255);
            int lightColor = Color.argb(alpha, 255, 255, 255);
            RadialGradient rg = new RadialGradient(
                    touchX == 0 ? w / 2f : touchX,
                    touchY == 0 ? h / 2f : touchY,
                    75f * density,
                    lightColor,
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
            );
            lightPaint.setShader(rg);
            canvas.drawRoundRect(rect, radius, radius, lightPaint);
        }

        canvas.drawRoundRect(rect, radius, radius, borderBottomPaint);

        float textSize = isAccent ? 16f : (label.length() > 3 ? 13f : 20f);
        textPaint.setTextSize(textSize * getResources().getDisplayMetrics().scaledDensity);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = h / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(label, w / 2f, textY, textPaint);

        canvas.restore();

        if (isTouching || Math.abs(press.at) > 0.002f || Math.abs(sx.at) > 0.05f || Math.abs(sy.at) > 0.05f || Math.abs(press.speed) > 0.002f) {
            postInvalidateOnAnimation();
        }
    }
}
