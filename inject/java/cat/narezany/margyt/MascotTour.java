package cat.narezany.margyt;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;
import java.lang.ref.WeakReference;

/**
 * First-run onboarding with the 3D Котокролик mascot.
 *
 * Five flat, TikTok-styled steps over a live GL stage. Drag turns the model,
 * idle turns it slowly, every step triggers a small procedural reaction, and
 * any GL/asset problem swaps in the existing 2D cabbit picture. Skip or system
 * back remembers completion; pausing the screen never does.
 */
final class MascotTour {
    private static final String DONE = "mascot_tour_done_v1";
    private static final int STEP_COUNT = 5;
    private static final WeakReference<Dialog> NONE = new WeakReference<>(null);
    private static WeakReference<Dialog> open = NONE;
    private static WeakReference<Activity> owner = new WeakReference<>(null);
    private static MascotStage currentStage;

    private MascotTour() {}

    static boolean pending(Context context) {
        try {
            return !context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                    .getBoolean(DONE, false);
        } catch (Throwable error) {
            return false;
        }
    }

    static boolean isShowing() {
        Dialog dialog = open.get();
        return dialog != null && dialog.isShowing();
    }

    static void maybeShow(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String name = activity.getClass().getName();
        if (!(activity instanceof SettingsActivity) && !SettingsRow.SETTINGS_ACTIVITY.equals(name)) return;
        if (!pending(activity)) return;
        final WeakReference<Activity> target = new WeakReference<>(activity);
        activity.getWindow().getDecorView().postDelayed(() -> {
            Activity current = target.get();
            if (current == null || current != Screen.now() || current.isFinishing() || current.isDestroyed()) return;
            if (!current.getWindow().getDecorView().hasWindowFocus()) return;
            if (!pending(current)) return;
            if (Tutorial.isShowing()) {
                // The old walkthrough was opened manually; wait for it to close.
                maybeShow(current);
                return;
            }
            if (!CrashConsent.asked(current)) {
                CrashConsent.show(current, () -> maybeShow(current));
                return;
            }
            present(current);
        }, 700L);
    }

    /** Manual replay from "About the mod". */
    static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (Tutorial.isShowing()) return;
        present(activity);
    }

    private static void present(final Activity activity) {
        Dialog previous = open.get();
        if (previous != null && previous.isShowing()) return;
        if (activity.isFinishing() || activity.isDestroyed() || Tutorial.isShowing()) return;

        final Skin skin = Skin.remembered(activity);
        final int accent = Accent.colour() | 0xFF000000;
        final int ink = onAccent(accent);

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(false);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setDimAmount(0.46f);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            if (Build.VERSION.SDK_INT >= 26) {
                int flags = window.getDecorView().getSystemUiVisibility();
                if (skin.dark()) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                else flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                window.getDecorView().setSystemUiVisibility(flags);
            }
            window.setNavigationBarColor(skin.page);
        }

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setClickable(true);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(activity, 20), dp(activity, 14), dp(activity, 20), dp(activity, 18));
        GradientDrawable cardShape = new GradientDrawable();
        cardShape.setColor(skin.card);
        float corner = dp(activity, 20);
        cardShape.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        card.setBackground(cardShape);
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        int cardWidth = Math.min(dp(activity, 520), screenWidth > 0 ? screenWidth : dp(activity, 360));
        FrameLayout.LayoutParams cardAt = new FrameLayout.LayoutParams(
                cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        root.addView(card, cardAt);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(activity, Text.MASCOT_TOUR_NAME, skin.text,
                TypedValue.COMPLEX_UNIT_SP, 18f, true);
        header.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView skip = text(activity, Text.TUTORIAL_SKIP, skin.muted(),
                TypedValue.COMPLEX_UNIT_SP, 14f, true);
        skip.setGravity(Gravity.CENTER);
        skip.setMinHeight(dp(activity, 44));
        skip.setPadding(dp(activity, 12), 0, dp(activity, 2), 0);
        skip.setFocusable(true);
        Motion.touch(skip);
        header.addView(skip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(header);

        final FrameLayout stageBox = new FrameLayout(activity);
        GradientDrawable stageShape = new GradientDrawable();
        stageShape.setColor(Expressive.mix(skin.card, accent, skin.dark() ? 0.16f : 0.09f));
        stageShape.setCornerRadius(dp(activity, 16));
        stageBox.setBackground(stageShape);
        int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;
        int stageHeight = Math.max(dp(activity, 150),
                Math.min(dp(activity, 210), Math.round(screenHeight * 0.26f)));
        LinearLayout.LayoutParams stageAt = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, stageHeight);
        stageAt.topMargin = dp(activity, 8);
        card.addView(stageBox, stageAt);

        MascotStage stage = new MascotStage(activity, error -> showFallback(activity, stageBox, skin));
        currentStage = stage;
        stageBox.addView(stage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView hint = text(activity, Text.MASCOT_TOUR_DRAG_HINT, skin.muted(),
                TypedValue.COMPLEX_UNIT_SP, 12f, false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(activity, 7), 0, dp(activity, 2));
        card.addView(hint, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout dots = new LinearLayout(activity);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, dp(activity, 6), 0, dp(activity, 8));
        for (int i = 0; i < STEP_COUNT; i++) {
            View dot = new View(activity);
            LinearLayout.LayoutParams dotAt = new LinearLayout.LayoutParams(
                    dp(activity, 6), dp(activity, 6));
            dotAt.leftMargin = dp(activity, 3);
            dotAt.rightMargin = dp(activity, 3);
            dots.addView(dot, dotAt);
        }
        card.addView(dots, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView title = text(activity, "", skin.text, TypedValue.COMPLEX_UNIT_SP, 21f, true);
        title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        card.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView body = text(activity, "", skin.text, TypedValue.COMPLEX_UNIT_SP, 15f, false);
        body.setAlpha(0.86f);
        body.setLineSpacing(0f, 1.18f);
        body.setMinHeight(dp(activity, 92));
        body.setPadding(0, dp(activity, 6), 0, dp(activity, 4));
        card.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        final TextView back = button(activity, Text.TUTORIAL_BACK, false, skin);
        final TextView next = button(activity, Text.TUTORIAL_NEXT, true, skin);
        actions.addView(back, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(next, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams actionsAt = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsAt.topMargin = dp(activity, 10);
        card.addView(actions, actionsAt);

        Fonts.applyTree(card);

        final int[] step = {0};
        final Runnable render = () -> {
            int current = step[0];
            title.setText(Text.MASCOT_TOUR_TITLES[current]);
            body.setText(Text.MASCOT_TOUR_WORDS[current]);
            next.setText(current == STEP_COUNT - 1 ? Text.TUTORIAL_DONE : Text.TUTORIAL_NEXT);
            back.setVisibility(current == 0 ? View.GONE : View.VISIBLE);
            for (int i = 0; i < STEP_COUNT; i++) {
                View dot = dots.getChildAt(i);
                boolean active = i == current;
                LinearLayout.LayoutParams dotAt = (LinearLayout.LayoutParams) dot.getLayoutParams();
                int width = dp(activity, active ? 18 : 6);
                if (dotAt.width != width) {
                    dotAt.width = width;
                    dot.setLayoutParams(dotAt);
                }
                dot.setBackground(pill(activity,
                        active ? accent : Expressive.mix(skin.card, skin.text, 0.22f),
                        dp(activity, 3)));
            }
            stage.setStep(current);
            Motion.change(title);
        };
        render.run();

        skip.setOnClickListener(v -> {
            finish(activity);
            close(dialog);
        });
        back.setOnClickListener(v -> {
            if (step[0] > 0) {
                step[0]--;
                render.run();
            }
        });
        next.setOnClickListener(v -> {
            if (step[0] == STEP_COUNT - 1) {
                finish(activity);
                close(dialog);
            } else {
                step[0]++;
                render.run();
            }
        });
        dialog.setOnCancelListener(d -> finish(activity));
        dialog.setOnDismissListener(d -> {
            MascotStage stageNow = currentStage;
            currentStage = null;
            if (stageNow != null) {
                try { stageNow.onPause(); } catch (Throwable ignored) { }
            }
            if (open.get() == dialog) {
                open = NONE;
                owner = new WeakReference<>(null);
            }
        });

        open = new WeakReference<>(dialog);
        owner = new WeakReference<>(activity);
        dialog.setContentView(root);
        dialog.show();
        Window shown = dialog.getWindow();
        if (shown != null) {
            shown.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            shown.setGravity(Gravity.BOTTOM);
        }
        stage.onResume();
    }

    /** Pausing the screen closes the window without marking the tour as seen. */
    static void paused(Activity activity) {
        if (owner.get() != activity) return;
        Dialog dialog = open.get();
        open = NONE;
        owner = new WeakReference<>(null);
        if (dialog != null) close(dialog);
    }

    private static void finish(Activity activity) {
        try {
            activity.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean(DONE, true).apply();
            // The mascot tour replaces the old automatic walkthrough; the old
            // one stays available manually from the settings "Обучение" row.
            Tutorial.markDone(activity);
        } catch (Throwable error) {
            Diary.note("mascot tour: " + error);
        }
    }

    private static void close(Dialog dialog) {
        try {
            if (dialog.isShowing()) dialog.dismiss();
        } catch (Throwable ignored) { }
    }

    private static void showFallback(Activity activity, FrameLayout box, Skin skin) {
        if (box == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        box.removeAllViews();
        try (InputStream input = activity.getAssets().open("margyt/tilcayo_run.png")) {
            Bitmap picture = BitmapFactory.decodeStream(input);
            if (picture != null) {
                ImageView image = new ImageView(activity);
                image.setImageBitmap(picture);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                int pad = Math.round(24f * activity.getResources().getDisplayMetrics().density);
                image.setPadding(pad, pad, pad, pad);
                image.setContentDescription(Text.MASCOT_TOUR_NAME);
                box.addView(image, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                return;
            }
        } catch (Throwable ignored) { }
        TextView fallback = text(activity, Text.MASCOT_TOUR_NAME, skin.text,
                TypedValue.COMPLEX_UNIT_SP, 22f, true);
        fallback.setGravity(Gravity.CENTER);
        box.addView(fallback, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static TextView text(Activity activity, String value, int colour, int unit, float size,
                                 boolean medium) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextColor(colour);
        view.setTextSize(unit, size);
        if (medium) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setIncludeFontPadding(false);
        return view;
    }

    private static TextView button(Activity activity, String label, boolean primary, Skin skin) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setMinHeight(dp(activity, 48));
        view.setMinimumWidth(dp(activity, 96));
        view.setPadding(dp(activity, 18), 0, dp(activity, 18), 0);
        view.setFocusable(true);
        int accent = Accent.colour() | 0xFF000000;
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(activity, 10));
        if (primary) {
            shape.setColor(accent);
            view.setTextColor(onAccent(accent));
        } else {
            shape.setColor(Expressive.mix(skin.card, skin.text, 0.08f));
            view.setTextColor(skin.text);
        }
        view.setBackground(shape);
        Motion.touch(view);
        return view;
    }

    private static GradientDrawable pill(Activity activity, int colour, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(colour);
        shape.setCornerRadius(radius);
        return shape;
    }

    private static int onAccent(int colour) {
        double brightness = 0.299 * Color.red(colour) + 0.587 * Color.green(colour)
                + 0.114 * Color.blue(colour);
        return brightness > 165.0 ? 0xFF111111 : 0xFFFFFFFF;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
