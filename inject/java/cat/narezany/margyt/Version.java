package cat.narezany.margyt;

/**
 * Written by the build. Do not edit.
 *
 * MOD is this repository's VERSION file; TIKTOK is what the apk this
 * was built from calls itself. The first is compared against the
 * repository to know whether there is an update; the second is there
 * so a person reporting something can say which TikTok it happened on.
 *
 */
final class Version {

    private Version() {}

    static final String MOD = "0.5";
    /** What the update is called, from VERSION-NAME; empty when it has no name. */
    static final String NAME = "CabbitTok";
    static final String TIKTOK = "47.9.3";
    /** A profiling build (MARGYT_PROFILE=1): the mod's probes write to the log. */
    static final boolean PROFILE = false;
    /** Built into TikTok Lite: only what does not need TikTok's own classes runs. */
    static final boolean LITE = false;
    /** A preview of the birthday (MARGYT_PARTY_PREVIEW=1): the game, the letter and the cake before the day. */
    static final boolean PARTY_PREVIEW = false;
    static final boolean ART = true;
}
