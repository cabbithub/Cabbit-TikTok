package cat.narezany.margyt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/** The mascot mesh and its two textures, read from assets/margyt/cat. */
final class MascotModel {
    static final int FLOATS_PER_VERTEX = 8; // position(3) + normal(3) + uv(2)
    private static final int MAX_MESH_BYTES = 16 * 1024 * 1024;

    final float[] vertices;
    final short[] indices;
    final Bitmap baseColour;
    final Bitmap metallicRoughness;
    final int vertexCount;
    final int indexCount;

    private MascotModel(float[] vertices, short[] indices, int vertexCount, int indexCount,
                        Bitmap baseColour, Bitmap metallicRoughness) {
        this.vertices = vertices;
        this.indices = indices;
        this.vertexCount = vertexCount;
        this.indexCount = indexCount;
        this.baseColour = baseColour;
        this.metallicRoughness = metallicRoughness;
    }

    static MascotModel load(Context context) throws IOException {
        byte[] raw = readAsset(context, "margyt/cat/cat.mesh", MAX_MESH_BYTES);
        if (raw.length < 12) throw new IOException("mascot mesh is too short");
        ByteBuffer buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        if (buffer.get() != 'C' || buffer.get() != 'B' || buffer.get() != 'M' || buffer.get() != '1') {
            throw new IOException("mascot mesh has an unknown format");
        }
        int vertexCount = buffer.getInt();
        int indexCount = buffer.getInt();
        if (vertexCount <= 0 || vertexCount > 65535 || indexCount <= 0 || indexCount % 3 != 0) {
            throw new IOException("mascot mesh has invalid counts");
        }
        long expected = 12L + (long) vertexCount * FLOATS_PER_VERTEX * 4L + (long) indexCount * 2L;
        if (expected != raw.length) throw new IOException("mascot mesh is truncated");
        float[] vertices = new float[vertexCount * FLOATS_PER_VERTEX];
        FloatBuffer floats = buffer.slice().order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
        floats.get(vertices, 0, vertices.length);
        int indexOffset = 12 + vertexCount * FLOATS_PER_VERTEX * 4;
        ShortBuffer shorts = ByteBuffer.wrap(raw, indexOffset, indexCount * 2)
                .slice().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
        short[] indices = new short[indexCount];
        shorts.get(indices, 0, indexCount);

        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (int i = 0; i < vertexCount; i++) {
            int at = i * FLOATS_PER_VERTEX;
            for (int k = 0; k < FLOATS_PER_VERTEX; k++) {
                if (!isFinite(vertices[at + k])) throw new IOException("mascot mesh is not finite");
            }
            float x = vertices[at], y = vertices[at + 1], z = vertices[at + 2];
            if (x < minX) minX = x; if (x > maxX) maxX = x;
            if (y < minY) minY = y; if (y > maxY) maxY = y;
            if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
        }
        float cx = (minX + maxX) * 0.5f, cy = (minY + maxY) * 0.5f, cz = (minZ + maxZ) * 0.5f;
        float half = Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ)) * 0.5f;
        if (half <= 1e-6f) half = 1f;
        float inverse = 1f / half;
        for (int i = 0; i < vertexCount; i++) {
            int at = i * FLOATS_PER_VERTEX;
            vertices[at] = (vertices[at] - cx) * inverse;
            vertices[at + 1] = (vertices[at + 1] - cy) * inverse;
            vertices[at + 2] = (vertices[at + 2] - cz) * inverse;
        }
        for (int i = 0; i < indexCount; i++) {
            int index = indices[i] & 0xFFFF;
            if (index >= vertexCount) throw new IOException("mascot mesh index is out of range");
        }
        Bitmap base = decodeAsset(context, "margyt/cat/cat_base.jpg", 1024);
        if (base == null) throw new IOException("mascot base texture is missing");
        Bitmap mr = null;
        try {
            mr = decodeAsset(context, "margyt/cat/cat_mr.jpg", 512);
            if (mr == null) throw new IOException("mascot material texture is missing");
            return new MascotModel(vertices, indices, vertexCount, indexCount, base, mr);
        } catch (IOException | RuntimeException error) {
            if (!base.isRecycled()) base.recycle();
            if (mr != null && !mr.isRecycled()) mr.recycle();
            throw error;
        }
    }

    private static boolean isFinite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }

    private static byte[] readAsset(Context context, String name, int cap) throws IOException {
        try (InputStream input = context.getAssets().open(name)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.min(cap, 1 << 20));
            byte[] chunk = new byte[16384];
            int total = 0;
            int read;
            while ((read = input.read(chunk)) != -1) {
                total += read;
                if (total > cap) throw new IOException("mascot asset is too large: " + name);
                output.write(chunk, 0, read);
            }
            return output.toByteArray();
        }
    }

    private static Bitmap decodeAsset(Context context, String name, int maxSize) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = context.getAssets().open(name)) {
            BitmapFactory.decodeStream(input, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        int sample = 1;
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        while (largest / sample > maxSize) sample *= 2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try (InputStream input = context.getAssets().open(name)) {
            return BitmapFactory.decodeStream(input, null, options);
        }
    }

    void recycle() {
        if (baseColour != null && !baseColour.isRecycled()) baseColour.recycle();
        if (metallicRoughness != null && !metallicRoughness.isRecycled()) metallicRoughness.recycle();
    }
}
