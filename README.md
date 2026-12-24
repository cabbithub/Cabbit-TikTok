**A TikTok mod for Android.**
CabbitTok by cabbitstiktok (Козявка).
Built from the official apk with the patches in this repository.

---

Keeps TikTok's own package, `com.zhiliaoapp.musically`, so it goes in **instead
of** the official app rather than beside it: uninstall TikTok first, then
install this. arm64 only. No root.

The finished apk is on the
[releases page](https://github.com/cabbithub/Cabbit-TikTok/releases). It can
also be built from the official TikTok apk with the steps below.

Everything the mod adds is under **Settings and privacy → CabbitTok**, the first
row, and a long press on **Home** opens its quick settings. There is no second
icon on the home screen.

CabbitTok 0.5 adds Nunito Sans Bold as the default typeface, themed settings
with a Video break card, a calm video break with the cabbit after 100–300
videos or 1–2 hours, and a TikTok-style profile with an oldest-first sort and
local-only checkmark and follower/like display options. It keeps the 0.4
cleanup: no donations, payments, supporter tiers, plugins, gifts and coins,
Margy Chat/Margy ID, Margy AI, avatar frames, name fonts, the mailbox,
hotfixes or test-build gating. The mod is free and has no paid tiers.

## What it adds

- **Feed and video**: ad blocking down to TikTok's own ad model, sponsor block
  for adverts read by authors, a word filter, **Not interested**, video quality
  and H.264, auto-scroll, picture-in-picture, ambient mode, date filter, a
  simplified feed, playback speed, brightness and frame rate controls, and
  screen protection (anti burn-in, motion sickness dots).
- **Downloads**: video without the watermark, photos without the stamp, audio,
  a frame from the current moment, avatars and stickers, with quality choices
  and a download sheet on long-press **Share**.
- **Appearance**: the phone's own Material palette on Android 12+, AMOLED black,
  accent colour, typeface and emoji packs, interface animations, text typing
  animation, motion blur, a custom home-screen shortcut icon, region selection
  and full-screen mode.
- **Privacy and chats**: ghost mode, clean links, app lock, chat folders,
  hidden inbox clutter, read-all, kept deleted messages, long comments, comment
  selection and copy, poll results without voting, story likes, streak renewal
  and notification controls.
- **Profile**: badges after a name, a badge list and order, account ids,
  profile layout switching and repost cleanup.
- **Tools**: settings backup and restore, diagnostics, the mod diary, the
  developer report and GitHub update checks.
- **Silly things**: Cabbits running along the bottom of the screen, a fake
  Android "app not responding" prank, the **Narezany vs Selfcoding** mini game
  and the birthday party preview when enabled. All of it is off by default.

## How the build works

The apk is never taken apart with apktool. The build edits the bytes that have
to change and copies everything else across exactly as it found it:

| what | how |
|---|---|
| the zip | rewritten entry by entry, each one still compressed the way it arrived; `resources.arsc` stays stored and four-byte aligned |
| `AndroidManifest.xml` | parsed and rebuilt by `margyt/axml.py`, which round-trips aapt2's own output byte for byte |
| `resources.arsc` | read to find where things live, and written only in place: a colour repainted where it lies, never a byte moved |
| the icon | the files behind the existing resource are replaced, so no new id is ever needed |
| the accent | `margyt/palette.py` moves the whole family of reds onto the chosen colour, in the table and in every compiled xml that draws one |
| the theme | `margyt/nightly.py` reads the style table to find which colours TikTok itself repaints between light and dark, and writes that set into the mod |
| the dex | the files that hold something worth rewriting go through baksmali and smali; the rest are copied |
| the mod | javac and d8, in as the next `classesN.dex` — the run has to be unbroken or the runtime stops reading |
| the landing sites | every static a rewrite points at is checked against the mod's own dex before the apk is written |

Files in `inject/java/` written by the build rather than by hand say so at the
top. They hold what only the apk in front of the build can know: what it calls
itself, what colour it was baked with, which colours are themed, and where the
methods the mod hands calls back to actually live.

The package name stays TikTok's. The cost of keeping it is that the two cannot
be installed side by side — the signature differs, so Android will not put this
one over the official app, and the official app has to go first.

The one permission the build adds is `REQUEST_INSTALL_PACKAGES`, because the
mod offers its own updates from GitHub.

## Building it yourself

You need a JDK (17 or newer) and Python 3. Nothing else: smali, d8, android.jar
and the signer are downloaded into `tools/` on the first run, each pinned to a
version. You also need a **universal** apk of TikTok **47.9.3**, the version the
current patches are written against — on APKMirror the variant of type **APK**,
not **BUNDLE**, `arm64-v8a`, `nodpi`. A split has no resource table of its own
to read.

```bash
git clone https://github.com/cabbithub/Cabbit-TikTok
cd Cabbit-TikTok
./build.sh path/to/tiktok-47-9-3.apk
```

The apk lands in `build/`. By default everything is done by rewriting the
bytecode; `MARGYT_ART=1` enables the runtime hook library as well.

The first build is minutes of taking dex files apart and putting them back,
several at a time. Builds after it are shorter because every dex taken apart and
every patched dex is kept in `~/.cache/margyt-dex`. `MARGYT_NO_CACHE=1` ignores
all of it, `MARGYT_WORKERS` says how many dex files to do at once.

To move the brand colour everywhere, including the pictures the palette cannot
reach while the app runs:

```bash
./build.sh path/to/tiktok.apk --accent FE2C55
```

## Tests

```bash
python3 -m unittest discover tests
```

The tests run without a toolchain or network against
`tests/data/fixture.apk`, a small apk built by aapt2 from `tests/fixture/` and
checked in. Some runtime tests invoke `javac` and are skipped when no JDK is
installed. Rebuild the fixture with `tests/make_fixture.sh` if you change it.

## What this repository does not contain

- **TikTok's apk**, and nothing derived from it: not the resources, not the
  smali. It is someone else's proprietary code and it is not ours to
  redistribute. The build needs the apk; you bring your own.
- **A signing key.** A debug signer uses its own key. Ship the result to anyone
  and they will have to uninstall before they can take an update signed by a
  different key.
- **Donations, payments or supporter tiers.** None are part of CabbitTok 0.5.

## Files here

| | |
|---|---|
| `build.sh` | the whole thing, one command |
| `margyt/axml.py` | binary XML: parse, edit, write |
| `margyt/arsc.py` | the resource table, read and patched in place |
| `margyt/apkzip.py` | the zip, rewritten entry by entry |
| `margyt/dexpatch.py` | every rewrite, and what it is anchored on |
| `margyt/palette.py` | which colours the accent takes over, and what it turns them into |
| `margyt/nightly.py` | which colours TikTok itself repaints between light and dark |
| `margyt/icon.py` | the icon, replaced file by file |
| `margyt/delta.py` | makes and applies `.mpatch` updates |
| `native/margyhook/` | the runtime hook library, built on LSPlant |
| `third_party/lsplant/` | the built library and the licences of what it links |
| `server/` | the optional badge server: badge lists, panel and Telegram bot |
| `inject/java/` | the mod itself: its screen, and the methods the rewrites land in |
| `badges.json` | badge definitions read by the mod from this repository |
| `version.json` | what the latest release is, read from here by every install |
| `docs/mtui.md` | interface style note |
| `icons/` | the Material glyphs the settings screen draws, Apache 2.0; launcher art in `icons/launcher/` |
| `icon_out/` | the app icon: the 512px master the build scales from, and the density set |
| `tests/` | the fixture apk and what is asserted about it |

`margyt/dexpatch.py` is the file to read before moving the mod to a newer
TikTok. Everything else is either ours outright or finds its own targets; the
rewrites are the part that has to find them again in a rebuilt apk.

## Licence

GPL-3.0-or-later, with additional terms under its section 7 that are in
[ADDITIONAL-TERMS.md](ADDITIONAL-TERMS.md). The short version: fork it, change
it, ship it, but keep the screen that names the author where people can see it,
and say that your build is yours rather than his.

Up to 0.23.2 MargyT was MIT and those copies stay MIT.

TikTok's apk is not here and its terms are its own: this repository is patches,
not a redistribution.

The Material icons under `icons/` are Google's, Apache 2.0.
