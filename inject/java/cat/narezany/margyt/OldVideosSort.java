package cat.narezany.margyt;

import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Adds one "Старые" entry to TikTok's own profile video-grid sort menu and
 * orders the shared video list oldest first (ascending createTime).
 *
 * The native menu is left as it is: "Недавние" and "Популярные" keep their
 * labels, listeners and order. The extra entry is appended once, marked with
 * a tag, and is safe to call again whenever the header/menu is rebound.
 */
public final class OldVideosSort {

    private static final java.util.concurrent.atomic.AtomicBoolean LOADING =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    public static final String LABEL = "Старые";
    public static final String TITLE = LABEL;
    public static final String KEY = "old_videos_sort";
    public static final int MAX_PAGES = 10;

    /** Native resource ids of the profile sort menu. */
    public static final int SORT_TITLE = 0x7f0a97a5;
    public static final int RECENT = 0x7f0a96bb;
    public static final int POPULAR = 0x7f0a963d;
    public static final int GROUP_RECENT = 0x7f0a9ff4;

    public static final int OLD_TAG = 0x7e0c0c10;
    public static final int MENU_TAG = 0x7e0c0c11;
    public static final int SELECTED_TAG = 0x7e0c0c12;

    private static final int WATCHED = 0x7e0c0c13;
    private static final int OWNER_TAG = 0x7e0c0c14;
    private static final int MAX_DEPTH = 64;
    private static final Object NOT_HANDLED = new Object();
    private static final Map<View, View> injected = new WeakHashMap<View, View>();
    private static final Map<View, Boolean> roots = new WeakHashMap<View, Boolean>();
    private static final Map<View, Object> owners = new WeakHashMap<View, Object>();

    private OldVideosSort() {}

    // ------------------------------------------------------------ ordering

    public static final Comparator<Object> OLDEST_FIRST = new Comparator<Object>() {
        @Override public int compare(Object a, Object b) {
            return compareCreateTime(a, b);
        }
    };
    public static final Comparator<Object> OLDEST_FIRST_COMPARATOR = OLDEST_FIRST;

    public static Comparator<Object> comparator() {
        return OLDEST_FIRST;
    }

    public static Comparator<Object> oldestFirstComparator() {
        return OLDEST_FIRST;
    }

    public static Comparator<Object> oldestComparator() {
        return OLDEST_FIRST;
    }

    /** Ascending createTime; items without a readable time go last, stably. */
    public static int compareCreateTime(Object a, Object b) {
        if (a == b) return 0;
        if (a == null) return 1;
        if (b == null) return -1;
        long left = createTime(a);
        long right = createTime(b);
        return left < right ? -1 : left > right ? 1 : 0;
    }

    public static int compare(Object a, Object b) {
        return compareCreateTime(a, b);
    }

    /** createTime in whatever shape the model gives it; missing/invalid sorts last. */
    public static long createTime(Object item) {
        Long value = time(item, 0);
        return value == null ? Long.MAX_VALUE : value.longValue();
    }

    public static Long createTimeValue(Object item) {
        return time(item, 0);
    }

    private static Long time(Object item, int depth) {
        if (item == null || depth > 4) return null;
        if (item instanceof Number) return Long.valueOf(((Number) item).longValue());
        if (item instanceof CharSequence) return parseLong(item.toString());
        if (item instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) item;
            for (String key : new String[]{"createTime", "create_time", "createTimeMs",
                    "create_time_ms", "createTimeMillis", "aweme_create_time"}) {
                Long found = parseLong(map.get(key));
                if (found != null) return found;
            }
            for (String nested : new String[]{"aweme", "video", "item", "data"}) {
                Long found = time(map.get(nested), depth + 1);
                if (found != null) return found;
            }
            return null;
        }
        Class<?> type = item.getClass();
        Long found = callTime(item, type);
        if (found != null) return found;
        // Model wrappers often hold the Aweme under getAweme()/aweme field.
        for (String getter : new String[]{"getAweme", "getVideo", "getItem", "aweme", "video", "item"}) {
            Object nested = invokeNoArg(item, getter);
            found = time(nested, depth + 1);
            if (found != null) return found;
        }
        for (String fieldName : new String[]{"aweme", "video", "item"}) {
            Object nested = field(item, fieldName);
            found = time(nested, depth + 1);
            if (found != null) return found;
        }
        // JSONObject-like models.
        try {
            Method optLong = type.getMethod("optLong", String.class);
            for (String key : new String[]{"createTime", "create_time", "createTimeMs"}) {
                Object value = optLong.invoke(item, key);
                if (value instanceof Number && ((Number) value).longValue() != 0)
                    return Long.valueOf(((Number) value).longValue());
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Long callTime(Object item, Class<?> type) {
        for (String name : new String[]{"getCreateTime", "getCreate_time", "getCreateTimeMs",
                "getCreateTimeMillis", "createTime", "create_time", "getCreate_time_ms"}) {
            Object value = invokeNoArg(item, name);
            Long parsed = parseLong(value);
            if (parsed != null) return parsed;
        }
        for (String name : new String[]{"createTime", "create_time", "createTimeMs",
                "createTimeMillis", "create_time_ms", "aweme_create_time"}) {
            Object value = field(item, name);
            Long parsed = parseLong(value);
            if (parsed != null) return parsed;
        }
        return null;
    }

    private static Long parseLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return Long.valueOf(((Number) value).longValue());
        if (value instanceof CharSequence) {
            String text = value.toString().trim();
            if (text.length() == 0) return null;
            try { return Long.valueOf(Long.parseLong(text)); } catch (Throwable ignored) {}
            try { return Long.valueOf((long) Double.parseDouble(text)); } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        try {
            Method method = target.getClass().getMethod(name);
            method.setAccessible(true);
            return method.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object field(Object target, String name) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> sort(List<T> videos) {
        if (videos == null) return null;
        try {
            Collections.sort(videos, (Comparator<? super T>) (Comparator<?>) OLDEST_FIRST);
            return videos;
        } catch (Throwable unsupported) {
            try {
                List<T> copy = new ArrayList<T>(videos);
                Collections.sort(copy, (Comparator<? super T>) (Comparator<?>) OLDEST_FIRST);
                return copy;
            } catch (Throwable ignored) {
                return videos;
            }
        }
    }

    public static <T> List<T> sorted(List<T> videos) {
        if (videos == null) return null;
        List<T> copy = new ArrayList<T>(videos);
        Collections.sort(copy, (Comparator<? super T>) (Comparator<?>) OLDEST_FIRST);
        return copy;
    }

    public static List<?> sortVideos(List<?> videos) { return sort(videos); }
    public static List<?> sortOldest(List<?> videos) { return sort(videos); }
    public static List<?> sortByCreateTime(List<?> videos) { return sort(videos); }
    public static List<?> oldestFirst(List<?> videos) { return sort(videos); }
    public static List<?> sortList(List<?> videos) { return sort(videos); }
    public static List<?> applySort(List<?> videos) { return sort(videos); }
    public static List<?> order(List<?> videos) { return sort(videos); }
    public static List<?> arrange(List<?> videos) { return sort(videos); }
    public static List<?> sortedOldest(List<?> videos) { return sorted(videos); }

    // ------------------------------------------------------------- loading

    /** Loads up to {@link #MAX_PAGES} pages from a model, sorting the shared list after each. */
    public static int loadPages(Object model, Object sharedList) {
        if (model == null) return 0;
        if (!LOADING.compareAndSet(false, true)) return 0;
        try {
            List<?> list = sharedList instanceof List ? (List<?>) sharedList : sharedList(model);
            Loader loader = loader(model, 0);
            if (loader == null) {
                if (list != null) sort(list);
                return 0;
            }
            int pages = 0;
            int previous = list == null ? -1 : list.size();
            for (int page = 0; page < MAX_PAGES; page++) {
                Object result;
                try {
                    result = loader.load(page);
                } catch (Throwable error) {
                    Diary.note("old videos sort load: " + error);
                    break;
                }
                if (result == NOT_HANDLED) break;
                pages++;
                if (list == null && result instanceof List) list = (List<?>) result;
                if (list != null) sort(list);
                if (list == null) list = sharedList(model);
                if (stop(result)) break;
                int now = list == null ? -1 : list.size();
                // A void loader that changed nothing will not produce anything on
                // another page; stop rather than looping ten empty requests.
                if (result == null && now == previous && previous >= 0) break;
                if (now >= 0) previous = now;
                if (pages >= MAX_PAGES) break;
            }
            if (list != null) sort(list);
            return Math.min(pages, MAX_PAGES);
        } finally {
            LOADING.set(false);
        }
    }

    private static boolean stop(Object result) {
        if (result == null || result == NOT_HANDLED) return false;
        if (result instanceof Boolean) return !((Boolean) result).booleanValue();
        if (result instanceof Number) return ((Number) result).longValue() <= 0;
        if (result instanceof Collection) return ((Collection<?>) result).isEmpty();
        if (result instanceof Object[]) return ((Object[]) result).length == 0;
        return false;
    }

    public static int loadAndSort(Object model) {
        return loadPages(model, sharedList(model));
    }

    public static int loadAndSort(Object model, List<?> sharedList) {
        return loadPages(model, sharedList);
    }

    public static int loadAll(Object model) {
        return loadAndSort(model);
    }

    public static int loadAll(Object model, List<?> sharedList) {
        return loadPages(model, sharedList);
    }

    public static int sortAll(Object model) {
        return loadAndSort(model);
    }

    public static int loadAndSortVideos(Object model) {
        return loadAndSort(model);
    }

    public static List<?> sharedList(Object host) {
        return listIn(host, 0, new HashSet<Object>());
    }

    private static List<?> listIn(Object host, int depth, Set<Object> seen) {
        if (host == null || depth > 3) return null;
        if (host instanceof List) return (List<?>) host;
        if (!seen.add(host)) return null;
        if (host instanceof Map) {
            for (Object value : ((Map<?, ?>) host).values()) {
                if (value instanceof List) return (List<?>) value;
            }
            return null;
        }
        Class<?> type = host.getClass();
        Object tag = invokeNoArg(host, "getTag");
        if (tag instanceof List) return (List<?>) tag;
        if (tag != null && tag != host && depth < 2) {
            List<?> tagged = listIn(tag, depth + 1, seen);
            if (tagged != null) return tagged;
        }
        for (String name : new String[]{"getVideos", "getVideoList", "getAwemeList", "getItems",
                "getList", "getData", "getSharedList", "videos", "videoList", "awemeList",
                "items", "list", "data", "mList", "mItems", "mVideoList"}) {
            Object value = invokeNoArg(host, name);
            if (value instanceof List) return (List<?>) value;
            if (value != null && depth < 2) {
                List<?> nested = listIn(value, depth + 1, seen);
                if (nested != null) return nested;
            }
        }
        for (String name : new String[]{"videos", "videoList", "awemeList", "items", "list",
                "data", "mList", "mItems", "mVideoList", "sharedList"}) {
            Object value = field(host, name);
            if (value instanceof List) return (List<?>) value;
        }
        // A presenter/view-model held as a field may own the list.
        if (depth < 2) {
            for (Class<?> step = type; step != null && step != Object.class; step = step.getSuperclass()) {
                try {
                    for (Field field : step.getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                        Class<?> fieldType = field.getType();
                        if (fieldType.isPrimitive() || fieldType == String.class
                                || View.class.isAssignableFrom(fieldType)) continue;
                        field.setAccessible(true);
                        Object value = field.get(host);
                        if (value instanceof List) return (List<?>) value;
                        if (value != null && value != host && !seen.contains(value)) {
                            List<?> nested = listIn(value, depth + 1, seen);
                            if (nested != null) return nested;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static final class Loader {
        final Object target;
        final Method method;
        final boolean pageIndex;
        Loader(Object target, Method method, boolean pageIndex) {
            this.target = target;
            this.method = method;
            this.pageIndex = pageIndex;
        }
        Object load(int page) throws Exception {
            try {
                if (pageIndex) return method.invoke(target, Integer.valueOf(page));
                return method.invoke(target);
            } catch (java.lang.reflect.InvocationTargetException error) {
                Throwable cause = error.getCause();
                if (cause instanceof Exception) throw (Exception) cause;
                throw error;
            }
        }
    }

    private static Loader loader(Object model, int depth) {
        if (model == null || depth > 2) return null;
        if (model instanceof List || model instanceof Map || model instanceof Number
                || model instanceof CharSequence) return null;
        Class<?> type = model.getClass();
        String[] names = {"loadNextPage", "loadPage", "loadMore", "loadNext", "nextPage",
                "fetchNextPage", "requestPage", "loadMoreVideos", "load", "refresh"};
        // Prefer a page-index method first.
        for (String name : names) {
            try {
                Method method = type.getMethod(name, int.class);
                method.setAccessible(true);
                return new Loader(model, method, true);
            } catch (Throwable ignored) {
            }
        }
        for (String name : names) {
            try {
                Method method = type.getMethod(name);
                method.setAccessible(true);
                return new Loader(model, method, false);
            } catch (Throwable ignored) {
            }
        }
        // The loader may live on a delegate field (presenter, view model).
        if (depth < 2) {
            for (Class<?> step = type; step != null && step != Object.class; step = step.getSuperclass()) {
                try {
                    for (Field field : step.getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                        if (field.getType().isPrimitive() || field.getType() == String.class) continue;
                        field.setAccessible(true);
                        Object value = field.get(model);
                        if (value == null || value == model || value instanceof View) continue;
                        Loader found = loader(value, depth + 1);
                        if (found != null) return found;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    // --------------------------------------------------------- menu injection

    public static void bind(Object component, View view) {
        if (view == null) return;
        try {
            Object owner = component != null ? component : view;
            synchronized (owners) { owners.put(view, owner); }
            try { view.setTag(OWNER_TAG, owner); } catch (Throwable ignored) {}
            bind(view);
        } catch (Throwable error) {
            Diary.note("old videos bind: " + error);
        }
    }

    public static void apply(Object component, View view) {
        bind(component, view);
    }

    public static void hook(Object component, View view) {
        bind(component, view);
    }

    public static void attach(Object component, View view) {
        bind(component, view);
    }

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
            Diary.note("old videos bind: " + error);
        }
    }

    public static void apply(View root) {
        if (root == null) return;
        try {
            synchronized (roots) { roots.put(root, Boolean.TRUE); }
            View tree = root;
            try {
                View top = root.getRootView();
                if (top != null && top != root) tree = top;
            } catch (Throwable ignored) {
            }
            injectOne(tree);
            if (tree != root) injectOne(root);
        } catch (Throwable error) {
            Diary.note("old videos sort: " + error);
        }
    }

    public static void attach(View view) { bind(view); }
    public static void scan(View view) { apply(view); }
    public static void refresh(View view) { apply(view); }
    public static void prepare(View view) { apply(view); }
    public static void install(View view) { apply(view); }
    public static void hook(View view) { bind(view); }

    public static View inject(View view) {
        apply(view);
        return injectedIn(view, 0);
    }

    public static View inject(Object component, View view) {
        bind(component, view);
        return injectedIn(view, 0);
    }

    public static View ensureMenu(View view) {
        return inject(view);
    }

    public static boolean isInjected(View root) {
        return injectedIn(root, 0) != null;
    }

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
                            if ("toString".equals(call.getName())) return "MargyT old videos sort";
                            return null;
                        });
                method.invoke(view, proxy);
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    public static void reload() {
        List<View> copy;
        synchronized (roots) { copy = new ArrayList<View>(roots.keySet()); }
        for (View view : copy) if (view != null) apply(view);
    }

    private static void injectOne(View root) {
        if (root == null) return;
        Menu menu = menu(root, 0, null);
        if (menu == null || menu.container == null) return;
        ViewGroup container = menu.container;
        synchronized (injected) {
            View known = injected.get(container);
            if (known != null && known.getParent() == container) return;
        }
        if (existing(container, 0) != null) return;

        Object owner = ownerOf(menu.reference != null ? menu.reference : (View) container);
        View item = buildItem(container, menu, owner);
        if (item == null) return;
        try { item.setTag(OLD_TAG, Boolean.TRUE); } catch (Throwable ignored) {}
        try { item.setTag(OWNER_TAG, owner); } catch (Throwable ignored) {}
        try { item.setContentDescription(LABEL); } catch (Throwable ignored) {}
        try { container.setTag(MENU_TAG, Boolean.TRUE); } catch (Throwable ignored) {}
        synchronized (injected) { injected.put(container, item); }
    }

    private static final class Menu {
        final ViewGroup container;
        final View reference;
        final View label;
        final View row;
        Menu(ViewGroup container, View reference, View label, View row) {
            this.container = container;
            this.reference = reference;
            this.label = label;
            this.row = row;
        }
    }

    private static Menu menu(View root, int depth, Menu best) {
        List<View> all = new ArrayList<View>();
        collect(root, all, 0);
        View recent = null, popular = null, title = null, group = null;
        for (View view : all) {
            int id = idOf(view);
            String name = nameOf(view);
            if (recent == null && (id == RECENT || "tv_recent".equals(name) || "recent".equals(name))) recent = view;
            if (popular == null && (id == POPULAR || "tv_popular".equals(name) || "popular".equals(name))) popular = view;
            if (title == null && (id == SORT_TITLE || "tv_sort_title".equals(name))) title = view;
            if (group == null && (id == GROUP_RECENT || "view_group_recent".equals(name))) group = view;
        }
        ViewGroup container = null;
        View reference = null, label = null;
        if (recent != null && popular != null) {
            container = lca(recent, popular);
            reference = popular;
            label = popular;
        } else if (popular != null) {
            container = parentGroup(popular);
            reference = popular;
            label = popular;
        } else if (recent != null) {
            container = parentGroup(recent);
            reference = recent;
            label = recent;
        } else if (group != null && title != null) {
            ViewGroup parent = parentGroup(group);
            ViewGroup shared = lca(group, title);
            container = shared != null ? shared : (parent != null ? parent : asGroup(group));
            reference = group;
            label = findText(group, 0);
        } else if (title != null) {
            // The options may not be inflated yet; only a menu with a title and
            // at least one option is touched, so nothing unrelated gets a row.
            return best;
        }
        if (container == null || reference == null) return best;
        if (label == null) label = findText(reference, 0);
        View row = null;
        View parent = parentOf(reference);
        if (parent instanceof ViewGroup && parent != container && parentOf(parent) == container)
            row = parent;
        Menu candidate = new Menu(container, reference, label, row);
        if (candidate.container != null) return candidate;
        return best;
    }

    private static View buildItem(ViewGroup container, Menu menu, Object owner) {
        try {
            View item;
            if (menu.row != null) {
                View cloned = newSameType(menu.row);
                if (cloned instanceof ViewGroup) {
                    copyOrientation(menu.row, cloned);
                    View label = menu.label != null ? newLabel(menu.label) : newLabel(menu.reference);
                    if (label == null) return null;
                    setLabel(label, LABEL);
                    if (menu.label != null) copyTextStyle(menu.label, label);
                    if (!addView((ViewGroup) cloned, label, -1, layoutParams(menu.label != null ? menu.label : menu.reference)))
                        return null;
                    installClick(label, owner);
                    installClick(cloned, owner);
                    copyLayoutParams(menu.row, cloned);
                    View target = popularRow(menu);
                    if (target != null && target.getParent() == container) {
                        int at = indexOf(container, target) + 1;
                        if (addView(container, cloned, at, layoutParams(menu.row))) {
                            item = cloned;
                            return item;
                        }
                    }
                    if (addView(container, cloned, -1, layoutParams(menu.row))) return cloned;
                    return null;
                }
            }
            View source = menu.label != null ? menu.label : menu.reference;
            item = newLabel(source != null ? source : menu.reference);
            if (item == null) return null;
            setLabel(item, LABEL);
            if (source != null) copyTextStyle(source, item);
            copyLayoutParams(source != null ? source : menu.reference, item);
            int at = indexOf(container, menu.reference) + 1;
            if (at <= 0) at = container.getChildCount();
            installClick(item, owner);
            if (!addView(container, item, at, layoutParams(source != null ? source : menu.reference))) return null;
            return item;
        } catch (Throwable error) {
            Diary.note("old videos menu item: " + error);
            return null;
        }
    }

    private static View popularRow(Menu menu) {
        if (menu.row != null) return menu.row;
        View parent = parentOf(menu.reference);
        return parent != null && parent.getParent() == menu.container ? parent : menu.reference;
    }

    private static View newLabel(View reference) {
        try {
            Class<?> textClass = Class.forName("android.widget.TextView");
            Object context = reference == null ? null : reference.getContext();
            View view = instantiate(textClass, context);
            if (view != null) return view;
            if (reference != null && isText(reference)) {
                View same = newSameType(reference);
                if (same != null) return same;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static View newSameType(View source) {
        if (source == null) return null;
        try {
            return instantiate(source.getClass(), source.getContext());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static View instantiate(Class<?> type, Object context) {
        if (type == null) return null;
        try {
            Class<?> contextType = Class.forName("android.content.Context");
            java.lang.reflect.Constructor<?> withContext = type.getConstructor(contextType);
            withContext.setAccessible(true);
            return (View) withContext.newInstance(context);
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Constructor<?> empty = type.getConstructor();
            empty.setAccessible(true);
            return (View) empty.newInstance();
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void setLabel(View view, String text) {
        if (view == null) return;
        try {
            for (Method method : view.getClass().getMethods()) {
                if (!"setText".equals(method.getName()) || method.getParameterTypes().length != 1) continue;
                Class<?> arg = method.getParameterTypes()[0];
                if (arg == CharSequence.class || arg == String.class || arg == Object.class) {
                    method.invoke(view, text);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void copyTextStyle(View from, View to) {
        if (from == null || to == null) return;
        try {
            Object color = invokeNoArg(from, "getCurrentTextColor");
            if (color instanceof Integer) {
                Method set = findOne(to.getClass(), "setTextColor", int.class);
                if (set != null) set.invoke(to, color);
            }
        } catch (Throwable ignored) {
        }
        try {
            Object size = invokeNoArg(from, "getTextSize");
            if (size instanceof Number) {
                Method set = findOne(to.getClass(), "setTextSize", int.class, float.class);
                if (set != null) set.invoke(to, Integer.valueOf(2), size);
                else {
                    Method single = findOne(to.getClass(), "setTextSize", float.class);
                    if (single != null) single.invoke(to, size);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void copyOrientation(View from, View to) {
        try {
            Object value = invokeNoArg(from, "getOrientation");
            if (value instanceof Integer) {
                Method setter = findOne(to.getClass(), "setOrientation", int.class);
                if (setter != null) setter.invoke(to, value);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Method findOne(Class<?> type, String name, Class<?>... args) {
        try {
            Method method = type.getMethod(name, args);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object layoutParams(View view) {
        if (view == null) return null;
        try {
            return view.getLayoutParams();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void copyLayoutParams(View from, View to) {
        Object params = layoutParams(from);
        if (params == null || to == null) return;
        try {
            for (Method method : to.getClass().getMethods()) {
                if ("setLayoutParams".equals(method.getName()) && method.getParameterTypes().length == 1) {
                    Class<?> arg = method.getParameterTypes()[0];
                    if (arg.isInstance(params)) {
                        method.invoke(to, params);
                        return;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean addView(ViewGroup parent, View child, int index, Object params) {
        if (parent == null || child == null) return false;
        Class<?> lp = null;
        try { lp = Class.forName("android.view.ViewGroup$LayoutParams"); } catch (Throwable ignored) {}
        List<Method> methods = new ArrayList<Method>();
        for (Method method : parent.getClass().getMethods())
            if ("addView".equals(method.getName())) methods.add(method);
        // Prefer the most specific overload matching what we have.
        for (Method method : methods) {
            Class<?>[] args = method.getParameterTypes();
            try {
                method.setAccessible(true);
                if (args.length == 3 && args[0].isInstance(child) && args[1] == int.class
                        && lp != null && args[2].isInstance(params)) {
                    method.invoke(parent, child, Integer.valueOf(index), params);
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        for (Method method : methods) {
            Class<?>[] args = method.getParameterTypes();
            try {
                method.setAccessible(true);
                if (args.length == 2 && args[0].isInstance(child)
                        && lp != null && args[1].isInstance(params)) {
                    method.invoke(parent, child, params);
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        for (Method method : methods) {
            Class<?>[] args = method.getParameterTypes();
            try {
                method.setAccessible(true);
                if (args.length == 2 && args[0].isInstance(child) && args[1] == int.class
                        && index >= 0) {
                    method.invoke(parent, child, Integer.valueOf(index));
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        for (Method method : methods) {
            Class<?>[] args = method.getParameterTypes();
            try {
                method.setAccessible(true);
                if (args.length == 1 && args[0].isInstance(child)) {
                    method.invoke(parent, child);
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static void installClick(View view, final Object owner) {
        if (view == null) return;
        try {
            Class<?> listenerType = Class.forName("android.view.View$OnClickListener");
            if (!listenerType.isInterface()) return;
            Object listener = Proxy.newProxyInstance(listenerType.getClassLoader(), new Class<?>[]{listenerType},
                    (proxy, method, args) -> {
                        if ("onClick".equals(method.getName())) {
                            selectOld(view, owner);
                            return null;
                        }
                        if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                        if ("equals".equals(method.getName())) return proxy == (args == null ? null : args[0]);
                        if ("toString".equals(method.getName())) return "MargyT old videos sort";
                        return null;
                    });
            Method setter = findOne(view.getClass(), "setOnClickListener", listenerType);
            if (setter != null) setter.invoke(view, listener);
        } catch (Throwable ignored) {
        }
    }

    /** What tapping "Старые" does: mark the choice and sort the shared list, loading up to ten pages. */
    public static void selectOld(View view) {
        selectOld(view, null);
    }

    public static void selectOld(View view, Object owner) {
        try {
            if (view != null) {
                view.setTag(SELECTED_TAG, Boolean.TRUE);
                if (owner == null) owner = ownerOf(view);
            }
            Object target = owner != null ? owner : view;
            // Sorting what is already shared is immediate; loading asks for more pages
            // only when the model exposes a loader, and never beyond ten.
            if (target != null) loadAndSort(target);
            else if (view != null) apply(view);
        } catch (Throwable error) {
            Diary.note("old videos select: " + error);
        }
    }

    public static void onOld(View view, Object owner) {
        selectOld(view, owner);
    }

    public static void onOldSelected(View view) {
        selectOld(view, null);
    }

    public static void chooseOld(View view) {
        selectOld(view, null);
    }

    private static Object ownerOf(View view) {
        View step = view;
        for (int i = 0; i < MAX_DEPTH && step != null; i++) {
            Object tagged = null;
            try { tagged = step.getTag(OWNER_TAG); } catch (Throwable ignored) {}
            if (tagged != null) return tagged;
            synchronized (owners) {
                if (owners.containsKey(step)) return owners.get(step);
            }
            View parent = parentOf(step);
            if (parent == null) break;
            step = parent;
        }
        return view;
    }

    // ------------------------------------------------------------ tree tools

    private static void collect(View view, List<View> out, int depth) {
        if (view == null || depth > MAX_DEPTH) return;
        out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) collect(group.getChildAt(i), out, depth + 1);
        }
    }

    private static View existing(View view, int depth) {
        if (view == null || depth > MAX_DEPTH) return null;
        if (Boolean.TRUE.equals(tag(view, OLD_TAG))) return view;
        if (isText(view) && LABEL.equals(textOf(view))) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = existing(group.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View injectedIn(View view, int depth) {
        if (view == null || depth > MAX_DEPTH) return null;
        if (Boolean.TRUE.equals(tag(view, OLD_TAG))) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = injectedIn(group.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View findText(View view, int depth) {
        if (view == null || depth > MAX_DEPTH) return null;
        if (isText(view)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findText(group.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isText(View view) {
        if (view == null) return false;
        try {
            return findOne(view.getClass(), "getText") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String textOf(View view) {
        Object value = invokeNoArg(view, "getText");
        return value == null ? null : value.toString();
    }

    private static int indexOf(ViewGroup parent, View child) {
        if (parent == null || child == null) return -1;
        int count = parent.getChildCount();
        for (int i = 0; i < count; i++) if (parent.getChildAt(i) == child) return i;
        return -1;
    }

    private static Object tag(View view, int key) {
        try { return view.getTag(key); } catch (Throwable ignored) { return null; }
    }

    private static View parentOf(View view) {
        if (view == null) return null;
        try {
            Object parent = view.getParent();
            return parent instanceof View ? (View) parent : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ViewGroup parentGroup(View view) {
        View parent = parentOf(view);
        return parent instanceof ViewGroup ? (ViewGroup) parent : null;
    }

    private static ViewGroup asGroup(View view) {
        return view instanceof ViewGroup ? (ViewGroup) view : null;
    }

    private static ViewGroup lca(View a, View b) {
        if (a == null || b == null) return null;
        List<View> left = new ArrayList<View>();
        Set<View> seen = new HashSet<View>();
        for (View step = a; step != null && left.size() < MAX_DEPTH; step = parentOf(step)) {
            if (!seen.add(step)) break;
            left.add(step);
        }
        Set<View> right = new HashSet<View>();
        for (View step = b; step != null && right.size() < MAX_DEPTH; step = parentOf(step)) {
            if (!right.add(step)) break;
            if (left.contains(step)) return step instanceof ViewGroup ? (ViewGroup) step : null;
        }
        return null;
    }

    private static int idOf(View view) {
        try { return view.getId(); } catch (Throwable ignored) { return 0; }
    }

    private static String nameOf(View view) {
        try {
            int id = view.getId();
            if (id == 0 || view.getResources() == null) return "";
            String name = view.getResources().getResourceEntryName(id);
            return name == null ? "" : name.toLowerCase(java.util.Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
