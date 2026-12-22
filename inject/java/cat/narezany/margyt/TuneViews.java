package cat.narezany.margyt;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class TuneViews {
    private TuneViews() {}

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static ImageView cover(Context context, int sizeDp, float radiusDp, int back) {
        ImageView image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable ground = new GradientDrawable();
        ground.setColor(back);
        ground.setCornerRadius(dp(context, radiusDp));
        image.setBackground(ground);
        final float r = dp(context, radiusDp);
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
            }
        });
        image.setClipToOutline(true);
        image.setLayoutParams(new LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp)));
        return image;
    }

    static TextView text(Context context, String words, int colour, float sp, boolean bold) {
        TextView view = new TextView(context);
        view.setText(words);
        view.setTextColor(colour);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        if (bold) view.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        Fonts.apply(view);
        return view;
    }

    static TextView pill(Context context, String words, String glyph, int ink, int fill, View.OnClickListener tap) {
        TextView pill = new TextView(context);
        pill.setText(words);
        pill.setTextColor(ink);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pill.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        Fonts.apply(pill);
        int h = dp(context, 40);
        pill.setMinHeight(h);
        pill.setPadding(dp(context, glyph == null ? 20 : 14), 0, dp(context, 20), 0);
        if (glyph != null) {
            android.graphics.drawable.Drawable icon = SettingsGlyph.make(glyph, ink);
            if (icon != null) {
                icon.setBounds(0, 0, dp(context, 18), dp(context, 18));
                pill.setCompoundDrawables(icon, null, null, null);
                pill.setCompoundDrawablePadding(dp(context, 8));
            }
        }
        pill.setBackground(Expressive.tile(context, fill, (ink & 0xFFFFFF) | 0x33000000, h / 2f, h / 2f, h / 4f));
        pill.setOnClickListener(tap);
        Motion.touch(pill);
        return pill;
    }

    static FrameLayout.LayoutParams fill() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }
}
