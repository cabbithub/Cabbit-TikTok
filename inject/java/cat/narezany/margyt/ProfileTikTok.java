package cat.narezany.margyt;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * The TikTok-style profile: a banner across the top, the avatar in the middle,
 * then the name, the handle and the counters, with the bio underneath.
 *
 * TikTok's own components are kept; the layout around them is built here and
 * taken apart again when the switch is turned off. The old sort order and the
 * local decorations (a check beside one's own name and boosted counters) live
 * in SharedPreferences and never touch TikTok's servers or account models.
 */
public final class ProfileTikTok {
    private ProfileTikTok() {}

    static final String KEY_ON = "profile_tiktok_on", KEY_OLD = "profile_sort_old";

    private static final int STATE = 0x7e0c05e0, BANNER = 0x7e0c05e1;

    private static final class State {
        int headId, editId, handleId, collegeId, tabsId;
        View banner;
        final List<Aligned> alignments = new ArrayList<>();
        final List<Aligned> headerAlignments = new ArrayList<>();
    }

    private static final class Aligned {
        final View view;
        final int gravity;

        Aligned(View view, int gravity) {
            this.view = view;
            this.gravity = gravity;
        }

        void restore() {
            if (view instanceof TextView) ((TextView) view).setGravity(gravity);
            else if (view instanceof LinearLayout) ((LinearLayout) view).setGravity(gravity);
        }
    }

    private static WeakReference<ViewGroup> showing = new WeakReference<>(null);
    private static boolean touched;

    private static SharedPreferences prefs() {
        Context context = Margy.context();
        return context == null ? null
                : context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE);
    }

    /** Whether the centred TikTok-style profile is drawn. On by default. */
    public static boolean on() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_ON, true);
    }

    public static void setOn(Context context, boolean on) {
        Context c = context == null ? Margy.context() : context;
        if (c != null) c.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ON, on).apply();
        refresh();
    }

    /** The "Старые" order for profile videos and reposts: oldest first. */
    public static boolean oldFirst() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_OLD, false);
    }

    public static void setOldFirst(Context context, boolean old) {
        Context c = context == null ? Margy.context() : context;
        if (c != null) c.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_OLD, old).apply();
        refresh();
    }

    static void refresh() {
        try {
            ViewGroup column = showing.get();
            if (column == null || !column.isAttachedToWindow()) return;
            State state = column.getTag(STATE) instanceof State ? (State) column.getTag(STATE) : null;
            if (state != null) apply(column, state);
        } catch (Throwable error) {
            Diary.note("profile tiktok: " + error);
        }
    }

    // ------------------------------------------------------------- the screen

    /** Called before one pass over the screen's view tree. */
    static void beginLook() {
        touched = false;
    }

    /** Called after one pass: a profile that was not seen is no longer on screen. */
    static void endLook() {
        if (!touched) showing = new WeakReference<>(null);
    }

    static void visit(ViewGroup column, int headId, int editId, int handleId, int collegeId, int tabsId) {
        if (column == null) return;
        try {
            State state = column.getTag(STATE) instanceof State
                    ? (State) column.getTag(STATE) : new State();
            state.headId = headId;
            state.editId = editId;
            state.handleId = handleId;
            state.collegeId = collegeId;
            state.tabsId = tabsId;
            column.setTag(STATE, state);
            showing = new WeakReference<>(column);
            touched = true;
            apply(column, state);
        } catch (Throwable error) {
            Diary.note("profile tiktok: " + error);
        }
    }

    private static void apply(ViewGroup column, State state) {
        if (!on()) {
            ProfileLocal.restore(column);
            ProfileHead.restore(column);
            modernRestore(column, state);
            return;
        }
        View modern = state.headId == 0 ? null : column.findViewById(state.headId);
        if (modern != null) {
            ProfileHead.restore(column);
            modernHeader(column, modern, state);
        } else {
            modernRestore(column, state);
            ProfileHead.prepare(column, state.headId, true);
        }
        boolean own = own(column, state.editId);
        // The name, handle and counters keep TikTok's own text; only the
        // decorations and displayed counter values are laid over the views.
        int name = id(column, "tmr");
        int altName = id(column, "t75");
        if (name != 0) ProfileLocal.names(column, own, name);
        if (altName != 0 && altName != name) ProfileLocal.names(column, own, altName);
        int number = id(column, "tl6");
        if (number == 0) number = id(column, "t7t");
        int label = id(column, "tl5");
        if (label == 0) label = id(column, "t7s");
        if (number != 0) ProfileLocal.stats(column, own, number, label);
    }

    private static boolean own(ViewGroup column, int editId) {
        View edit = ProfileHead.edit(column);
        if (edit == null && editId != 0) edit = column.findViewById(editId);
        if (edit == null && editId != 0) {
            View root = column.getRootView();
            if (root != null && root != column) edit = root.findViewById(editId);
        }
        return edit != null && edit.getVisibility() == View.VISIBLE && edit.isShown();
    }

    // ------------------------------------------------------------- modern header

    /** On TikTok's new head component we add a banner above it and centre its known text. */
    private static void modernHeader(ViewGroup column, View head, State state) {
        float density = column.getResources().getDisplayMetrics().density;
        if (state.banner == null || state.banner.getParent() != column) {
            removeBanner(column, state);
            View banner = new View(column.getContext());
            banner.setTag(BANNER, Boolean.TRUE);
            GradientDrawable shade = new GradientDrawable();
            shade.setColors(new int[] {0xFFFE2C55, 0xFF7C5CFC, 0xFF25F4EE});
            shade.setCornerRadius(Math.round(22 * density));
            banner.setBackground(shade);
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.round(112 * density));
            place.setMargins(Math.round(12 * density), Math.round(6 * density),
                    Math.round(12 * density), Math.round(8 * density));
            if (head.getParent() == column) column.addView(banner, column.indexOfChild(head), place);
            else column.addView(banner, 0, place);
            state.banner = banner;
        }
        if (state.headerAlignments.isEmpty()) {
            centreHead(column, head, state);
        }
    }

    private static void centreHead(ViewGroup column, View head, State state) {
        if (head instanceof LinearLayout) modify(head, state);
        String[] names = {"t75", "tmr"};
        for (int i = 0; i < names.length; i++) {
            int at = id(column, names[i]);
            if (at == 0) continue;
            View found = column.findViewById(at);
            if (found != null) centreTree(found, state, 0);
        }
        String[] counts = {"tl6", "tl5", "tgt"};
        for (int i = 0; i < counts.length; i++) {
            int at = id(column, counts[i]);
            if (at == 0) continue;
            View found = column.findViewById(at);
            if (found != null) centreTree(found, state, 0);
        }
    }

    private static void centreTree(View view, State state, int depth) {
        if (view == null || depth > 3) return;
        if (view instanceof TextView || (view instanceof LinearLayout && view != state.banner)) {
            modify(view, state);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount() && i < 16; i++) {
                centreTree(group.getChildAt(i), state, depth + 1);
            }
        }
    }

    private static void modify(View view, State state) {
        for (Aligned already : state.headerAlignments) if (already.view == view) return;
        int was = view instanceof TextView ? ((TextView) view).getGravity()
                : view instanceof LinearLayout ? ((LinearLayout) view).getGravity() : 0;
        state.headerAlignments.add(new Aligned(view, was));
        if (view instanceof TextView) ((TextView) view).setGravity(Gravity.CENTER);
        else ((LinearLayout) view).setGravity(Gravity.CENTER_HORIZONTAL);
    }

    private static void modernRestore(ViewGroup column, State state) {
        removeBanner(column, state);
        for (int i = state.headerAlignments.size() - 1; i >= 0; i--) {
            state.headerAlignments.get(i).restore();
        }
        state.headerAlignments.clear();
    }

    private static void removeBanner(ViewGroup column, State state) {
        View banner = state.banner;
        if (banner != null) {
            if (banner.getParent() instanceof ViewGroup) {
                ((ViewGroup) banner.getParent()).removeView(banner);
            } else if (column.indexOfChild(banner) >= 0) {
                column.removeView(banner);
            }
            state.banner = null;
        }
    }

    // ------------------------------------------------------------- the order

    /** Whether profile lists on screen should be shown oldest first. */
    public static boolean sorting() {
        if (!oldFirst()) return false;
        ViewGroup column = showing.get();
        if (column == null || !column.isAttachedToWindow()) return false;
        View root = column.getRootView();
        return root != null && ProfileLayout.onScreen(column, root);
    }

    /**
     * Profile videos and reposts pass through the feed model on their way to
     * the grid. In the "Старые" order they are put from oldest to newest; any
     * other list, and any page that cannot be dated, is left as it was.
     */
    public static List sorted(List items) {
        try {
            if (items == null || items.size() < 2 || !sorting()) return items;
            int count = items.size();
            long[] times = new long[count];
            for (int i = 0; i < count; i++) {
                Object item = items.get(i);
                Object post = NativeRead.get(item, "getAweme");
                long time = timeOf(item);
                if (time <= 0 && post != null && post != item) time = timeOf(post);
                if (time <= 0) return items;
                times[i] = time;
            }
            Integer[] order = new Integer[count];
            for (int i = 0; i < count; i++) order[i] = i;
            java.util.Arrays.sort(order, (a, b) -> {
                int byTime = Long.compare(times[a], times[b]);
                return byTime != 0 ? byTime : Integer.compare(a, b);
            });
            boolean same = true;
            for (int i = 0; i < count && same; i++) same = order[i] == i;
            if (same) return items;
            ArrayList<Object> out = new ArrayList<>(count);
            for (int i = 0; i < count; i++) out.add(items.get(order[i]));
            return out;
        } catch (Throwable error) {
            Diary.note("profile sort: " + error);
            return items;
        }
    }

    private static long timeOf(Object post) {
        long time = NativeRead.number(NativeRead.get(post, "getCreateTime"));
        if (time <= 0) time = NativeRead.number(NativeRead.field(post, "createTime"));
        return time;
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }
}
