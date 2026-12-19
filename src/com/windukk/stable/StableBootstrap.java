package com.windukk.stable;

import a.e;
import a.g;
import a.i;
import a.j;
import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.windukk.hook.HookBridge;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public final class StableBootstrap {
    public static boolean a;

    static {
    }

    public static void a(final g gVar, final e eVar) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public final void run() {
                StableBootstrap.b(gVar, eVar);
            }
        }, 10000L);
    }

    public static void b(g gVar, e eVar) {
        try {
            gVar.a(eVar);
            Log.i("TTModBootstrap", "Dynamic module health confirmed (" + eVar.e + ")");
        } catch (IOException e) {
            Log.e("TTModBootstrap", "Cannot confirm dynamic module health", e);
        }
    }

    public static synchronized void start(Application application, Context context) {
        if (!a) {
            a = true;
            j.f4a = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            g gVar = new g(context);
            e module = null;
            try {
                module = gVar.m();
                HookBridge.disableHiddenApiRestrictions();
                ClassLoader classLoader = application.getClassLoader();
                i.a(context, classLoader, module.b);
                File resourceDir = module.c == null ? null : new File(module.c, "resources");
                ResourceOverlay.a = resourceDir != null && resourceDir.isDirectory() ? resourceDir : null;
                a(application, context, classLoader);
                if (module.d) {
                    a(gVar, module);
                } else {
                    gVar.a(module);
                }
                Log.i("TTModBootstrap", "Dynamic module started from " + module.f1a + " (" + module.e + ")");
            } catch (Throwable th) {
                if (th instanceof InvocationTargetException) {
                    InvocationTargetException invocationTargetException = (InvocationTargetException) th;
                    if (invocationTargetException.getCause() != null) {
                        th = invocationTargetException.getCause();
                    }
                }
                Log.e("TTModBootstrap", "Dynamic module startup failed", th);
                if (module != null) {
                    gVar.a(module, th);
                }
            }
        }
    }

    public static void a(Application application, Context context, ClassLoader classLoader) throws ReflectiveOperationException {
        Class.forName("com.windukk.mod.Main", true, classLoader).getMethod("start", Application.class, Context.class).invoke(null, application, context);
    }
}
