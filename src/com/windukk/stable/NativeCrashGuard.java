package com.windukk.stable;

import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.windukk.hook.HookBridge;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/* compiled from: r8-map-id-69448eb6f2504119d311518b317409d872b3ae8e2f56c21957484f4f1da54b46 */
public final class NativeCrashGuard {
    public static final String REPORT_FILE = "report.txt";

    public static volatile boolean f28a;

    public static File f29b;

    static {
    }

    public static boolean areHooksDisabled() {
        return f28a;
    }

    public static void attachTombstone(Context context, File file) {
        Object exitInfo;
        if (Build.VERSION.SDK_INT < 30) {
            return;
        }
        File file2 = new File(file, "tombstone.pb");
        if (file2.isFile()) {
            return;
        }
        int pid = -1;
        String str = (String) c(new File(file, "report.txt")).get("pid");
        if (str != null) {
            try {
                pid = Integer.parseInt(str.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        String process = (String) c(new File(file, "meta.txt")).get("process");
        if (process == null) {
            return;
        }
        exitInfo = a(context, process, pid, 0L);
        if (exitInfo == null) {
            return;
        }
        a((ApplicationExitInfo) exitInfo, file2);
    }

    public static void b() {
        HookBridge.setCrashStartup(false);
        File file = f29b;
        if (file == null || !file.exists() || file.delete()) {
            return;
        }
        Log.w("TTModCrashGuard", "Cannot delete " + file);
    }

    public static boolean disabledHooks(File file) {
        return "1".equals(c(new File(file, "meta.txt")).get("safe_mode"));
    }

    public static void markSeen(File file) {
        try {
            a(new File(file, "seen"), Long.toString(System.currentTimeMillis()));
        } catch (IOException e) {
            Log.w("TTModCrashGuard", "Cannot mark native crash report as seen", e);
        }
    }

    public static List<File> pendingReports(Context context) {
        File[] listFiles = reportsDir(context).listFiles(new NativeCrashGuard$$ExternalSyntheticLambda1());
        ArrayList arrayList = new ArrayList();
        if (listFiles != null) {
            Arrays.sort(listFiles, new Comparator<File>() {
                @Override
                public int compare(File file, File file2) {
                    return file2.getName().compareTo(file.getName());
                }
            });
            for (File file : listFiles) {
                if (!new File(file, "seen").exists()) {
                    arrayList.add(file);
                }
            }
        }
        return arrayList;
    }

    public static File reportsDir(Context context) {
        return new File(new File(new File(context.getFilesDir(), "tty_crash"), "native"), "reports");
    }

    public static void a() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public final void run() {
                NativeCrashGuard.b();
            }
        }, 15000L);
    }

    public static boolean $r8$lambda$phMJnUSDNE1oaCR8Amcd4RFLhw0(File file) {
        return file != null && file.isDirectory() && file.getName().startsWith("session_");
    }

    public static HashMap c(File file) {
        HashMap hashMap = new HashMap();
        if (!file.isFile()) {
            return hashMap;
        }
        int min = (int) Math.min(file.length(), 8192L);
        byte[] bArr = new byte[min];
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            int i = 0;
            while (i < min) {
                int read = fileInputStream.read(bArr, i, min - i);
                if (read == -1) {
                    break;
                }
                i += read;
            }
            String[] split = new String(bArr, 0, i, StandardCharsets.UTF_8).split("\n");
            for (String str : split) {
                if (str.isEmpty()) {
                    break;
                }
                int indexOf = str.indexOf(61);
                if (indexOf > 0) {
                    hashMap.put(str.substring(0, indexOf), str.substring(indexOf + 1));
                }
            }
            return hashMap;
        } catch (IOException e) {
            Log.w("TTModCrashGuard", "Cannot read " + file, e);
            return hashMap;
        }
    }

    public static boolean a(Context context, File file, String str, String str2, File file2, HashMap hashMap, HashMap hashMap2, Object obj) {
        throw new UnsupportedOperationException("Method not decompiled: com.windukk.stable.NativeCrashGuard.a(android.content.Context, java.io.File, java.lang.String, java.lang.String, java.io.File, java.util.HashMap, java.util.HashMap, java.lang.Object):boolean");
    }

    public static void b(File file) {
        File[] listFiles = file.listFiles(new NativeCrashGuard$$ExternalSyntheticLambda1());
        if (listFiles != null) {
            if (listFiles.length <= 10) {
                return;
            }
            Arrays.sort(listFiles, new Comparator<File>() {
                @Override
                public int compare(File file, File file2) {
                    return file2.getName().compareTo(file.getName());
                }
            });
            for (int i = 10; i < listFiles.length; i++) {
                a(listFiles[i]);
            }
        }
    }

    public static boolean a(String str, File file, String str2) {
        return str2.startsWith("session_") && str2.endsWith(str);
    }

    public static Object a(Context context, String str, int i, long j) {
        ActivityManager activityManager;
        if (Build.VERSION.SDK_INT < 30) {
            return null;
        }
        try {
            activityManager = (ActivityManager) context.getSystemService(ActivityManager.class);
        } catch (Throwable th) {
            Log.w("TTModCrashGuard", "Cannot read process exit reasons", th);
            return null;
        }
        if (activityManager == null) {
            return null;
        }
        for (ApplicationExitInfo applicationExitInfo : activityManager.getHistoricalProcessExitReasons(null, 0, 16)) {
            if (applicationExitInfo.getReason() == 5 && str.equals(applicationExitInfo.getProcessName())) {
                if (i > 0) {
                    if (applicationExitInfo.getPid() == i) {
                        return applicationExitInfo;
                    }
                } else if (applicationExitInfo.getTimestamp() >= j) {
                    return applicationExitInfo;
                }
            }
        }
        return null;
    }

    public static void a(ApplicationExitInfo applicationExitInfo, File file) {
        try {
            InputStream traceInputStream = applicationExitInfo.getTraceInputStream();
            if (traceInputStream == null) {
                Log.w("TTModCrashGuard", "Tombstone is not available yet for pid " + applicationExitInfo.getPid());
                return;
            }
            long total = 0;
            try (InputStream in = traceInputStream; FileOutputStream out = new FileOutputStream(file)) {
                byte[] bArr = new byte[65536];
                while (total < 16777216) {
                    int read = in.read(bArr);
                    if (read == -1) {
                        break;
                    }
                    out.write(bArr, 0, read);
                    total += read;
                }
            }
            if (total == 0 && file.exists() && !file.delete()) {
                Log.w("TTModCrashGuard", "Cannot delete " + file);
            }
        } catch (Throwable th) {
            Log.w("TTModCrashGuard", "Cannot save tombstone", th);
        }
    }

    public static void a(File file) {
        File[] listFiles = file.listFiles();
        if (listFiles != null) {
            for (File file2 : listFiles) {
                a(file2);
            }
        }
        if (!file.exists() || file.delete()) {
            return;
        }
        Log.w("TTModCrashGuard", "Cannot delete " + file);
    }

    public static String a(Application application) {
        if (Build.VERSION.SDK_INT >= 28) {
            String processName = Application.getProcessName();
            if (processName != null && !processName.isEmpty()) {
                return processName;
            }
        }
        try (FileInputStream fileInputStream = new FileInputStream("/proc/self/cmdline")) {
            byte[] bArr = new byte[256];
            int read = fileInputStream.read(bArr);
            int i = 0;
            while (i < Math.max(read, 0) && bArr[i] != 0) {
                i++;
            }
            if (i > 0) {
                return new String(bArr, 0, i, StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
        }
        return application.getPackageName();
    }

    public static void a(File file, File file2, long j) throws IOException {
        try (RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
             FileOutputStream fileOutputStream = new FileOutputStream(file2)) {
            long length = randomAccessFile.length();
            if (length > j) {
                randomAccessFile.seek(length - j);
            }
            byte[] bArr = new byte[65536];
            while (true) {
                int read = randomAccessFile.read(bArr);
                if (read == -1) {
                    return;
                }
                fileOutputStream.write(bArr, 0, read);
            }
        }
    }

    public static void a(File file, String str) throws IOException {
        try (FileOutputStream fileOutputStream = new FileOutputStream(file, false)) {
            fileOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
        }
    }
}
