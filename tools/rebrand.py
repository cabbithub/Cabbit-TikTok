#!/usr/bin/env python3
"""Rebrand binary Android XML/ARSC string data for CabbitTok.

These helpers run in the patcher on the build runner; no local APK build is
needed. AXML string pools are rebuilt so string lengths may change, and the
application label is replaced with a literal CabbitTok string.
"""
from __future__ import annotations


def _u16(data: bytes, off: int) -> int:
    return int.from_bytes(data[off:off + 2], "little")


def _u32(data: bytes, off: int) -> int:
    return int.from_bytes(data[off:off + 4], "little")


def _decode_string(data: bytes, off: int, utf8: bool) -> str:
    if utf8:
        byte_len = data[off + 1]
        raw = data[off + 2:off + 2 + byte_len]
        return raw.decode("utf-8", errors="replace")
    char_len = _u16(data, off)
    raw = data[off + 2:off + 2 + 2 * char_len]
    return raw.decode("utf-16-le", errors="replace")


def _encode_string(text: str, utf8: bool) -> bytes:
    if utf8:
        raw = text.encode("utf-8")
        return bytes((len(text), len(raw))) + raw + b"\x00"
    raw = text.encode("utf-16-le")
    return len(text).to_bytes(2, "little") + raw + b"\x00\x00"


def _apply_brand(text: str) -> str:
    for old, new in (("TikTok You", "CabbitTok"), ("TikTokYou", "CabbitTok"),
                     ("TikTok", "CabbitTok")):
        text = text.replace(old, new)
    return text


def rebrand_axml(data: bytes) -> bytes:
    """Rebrand strings and force literal application label CabbitTok."""
    if len(data) < 8 or _u16(data, 0) != 0x0003:
        return data

    pool = -1
    off = 8
    while off + 8 <= len(data):
        chunk_type = _u16(data, off)
        chunk_header = _u16(data, off + 2)
        chunk_size = _u32(data, off + 4)
        if chunk_size < 8:
            break
        if chunk_type == 0x0001 and chunk_header >= 28:
            pool = off
            break
        off += chunk_size
    if pool < 0:
        return data

    header_size = _u16(data, pool + 2)
    old_pool_size = _u32(data, pool + 4)
    string_count = _u32(data, pool + 8)
    style_count = _u32(data, pool + 12)
    flags = _u32(data, pool + 16)
    strings_start = _u32(data, pool + 20)
    styles_start = _u32(data, pool + 24)
    utf8 = bool(flags & 0x100)
    if style_count:
        # Style offsets would need re-basing; the host manifest has none.
        return data

    offsets = [_u32(data, pool + header_size + 4 * i) for i in range(string_count)]
    strings = []
    for item in offsets:
        strings.append(_decode_string(data, pool + strings_start + item, utf8))
    branded = [_apply_brand(s) for s in strings]
    if "CabbitTok" not in branded:
        branded.append("CabbitTok")
    label_index = branded.index("CabbitTok")
    new_count = len(branded)

    blob = bytearray()
    new_offsets = []
    for text in branded:
        new_offsets.append(len(blob))
        blob += _encode_string(text, utf8)
    while len(blob) % 4:
        blob.append(0)
    new_strings_start = 28 + 4 * new_count
    new_pool_size = new_strings_start + len(blob)

    new_pool = bytearray()
    new_pool += (0x0001).to_bytes(2, "little")
    new_pool += (28).to_bytes(2, "little")
    new_pool += new_pool_size.to_bytes(4, "little")
    new_pool += new_count.to_bytes(4, "little")
    new_pool += style_count.to_bytes(4, "little")
    new_pool += flags.to_bytes(4, "little")
    new_pool += new_strings_start.to_bytes(4, "little")
    new_pool += styles_start.to_bytes(4, "little")
    for item in new_offsets:
        new_pool += item.to_bytes(4, "little")
    new_pool += blob

    out = bytearray(data[:pool] + new_pool + data[pool + old_pool_size:])
    out[4:8] = len(out).to_bytes(4, "little")

    app_name = "application".encode("utf-16-le")
    app_index = next((i for i, s in enumerate(branded)
                      if s.encode("utf-16-le") == app_name), None)
    label_attr_index = next((i for i, s in enumerate(branded) if s == "label"), None)
    if app_index is None or label_attr_index is None:
        return bytes(out)

    pos = 8
    while pos + 16 <= len(out):
        chunk_type = _u16(out, pos)
        chunk_size = _u32(out, pos + 4)
        if chunk_size < 16:
            break
        if chunk_type == 0x0102:  # RES_XML_START_ELEMENT
            name = _u32(out, pos + 20)
            if name == app_index:
                attribute_start = _u16(out, pos + 24)
                attribute_size = _u16(out, pos + 26)
                attribute_count = _u16(out, pos + 28)
                base = pos + 16 + attribute_start
                for i in range(attribute_count):
                    attr = base + i * attribute_size
                    attr_name = _u32(out, attr + 4)
                    if attr_name == label_attr_index:  # android:label
                        out[attr + 8:attr + 12] = label_index.to_bytes(4, "little")
                        out[attr + 15] = 0x03  # TYPE_STRING
                        out[attr + 16:attr + 20] = label_index.to_bytes(4, "little")
        pos += chunk_size
    return bytes(out)


def rebrand_arsc(data: bytes) -> bytes:
    """Fixed-length replacements in ARSC string pools (launcher label, UI)."""
    for old, new in (("TikTok You", "CabbitTok "), ("TikTokYou", "CabbitTok")):
        for encoding in ("utf-16-le", "utf-8"):
            needle = old.encode(encoding)
            replacement = new.encode(encoding)
            if len(needle) == len(replacement):
                data = data.replace(needle, replacement)
    return data
