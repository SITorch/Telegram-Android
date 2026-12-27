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

    private static final String KEY_GLASS_STYLE = "glass_style";
    private static final String KEY_UNLOCK_LIQUID_GLASS = "unlock_liquid_glass";
    private static final String KEY_SHOW_NUMERIC_ID = "show_numeric_id";
    private static final String KEY_HEADER_TITLE_STYLE = "header_title_style";

    private static final String KEY_USE_SYSTEM_FONT = "use_system_font";
    private static final String KEY_DISABLE_PROXIMITY_SENSOR = "disable_proximity_sensor";
    private static final String KEY_KEEP_SCREEN_ON_IN_CHATS = "keep_screen_on_in_chats";
    private static final String KEY_CONFIRM_BEFORE_STICKER = "confirm_before_sticker";
    private static final String KEY_SECOND_TAB_MODE = "second_tab_mode";

    public static final int TAB_MODE_CONTACTS = 0;
    public static final int TAB_MODE_NEWS = 1;
    public static final int TAB_MODE_BROWSER = 2;

    public static final int GLASS_STYLE_CLASSIC = 0;
    public static final int GLASS_STYLE_FROSTED = 1;
    public static final int GLASS_STYLE_ULTRA_LIQUID = 2;

    public static final int HEADER_STYLE_LOGO = 0;
    public static final int HEADER_STYLE_TELEGRAM_PLUS = 1;
    public static final int HEADER_STYLE_MINIMAL_PRO = 2;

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

    public static int glassStyle;
    public static boolean unlockLiquidGlass;
    public static boolean showNumericId;
    public static int headerTitleStyle;

    public static boolean useSystemFont;
    public static boolean disableProximitySensor;
    public static boolean keepScreenOnInChats;
    public static boolean confirmBeforeSticker;
    public static int secondTabMode;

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

            glassStyle = prefs.getInt(KEY_GLASS_STYLE, GLASS_STYLE_FROSTED);
            unlockLiquidGlass = prefs.getBoolean(KEY_UNLOCK_LIQUID_GLASS, true);
            showNumericId = prefs.getBoolean(KEY_SHOW_NUMERIC_ID, true);
            headerTitleStyle = prefs.getInt(KEY_HEADER_TITLE_STYLE, HEADER_STYLE_TELEGRAM_PLUS);

            useSystemFont = prefs.getBoolean(KEY_USE_SYSTEM_FONT, false);
            disableProximitySensor = prefs.getBoolean(KEY_DISABLE_PROXIMITY_SENSOR, false);
            keepScreenOnInChats = prefs.getBoolean(KEY_KEEP_SCREEN_ON_IN_CHATS, false);
            confirmBeforeSticker = prefs.getBoolean(KEY_CONFIRM_BEFORE_STICKER, false);
            secondTabMode = prefs.getInt(KEY_SECOND_TAB_MODE, TAB_MODE_CONTACTS);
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

    public static int getGlassStyle() {
        ensureLoaded();
        return glassStyle;
    }

    public static void setGlassStyle(int style) {
        ensureLoaded();
        glassStyle = Math.max(0, Math.min(2, style));
        if (prefs != null) {
            prefs.edit().putInt(KEY_GLASS_STYLE, glassStyle).apply();
        }
        if (glassStyle == GLASS_STYLE_FROSTED || glassStyle == GLASS_STYLE_ULTRA_LIQUID) {
            setUnlockLiquidGlass(true);
            setReduceBlurOverhead(false);
            LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, true);
            LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, true);
        }
    }

    public static String getGlassStyleName() {
        switch (getGlassStyle()) {
            case GLASS_STYLE_FROSTED:
                return "Frosted";
            case GLASS_STYLE_ULTRA_LIQUID:
                return "Ultra Liquid";
            default:
                return "Classic";
        }
    }

    public static float getGlassAlpha(float defaultAlpha) {
        switch (getGlassStyle()) {
            case GLASS_STYLE_FROSTED:
                return Math.max(0.58f, defaultAlpha - 0.14f);
            case GLASS_STYLE_ULTRA_LIQUID:
                return Math.max(0.46f, defaultAlpha - 0.24f);
            default:
                return defaultAlpha;
        }
    }

    public static int getGlassStrokeTop(int lightDefault, int darkDefault, boolean isDark) {
        switch (getGlassStyle()) {
            case GLASS_STYLE_FROSTED:
                return isDark ? 0x22FFFFFF : 0x33FFFFFF;
            case GLASS_STYLE_ULTRA_LIQUID:
                return isDark ? 0x38FFFFFF : 0x55FFFFFF;
            default:
                return isDark ? darkDefault : lightDefault;
        }
    }

    public static int getGlassStrokeBottom(int lightDefault, int darkDefault, boolean isDark) {
        switch (getGlassStyle()) {
            case GLASS_STYLE_FROSTED:
                return isDark ? 0x18FFFFFF : 0x2A000000;
            case GLASS_STYLE_ULTRA_LIQUID:
                return isDark ? 0x28FFFFFF : 0x3A000000;
            default:
                return isDark ? darkDefault : lightDefault;
        }
    }

    public static boolean isUnlockLiquidGlass() {
        ensureLoaded();
        return unlockLiquidGlass;
    }

    public static void setUnlockLiquidGlass(boolean value) {
        ensureLoaded();
        unlockLiquidGlass = value;
        putBool(KEY_UNLOCK_LIQUID_GLASS, value);
    }

    public static boolean isShowNumericId() {
        ensureLoaded();
        return showNumericId;
    }

    public static void setShowNumericId(boolean value) {
        ensureLoaded();
        showNumericId = value;
        putBool(KEY_SHOW_NUMERIC_ID, value);
    }

    public static int getHeaderTitleStyle() {
        ensureLoaded();
        return headerTitleStyle;
    }

    public static void setHeaderTitleStyle(int style) {
        ensureLoaded();
        headerTitleStyle = Math.max(0, Math.min(2, style));
        if (prefs != null) {
            prefs.edit().putInt(KEY_HEADER_TITLE_STYLE, headerTitleStyle).apply();
        }
    }

    public static String getHeaderTitleStyleName() {
        switch (getHeaderTitleStyle()) {
            case HEADER_STYLE_TELEGRAM_PLUS:
                return "Telegram+";
            case HEADER_STYLE_MINIMAL_PRO:
                return "Minimal Pro";
            default:
                return "Default Logo";
        }
    }

    public static boolean isUseSystemFont() {
        ensureLoaded();
        return useSystemFont;
    }

    public static void setUseSystemFont(boolean value) {
        ensureLoaded();
        useSystemFont = value;
        putBool(KEY_USE_SYSTEM_FONT, value);
    }

    public static boolean isDisableProximitySensor() {
        ensureLoaded();
        return disableProximitySensor;
    }

    public static void setDisableProximitySensor(boolean value) {
        ensureLoaded();
        disableProximitySensor = value;
        putBool(KEY_DISABLE_PROXIMITY_SENSOR, value);
    }

    public static boolean isKeepScreenOnInChats() {
        ensureLoaded();
        return keepScreenOnInChats;
    }

    public static void setKeepScreenOnInChats(boolean value) {
        ensureLoaded();
        keepScreenOnInChats = value;
        putBool(KEY_KEEP_SCREEN_ON_IN_CHATS, value);
    }

    public static boolean isConfirmBeforeSticker() {
        ensureLoaded();
        return confirmBeforeSticker;
    }

    public static void setConfirmBeforeSticker(boolean value) {
        ensureLoaded();
        confirmBeforeSticker = value;
        putBool(KEY_CONFIRM_BEFORE_STICKER, value);
    }

    public static int getSecondTabMode() {
        ensureLoaded();
        return secondTabMode;
    }

    public static void setSecondTabMode(int mode) {
        ensureLoaded();
        secondTabMode = Math.max(0, Math.min(2, mode));
        if (prefs != null) {
            prefs.edit().putInt(KEY_SECOND_TAB_MODE, secondTabMode).apply();
        }
    }

    public static String getSecondTabModeName() {
        switch (getSecondTabMode()) {
            case TAB_MODE_NEWS:
                return "News";
            case TAB_MODE_BROWSER:
                return "Browser";
            default:
                return "Contacts";
        }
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
        if (unlockLiquidGlass) count++;
        if (showNumericId) count++;
        if (glassStyle != GLASS_STYLE_CLASSIC) count++;
        if (headerTitleStyle != HEADER_STYLE_LOGO) count++;
        if (useSystemFont) count++;
        if (disableProximitySensor) count++;
        if (keepScreenOnInChats) count++;
        if (confirmBeforeSticker) count++;
        if (secondTabMode != TAB_MODE_CONTACTS) count++;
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
        setGlassStyle(GLASS_STYLE_CLASSIC);
        setUnlockLiquidGlass(false);
        setShowNumericId(true);
        setHeaderTitleStyle(HEADER_STYLE_LOGO);
        setUseSystemFont(false);
        setDisableProximitySensor(false);
        setKeepScreenOnInChats(false);
        setConfirmBeforeSticker(false);
        setSecondTabMode(TAB_MODE_CONTACTS);
    }

    public static void applyUltraSmoothPreset() {
        setForceLowRamClass(true);
        setReduceBlurOverhead(true);
        setLeanImageCache(true);
        setFastDownloadBoost(true);
        glassStyle = GLASS_STYLE_CLASSIC;
        if (prefs != null) {
            prefs.edit().putInt(KEY_GLASS_STYLE, glassStyle).apply();
        }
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
