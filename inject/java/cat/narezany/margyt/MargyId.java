package cat.narezany.margyt;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

final class MargyId {
    private MargyId() {}

    interface TicketDone {
        void done(String url, String trouble);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String KEY_UID = "margyid_uid";
    private static final String KEY_LINKED = "margyid_linked";
    private static final String KEY_USER = "margyid_user";
    private static final String KEY_NAME = "margyid_name";
    private static final String KEY_STATUS = "margyid_status";

    private static volatile String cachedUid = "";
    private static volatile boolean cachedLinked;
    private static volatile String cachedUsername = "";
    private static volatile String cachedDisplay = "";
    private static volatile String cachedStatus = "active";
    private static volatile boolean loaded;

    private static SharedPreferences prefs() {
        Context c = Margy.context();
        return c == null ? null : c.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE);
    }

    private static void load() {
        String uid = Account.id();
        if (uid == null || uid.length() == 0) {
            cachedUid = "";
            cachedLinked = false;
            cachedUsername = "";
            cachedDisplay = "";
            cachedStatus = "active";
            return;
        }
        if (loaded && uid.equals(cachedUid)) return;
        SharedPreferences p = prefs();
        if (p != null && uid.equals(p.getString(KEY_UID, ""))) {
            cachedUid = uid;
            cachedLinked = p.getBoolean(KEY_LINKED, false);
            cachedUsername = p.getString(KEY_USER, "");
            cachedDisplay = p.getString(KEY_NAME, "");
            cachedStatus = p.getString(KEY_STATUS, "active");
        } else {
            cachedUid = uid;
            cachedLinked = false;
            cachedUsername = "";
            cachedDisplay = "";
            cachedStatus = "active";
        }
        loaded = true;
    }

    private static void save(String uid, boolean linked, JSONObject acc) {
        cachedUid = uid;
        cachedLinked = linked;
        cachedUsername = linked && acc != null ? acc.optString("username", "") : "";
        cachedDisplay = linked && acc != null ? acc.optString("display_name", "") : "";
        cachedStatus = linked && acc != null ? acc.optString("status", "active") : "active";
        loaded = true;
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit()
                    .putString(KEY_UID, uid)
                    .putBoolean(KEY_LINKED, cachedLinked)
                    .putString(KEY_USER, cachedUsername)
                    .putString(KEY_NAME, cachedDisplay)
                    .putString(KEY_STATUS, cachedStatus)
                    .apply();
        }
    }

    static boolean linked() {
        return false;
    }

    static String username() {
        return "";
    }

    static String displayName() {
        return "";
    }

    static boolean deactivated() {
        return false;
    }

    static void clear() {
        cachedLinked = false;
        cachedUsername = "";
        cachedDisplay = "";
        cachedStatus = "active";
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit()
                    .remove(KEY_UID)
                    .remove(KEY_LINKED)
                    .remove(KEY_USER)
                    .remove(KEY_NAME)
                    .remove(KEY_STATUS)
                    .apply();
        }
    }

    static void ask(final Runnable then) {
        if (then != null) MAIN.post(then);
    }

    static void ticket(final TicketDone done) {
        if (done != null) MAIN.post(() -> done.done(null, null));
    }
}
