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

    // Material 3 Expressive lists: each row its own tile, 2 between them, large outer
    // corners and small inner ones (the way the phone's own settings look)
    static final UiStyle MATERIAL = new UiStyle("md3", "Material 3", "", "", MD3, MD3,
            24, 4, 28, 24, -1, 2, 1.45f, .24f, 1f, .065f, .003f, 0, 300, 1.6f, .985f, false, .045f);
    static final UiStyle LIQUID = new UiStyle("glass", "Liquid Glass", "", "", GLASS, GLASS,
            26, 0, 28, 24, -1, 0, 1.45f, .24f, 1f, .065f, .003f, 26, 300, 1.6f, 1.025f, false, .045f);
    static final UiStyle ACRYLIC = new UiStyle("fluent", "Fluent", "", "", FLUENT, FLUENT,
            8, 6, 8, 4, 8, 4, 1.15f, .24f, 0f, 0f, .003f, 4, 180, 0f, .995f, true, .075f);

    static UiStyle builtIn(int base) {
        return base == GLASS ? LIQUID : base == FLUENT ? ACRYLIC : MATERIAL;
    }
}
