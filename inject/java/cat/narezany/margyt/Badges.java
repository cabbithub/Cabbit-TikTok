package cat.narezany.margyt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The badges, and where they come from.
 *
 * The list is `badges.json` in the repository and the pictures live beside it
 * under `badges/`, as ordinary PNG or JPG files. The app fetches both from
 * GitHub's raw host and keeps a copy on disk; a seed copy of the same files
 * travels inside the apk so the badges work on the very first start with no
 * network at all.
 *
 * Everything arriving from the network is checked before it is used: the URL
 * must be HTTPS on raw.githubusercontent.com, the manifest and each picture
 * are bounded in size, picture names stay under `badges/`, pictures have
 * bounded dimensions, and a picture must match the sha256 written in the
 * manifest. A file that fails any check is ignored or dropped.
 *
 * Pictures are cached beside the manifest, by the hash of their content, so
 * the same picture is never fetched twice and an updated picture is never
 * confused with an old one.
 */
public final class Badges {

    private Badges() {}

    public static final String REPO = "https://github.com/cabbithub/Cabbit-TikTok";
    public static final String RAW_BASE =
            "https://raw.githubusercontent.com/cabbithub/Cabbit-TikTok/main/";
    private static final String RAW_HOST = "raw.githubusercontent.com";
    private static final String MANIFEST_PATH = "badges.json";

    private static final int MAX_MANIFEST = 64 * 1024;
    private static final int MAX_IMAGE = 512 * 1024;
    private static final int MIN_SIDE = 8;
    private static final int MAX_SIDE = 512;

    private static final long EVERY = 2 * 60 * 1000L;
    private static final long AGAIN = 60000;

    private static final Pattern BADGE_ID = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final Pattern IMAGE_PATH =
            Pattern.compile("badges/[A-Za-z0-9][A-Za-z0-9_.-]{0,63}\\.(?:png|jpg|jpeg)");
    private static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");

    /** One badge, as the manifest describes it. */
    public static final class Badge {
        public final String id;
        public final String image;
        public final int colour;
        public final String title;
        public final String text;
        public final String button;

        Badge(String id, String image, int colour, String title, String text, String button) {
            this.id = id;
            this.image = image;
            this.colour = colour;
            this.title = title;
            this.text = text;
            this.button = button;
        }
    }

    /** What the manifest promises about one picture. */
    private static final class Picture {
        final String path, sha256, extension;
        final int bytes, width, height;

        Picture(String path, String sha256, int bytes, int width, int height) {
            this.path = path;
            this.sha256 = sha256;
            this.bytes = bytes;
            this.width = width;
            this.height = height;
            int dot = path.lastIndexOf('.');
            extension = dot < 0 ? "" : path.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
    }

    public static final String KEY = "badges_on";

    private static volatile Boolean cached;

    public static boolean isEnabled() {
        Boolean known = cached;
        if (known != null) return known;
        try {
            Context context = Margy.context();
            if (context == null) return true;  // on until there is somewhere to read from
            boolean on = context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY, true);
            cached = on;
            return on;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setEnabled(boolean enabled) {
        cached = enabled;
        try {
            Context context = Margy.context();
            if (context == null) return;
            context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE)
                    .edit().putBoolean(KEY, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    /** uid -> every badge that account has, in the order the manifest lists them. */
    private static volatile Map<String, Badge[]> known =
            Collections.<String, Badge[]>emptyMap();

    /** The same badges by number, because a name has to carry which one it has. */
    private static volatile Badge[] numbered = new Badge[0];

    /** Every picture path the current manifest names, and what it promises. */
    private static volatile Map<String, Picture> picturesByPath =
            Collections.<String, Picture>emptyMap();

    private static final char FIRST = pick();

    private static final int MOST = 64;

    private static char pick() {
        // U+E000..U+F8FF is the private-use area. The room kept free is for
        // every badge the manifest may name at once.
        int room = 0xF8FF - 0xE000 - MOST;
        return (char) (0xE000 + (int) (Math.random() * room));
    }

    /** Anything in the private-use area, ours or not. Names are cleared of it. */
    public static boolean isPrivate(char c) {
        return c >= '\uE000' && c <= '\uF8FF';
    }

    private static volatile boolean started;

    /** The mod's own note, for anything that needs a picture and has none. */
    public static Bitmap note() {
        Bitmap known = ownNote;
        if (known != null) return known;
        try {
            byte[] png = android.util.Base64.decode(Emblem.PNG, android.util.Base64.DEFAULT);
            ownNote = BitmapFactory.decodeByteArray(png, 0, png.length);
        } catch (Throwable error) {
            Diary.note("badge: " + error);
        }
        return ownNote;
    }

    private static volatile Bitmap ownNote;

    /** One badge by the name the manifest gives it. */
    public static Badge byId(String id) {
        for (Badge badge : numbered) {
            if (badge != null && badge.id.equals(id)) return badge;
        }
        return null;
    }

    /** Every badge the manifest knows, in its order. */
    static Badge[] all() {
        return numbered.clone();
    }

    public static Badge[] of(String uid) {
        if (uid == null) return null;
        return known.get(uid);
    }

    /**
     * The characters that stand for this account's badges, in order.
     *
     * The mark left on a name is a single private-use character, and the
     * character is the badge's number in this run's list. The base of the
     * range moves every start, so a character copied from a screenshot is not
     * a mark on anybody else's phone.
     */
    public static String marksFor(String uid) {
        if (!isEnabled()) return "";
        Badge[] held = of(uid);
        if (held == null || held.length == 0) return "";
        Badge[] list = numbered;
        StringBuilder out = new StringBuilder(held.length);
        for (Badge badge : held) {
            for (int i = 0; i < list.length; i++) {
                if (list[i] == badge) {
                    out.append((char) (FIRST + i));
                    break;
                }
            }
        }
        return out.toString();
    }

    /** Whether a character is one of ours, without looking anything up. */
    public static boolean isMark(char c) {
        return c >= FIRST && c < FIRST + MOST;
    }

    public static Badge byMark(char c) {
        Badge[] list = numbered;
        int at = c - FIRST;
        return at >= 0 && at < list.length ? list[at] : null;
    }

    // ------------------------------------------------------------- keeping up

    /**
     * Read the cached list (or the seed bundled in the apk), then ask GitHub
     * for the current one now and every two minutes.
     */
    public static synchronized void start(Context context) {
        if (started) return;
        started = true;

        Context application = context.getApplicationContext();
        if (application == null) application = context;

        boolean loaded = false;
        byte[] cachedJson = Net.read(file(application));
        if (cachedJson != null) loaded = apply(cachedJson);
        if (!loaded) {
            byte[] seed = readStream(asset(application, MANIFEST_PATH), MAX_MANIFEST);
            if (seed != null) apply(seed);
        }
        prefetch(application);

        final Context app = application;
        final Handler handler = new Handler(Looper.getMainLooper());
        refresh(app);
        handler.post(new Runnable() {
            @Override
            public void run() {
                // a TikTok put away keeps running for hours: nothing is fetched
                // for a screen nobody sees
                if (Watch.here() != null) refresh(app);
                handler.postDelayed(this, EVERY);
            }
        });
    }

    /** What GitHub said last time, so it need not say it again. */
    private static volatile String tag;

    /** Ask GitHub again now. */
    public static void refresh() {
        Context context = Margy.context();
        if (context != null) refresh(context);
    }

    private static void refresh(final Context context) {
        Net.away("badges", new Runnable() {
            @Override
            public void run() {
                String url = rawUrl(MANIFEST_PATH);
                if (url == null) return;
                Net.Answer said = Net.fetch(url, tag);
                if (said == null || said.unchanged || said.body == null) return;
                if (said.body.length > MAX_MANIFEST) return;
                if (!apply(said.body)) return;
                tag = said.tag;
                Net.save(file(context), said.body);
                prefetch(context);
                Diary.note("badges: " + known.size() + " accounts, "
                        + numbered.length + " badges");
                told();
            }
        });
    }

    /** Somebody waiting to hear that the list has arrived. */
    private static volatile Runnable waiting;

    public static void tell(Runnable then) {
        waiting = then;
    }

    /** The screen that asked to be told is going away: stop holding on to it. */
    public static void stopTelling(Runnable then) {
        if (waiting == then) waiting = null;
    }

    private static void told() {
        final Runnable then = waiting;
        if (then == null) return;
        new Handler(Looper.getMainLooper()).post(then);
    }

    /** Fetch every badge's picture now rather than when a name needs it. */
    private static void prefetch(Context context) {
        try {
            for (Picture picture : picturesByPath.values()) {
                if (picture != null) picture(context, picture.path);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Read and validate a badge manifest.
     *
     * Bad entries make the whole manifest invalid rather than half of it
     * being shown: a file that was cut short or edited wrongly is ignored
     * and the last good one stays.
     */
    private static boolean apply(byte[] json) {
        if (json == null || json.length == 0 || json.length > MAX_MANIFEST) return false;
        try {
            String text = new String(json, "UTF-8");
            JSONObject root = new JSONObject(text);
            JSONArray list = root.optJSONArray("badges");
            if (list == null || list.length() > MOST) return false;

            Map<String, List<Badge>> built = new HashMap<String, List<Badge>>();
            LinkedHashMap<Badge, Boolean> distinct = new LinkedHashMap<Badge, Boolean>();
            Map<String, Picture> specs = new HashMap<String, Picture>();
            Map<String, Boolean> ids = new HashMap<String, Boolean>();

            for (int i = 0; i < list.length(); i++) {
                JSONObject one = list.optJSONObject(i);
                if (one == null) return false;
                String badgeId = one.optString("id", "");
                if (!BADGE_ID.matcher(badgeId).matches() || ids.put(badgeId, Boolean.TRUE) != null) {
                    return false;
                }
                String image = one.optString("image", "");
                if (image.length() > 0) {
                    if (!validImagePath(image)) return false;
                    String sha = one.optString("image_sha256", "");
                    if (!SHA256.matcher(sha).matches()) return false;
                    int bytes = one.optInt("image_size", 0);
                    int width = one.optInt("image_width", 0);
                    int height = one.optInt("image_height", 0);
                    if (bytes < 1 || bytes > MAX_IMAGE
                            || width < MIN_SIDE || width > MAX_SIDE
                            || height < MIN_SIDE || height > MAX_SIDE) {
                        return false;
                    }
                    Picture declared = new Picture(image, sha, bytes, width, height);
                    Picture already = specs.get(image);
                    if (already != null && (!already.sha256.equals(declared.sha256)
                            || already.bytes != declared.bytes
                            || already.width != declared.width
                            || already.height != declared.height)) {
                        return false;
                    }
                    specs.put(image, declared);
                }
                String title = localised(one, "title");
                String body = localised(one, "text");
                String button = buttonLabel(one);
                if (title.length() > 200 || body.length() > 1000 || button.length() > 60) {
                    return false;
                }
                Badge badge = new Badge(
                        badgeId,
                        image,
                        colour(one.optString("colour", "")),
                        title,
                        body,
                        button);
                JSONArray users = one.optJSONArray("users");
                if (users == null) return false;
                distinct.put(badge, Boolean.TRUE);
                for (int u = 0; u < users.length(); u++) {
                    String uid = users.optString(u, "");
                    if (uid.length() == 0 || uid.length() > 64) return false;
                    List<Badge> theirs = built.get(uid);
                    if (theirs == null) {
                        theirs = new ArrayList<Badge>(2);
                        built.put(uid, theirs);
                    }
                    if (!theirs.contains(badge)) theirs.add(badge);
                }
            }

            Badge[] order = new Badge[distinct.size()];
            int at = 0;
            for (Badge badge : distinct.keySet()) order[at++] = badge;
            Map<String, Badge[]> settled = new HashMap<String, Badge[]>(built.size());
            for (Map.Entry<String, List<Badge>> entry : built.entrySet()) {
                settled.put(entry.getKey(), entry.getValue().toArray(new Badge[0]));
            }

            numbered = order;
            known = settled;
            picturesByPath = Collections.unmodifiableMap(new HashMap<String, Picture>(specs));
            return true;
        } catch (Throwable error) {
            Diary.note("badges: unreadable, keeping the last ones -- " + error);
            return false;
        }
    }

    private static String localised(JSONObject one, String field) {
        String language = Locale.getDefault().getLanguage();
        String translated = one.optString(field + "_" + language, "");
        if (translated.length() > 0) return translated;
        return one.optString(field, "");
    }

    private static String buttonLabel(JSONObject one) {
        String language = Locale.getDefault().getLanguage();
        String translated = one.optString("button_" + language, "");
        if (translated.length() > 0) return translated;
        String raw = one.optString("button", "");
        String trimmed = raw.trim();
        if (trimmed.length() == 0 || "Got it".equalsIgnoreCase(trimmed) || "Close".equalsIgnoreCase(trimmed)) {
            return Text.CLOSE;
        }
        return raw;
    }

    private static int colour(String hex) {
        try {
            if (hex.length() == 0) return 0;
            return 0xFF000000 | Integer.parseInt(hex.replace("#", ""), 16);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean validImagePath(String path) {
        return path.length() <= 96
                && IMAGE_PATH.matcher(path).matches()
                && !path.contains("..");
    }

    /**
     * The URL of a path in this repository's raw tree, or null when the path
     * is not one this class is willing to fetch at all.
     */
    static String rawUrl(String path) {
        try {
            if (path == null) return null;
            if (!MANIFEST_PATH.equals(path) && !validImagePath(path)) return null;
            String url = RAW_BASE + path;
            java.net.URI uri = new java.net.URI(url);
            if (!"https".equalsIgnoreCase(uri.getScheme())) return null;
            if (!RAW_HOST.equalsIgnoreCase(uri.getHost())) return null;
            if (uri.getUserInfo() != null || uri.getPort() != -1) return null;
            if (!url.startsWith(RAW_BASE)) return null;
            return url;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), "margyt/badges.json");
    }

    private static File cachedPicture(Context context, Picture picture) {
        return new File(context.getFilesDir(), "margyt/badges/" + picture.sha256 + "." + picture.extension);
    }

    private static InputStream asset(Context context, String path) {
        try {
            return context.getAssets().open("margyt/" + path);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] readStream(InputStream in, int limit) {
        if (in == null) return null;
        try {
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (out.size() + read > limit) return null;
                    out.write(buffer, 0, read);
                }
                return out.toByteArray();
            } finally {
                in.close();
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    // -------------------------------------------------------- their pictures

    private static final Map<String, Bitmap> pictures = new HashMap<String, Bitmap>();

    /** When each picture was last asked for, so a failure is not forever. */
    private static final Map<String, Long> asked = new HashMap<String, Long>();

    /**
     * The picture a badge names, or null for the mod's own note.
     *
     * Answers from memory, the disk cache, or the seed in the apk, and never
     * waits: a picture that is not here yet is fetched on a thread, and the
     * badge draws the note until the next time it is drawn.
     */
    public static Bitmap picture(final Context context, final String path) {
        if (path == null || path.length() == 0) return null;
        final Picture picture = picturesByPath.get(path);
        if (picture == null) return null;
        final String key = picture.path + "@" + picture.sha256;
        long now = android.os.SystemClock.elapsedRealtime();
        synchronized (pictures) {
            Bitmap known = pictures.get(key);
            if (known != null) return known;
            Long when = asked.get(key);
            if (when != null && now - when.longValue() < AGAIN) return null;
            asked.put(key, Long.valueOf(now));
        }

        final File cache = cachedPicture(context, picture);
        byte[] have = Net.read(cache);
        if (have != null) {
            Bitmap drawn = remember(key, picture, have);
            if (drawn != null) return drawn;
            // a cached file that fails its check is not a picture, and keeping
            // it meant the real one was never fetched again
            cache.delete();
        }

        byte[] seed = readStream(asset(context, picture.path), MAX_IMAGE);
        if (seed != null) {
            Bitmap drawn = remember(key, picture, seed);
            if (drawn != null) {
                Net.save(cache, seed);
                return drawn;
            }
        }

        Net.away("badge picture", new Runnable() {
            @Override
            public void run() {
                String url = rawUrl(picture.path);
                if (url == null) return;
                byte[] raw = Net.bytes(url);
                if (raw == null || raw.length > MAX_IMAGE) return;
                Bitmap drawn = remember(key, picture, raw);
                if (drawn == null) return;
                Net.save(cache, raw);
            }
        });
        return null;
    }

    /**
     * Check a picture's size, hash and dimensions, then decode and trim it.
     * A picture that fails any check is not remembered.
     */
    private static Bitmap remember(String key, Picture picture, byte[] raw) {
        try {
            if (raw == null || raw.length == 0 || raw.length > MAX_IMAGE) return null;
            if (picture.bytes > 0 && raw.length != picture.bytes) return null;
            if (!picture.sha256.equals(sha256(raw))) return null;

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(raw, 0, raw.length, bounds);
            if (bounds.outWidth < MIN_SIDE || bounds.outHeight < MIN_SIDE
                    || bounds.outWidth > MAX_SIDE || bounds.outHeight > MAX_SIDE) {
                return null;
            }
            if (picture.width > 0 && bounds.outWidth != picture.width) return null;
            if (picture.height > 0 && bounds.outHeight != picture.height) return null;
            if (bounds.outMimeType != null) {
                boolean png = "png".equals(picture.extension);
                String wanted = png ? "image/png" : "image/jpeg";
                if (!wanted.equalsIgnoreCase(bounds.outMimeType)) return null;
            }

            Bitmap bitmap = BitmapFactory.decodeByteArray(raw, 0, raw.length);
            if (bitmap == null) return null;
            if (bitmap.getWidth() != bounds.outWidth || bitmap.getHeight() != bounds.outHeight) {
                return null;
            }
            bitmap = cat.narezany.margyt.Badge.crop(bitmap);
            synchronized (pictures) {
                pictures.put(key, bitmap);
            }
            return bitmap;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String sha256(byte[] raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] sum = digest.digest(raw);
            StringBuilder out = new StringBuilder(sum.length * 2);
            for (byte b : sum) {
                int value = b & 0xFF;
                if (value < 16) out.append('0');
                out.append(Integer.toHexString(value));
            }
            return out.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }
}
