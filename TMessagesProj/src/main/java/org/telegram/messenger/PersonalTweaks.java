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

    private static final String KEY_HIDE_PHONE_NUMBER = "hide_phone_number";
    private static final String KEY_CONFIRM_BEFORE_CALL = "confirm_before_call";
    private static final String KEY_DISABLE_DOUBLE_TAP_REACTION = "disable_double_tap_reaction";
    private static final String KEY_SHOW_TIME_WITH_SECONDS = "show_time_with_seconds";
    private static final String KEY_HIDE_STORIES = "hide_stories";

    private static SharedPreferences prefs;

    private static boolean loaded;
    private static boolean isLowRamHardware;
    private static int memoryClassMb;

    public static boolean forceLowRamClass;
    public static boolean reduceBlurOverhead;
    public static boolean leanImageCache;
    public static boolean fastDownloadBoost;

    public static boolean hidePhoneNumber;
    public static boolean confirmBeforeCall;
    public static boolean disableDoubleTapReaction;
    public static boolean showTimeWithSeconds;
    public static boolean hideStories;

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

            hidePhoneNumber = prefs.getBoolean(KEY_HIDE_PHONE_NUMBER, false);
            confirmBeforeCall = prefs.getBoolean(KEY_CONFIRM_BEFORE_CALL, false);
            disableDoubleTapReaction = prefs.getBoolean(KEY_DISABLE_DOUBLE_TAP_REACTION, false);
            showTimeWithSeconds = prefs.getBoolean(KEY_SHOW_TIME_WITH_SECONDS, false);
            hideStories = prefs.getBoolean(KEY_HIDE_STORIES, false);
            loaded = true;
        }
    }

    private static void putBool(String key, boolean value) {
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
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
        putBool(KEY_FORCE_LOW_RAM_CLASS, value);
        SharedConfig.devicePerformanceClass = -1;
    }

    public static boolean isReduceBlurOverhead() {
        ensureLoaded();
        return reduceBlurOverhead;
    }

    public static void setReduceBlurOverhead(boolean value) {
        ensureLoaded();
        reduceBlurOverhead = value;
        putBool(KEY_REDUCE_BLUR_OVERHEAD, value);
    }

    public static boolean isLeanImageCache() {
        ensureLoaded();
        return leanImageCache;
    }

    public static void setLeanImageCache(boolean value) {
        ensureLoaded();
        leanImageCache = value;
        putBool(KEY_LEAN_IMAGE_CACHE, value);
    }

    public static boolean isFastDownloadBoost() {
        ensureLoaded();
        return fastDownloadBoost;
    }

    public static void setFastDownloadBoost(boolean value) {
        ensureLoaded();
        fastDownloadBoost = value;
        putBool(KEY_FAST_DOWNLOAD_BOOST, value);
    }

    public static boolean isHidePhoneNumber() {
        ensureLoaded();
        return hidePhoneNumber;
    }

    public static void setHidePhoneNumber(boolean value) {
        ensureLoaded();
        hidePhoneNumber = value;
        putBool(KEY_HIDE_PHONE_NUMBER, value);
    }

    public static boolean isConfirmBeforeCall() {
        ensureLoaded();
        return confirmBeforeCall;
    }

    public static void setConfirmBeforeCall(boolean value) {
        ensureLoaded();
        confirmBeforeCall = value;
        putBool(KEY_CONFIRM_BEFORE_CALL, value);
    }

    public static boolean isDisableDoubleTapReaction() {
        ensureLoaded();
        return disableDoubleTapReaction;
    }

    public static void setDisableDoubleTapReaction(boolean value) {
        ensureLoaded();
        disableDoubleTapReaction = value;
        putBool(KEY_DISABLE_DOUBLE_TAP_REACTION, value);
    }

    public static boolean isShowTimeWithSeconds() {
        ensureLoaded();
        return showTimeWithSeconds;
    }

    public static void setShowTimeWithSeconds(boolean value) {
        ensureLoaded();
        showTimeWithSeconds = value;
        putBool(KEY_SHOW_TIME_WITH_SECONDS, value);
    }

    public static boolean isHideStories() {
        ensureLoaded();
        return hideStories;
    }

    public static void setHideStories(boolean value) {
        ensureLoaded();
        hideStories = value;
        putBool(KEY_HIDE_STORIES, value);
    }

    public static int getActiveTweaksCount() {
        ensureLoaded();
        int count = 0;
        if (forceLowRamClass) count++;
        if (reduceBlurOverhead) count++;
        if (leanImageCache) count++;
        if (fastDownloadBoost) count++;
        if (hidePhoneNumber) count++;
        if (confirmBeforeCall) count++;
        if (disableDoubleTapReaction) count++;
        if (showTimeWithSeconds) count++;
        if (hideStories) count++;
        return count;
    }

    public static void resetAllToDefaults() {
        ensureLoaded();
        boolean lowRamDefault = isLowRamHardware || (memoryClassMb > 0 && memoryClassMb <= 128);
        setForceLowRamClass(lowRamDefault);
        setReduceBlurOverhead(lowRamDefault);
        setLeanImageCache(lowRamDefault);
        setFastDownloadBoost(true);
        setHidePhoneNumber(false);
        setConfirmBeforeCall(false);
        setDisableDoubleTapReaction(false);
        setShowTimeWithSeconds(false);
        setHideStories(false);
    }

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
