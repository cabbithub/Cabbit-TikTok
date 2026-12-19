package com.windukk.mod.hooks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.os.Bundle;
import android.widget.TextView;
import com.windukk.hook.HookBridge;
import com.windukk.hook.HookMethod;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* CabbitTok: profile video tab "Старые" (oldest -> newest). */
public final class OldVideosTabHooks {
    private static final String FRAGMENT =
            "com.bytedance.android.livesdk.game.bottombar.herosheet.MoreAvatarListFragment";
    private static final int TV_POPULAR = 0x7f0a963d;
    private static final int RV_RECENT = 0x7f0a7286;
    private static final int RV_POPULAR = 0x7f0a7278;

    public static void a() {
        try {
            Class<?> cls = Class.forName(FRAGMENT);
            Method method = cls.getDeclaredMethod(
                    "onCreateView", LayoutInflater.class, ViewGroup.class, Bundle.class);
            HookBridge.hookMethod(method, new TabHook());
            Z.g7.a(4, "Old videos tab hooked", null);
        } catch (Throwable th) {
            Z.g7.a(6, "Old videos tab init failed", th);
        }
    }

    static final class TabHook extends HookMethod {
        @Override
        public void afterHookedMethod(HookMethodParam param) {
            try {
                Object result = param.getResult();
                if (!(result instanceof View)) {
                    return;
                }
                View root = (View) result;
                TextView tab = (TextView) root.findViewById(TV_POPULAR);
                if (tab == null) {
                    return;
                }
                tab.setText("Старые");
                View rvRecent = root.findViewById(RV_RECENT);
                View rvPopular = root.findViewById(RV_POPULAR);
                if (rvRecent == null || rvPopular == null) {
                    return;
                }
                Object recentAdapter = rvRecent.getClass().getMethod("getAdapter").invoke(rvRecent);
                Object popularAdapter = rvPopular.getClass().getMethod("getAdapter").invoke(rvPopular);
                if (recentAdapter == null || popularAdapter == null) {
                    return;
                }
                Field recentField = findListField(recentAdapter.getClass());
                Field popularField = findListField(popularAdapter.getClass());
                if (recentField == null || popularField == null) {
                    return;
                }
                recentField.setAccessible(true);
                popularField.setAccessible(true);
                Object value = recentField.get(recentAdapter);
                if (!(value instanceof List)) {
                    return;
                }
                List<?> reversed = new ArrayList<Object>((List<?>) value);
                Collections.reverse(reversed);
                popularField.set(popularAdapter, reversed);
                popularAdapter.getClass().getMethod("notifyDataSetChanged").invoke(popularAdapter);
            } catch (Throwable th) {
                Z.g7.a(6, "Old videos tab apply failed", th);
            }
        }

        private static Field findListField(Class<?> cls) {
            for (Class<?> current = cls; current != null; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    if (List.class.isAssignableFrom(field.getType()) && "LL".equals(field.getName())) {
                        return field;
                    }
                }
            }
            return null;
        }
    }
}
