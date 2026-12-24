package cat.narezany.margyt;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.ref.WeakReference;

/**
 * A calm video break after a chosen number of videos or a chosen time.
 *
 * Everything is local: the loop and its poster come from the apk, the choice
 * and counters live in SharedPreferences, and no request is sent anywhere.
 * The HD copy of the same clip is on GitHub for anyone who wants it.
 */
public final class VideoRest {
    private VideoRest() {}

    static final String KEY_ON = "video_rest_on", KEY_MODE = "video_rest_mode",
            KEY_COUNT = "video_rest_count", KEY_MINUTES = "video_rest_minutes";
    private static final String SEEN_AID = "video_rest_seen_aid",
            COUNTED = "video_rest_counted", SPENT = "video_rest_spent";

    static final int MODE_VIDEOS = 0, MODE_TIME = 1;
    static final int MIN_VIDEOS = 100, MAX_VIDEOS = 300, DEFAULT_VIDEOS = 150;
    static final int MIN_MINUTES = 60, MAX_MINUTES = 120, DEFAULT_MINUTES = 90;
    private static final int REST_SECONDS = 30;
    private static final long CHECK_EVERY = 15_000L;
    private static final String HD_URL =
            "https://github.com/cabbithub/Cabbit-TikTok/releases/latest/download/rest-hd.mp4";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> active = new WeakReference<>(null);
    private static long lastTick;
    private static Rest showing;
    private static boolean scheduled;

    private static SharedPreferences prefs() {
        Context context = Margy.context();
        return context == null ? null : context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE);
    }

    public static boolean enabled() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_ON, true);
    }

    static void setEnabled(Context context, boolean on) {
        Context c = context == null ? Margy.context() : context;
        if (c != null) c.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ON, on).apply();
        lastTick = 0;
        if (!on) dismiss();
        resetProgress();
        if (on) schedule();
    }

    static int mode() {
        SharedPreferences p = prefs();
        int value = p == null ? MODE_VIDEOS : p.getInt(KEY_MODE, MODE_VIDEOS);
        return value == MODE_TIME ? MODE_TIME : MODE_VIDEOS;
    }

    static void setMode(int value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(KEY_MODE, value == MODE_TIME ? MODE_TIME : MODE_VIDEOS).apply();
        resetProgress();
    }

    static int countTarget() {
        SharedPreferences p = prefs();
        return clamp(p == null ? DEFAULT_VIDEOS : p.getInt(KEY_COUNT, DEFAULT_VIDEOS), MIN_VIDEOS, MAX_VIDEOS);
    }

    static void setCount(int value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(KEY_COUNT, clamp(value, MIN_VIDEOS, MAX_VIDEOS)).apply();
    }

    static int minutesTarget() {
        SharedPreferences p = prefs();
        return clamp(p == null ? DEFAULT_MINUTES : p.getInt(KEY_MINUTES, DEFAULT_MINUTES), MIN_MINUTES, MAX_MINUTES);
    }

    static void setMinutes(int value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(KEY_MINUTES, clamp(value, MIN_MINUTES, MAX_MINUTES)).apply();
    }

    private static int clamp(int value, int low, int high) {
        return Math.max(low, Math.min(high, value));
    }

    private static void resetProgress() {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(COUNTED, 0).putLong(SPENT, 0).apply();
    }

    /** One unique video started playing. */
    static void video(String aid) {
        if (aid == null || aid.isEmpty() || !enabled()) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> video(aid));
            return;
        }
        SharedPreferences p = prefs();
        if (p == null || mode() != MODE_VIDEOS || showing != null) return;
        if (aid.equals(p.getString(SEEN_AID, ""))) return;
        p.edit().putString(SEEN_AID, aid).apply();
        int now = p.getInt(COUNTED, 0) + 1;
        if (now >= countTarget()) {
            if (!startRest(activity())) p.edit().putInt(COUNTED, countTarget()).apply();
        } else {
            p.edit().putInt(COUNTED, now).apply();
        }
    }

    /** A TikTok screen is in front and the time counter may run. */
    static void came(Activity activity) {
        if (activity == null) return;
        active = new WeakReference<>(activity);
        lastTick = SystemClock.uptimeMillis();
        schedule();
    }

    /** The app went away: save the visible time only, never the gap. */
    static void paused() {
        tick();
        lastTick = 0;
        active = new WeakReference<>(null);
        MAIN.removeCallbacks(ticker);
        scheduled = false;
    }

    private static final Runnable ticker = new Runnable() {
        @Override public void run() {
            scheduled = false;
            if (!enabled() || showing != null || activity() == null) return;
            tick();
            schedule();
        }
    };

    private static void schedule() {
        if (scheduled || !enabled() || showing != null || activity() == null) return;
        scheduled = true;
        MAIN.postDelayed(ticker, CHECK_EVERY);
    }

    static void tick() {
        if (!enabled() || showing != null) return;
        long now = SystemClock.uptimeMillis();
        long since = lastTick;
        lastTick = now;
        if (since <= 0) return;
        long delta = Math.max(0L, Math.min(60_000L, now - since));
        SharedPreferences p = prefs();
        if (p == null) return;
        long spent = p.getLong(SPENT, 0) + delta;
        if (mode() == MODE_TIME && spent >= minutesTarget() * 60_000L) {
            if (!startRest(activity())) spent = minutesTarget() * 60_000L;
            else return;
        }
        p.edit().putLong(SPENT, spent).apply();
    }

    private static Activity activity() {
        Activity current = active.get();
        if (current != null && !current.isFinishing()) return current;
        Activity screen = Screen.now();
        return screen == null || screen.isFinishing() ? null : screen;
    }

    private static boolean startRest(Activity activity) {
        if (activity == null || activity.isFinishing() || showing != null || !enabled()) return false;
        try {
            Rest rest = new Rest(activity);
            showing = rest;
            resetProgress();
            rest.show();
            return true;
        } catch (Throwable error) {
            Diary.note("video rest: " + error);
            showing = null;
            return false;
        }
    }

    private static void dismiss() {
        Rest open = showing;
        showing = null;
        if (open != null) open.close();
    }

    static void finished() {
        showing = null;
        lastTick = SystemClock.uptimeMillis();
        schedule();
    }

    static void openHd(Context context) {
        if (context == null) context = Margy.context();
        if (context == null) return;
        try {
            Intent get = new Intent(Intent.ACTION_VIEW, Uri.parse(HD_URL));
            get.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(get);
        } catch (Throwable error) {
            Diary.note("video rest HD: " + error);
        }
    }

    static boolean resting() {
        return showing != null;
    }

    /** The full-screen calm break with its loop, countdown and Continue button. */
    private static final class Rest {
        private final Activity activity;
        private final Dialog dialog;
        private final FrameLayout root;
        private final SurfaceView surface;
        private final ImageView poster;
        private final TextView timer;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private MediaPlayer player;
        private AssetFileDescriptor source;
        private long endsAt;
        private boolean done;

        private final Runnable countdown = new Runnable() {
            @Override public void run() {
                if (done) return;
                long left = Math.max(0L, endsAt - SystemClock.uptimeMillis());
                int seconds = (int) ((left + 999L) / 1000L);
                timer.setText(Text.restBreak(seconds));
                if (seconds <= 0) {
                    finish();
                    return;
                }
                handler.postDelayed(this, 250L);
            }
        };

        Rest(Activity activity) {
            this.activity = activity;
            dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            root = new FrameLayout(activity);
            root.setBackgroundColor(0xFF000000);
            surface = new SurfaceView(activity);
            root.addView(surface, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            poster = new ImageView(activity);
            poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
            poster.setImageBitmap(poster(activity));
            poster.setBackgroundColor(0xFF101015);
            root.addView(poster, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            timer = new TextView(activity);
            timer.setText(Text.restBreak(REST_SECONDS));
            timer.setTextColor(0xFFFFFFFF);
            timer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
            timer.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            timer.setGravity(Gravity.CENTER);
            timer.setShadowLayer(dp(8), 0f, dp(2), 0xAA000000);
            timer.setPadding(dp(18), dp(9), dp(18), dp(9));
            GradientDrawable timerBack = new GradientDrawable();
            timerBack.setColor(0x66000000);
            timerBack.setCornerRadius(dp(22));
            timer.setBackground(timerBack);
            Fonts.apply(timer);
            FrameLayout.LayoutParams top = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            top.topMargin = dp(68);
            root.addView(timer, top);

            TextView go = new TextView(activity);
            go.setText(Text.REST_CONTINUE);
            go.setTextColor(0xFF111111);
            go.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            go.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            go.setGravity(Gravity.CENTER);
            go.setPadding(dp(34), dp(14), dp(34), dp(14));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0xFFFFFFFF);
            pill.setCornerRadius(dp(26));
            go.setBackground(pill);
            go.setContentDescription(Text.REST_CONTINUE);
            go.setClickable(true);
            go.setFocusable(true);
            Fonts.apply(go);
            go.setOnClickListener(v -> finish());
            FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            bottom.bottomMargin = dp(86);
            root.addView(go, bottom);
            dialog.setContentView(root);
            dialog.setOnKeyListener((d, keyCode, event) -> keyCode == KeyEvent.KEYCODE_BACK);
        }

        void show() {
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(0xFF000000));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_FULLSCREEN);
                if (Build.VERSION.SDK_INT >= 21) {
                    window.setStatusBarColor(0xFF000000);
                    window.setNavigationBarColor(0xFF000000);
                }
            }
            surface.getHolder().addCallback(new SurfaceHolder.Callback() {
                @Override public void surfaceCreated(SurfaceHolder holder) { if (!done) play(holder); }
                @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}
                @Override public void surfaceDestroyed(SurfaceHolder holder) { releasePlayer(); }
            });
            endsAt = SystemClock.uptimeMillis() + REST_SECONDS * 1000L;
            handler.post(countdown);
        }

        private void play(SurfaceHolder holder) {
            releasePlayer();
            try {
                source = activity.getAssets().openFd("margyt/rest.mp4");
                player = new MediaPlayer();
                player.setDataSource(source.getFileDescriptor(), source.getStartOffset(), source.getLength());
                player.setDisplay(holder);
                player.setLooping(true);
                player.setVolume(0.55f, 0.55f);
                try {
                    if (Build.VERSION.SDK_INT >= 16)
                        player.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                } catch (Throwable ignored) {}
                player.setOnPreparedListener(p -> {
                    if (done) return;
                    try {
                        p.start();
                        poster.setVisibility(View.GONE);
                    } catch (Throwable error) {
                        fallback(error);
                    }
                });
                player.setOnErrorListener((p, what, extra) -> {
                    fallback(new IllegalStateException("media " + what + "/" + extra));
                    return true;
                });
                player.prepareAsync();
            } catch (Throwable error) {
                fallback(error);
            }
        }

        private void fallback(Throwable error) {
            if (error != null) Diary.note("video rest player: " + error);
            releasePlayer();
            try { surface.setVisibility(View.GONE); } catch (Throwable ignored) {}
            try { poster.setVisibility(View.VISIBLE); } catch (Throwable ignored) {}
        }

        private void releasePlayer() {
            MediaPlayer old = player;
            player = null;
            if (old != null) {
                try { old.reset(); } catch (Throwable ignored) {}
                try { old.release(); } catch (Throwable ignored) {}
            }
            AssetFileDescriptor fd = source;
            source = null;
            if (fd != null) {
                try { fd.close(); } catch (Throwable ignored) {}
            }
        }

        private void finish() {
            if (done) return;
            done = true;
            handler.removeCallbacks(countdown);
            releasePlayer();
            try { dialog.dismiss(); } catch (Throwable ignored) {}
            VideoRest.finished();
        }

        void close() {
            if (done) return;
            done = true;
            handler.removeCallbacks(countdown);
            releasePlayer();
            try { dialog.dismiss(); } catch (Throwable ignored) {}
        }

        private Bitmap poster(Context context) {
            InputStream in = null;
            try {
                in = context.getAssets().open("margyt/rest_poster.jpg");
                return BitmapFactory.decodeStream(in);
            } catch (Throwable error) {
                Diary.note("video rest poster: " + error);
                return null;
            } finally {
                if (in != null) try { in.close(); } catch (Throwable ignored) {}
            }
        }

        private int dp(int value) {
            return Math.round(value * activity.getResources().getDisplayMetrics().density);
        }
    }
}
