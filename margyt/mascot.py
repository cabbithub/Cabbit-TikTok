"""Turn the mascot's glTF binary into the small files the phone reads.

The source model is kept as ``assets/cat/cat.glb`` (glTF 2.0, one static
mesh, two textures).  It is not shipped as-is: the glTF JSON is around 6.7 MB
mostly because of a 2048 px metallic-roughness PNG, and parsing JSON in Java
just to draw one mesh would buy nothing.  At build time this module extracts
the already-indexed geometry into a flat little-endian buffer and folds the
two textures down to sensible sizes.  The runtime then only needs a
``ByteBuffer`` and ``BitmapFactory``.
"""

from __future__ import annotations

import array
import io
import json
import os
import struct
import sys
from typing import Dict, List, Tuple

MAGIC = b"CBM1"
VERTEX_FLOATS = 8  # position(3) + normal(3) + uv(2)
BASE_TEXTURE = "cat_base.jpg"
ROUGHNESS_TEXTURE = "cat_mr.jpg"
MESH_FILE = "cat.mesh"


class MascotAssetError(RuntimeError):
    """The source model is missing or cannot be used by the renderer."""


def _read_glb(path: str) -> Tuple[dict, bytes]:
    if not os.path.isfile(path):
        raise MascotAssetError("mascot model is missing: " + path)
    with open(path, "rb") as handle:
        raw = handle.read()
    if len(raw) < 20:
        raise MascotAssetError("mascot model is too short: " + path)
    magic, version, length = struct.unpack_from("<4sII", raw, 0)
    if magic != b"glTF" or version != 2:
        raise MascotAssetError("mascot model is not glTF 2.0: " + path)
    if length > len(raw):
        raise MascotAssetError("mascot model is truncated: " + path)
    offset = 12
    document = None
    binary = b""
    while offset + 8 <= length:
        chunk_length, chunk_type = struct.unpack_from("<II", raw, offset)
        offset += 8
        if offset + chunk_length > length:
            raise MascotAssetError("mascot model has a truncated chunk")
        chunk = raw[offset:offset + chunk_length]
        offset += chunk_length
        if chunk_type == 0x4E4F534A:  # JSON
            document = json.loads(chunk.decode("utf-8"))
        elif chunk_type == 0x004E4942:  # BIN
            binary = chunk
    if document is None or not binary:
        raise MascotAssetError("mascot model is missing its JSON or binary chunk")
    return document, binary


def _buffer_view(document: dict, binary: bytes, index: int) -> Tuple[int, int, int]:
    try:
        view = document["bufferViews"][index]
    except (KeyError, IndexError, TypeError):
        raise MascotAssetError("mascot model has an invalid bufferView")
    if view.get("buffer", 0) != 0:
        raise MascotAssetError("mascot model uses an external buffer")
    start = int(view.get("byteOffset", 0))
    length = int(view.get("byteLength", 0))
    stride = int(view.get("byteStride", 0))
    if start < 0 or length < 0 or start + length > len(binary):
        raise MascotAssetError("mascot model bufferView is out of range")
    return start, length, stride


def _accessor(document: dict, binary: bytes, index: int, expected_type: str,
              allowed_components: Tuple[int, ...]) -> Tuple[List[float], int, int, int]:
    try:
        accessor = document["accessors"][index]
    except (KeyError, IndexError, TypeError):
        raise MascotAssetError("mascot model has an invalid accessor")
    if accessor.get("type") != expected_type:
        raise MascotAssetError("mascot model accessor has an unexpected type")
    component = int(accessor.get("componentType", 0))
    if component not in allowed_components:
        raise MascotAssetError("mascot model accessor has an unsupported component type")
    count = int(accessor.get("count", 0))
    if count <= 0:
        raise MascotAssetError("mascot model accessor is empty")
    if "bufferView" not in accessor:
        raise MascotAssetError("mascot model accessor has no bufferView")
    start, length, stride = _buffer_view(document, binary, int(accessor["bufferView"]))
    components = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[expected_type]
    sizes = {5120: 1, 5121: 1, 5122: 2, 5123: 2, 5125: 4, 5126: 4}
    formats = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
    item = sizes[component] * components
    step = stride if stride else item
    if step < item:
        raise MascotAssetError("mascot model bufferView stride is too small")
    base = start + int(accessor.get("byteOffset", 0))
    if base < start or base + step * (count - 1) + item > start + length:
        raise MascotAssetError("mascot model accessor runs past its bufferView")
    pattern = "<" + formats[component] * components
    values: List[float] = []
    for i in range(count):
        values.extend(struct.unpack_from(pattern, binary, base + i * step))
    if component == 5126:
        for value in values:
            if value != value or value in (float("inf"), float("-inf")):
                raise MascotAssetError("mascot model contains a non-finite value")
    return values, count, components, component


def _first_mesh(document: dict) -> dict:
    meshes = document.get("meshes") or []
    if len(meshes) != 1:
        raise MascotAssetError("mascot model must contain exactly one mesh")
    primitives = meshes[0].get("primitives") or []
    if len(primitives) != 1:
        raise MascotAssetError("mascot model must contain exactly one primitive")
    primitive = primitives[0]
    if int(primitive.get("mode", 4)) != 4:
        raise MascotAssetError("mascot model primitive must be triangles")
    for node in document.get("nodes") or []:
        if "mesh" in node:
            for transform in ("matrix", "translation", "rotation", "scale"):
                if transform in node:
                    raise MascotAssetError("mascot model node transforms are not supported")
    return primitive


def _mesh_bytes(document: dict, binary: bytes) -> bytes:
    primitive = _first_mesh(document)
    attributes = primitive.get("attributes") or {}
    for required in ("POSITION", "NORMAL", "TEXCOORD_0"):
        if required not in attributes:
            raise MascotAssetError("mascot model lacks " + required)
    if "indices" not in primitive:
        raise MascotAssetError("mascot model is not indexed")
    positions, pcount, _, _ = _accessor(document, binary, int(attributes["POSITION"]), "VEC3", (5126,))
    normals, ncount, _, _ = _accessor(document, binary, int(attributes["NORMAL"]), "VEC3", (5126,))
    uvs, ucount, _, _ = _accessor(document, binary, int(attributes["TEXCOORD_0"]), "VEC2", (5126,))
    if not (pcount == ncount == ucount):
        raise MascotAssetError("mascot model vertex attributes have different lengths")
    if pcount > 65535:
        raise MascotAssetError("mascot model has too many vertices for 16-bit indices")
    indices_raw, icount, _, component = _accessor(
        document, binary, int(primitive["indices"]), "SCALAR", (5121, 5123, 5125))
    if icount == 0 or icount % 3 != 0:
        raise MascotAssetError("mascot model index count is not a triangle list")
    indices = [int(value) for value in indices_raw]
    if max(indices) >= pcount:
        raise MascotAssetError("mascot model index is outside the vertex buffer")
    if min(indices) < 0:
        raise MascotAssetError("mascot model contains a negative index")

    interleaved = array.array("f")
    for i in range(pcount):
        p = i * 3
        t = i * 2
        nx, ny, nz = normals[p], normals[p + 1], normals[p + 2]
        length = (nx * nx + ny * ny + nz * nz) ** 0.5
        if length > 1e-8:
            nx, ny, nz = nx / length, ny / length, nz / length
        interleaved.extend((
            positions[p], positions[p + 1], positions[p + 2],
            nx, ny, nz,
            uvs[t], uvs[t + 1],
        ))
    index_array = array.array("H", indices)
    if sys.byteorder != "little":
        interleaved.byteswap()
        index_array.byteswap()
    header = struct.pack("<4sII", MAGIC, pcount, icount)
    return header + interleaved.tobytes() + index_array.tobytes()


def _image_bytes(document: dict, binary: bytes, image_index: int) -> bytes:
    try:
        image = document["images"][image_index]
    except (KeyError, IndexError, TypeError):
        raise MascotAssetError("mascot model has an invalid image reference")
    if "bufferView" not in image:
        raise MascotAssetError("mascot model image is not embedded")
    start, length, _ = _buffer_view(document, binary, int(image["bufferView"]))
    return binary[start:start + length]


def _material_images(document: dict) -> Tuple[int, int]:
    materials = document.get("materials") or []
    if not materials:
        raise MascotAssetError("mascot model has no material")
    pbr = materials[0].get("pbrMetallicRoughness") or {}
    textures = document.get("textures") or []
    images = document.get("images") or []

    def resolve(texture_info: dict) -> int:
        try:
            texture = textures[int(texture_info["index"])]
            source = int(texture["source"])
            if source < 0 or source >= len(images):
                raise IndexError
            return source
        except (KeyError, IndexError, TypeError, ValueError):
            raise MascotAssetError("mascot model texture reference is invalid")

    if "baseColorTexture" not in pbr or "metallicRoughnessTexture" not in pbr:
        raise MascotAssetError("mascot model needs base colour and metallic-roughness textures")
    return (resolve(pbr["baseColorTexture"]),
            resolve(pbr["metallicRoughnessTexture"]))


def _save_texture(raw: bytes, target: str, size: int, quality: int) -> None:
    try:
        from PIL import Image
    except ImportError:
        raise MascotAssetError("Pillow is required to prepare the mascot textures")
    try:
        with Image.open(io.BytesIO(raw)) as source:
            picture = source.convert("RGB")
    except Exception as error:
        raise MascotAssetError("mascot texture could not be decoded: %s" % error)
    if picture.width > size or picture.height > size:
        resampling = getattr(Image, "Resampling", Image).LANCZOS
        scale = size / float(max(picture.width, picture.height))
        picture = picture.resize((max(1, round(picture.width * scale)),
                                  max(1, round(picture.height * scale))), resampling)
    picture.save(target, "JPEG", quality=quality, optimize=True)


def prepare(root: str, out_dir: str) -> Dict[str, str]:
    """Convert the source GLB once per build into the runtime files."""
    source = os.path.join(root, "assets", "cat", "cat.glb")
    document, binary = _read_glb(source)
    os.makedirs(out_dir, exist_ok=True)
    mesh_path = os.path.join(out_dir, MESH_FILE)
    base_path = os.path.join(out_dir, BASE_TEXTURE)
    roughness_path = os.path.join(out_dir, ROUGHNESS_TEXTURE)
    with open(mesh_path, "wb") as handle:
        handle.write(_mesh_bytes(document, binary))
    base_image, roughness_image = _material_images(document)
    _save_texture(_image_bytes(document, binary, base_image), base_path, 1024, 90)
    _save_texture(_image_bytes(document, binary, roughness_image), roughness_path, 512, 90)
    return {"mesh": mesh_path, "base": base_path, "roughness": roughness_path}
