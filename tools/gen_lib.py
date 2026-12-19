#!/usr/bin/env python3
"""Generate the compile-time host jar (libs/tiktok.jar) from a vanilla TikTok APK.

Pipeline:
  1. dex2jar the APK -> raw jar (build/host-raw.jar). Multi-dex APKs are
     converted one dex at a time to keep Java heap usage bounded, then the
     resulting jars are merged.
  2. tools/prepare_host_jar.py: clear ACC_SYNTHETIC on Kotlin bridges, bump
     class-file versions, rename digit-prefixed classes so javac accepts the
     host classes on the compile classpath.

Usage:
  python3 tools/gen_lib.py <vanilla.apk> [--out libs/tiktok.jar]
                           [--raw build/host-raw.jar]
                           [--dex2jar /path/to/d2j-dex2jar.sh]
"""
import argparse
import concurrent.futures
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile

TOOLS = pathlib.Path(__file__).resolve().parent
PROJECT = TOOLS.parent
sys.path.insert(0, str(TOOLS))
import env  # noqa: E402

DEX_RE = re.compile(r"^classes(\d*)\.dex$")


def dex2jar_single(dex2jar: str, inp: pathlib.Path, out: pathlib.Path) -> bool:
    # -nc (--no-code) only emits class/member signatures and flags, which is all
    # javac needs for a compile-time host jar and is an order of magnitude faster.
    r = subprocess.run(
        [dex2jar, "-f", "-nc", str(inp), "-o", str(out)],
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True)
    if r.returncode != 0 or not out.is_file():
        print(f"ERROR: dex2jar failed for {inp.name}")
        print((r.stdout or "")[-4000:])
        return False
    return True


def dex2jar_apk(dex2jar: str, apk: pathlib.Path, raw: pathlib.Path) -> bool:
    try:
        with zipfile.ZipFile(apk) as z:
            dex_names = [
                name for name in z.namelist()
                if DEX_RE.fullmatch(name)
            ]
            if len(dex_names) <= 1:
                return dex2jar_single(dex2jar, apk, raw)

            dex_names.sort(key=lambda n: int(DEX_RE.fullmatch(n).group(1) or 0))
            with tempfile.TemporaryDirectory(prefix="dex2jar-") as tmp:
                tmp_dir = pathlib.Path(tmp)
                part_jars = []
                jobs = []
                for name in dex_names:
                    dex_path = tmp_dir / name
                    with z.open(name) as src, open(dex_path, "wb") as dst:
                        shutil.copyfileobj(src, dst)
                    part_jar = tmp_dir / f"{name}.jar"
                    part_jars.append(part_jar)
                    jobs.append((dex_path, part_jar))

                workers = max(1, min(4, os.cpu_count() or 1, len(jobs)))
                print(f"converting {len(jobs)} dex files with {workers} workers (-nc)")
                with concurrent.futures.ThreadPoolExecutor(max_workers=workers) as pool:
                    results = list(pool.map(
                        lambda job: dex2jar_single(dex2jar, job[0], job[1]),
                        jobs))
                if not all(results):
                    return False

                seen = set()
                with zipfile.ZipFile(raw, "w", zipfile.ZIP_DEFLATED,
                                     compresslevel=1) as zout:
                    for part_jar in part_jars:
                        with zipfile.ZipFile(part_jar) as zin:
                            for info in zin.infolist():
                                if info.is_dir() or info.filename in seen:
                                    continue
                                seen.add(info.filename)
                                zout.writestr(info.filename, zin.read(info))
                print(f"merged {len(part_jars)} dex jars -> {raw} "
                      f"({len(seen)} entries)")
                return True
    except zipfile.BadZipFile:
        return dex2jar_single(dex2jar, apk, raw)


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("apk", type=pathlib.Path)
    ap.add_argument("--out", type=pathlib.Path, default=PROJECT / "libs" / "tiktok.jar")
    ap.add_argument("--raw", type=pathlib.Path, default=PROJECT / "build" / "host-raw.jar")
    ap.add_argument("--dex2jar", default=env.dex2jar_path())
    args = ap.parse_args()

    if not args.dex2jar:
        print("ERROR: dex2jar not found "
              "(set DEX2JAR, install dex-tools, or pass --dex2jar)")
        return 1
    if not args.apk.is_file():
        print(f"ERROR: apk not found: {args.apk}")
        return 1
    args.raw.parent.mkdir(parents=True, exist_ok=True)
    args.out.parent.mkdir(parents=True, exist_ok=True)

    if not dex2jar_apk(args.dex2jar, args.apk, args.raw):
        print("ERROR: dex2jar failed")
        return 1

    r = subprocess.run([sys.executable, str(TOOLS / "prepare_host_jar.py"),
                        str(args.raw), str(args.out)])
    if r.returncode != 0:
        print("ERROR: prepare_host_jar failed")
        return 1

    print(f"done: {args.out} ({args.out.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
