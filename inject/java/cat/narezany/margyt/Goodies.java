package cat.narezany.margyt;

import android.content.Context;

final class Goodies {
    private Goodies() {}

    private static final String KEY = "goodies_on";
    private static volatile Boolean cached;

    static boolean on() {
        return false;
    }

    static void set(boolean value) {
        cached = false;
    }
}
