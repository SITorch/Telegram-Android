package org.telegram.messenger;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;

public class PersonalTweaks {

    private static final String PREFS_NAME = "personal_tweaks";

    private static final String KEY_FORCE_LOW_RAM_CLASS = "force_low_ram_class";
    private static final String KEY_REDUCE_BLUR_OVERHEAD = "reduce_blur_overhead";
    private static final String KEY_LEAN_IMAGE_CACHE = "lean_image_cache";
    private static final String KEY_FAST_DOWNLOAD_BOOST = "fast_download_boost";

    private static SharedPreferences prefs;

    private static boolean loaded;
    private static boolean isLowRamHardware;
    private static int memoryClassMb;

    public static boolean forceLowRamClass;
    public static boolean reduceBlurOverhead;
    public static boolean leanImageCache;
    public static boolean fastDownloadBoost;

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return;
        }
        synchronized (PersonalTweaks.class) {
            if (loaded) {
                return;
            }
            try {
                ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) {
                    isLowRamHardware = am.isLowRamDevice();
                    memoryClassMb = am.getMemoryClass();
                }
            } catch (Throwable ignore) {
            }

            boolean lowRamDefault = isLowRamHardware || (memoryClassMb > 0 && memoryClassMb <= 128);
            prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            forceLowRamClass = prefs.getBoolean(KEY_FORCE_LOW_RAM_CLASS, lowRamDefault);
            reduceBlurOverhead = prefs.getBoolean(KEY_REDUCE_BLUR_OVERHEAD, lowRamDefault);
            leanImageCache = prefs.getBoolean(KEY_LEAN_IMAGE_CACHE, lowRamDefault);
            fastDownloadBoost = prefs.getBoolean(KEY_FAST_DOWNLOAD_BOOST, true);
            loaded = true;
        }
    }

    public static boolean isLowRamHardware() {
        ensureLoaded();
        return isLowRamHardware;
    }

    public static int getMemoryClassMb() {
        ensureLoaded();
        return memoryClassMb;
    }

    public static boolean isForceLowRamClass() {
        ensureLoaded();
        return forceLowRamClass;
    }

    public static void setForceLowRamClass(boolean value) {
        ensureLoaded();
        forceLowRamClass = value;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FORCE_LOW_RAM_CLASS, value).apply();
        }
        SharedConfig.devicePerformanceClass = -1;
    }

    public static boolean isReduceBlurOverhead() {
        ensureLoaded();
        return reduceBlurOverhead;
    }

    public static void setReduceBlurOverhead(boolean value) {
        ensureLoaded();
        reduceBlurOverhead = value;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_REDUCE_BLUR_OVERHEAD, value).apply();
        }
    }

    public static boolean isLeanImageCache() {
        ensureLoaded();
        return leanImageCache;
    }

    public static void setLeanImageCache(boolean value) {
        ensureLoaded();
        leanImageCache = value;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_LEAN_IMAGE_CACHE, value).apply();
        }
    }

    public static boolean isFastDownloadBoost() {
        ensureLoaded();
        return fastDownloadBoost;
    }

    public static void setFastDownloadBoost(boolean value) {
        ensureLoaded();
        fastDownloadBoost = value;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_FAST_DOWNLOAD_BOOST, value).apply();
        }
    }

    /**
     * One-tap preset tuned for budget/low-RAM chipsets (e.g., UMS9230E / 3-4 GB RAM).
     * Disables heavy GPU glass/blur effects and background autoplay loops, then trims RAM cache.
     */
    public static void applyUltraSmoothPreset() {
        setForceLowRamClass(true);
        setReduceBlurOverhead(true);
        setLeanImageCache(true);
        setFastDownloadBoost(true);
        LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, false);
        LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_CHAT_THANOS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_AUTOPLAY_VIDEOS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_AUTOPLAY_GIFS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_ANIMATED_STICKERS_CHAT, false);
        freeMemoryNow();
    }

    public static long freeMemoryNow() {
        Runtime rt = Runtime.getRuntime();
        long before = rt.totalMemory() - rt.freeMemory();
        try {
            ImageLoader.getInstance().clearMemory();
        } catch (Throwable ignore) {
        }
        System.gc();
        long after = rt.totalMemory() - rt.freeMemory();
        return Math.max(0L, before - after);
    }

    public static int getUsedHeapMb() {
        Runtime rt = Runtime.getRuntime();
        return (int) ((rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
    }

    public static int getMaxHeapMb() {
        return (int) (Runtime.getRuntime().maxMemory() / (1024L * 1024L));
    }
}
