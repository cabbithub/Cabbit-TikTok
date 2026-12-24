package cat.narezany.margyt;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Purely local profile decorations: a verification check beside the owner's
 * name and a boosted display of follower/like counters.
 *
 * The switches and the numbers shown live in SharedPreferences and in the
 * views on this phone only. Nothing is sent to TikTok or any other server,
 * and TikTok's account models are never changed -- switching a decoration off
 * puts the native text back exactly as it came.
 */
public final class ProfileLocal {
    private ProfileLocal() {}

    static final String KEY_CHECK = "profile_local_check", KEY_BOOST = "profile_local_boost";

    private static final int NAME = 0x7e0c05d0, STAT = 0x7e0c05d1;
    private static final int CHECK_COLOUR = 0xFF1D9BF0;

    private static SharedPreferences prefs() {
        Context context = Margy.context();
        return context == null ? null
                : context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE);
    }

    public static boolean checkOn() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_CHECK, false);
    }

    public static void setCheck(Context context, boolean on) {
        Context c = context == null ? Margy.context() : context;
        if (c != null) c.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_CHECK, on).apply();
        refresh();
    }

    public static boolean boostOn() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_BOOST, false);
    }

    public static void setBoost(Context context, boolean on) {
        Context c = context == null ? Margy.context() : context;
        if (c != null) c.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_BOOST, on).apply();
        refresh();
    }

    private static void refresh() {
        try { ProfileTikTok.refresh(); } catch (Throwable ignored) {}
    }

    // ------------------------------------------------------------- the check

    private static final class Marked {
        final Drawable[] original;
        final Drawable check;
        Marked(Drawable[] original, Drawable check) {
            this.original = original;
            this.check = check;
        }
    }

    static void names(View column, boolean own, int nameId) {
        List<TextView> found = new ArrayList<>();
        texts(column, nameId, found);
        boolean check = checkOn() && own;
        for (TextView view : found) {
            Object held = view.getTag(NAME);
            Marked state = held instanceof Marked ? (Marked) held : null;
            Drawable[] current = view.getCompoundDrawables();
            if (!check) {
                if (state != null) {
                    if (current.length > 2 && current[2] == state.check)
                        view.setCompoundDrawables(state.original[0], state.original[1], state.original[2], state.original[3]);
                    view.setTag(NAME, null);
                }
                continue;
            }
            if (state == null) {
                state = new Marked(current.clone(), glyph("check_circle", view));
                view.setTag(NAME, state);
            }
            if (current.length <= 2 || current[2] != state.check) {
                view.setCompoundDrawables(state.original[0], state.original[1], state.check, state.original[3]);
            }
        }
    }

    private static Drawable glyph(String name, TextView view) {
        Drawable drawable = SettingsGlyph.make(name, CHECK_COLOUR);
        if (drawable == null) return null;
        float density = view.getResources().getDisplayMetrics().density;
        int size = Math.round(view.getTextSize() * 0.95f);
        if (size <= 0) size = Math.round(16 * density);
        int gap = Math.round(4 * density);
        drawable.setBounds(0, 0, size + gap, size);
        return drawable;
    }

    // ------------------------------------------------------------ the boost

    private static final class Shown {
        final String original, shown, kind;
        Shown(String original, String shown, String kind) {
            this.original = original;
            this.shown = shown;
            this.kind = kind;
        }
    }

    static final String FOLLOWERS = "followers", LIKES = "likes";

    static void stats(View column, boolean own, int numberId, int labelId) {
        List<TextView> found = new ArrayList<>();
        texts(column, numberId, found);
        boolean boost = boostOn() && own;
        for (int i = 0; i < found.size(); i++) {
            TextView view = found.get(i);
            Object held = view.getTag(STAT);
            Shown state = held instanceof Shown ? (Shown) held : null;
            String current = view.getText() == null ? "" : view.getText().toString();
            if (!boost) {
                if (state != null) {
                    if (state.shown.equals(current) && !state.original.equals(current))
                        view.setText(state.original);
                    view.setTag(STAT, null);
                }
                continue;
            }
            String kind = classify(view, labelId, numberId, found, i);
            if (kind == null) continue;
            if (state == null || !kind.equals(state.kind)) {
                state = new Shown(current, current, kind);
                view.setTag(STAT, state);
            } else if (!current.equals(state.original) && !current.equals(state.shown)) {
                state = new Shown(current, current, kind);
                view.setTag(STAT, state);
            }
            String out = boostNumber(state.original, kind);
            if (out != null && !out.equals(current)) view.setText(out);
            Shown next = new Shown(state.original, out == null ? state.original : out, kind);
            view.setTag(STAT, next);
        }
    }

    private static String classify(TextView number, int labelId, int numberId,
                                    List<TextView> all, int index) {
        View at = number;
        for (int depth = 0; depth < 4 && at != null && labelId != 0; depth++) {
            List<TextView> labels = new ArrayList<>();
            texts(at, labelId, labels);
            if (!labels.isEmpty()) {
                // The nearest cell holds this counter's own label. Do not climb
                // into the row above, where the other counters' labels live.
                if (labels.size() == 1 && labels.get(0) != number) {
                    return kindOf(labels.get(0).getText());
                }
                break;
            }
            android.view.ViewParent parent = at.getParent();
            at = parent instanceof View ? (View) parent : null;
        }
        if (all.size() == 3) return index == 1 ? FOLLOWERS : index == 2 ? LIKES : null;
        return null;
    }

    static String kindOf(CharSequence text) {
        if (text == null) return null;
        String value = text.toString().toLowerCase(Locale.ROOT);
        if (value.contains("подписчик") || value.contains("підписник")
                || value.contains("follower")) return FOLLOWERS;
        if (value.contains("лайк") || value.contains("вподоб") || value.contains("нрав")
                || value.contains("like")) return LIKES;
        return null;
    }

    /** Follower and like counts are changed for display only, by a fixed local formula. */
    static String boostNumber(String original, String kind) {
        long base = parse(original);
        if (base < 0) return null;
        long value = FOLLOWERS.equals(kind) ? base * 2L + 1000L : base * 3L + 5000L;
        return grouped(value);
    }

    static long parse(String text) {
        if (text == null) return -1;
        String lower = text.toLowerCase(Locale.ROOT).replace('\u00A0', ' ').trim();
        if (lower.length() == 0 || lower.indexOf('%') >= 0) return -1;
        double multiplier = 1d;
        if (lower.contains("млрд") || lower.endsWith("b")) multiplier = 1_000_000_000d;
        else if (lower.contains("млн") || lower.endsWith("m")) multiplier = 1_000_000d;
        else if (lower.contains("тыс") || lower.contains("тис") || lower.endsWith("k")) multiplier = 1_000d;
        int start = -1, end = -1;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if ((c >= '0' && c <= '9') || c == '.' || c == ',') {
                if (start < 0) start = i;
                end = i + 1;
            } else if (start >= 0 && end == i) {
                break;
            }
        }
        if (start < 0) return -1;
        String number = lower.substring(start, end).replace(',', '.');
        try {
            return Math.round(Double.parseDouble(number) * multiplier);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    static String grouped(long value) {
        String digits = Long.toString(Math.max(0L, value));
        StringBuilder out = new StringBuilder(digits.length() + digits.length() / 3);
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && (digits.length() - i) % 3 == 0) out.append(' ');
            out.append(digits.charAt(i));
        }
        return out.toString();
    }

    // ------------------------------------------------------------- walking

    private static void texts(View view, int id, List<TextView> out) {
        if (view == null) return;
        if (view instanceof TextView && (id == 0 || view.getId() == id)) out.add((TextView) view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) texts(group.getChildAt(i), id, out);
        }
    }

    /** Puts every boosted or marked text back to TikTok's own. */
    static void restore(View column) {
        names(column, false, 0);
        stats(column, false, 0, 0);
    }
}
