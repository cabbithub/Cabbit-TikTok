package cat.narezany.margyt;

final class UiStyle {

    static final int MD3 = 0, GLASS = 1, FLUENT = 2;

    final String key, name, author, description;
    final int base, controls;
    /** Corners in dp: cards and groups, rows inside a group, sheets, small pieces; bar -1 is a pill. */
    final float card, inner, sheet, small, bar;
    /** Between the rows of a group, dp. */
    final float gap;
    /** The material of glass and acrylic surfaces. */
    final float blur, tint, refraction, dispersion, grain, windowBlur;
    /** Motion: how long, how much overshoot (0 none), how much a pressed surface scales. */
    final int duration;
    final float bounce, press;
    /** Pages in neutral greys rather than TikTok's own; how much lighter or darker a card is than its page. */
    final boolean neutral;
    final float cardLift;

    private UiStyle(String key, String name, String author, String description, int base, int controls,
                    float card, float inner, float sheet, float small, float bar, float gap,
                    float blur, float tint, float refraction, float dispersion, float grain, float windowBlur,
                    int duration, float bounce, float press, boolean neutral, float cardLift) {
        this.key = key; this.name = name; this.author = author; this.description = description;
        this.base = base; this.controls = controls;
        this.card = card; this.inner = inner; this.sheet = sheet; this.small = small; this.bar = bar; this.gap = gap;
        this.blur = blur; this.tint = tint; this.refraction = refraction; this.dispersion = dispersion;
        this.grain = grain; this.windowBlur = windowBlur;
        this.duration = duration; this.bounce = bounce; this.press = press;
        this.neutral = neutral; this.cardLift = cardLift;
    }

    /**
     * The only design left: TikTok's own. Plain surfaces in TikTok's colours,
     * no glass, no acrylic, no Material 3 tonal palettes. The numbers below are
     * the modest corners and flat surfaces TikTok uses for its own menus.
     */
    static final UiStyle TIKTOK = new UiStyle("tiktok", "TikTok", "", "", MD3, MD3,
            8, 4, 8, 6, 8, 0, 0f, 0f, 0f, 0f, 0f, 0, 200, 0f, 1f, false, 0f);

    static UiStyle builtIn(int base) {
        return TIKTOK;
    }
}
