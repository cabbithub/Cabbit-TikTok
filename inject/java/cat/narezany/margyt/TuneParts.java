package cat.narezany.margyt;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

final class TuneParts {
    private TuneParts() {}

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static int alpha(int colour, float amount) {
        return (colour & 0xFFFFFF) | (Math.round(255 * Math.max(0, Math.min(1, amount))) << 24);
    }

    static final class Button extends FrameLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        final ImageView icon;
        private float corner = 0.5f, rest = 0.5f, pressedCorner = 0.22f, pressScale = 0.92f;
        private boolean wasPressed;
        private ValueAnimator spring;
        private String glyph;
        private int ink = 0xFFFFFFFF;
        private Spinner spinner;

        Button(Context context, int iconDp) {
            super(context);
            setWillNotDraw(false);
            setClickable(true);
            icon = new ImageView(context);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            addView(icon, new LayoutParams(dp(context, iconDp), dp(context, iconDp), Gravity.CENTER));
            paint.setColor(Color.TRANSPARENT);
        }

        void glyph(String name) {
            if (name.equals(glyph)) return;
            glyph = name;
            icon.setImageDrawable(SettingsGlyph.make(name, ink));
        }

        void drawable(Drawable drawable) {
            glyph = null;
            icon.setImageDrawable(drawable);
            if (drawable != null) drawable.setColorFilter(new android.graphics.PorterDuffColorFilter(ink, android.graphics.PorterDuff.Mode.SRC_IN));
        }

        void colours(int fill, int ink) {
            paint.setColor(fill);
            if (this.ink != ink) {
                this.ink = ink;
                if (glyph != null) icon.setImageDrawable(SettingsGlyph.make(glyph, ink));
                else if (icon.getDrawable() != null) icon.getDrawable().setColorFilter(new android.graphics.PorterDuffColorFilter(ink, android.graphics.PorterDuff.Mode.SRC_IN));
            }
            if (spinner != null) spinner.colour(ink);
            invalidate();
        }

        void loading(boolean on) {
            if (on && spinner == null) {
                spinner = new Spinner(getContext());
                spinner.colour(ink);
                int side = Math.round(icon.getLayoutParams().width * 1.1f);
                addView(spinner, new LayoutParams(side, side, Gravity.CENTER));
            }
            if (spinner != null) spinner.setVisibility(on ? VISIBLE : GONE);
            icon.setVisibility(on ? INVISIBLE : VISIBLE);
        }

        void shape(float restValue, float pressedValue, boolean animate) {
            pressedCorner = pressedValue;
            if (rest == restValue && (animate || corner == restValue)) return;
            rest = restValue;
            if (animate && isAttachedToWindow()) springTo(isPressed() ? pressedCorner : rest, true);
            else {
                if (spring != null) spring.cancel();
                corner = isPressed() ? pressedCorner : rest;
                invalidate();
            }
        }

        void pressScale(float value) {
            pressScale = value;
        }

        private void springTo(float value, boolean bouncy) {
            if (spring != null) spring.cancel();
            spring = ValueAnimator.ofFloat(corner, value);
            spring.setDuration(bouncy ? 420 : 160);
            spring.setInterpolator(bouncy ? new OvershootInterpolator(2.4f) : null);
            spring.addUpdateListener(a -> {
                corner = (float) a.getAnimatedValue();
                invalidate();
            });
            spring.start();
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            boolean pressed = isPressed();
            if (pressed == wasPressed) return;
            wasPressed = pressed;
            if (!Motion.enabled(getContext())) return;
            springTo(pressed ? pressedCorner : rest, !pressed);
            animate().cancel();
            animate().scaleX(pressed ? pressScale : 1f).scaleY(pressed ? pressScale : 1f)
                    .setDuration(pressed ? 90 : 260).setInterpolator(pressed ? null : new OvershootInterpolator(2.2f)).start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (Color.alpha(paint.getColor()) == 0) return;
            rect.set(0, 0, getWidth(), getHeight());
            float r = Math.max(0, Math.min(0.5f, corner)) * Math.min(getWidth(), getHeight());
            canvas.drawRoundRect(rect, r, r, paint);
        }
    }

    static final class Spinner extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private int colour = 0xFFFFFFFF;

        Spinner(Context context) {
            super(context);
        }

        void colour(int value) {
            colour = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            long now = SystemClock.uptimeMillis();
            int shapes = 7;
            float along = (now % (650L * shapes)) / 650f;
            int from = (int) along, to = (from + 1) % shapes;
            float t = along - from;
            float eased = t <= 0 ? 0 : t >= 1 ? 1 : (float) (1 - Math.pow(1 - t, 3) * Math.cos(t * Math.PI * 1.5));
            float angle = (float) Math.toRadians((now / 650L % 360 + eased) * 50);
            float size = Math.min(w, h) * 0.46f;
            path.rewind();
            for (int i = 0; i < 96; i++) {
                double around = 2 * Math.PI * i / 96;
                float one = radius(from, around);
                float radius = (one + (radius(to, around) - one) * eased) * size;
                float x = w / 2f + radius * (float) Math.cos(around + angle);
                float y = h / 2f + radius * (float) Math.sin(around + angle);
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
            paint.setColor(colour);
            canvas.drawPath(path, paint);
            if (isShown()) postInvalidateOnAnimation();
        }

        private static float radius(int shape, double a) {
            switch (shape) {
                case 0: return 0.78f + 0.22f * (float) Math.pow(Math.abs(Math.cos(a * 4)), 3);
                case 1: return 0.86f + 0.14f * (float) Math.cos(a * 6);
                case 2: return 0.84f + 0.16f * (float) Math.cos(a * 4);
                case 3: return 0.82f + 0.18f * (float) Math.cos(a * 8);
                case 4: return 0.9f + 0.1f * (float) Math.cos(a * 3);
                case 5: return 0.8f + 0.2f * (float) Math.pow(Math.abs(Math.sin(a * 5)), 2);
                default: return 0.88f + 0.12f * (float) Math.cos(a * 10);
            }
        }
    }
}
