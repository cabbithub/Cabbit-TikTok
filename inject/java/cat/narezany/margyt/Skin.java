package cat.narezany.margyt;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;

/**
 * TikTok's own settings style, measured off the screen it is going on.
 *
 * The rows on that screen are drawn by Compose, out of colours and dimensions
 * that live in obfuscated Kotlin, and the resource table is no help either --
 * TikTok's colours are called `ag` and `ah` in there. Copying the numbers out
 * of a screenshot would make the row right once, for one release, on one phone.
 *
 * So the screen is asked instead. It is drawn into a bitmap the mod owns, and
 * the card colour, the text colour, the side margin and the corner radius are
 * read out of the pixels: whatever TikTok is drawing today, in whichever theme,
 * is what the row is built from. When that fails the fallback is plain -- black
 * or white and a sensible radius -- and the diary says which one was used.
 */
final class Skin {

    // Native TikTok settings palette: flat black/grey surfaces, white and grey
    // text, one pink accent. Kept here so every helper on the settings screen
    // draws from the same numbers instead of guessing per row.
    static final int DARK_PAGE = 0xFF000000;
    static final int DARK_GROUP = 0xFF161616;
    static final int DARK_CARD = DARK_GROUP;
    static final int DARK_DIVIDER = 0xFF262626;
    static final int DARK_TEXT = 0xFFFFFFFF;
    static final int DARK_MUTED = 0xFFA6A6A6;
    static final int LIGHT_PAGE = 0xFFF5F5F5;
    static final int LIGHT_GROUP = 0xFFFFFFFF;
    static final int LIGHT_CARD = LIGHT_GROUP;
    static final int LIGHT_DIVIDER = 0xFFE5E5E5;
    static final int LIGHT_TEXT = 0xFF161823;
    static final int LIGHT_MUTED = 0xFF6B6B6F;
    static final int ACCENT = 0xFFE85D75;
    // Common aliases for callers and tests that ask for the palette by role.
    static final int GROUP_DARK = DARK_GROUP, DIVIDER_DARK = DARK_DIVIDER;
    static final int TEXT_DARK = DARK_TEXT, MUTED_DARK = DARK_MUTED;
    static final int PAGE_LIGHT = LIGHT_PAGE, GROUP_LIGHT = LIGHT_GROUP;
    static final int DIVIDER_LIGHT = LIGHT_DIVIDER, TEXT_LIGHT = LIGHT_TEXT;

    final int page;
    final int card;
    final int text;
    final int margin;   // px from the screen edge to the card
    final int radius;   // px
    final boolean measured;

    private Skin(int page, int card, int text, int margin, int radius, boolean measured) {
        this.page = page;
        this.card = card;
        this.text = text;
        this.margin = margin;
        this.radius = radius;
        this.measured = measured;
    }

    /** The colour of a section label or a caption on this screen. */
    int muted() {
        if (dark()) {
            if ((text & 0xFFFFFF) == (DARK_TEXT & 0xFFFFFF)) return DARK_MUTED;
        } else if ((text & 0xFFFFFF) == (LIGHT_TEXT & 0xFFFFFF)) {
            return LIGHT_MUTED;
        }
        return (text & 0xFFFFFF) | 0x99000000;
    }

    /** Native grouped-list hairline between rows. */
    int divider() {
        return dark() ? DARK_DIVIDER : LIGHT_DIVIDER;
    }

    /** Settings accent: #E85D75, independent of the gradient/nickname palette. */
    int accent() {
        return ACCENT;
    }

    boolean dark() {
        return (0.299f * android.graphics.Color.red(page)
                + 0.587f * android.graphics.Color.green(page)
                + 0.114f * android.graphics.Color.blue(page)) / 255f < 0.5f;
    }

    /**
     * The style measured last time, for MargyT's own screen to be drawn in.
     *
     * That screen can be opened from the launcher without TikTok's settings
     * ever being on screen, so there is nothing to measure at the time -- what
     * the row measured is kept instead, and used again here.
     */
    static Skin remembered(Context context) {
        try {
            SharedPreferences prefs =
                    context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE);
            if (prefs.contains("skin_card")) {
                Skin kept = new Skin(
                        prefs.getInt("skin_page", DARK_PAGE),
                        prefs.getInt("skin_card", DARK_GROUP),
                        prefs.getInt("skin_text", DARK_TEXT),
                        prefs.getInt("skin_margin", Math.round(
                                16 * context.getResources().getDisplayMetrics().density)),
                        prefs.getInt("skin_radius", Math.round(
                                12 * context.getResources().getDisplayMetrics().density)),
                        true);
                // Measured once, in whichever theme TikTok had then. After a switch to
                // the other one it was still drawing dark sheets on a light TikTok, and the
                // other way round: a measure taken in the other theme is not used.
                if (kept.dark() == dark(context)) return kept;
            }
        } catch (Throwable ignored) {
        }
        return fallback(context);
    }

    /**
     * MargyT's own settings in Material 3: the page as remembered, the cards a step
     * above it in the same neutral (surface container), not the lighter card TikTok
     * draws. Glass and Fluent keep the measured one.
     */
    static Skin forSettings(Context context) {
        Skin kept = remembered(context);
        if (Design.glass()) {
            boolean own = Themes.isEnabled() || AppearanceColors.get(AppearanceColors.BACKGROUND) != 0;
            int page = own ? Design.pageColour(context) : kept.dark() ? DARK_PAGE : LIGHT_PAGE;
            int card = own || AppearanceColors.get(AppearanceColors.SURFACE) != 0 ? Design.cardColour(context) : kept.dark() ? DARK_GROUP : LIGHT_GROUP;
            return new Skin(page, card, kept.text, kept.margin, kept.radius, false);
        }
        boolean dark = kept.dark();
        int text = dark ? DARK_TEXT : LIGHT_TEXT;
        boolean own = false;
        try {
            own = Themes.isEnabled()
                    || AppearanceColors.get(AppearanceColors.BACKGROUND) != 0
                    || AppearanceColors.get(AppearanceColors.SURFACE) != 0;
        } catch (Throwable ignored) {
        }
        if (own || Design.fluent()) {
            int page = Design.pageColour(context);
            int card = Design.cardColour(context);
            return new Skin(page, card, text, kept.margin, kept.radius, false);
        }
        int page = dark ? DARK_PAGE : LIGHT_PAGE;
        int card = dark ? DARK_GROUP : LIGHT_GROUP;
        return new Skin(page, card, text, kept.margin, kept.radius, false);
    }

    /** A detail window follows the actual page below its anchor, including TikTok's own theme choice. */
    static Skin onPage(Context context, int page) {
        Skin kept = remembered(context);
        boolean dark = NavBar.bright(page) < .5f;
        if (kept.dark() == dark) return kept;
        float d = context.getResources().getDisplayMetrics().density;
        return new Skin(page, NavBar.mix(page, dark ? 0xFFFFFFFF : 0xFF161823, .05f),
                Md3.ink(page), Math.round(16 * d), Math.round(28 * d), false);
    }

    void remember(Context context) {
        if (!measured) return;
        try {
            context.getSharedPreferences(Margy.PREFS, Context.MODE_PRIVATE).edit()
                    .putInt("skin_page", page)
                    .putInt("skin_card", card)
                    .putInt("skin_text", text)
                    .putInt("skin_margin", margin)
                    .putInt("skin_radius", radius)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    static Skin of(View screen) {
        try {
            Skin measured = measure(screen);
            if (measured != null) {
                measured.remember(screen.getContext());
                Diary.note(String.format(
                        "style read off the screen: card #%06X text #%06X margin %dpx radius %dpx",
                        measured.card & 0xFFFFFF, measured.text & 0xFFFFFF,
                        measured.margin, measured.radius));
                return measured;
            }
        } catch (Throwable error) {
            Diary.note("could not read the style: " + error);
        }
        return fallback(screen.getContext());
    }

    /** TikTok's own theme as the mod knows it, the phone's when it knows nothing yet. */
    private static boolean dark(Context context) {
        try { return Themes.isDark(); } catch (Throwable ignored) {}
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static Skin fallback(Context context) {
        boolean dark = dark(context);
        float density = context.getResources().getDisplayMetrics().density;
        return new Skin(
                dark ? DARK_PAGE : LIGHT_PAGE,
                dark ? DARK_GROUP : LIGHT_GROUP,
                dark ? DARK_TEXT : LIGHT_TEXT,
                Math.round(16 * density),
                Math.round(12 * density),
                false);
    }

    // ------------------------------------------------------------ measuring

    private static Skin measure(View screen) {
        int width = screen.getWidth();
        if (width <= 0) return null;
        float density = screen.getResources().getDisplayMetrics().density;
        int height = Math.min(screen.getHeight(), Math.round(520 * density));
        if (height <= 0) return null;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        try {
            screen.draw(new Canvas(bitmap));
            return read(bitmap, width, height, density);
        } finally {
            bitmap.recycle();
        }
    }

    private static Skin read(Bitmap bitmap, int width, int height, float density) {
        int page = commonest(bitmap, 1, height / 3, height - 1);
        if (Color.alpha(page) < 255) return null;

        // the first card: a run of a different colour down the middle of the
        // screen, long enough not to be a letter or a line
        int cardTop = -1, card = 0;
        int run = 0, minimum = Math.round(24 * density);
        for (int y = 0; y < height; y++) {
            int colour = bitmap.getPixel(width / 2, y);
            if (colour != page && Color.alpha(colour) == 255) {
                if (run == 0) {
                    card = colour;
                    cardTop = y;
                } else if (colour != card) {
                    run = 0;
                    continue;
                }
                if (++run >= minimum) break;
            } else {
                run = 0;
            }
        }
        if (run < minimum || cardTop < 0) return null;

        int inside = cardTop + Math.round(16 * density);
        if (inside >= height) return null;
        int margin = edge(bitmap, inside, width, card);
        if (margin < 0) return null;

        // the corner: how far down the card's left edge takes to reach the
        // margin it keeps for the rest of its height
        int radius = 0;
        for (int k = 0; k < Math.round(28 * density) && cardTop + k < height; k++) {
            int here = edge(bitmap, cardTop + k, width, card);
            if (here == margin) {
                radius = k;
                break;
            }
        }

        int text = contrast(bitmap, cardTop, Math.min(cardTop + Math.round(56 * density), height),
                margin, width - margin, card);
        return new Skin(page, card, text, margin, radius, true);
    }

    /** Where `colour` starts on row `y`, scanning in from the left. */
    private static int edge(Bitmap bitmap, int y, int width, int colour) {
        for (int x = 0; x < width / 2; x++) {
            if (bitmap.getPixel(x, y) == colour) return x;
        }
        return -1;
    }

    /** The colour on the card that stands out most: its text. */
    private static int contrast(Bitmap bitmap, int top, int bottom, int left, int right, int card) {
        float base = luminance(card);
        int best = card;
        float found = 0f;
        for (int y = top; y < bottom; y += 2) {
            for (int x = left; x < right; x += 2) {
                int colour = bitmap.getPixel(x, y);
                if (Color.alpha(colour) < 255) continue;
                float distance = Math.abs(luminance(colour) - base);
                if (distance > found) {
                    found = distance;
                    best = colour;
                }
            }
        }
        return found > 0.25f ? best : (base < 0.5f ? DARK_TEXT : LIGHT_TEXT);
    }

    /** The colour a column is mostly made of. */
    private static int commonest(Bitmap bitmap, int x, int from, int to) {
        int best = bitmap.getPixel(x, from), bestCount = 0;
        for (int y = from; y < to; y += 3) {
            int colour = bitmap.getPixel(x, y);
            int count = 0;
            for (int j = from; j < to; j += 3) {
                if (bitmap.getPixel(x, j) == colour) count++;
            }
            if (count > bestCount) {
                bestCount = count;
                best = colour;
            }
            if (bestCount > (to - from) / 6) break;  // good enough, and quicker
        }
        return best;
    }

    private static float luminance(int colour) {
        return (0.299f * Color.red(colour) + 0.587f * Color.green(colour)
                + 0.114f * Color.blue(colour)) / 255f;
    }
}
