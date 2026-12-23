package cat.narezany.margyt;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class Covers {
    private Covers() {}

    interface Got {
        void got(Bitmap picture);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(24 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };
    private static final Map<String, List<Got>> waiting = new HashMap<>();
    private static final int TAG = 0x7e0c0a01;

    static Bitmap cached(String url) {
        return url == null ? null : cache.get(url);
    }

    private static byte[] fetch(String address) throws Exception {
        java.net.HttpURLConnection link = (java.net.HttpURLConnection) new java.net.URL(address).openConnection();
        link.setConnectTimeout(15000);
        link.setReadTimeout(15000);
        link.setInstanceFollowRedirects(true);
        link.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");
        try {
            if (link.getResponseCode() / 100 != 2) throw new java.io.IOException("HTTP " + link.getResponseCode());
            try (java.io.InputStream in = link.getInputStream(); java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int got;
                while ((got = in.read(buffer)) > 0) {
                    out.write(buffer, 0, got);
                    if (out.size() > 4 * 1024 * 1024) break;
                }
                return out.toByteArray();
            }
        } finally {
            link.disconnect();
        }
    }

    static void get(final String url, final Got got) {
        if (url == null || url.isEmpty()) {
            got.got(null);
            return;
        }
        Bitmap have = cache.get(url);
        if (have != null) {
            got.got(have);
            return;
        }
        synchronized (waiting) {
            List<Got> list = waiting.get(url);
            if (list != null) {
                list.add(got);
                return;
            }
            list = new ArrayList<>();
            list.add(got);
            waiting.put(url, list);
        }
        Net.away("cover", () -> {
            Bitmap picture = null;
            try {
                byte[] raw = url.startsWith("https://raw.githubusercontent.com/") ? Net.bytes(url) : fetch(url);
                if (raw == null) throw new IllegalStateException("no picture");
                BitmapFactory.Options size = new BitmapFactory.Options();
                size.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(raw, 0, raw.length, size);
                int sample = 1;
                while (size.outWidth / (sample * 2) >= 512) sample *= 2;
                BitmapFactory.Options real = new BitmapFactory.Options();
                real.inSampleSize = sample;
                picture = BitmapFactory.decodeByteArray(raw, 0, raw.length, real);
                if (picture == null && android.os.Build.VERSION.SDK_INT >= 28) {
                    try {
                        picture = android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(java.nio.ByteBuffer.wrap(raw)),
                                (decoder, info, source) -> {
                                    decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);
                                    int w = info.getSize().getWidth();
                                    if (w > 512) decoder.setTargetSize(512, Math.max(1, info.getSize().getHeight() * 512 / w));
                                });
                    } catch (Throwable error) {
                        Diary.detail("cover heic: " + error);
                    }
                }
                if (picture != null) cache.put(url, picture);
            } catch (Throwable error) {
                Diary.detail("cover: " + error);
            }
            final Bitmap done = picture;
            final List<Got> list;
            synchronized (waiting) {
                list = waiting.remove(url);
            }
            MAIN.post(() -> {
                if (list != null) for (Got one : list) one.got(done);
            });
        });
    }

    static void into(final ImageView view, final String url) {
        view.setTag(TAG, url);
        Bitmap have = cached(url);
        if (have != null) {
            view.setImageBitmap(have);
            return;
        }
        view.setImageDrawable(null);
        get(url, picture -> {
            if (picture != null && url != null && url.equals(view.getTag(TAG))) view.setImageBitmap(picture);
        });
    }
}
