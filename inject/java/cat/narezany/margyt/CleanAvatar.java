package cat.narezany.margyt;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Hides the blue "+" badge beside the profile avatar and the note bubble above it.
 *
 * The avatar itself is never touched: its visibility, click listener and story
 * creation remain TikTok's. Only the decorative overlay views are set to GONE.
 */
public final class CleanAvatar {

    public static final String KEY = "clean_profile_avatar";
    public static final String PREF_KEY = KEY;
    public static final boolean DEFAULT = true;

    /** Resource ids seen on the native profile header. */
    static final int ICON_STORY_HIGHLIGHT_PLUS = 0x7f010bc7;
    static final int TV_STORY_NOTE_BUBBLE = 0x7f0a97cd;
    static final int TV_STORY_NOTE_UNDER_TEXT = 0x7f0a97ce;

    private static final int WATCHED = 0x7e0c0c01;
    private static final int MAX_DEPTH = 48;

    /** Views we hid, and what their visibility was before we touched them. */
    private static final Map<View, Integer> original = new WeakHashMap<View, Integer>();
    /** Roots handed to bind(), so a setting change repaints what is already on screen. */
    private static final Map<View, Boolean> roots = new WeakHashMap<View, Boolean>();

    private CleanAvatar() {}

    /** True unless the person explicitly switched the flag off. */
    public static boolean enabled() {
        try {
            return enabled(Margy.context());
        } catch (Throwable ignored) {
            return DEFAULT;
        }
    }

    public static boolean enabled(Context context) {
        if (context == null) return DEFAULT;
        try {
            try {
                SharedPreferences shared = shared(context);
                if (shared != null && shared.contains(KEY)) return shared.getBoolean(KEY, DEFAULT);
            } catch (Throwable ignored) {
            }
            SharedPreferences legacy = legacy(context);
            return legacy == null || legacy.getBoolean(KEY, DEFAULT);
        } catch (Throwable ignored) {
            return DEFAULT;
        }
    }

    public static boolean isEnabled() {
        return enabled();
    }

    public static boolean isEnabled(Context context) {
        return enabled(context);
    }

    public static boolean on() {
        return enabled();
    }

    public static boolean isOn() {
        return enabled();
    }

    public static boolean shouldHide() {
        return enabled();
    }

    public static boolean shouldHide(View view) {
        if (view == null) return false;
        try {
            return enabled() && isOverlay(view);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The shared appearance store when it is available, the legacy store otherwise. */
    private static SharedPreferences shared(Context context) {
        try {
            Class<?> appearance = Class.forName("cat.narezany.margyt.AccountAppearance");
            Method method = appearance.getMethod("prefs", Context.class);
            Object value = method.invoke(null, context);
            if (value instanceof SharedPreferences) return (SharedPreferences) value;
        } catch (Throwable ignored) {
            // Standalone test harnesses and early startup only have Margy.PREFS.
        }
        return null;
    }

    private static SharedPreferences legacy(Context context) {
        return context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE);
    }

    public static void setEnabled(boolean on) {
        setEnabled(Margy.context(), on);
    }

    public static void setEnabled(Context context, boolean on) {
        try {
            if (context != null) {
                try {
                    SharedPreferences shared = shared(context);
                    if (shared != null) shared.edit().putBoolean(KEY, on).apply();
                } catch (Throwable ignored) {
                }
                SharedPreferences legacy = legacy(context);
                if (legacy != null) legacy.edit().putBoolean(KEY, on).apply();
            }
        } catch (Throwable error) {
            try { Diary.note("clean avatar setting: " + error); } catch (Throwable ignored) {}
        }
        reload();
    }

    public static void set(boolean on) {
        setEnabled(on);
    }

    public static void toggle() {
        setEnabled(!enabled());
    }

    public static void enable() {
        setEnabled(true);
    }

    public static void disable() {
        setEnabled(false);
    }

    /** Rebinds a profile header/component. */
    public static void bind(Object component, View view) {
        bind(view);
    }

    public static void apply(Object component, View view) {
        apply(view);
    }

    /** Applies the flag now and keeps watching this tree for recycled header views. */
    public static void bind(View view) {
        if (view == null) return;
        try {
            synchronized (roots) { roots.put(view, Boolean.TRUE); }
            if (!Boolean.TRUE.equals(view.getTag(WATCHED))) {
                view.setTag(WATCHED, Boolean.TRUE);
                watch(view);
            }
            apply(view);
        } catch (Throwable error) {
            try { Diary.note("clean avatar bind: " + error); } catch (Throwable ignored) {}
        }
    }

    /** Installs a layout listener without assuming a particular View implementation. */
    private static void watch(final View view) {
        try {
            for (Method method : view.getClass().getMethods()) {
                if (!"addOnLayoutChangeListener".equals(method.getName())
                        || method.getParameterTypes().length != 1) continue;
                final Class<?> listener = method.getParameterTypes()[0];
                if (!listener.isInterface()) continue;
                Object proxy = Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[]{listener},
                        (object, call, args) -> {
                            if ("onLayoutChange".equals(call.getName())) apply(view);
                            if ("hashCode".equals(call.getName())) return System.identityHashCode(object);
                            if ("equals".equals(call.getName())) return object == (args == null ? null : args[0]);
                            if ("toString".equals(call.getName())) return "MargyT clean avatar";
                            return null;
                        });
                method.invoke(view, proxy);
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    public static void attach(View view) {
        bind(view);
    }

    public static void hook(Object component, View view) {
        bind(component, view);
    }

    public static void hide(View view) {
        apply(view);
    }

    public static void update(View view) {
        apply(view);
    }

    /** Hides overlays when the flag is on, puts them back when it is off. */
    public static void apply(View root) {
        if (root == null) return;
        try {
            View target = root;
            try {
                View top = root.getRootView();
                if (top != null) target = top;
            } catch (Throwable ignored) {
            }
            synchronized (roots) {
                roots.put(root, Boolean.TRUE);
                roots.put(target, Boolean.TRUE);
            }
            if (!enabled()) {
                restoreFor(target, 0);
                return;
            }
            walk(target, 0);
        } catch (Throwable error) {
            try { Diary.note("clean avatar: " + error); } catch (Throwable ignored) {}
        }
    }

    public static void clean(View root) {
        apply(root);
    }

    private static void walk(View view, int depth) {
        if (view == null || depth > MAX_DEPTH) return;
        if (isOverlay(view)) {
            if (view.getVisibility() != View.GONE) {
                synchronized (original) {
                    if (!original.containsKey(view)) original.put(view, view.getVisibility());
                }
                view.setVisibility(View.GONE);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) walk(group.getChildAt(i), depth + 1);
        }
    }

    private static boolean isOverlay(View view) {
        if (view == null) return false;
        int id = view.getId();
        if (id == ICON_STORY_HIGHLIGHT_PLUS
                || id == TV_STORY_NOTE_BUBBLE
                || id == TV_STORY_NOTE_UNDER_TEXT) return true;

        String name = nameOf(view);
        if ("icon_story_highlight_plus".equals(name)
                || "tv_story_note_bubble".equals(name)
                || "tv_story_note_under_text".equals(name)) return true;
        if (name.contains("story_note") || name.contains("note_bubble")
                || name.contains("note_under_text") || name.endsWith("story_highlight_plus")) return true;

        String type = view.getClass().getName().toLowerCase(Locale.ROOT);
        if ((type.contains("storyhighlight") && type.contains("plus"))
                || (type.contains("story") && type.contains("note")
                    && (type.contains("bubble") || type.contains("under")))) return true;
        return false;
    }

    private static String nameOf(View view) {
        try {
            int id = view.getId();
            if ((id >>> 24) != 0x7f && (id >>> 24) != 0x01) return "";
            if (view.getResources() == null) return "";
            String name = view.getResources().getResourceEntryName(id);
            return name == null ? "" : name.toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void restoreFor(View view, int depth) {
        if (view == null || depth > MAX_DEPTH) return;
        Integer visibility;
        synchronized (original) { visibility = original.remove(view); }
        if (visibility != null) {
            try { view.setVisibility(visibility); } catch (Throwable ignored) {}
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) restoreFor(group.getChildAt(i), depth + 1);
        }
    }

    public static void restore() {
        List<Map.Entry<View, Integer>> copy;
        synchronized (original) {
            copy = new ArrayList<Map.Entry<View, Integer>>(original.entrySet());
            original.clear();
        }
        for (Map.Entry<View, Integer> entry : copy) {
            View view = entry.getKey();
            Integer visibility = entry.getValue();
            if (view == null || visibility == null) continue;
            try { view.setVisibility(visibility); } catch (Throwable ignored) {}
        }
    }

    /** Re-applies the flag to every profile tree already seen. */
    public static void reload() {
        if (!enabled()) restore();
        List<View> copy;
        synchronized (roots) {
            copy = new ArrayList<View>(roots.keySet());
        }
        for (View view : copy) {
            if (view == null) continue;
            apply(view);
        }
    }

    public static void refresh() {
        reload();
    }
}
