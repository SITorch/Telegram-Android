package org.telegram.messenger;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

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

    // v4.0 additions
    private static final String KEY_CLEAN_SETTINGS_MODE = "clean_settings_mode";
    private static final String KEY_AMOLED_DARK_MODE = "amoled_dark_mode";
    private static final String KEY_HIDE_CHAT_DIVIDERS = "hide_chat_dividers";
    private static final String KEY_ACCENT_PRESET = "accent_preset";
    private static final String KEY_BROWSER_SEARCH_ENGINE = "browser_search_engine";
    private static final String KEY_MUTE_NON_CONTACTS = "mute_non_contacts";
    private static final String KEY_SPAM_KEYWORDS = "spam_keywords";
    private static final String KEY_CHAT_NOTES_JSON = "chat_notes_json";
    private static final String KEY_HIDE_COMPOSE_FAB = "hide_compose_fab";

    // v4.1 additions
    private static final String KEY_BROWSER_DARK_PAGES = "browser_dark_pages";
    private static final String KEY_QUICK_BOOKMARKS_JSON = "quick_bookmarks_json";
    private static final String KEY_AI_PROVIDER = "ai_provider";
    private static final String KEY_AI_API_KEY = "ai_api_key";
    private static final String KEY_AI_MODEL = "ai_model";
    private static final String KEY_APP_ICON_INDEX = "app_icon_index";

    public static final int AI_PROVIDER_GEMINI = 0;
    public static final int AI_PROVIDER_GROQ = 1;
    public static final int AI_PROVIDER_OPENAI = 2;
    public static final int AI_PROVIDER_OPENROUTER = 3;

    public static class QuickBookmark {
        public String title;
        public String url;

        public QuickBookmark(String title, String url) {
            this.title = title;
            this.url = url;
        }
    }

    public static final int GLASS_STYLE_CLASSIC = 0;
    public static final int GLASS_STYLE_FROSTED = 1;
    public static final int GLASS_STYLE_ULTRA_LIQUID = 2;
    public static final int GLASS_STYLE_FLAT = 3;

    public static final int HEADER_STYLE_LOGO = 0;
    public static final int HEADER_STYLE_TELEGRAM_PLUS = 1;
    public static final int HEADER_STYLE_MINIMAL_PRO = 2;

    public static final int TAB_MODE_CONTACTS = 0;
    public static final int TAB_MODE_NEWS = 1;
    public static final int TAB_MODE_BROWSER = 2;

    public static final int ACCENT_DEFAULT = 0;
    public static final int ACCENT_CYBER_CYAN = 1;
    public static final int ACCENT_EMERALD = 2;
    public static final int ACCENT_ROYAL_VIOLET = 3;
    public static final int ACCENT_SUNSET_AMBER = 4;
    public static final int ACCENT_ROSE = 5;
    public static final int ACCENT_MONET = 6;

    public static final int SEARCH_DUCKDUCKGO = 0;
    public static final int SEARCH_GOOGLE = 1;
    public static final int SEARCH_BRAVE = 2;
    public static final int SEARCH_STARTPAGE = 3;

    public static class ChatNote {
        public String id;
        public String title;
        public String note;
        public long updatedAt;

        public ChatNote(String id, String title, String note, long updatedAt) {
            this.id = id;
            this.title = title;
            this.note = note;
            this.updatedAt = updatedAt;
        }
    }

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

    // v4.0 fields
    public static boolean cleanSettingsMode;
    public static boolean amoledDarkMode;
    public static boolean hideChatDividers;
    public static int accentPreset;
    public static int browserSearchEngine;
    public static boolean muteNonContacts;
    public static boolean hideComposeFab;
    public static String spamKeywords = "";
    private static String[] cachedSpamTokens = new String[0];

    public static boolean browserDarkPages;
    public static int aiProvider;
    public static String aiApiKey = "";
    public static String aiModel = "";
    public static int appIconIndex;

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

            glassStyle = prefs.getInt(KEY_GLASS_STYLE, GLASS_STYLE_CLASSIC);
            unlockLiquidGlass = prefs.getBoolean(KEY_UNLOCK_LIQUID_GLASS, false);
            showNumericId = prefs.getBoolean(KEY_SHOW_NUMERIC_ID, true);
            headerTitleStyle = prefs.getInt(KEY_HEADER_TITLE_STYLE, HEADER_STYLE_TELEGRAM_PLUS);

            useSystemFont = prefs.getBoolean(KEY_USE_SYSTEM_FONT, false);
            disableProximitySensor = prefs.getBoolean(KEY_DISABLE_PROXIMITY_SENSOR, false);
            keepScreenOnInChats = prefs.getBoolean(KEY_KEEP_SCREEN_ON_IN_CHATS, false);
            confirmBeforeSticker = prefs.getBoolean(KEY_CONFIRM_BEFORE_STICKER, false);
            secondTabMode = prefs.getInt(KEY_SECOND_TAB_MODE, TAB_MODE_CONTACTS);

            cleanSettingsMode = prefs.getBoolean(KEY_CLEAN_SETTINGS_MODE, true);
            amoledDarkMode = prefs.getBoolean(KEY_AMOLED_DARK_MODE, false);
            hideChatDividers = prefs.getBoolean(KEY_HIDE_CHAT_DIVIDERS, true);
            accentPreset = prefs.getInt(KEY_ACCENT_PRESET, ACCENT_DEFAULT);
            browserSearchEngine = prefs.getInt(KEY_BROWSER_SEARCH_ENGINE, SEARCH_DUCKDUCKGO);
            muteNonContacts = prefs.getBoolean(KEY_MUTE_NON_CONTACTS, false);
            hideComposeFab = prefs.getBoolean(KEY_HIDE_COMPOSE_FAB, false);
            spamKeywords = prefs.getString(KEY_SPAM_KEYWORDS, "");
            browserDarkPages = prefs.getBoolean(KEY_BROWSER_DARK_PAGES, false);
            aiProvider = prefs.getInt(KEY_AI_PROVIDER, AI_PROVIDER_GEMINI);
            aiApiKey = prefs.getString(KEY_AI_API_KEY, "");
            aiModel = prefs.getString(KEY_AI_MODEL, "");
            appIconIndex = prefs.getInt(KEY_APP_ICON_INDEX, 0);
            rebuildSpamTokens();
            loaded = true;
        }
    }

    private static void putBool(String key, boolean value) {
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
    }

    private static void putInt(String key, int value) {
        if (prefs != null) {
            prefs.edit().putInt(key, value).apply();
        }
    }

    private static void rebuildSpamTokens() {
        if (TextUtils.isEmpty(spamKeywords)) {
            cachedSpamTokens = new String[0];
            return;
        }
        String[] parts = spamKeywords.split(",");
        ArrayList<String> list = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) {
                list.add(trimmed);
            }
        }
        cachedSpamTokens = list.toArray(new String[0]);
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
        glassStyle = Math.max(0, Math.min(3, style));
        putInt(KEY_GLASS_STYLE, glassStyle);
        if (glassStyle == GLASS_STYLE_FROSTED || glassStyle == GLASS_STYLE_ULTRA_LIQUID) {
            setUnlockLiquidGlass(true);
            setReduceBlurOverhead(false);
            LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, true);
            LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, true);
        } else if (glassStyle == GLASS_STYLE_FLAT) {
            setReduceBlurOverhead(true);
            LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, false);
            LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, false);
        }
    }

    public static String getGlassStyleName() {
        switch (getGlassStyle()) {
            case GLASS_STYLE_FROSTED:
                return "Frosted";
            case GLASS_STYLE_ULTRA_LIQUID:
                return "Ultra Liquid";
            case GLASS_STYLE_FLAT:
                return "Flat / Minimal";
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
            case GLASS_STYLE_FLAT:
                return 1.0f;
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
            case GLASS_STYLE_FLAT:
                return 0x00000000;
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
            case GLASS_STYLE_FLAT:
                return isDark ? 0x14FFFFFF : 0x12000000;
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
        putInt(KEY_HEADER_TITLE_STYLE, headerTitleStyle);
    }

    public static String getHeaderTitleStyleName() {
        switch (getHeaderTitleStyle()) {
            case HEADER_STYLE_TELEGRAM_PLUS:
                return "Telegram+";
            case HEADER_STYLE_MINIMAL_PRO:
                return "TG · Pro";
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
        putInt(KEY_SECOND_TAB_MODE, secondTabMode);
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

    // ===== v4.0 getters & setters =====

    public static boolean isCleanSettingsMode() {
        ensureLoaded();
        return cleanSettingsMode;
    }

    public static void setCleanSettingsMode(boolean value) {
        ensureLoaded();
        cleanSettingsMode = value;
        putBool(KEY_CLEAN_SETTINGS_MODE, value);
    }

    public static boolean isAmoledDarkMode() {
        ensureLoaded();
        return amoledDarkMode;
    }

    public static void setAmoledDarkMode(boolean value) {
        ensureLoaded();
        amoledDarkMode = value;
        putBool(KEY_AMOLED_DARK_MODE, value);
    }

    public static boolean isHideChatDividers() {
        ensureLoaded();
        return hideChatDividers;
    }

    public static void setHideChatDividers(boolean value) {
        ensureLoaded();
        hideChatDividers = value;
        putBool(KEY_HIDE_CHAT_DIVIDERS, value);
    }

    public static int getAccentPreset() {
        ensureLoaded();
        return accentPreset;
    }

    public static void setAccentPreset(int preset) {
        ensureLoaded();
        accentPreset = Math.max(0, Math.min(6, preset));
        putInt(KEY_ACCENT_PRESET, accentPreset);
    }

    public static String getAccentPresetName() {
        switch (getAccentPreset()) {
            case ACCENT_CYBER_CYAN:
                return "Cyber Cyan";
            case ACCENT_EMERALD:
                return "Emerald";
            case ACCENT_ROYAL_VIOLET:
                return "Royal Violet";
            case ACCENT_SUNSET_AMBER:
                return "Sunset Amber";
            case ACCENT_ROSE:
                return "Rose";
            case ACCENT_MONET:
                return "Monet (Material You)";
            default:
                return "Default";
        }
    }

    public static int getAccentColor() {
        switch (getAccentPreset()) {
            case ACCENT_CYBER_CYAN:
                return 0xFF00B8D4;
            case ACCENT_EMERALD:
                return 0xFF10B981;
            case ACCENT_ROYAL_VIOLET:
                return 0xFF7C3AED;
            case ACCENT_SUNSET_AMBER:
                return 0xFFF59E0B;
            case ACCENT_ROSE:
                return 0xFFF43F5E;
            case ACCENT_MONET:
                if (android.os.Build.VERSION.SDK_INT >= 31 && ApplicationLoader.applicationContext != null) {
                    try {
                        return ApplicationLoader.applicationContext.getColor(android.R.color.system_accent1_500);
                    } catch (Throwable ignore) {
                    }
                }
                return 0xFF00B8D4;
            default:
                return 0;
        }
    }

    public static boolean isHideComposeFab() {
        ensureLoaded();
        return hideComposeFab;
    }

    public static void setHideComposeFab(boolean value) {
        ensureLoaded();
        hideComposeFab = value;
        putBool(KEY_HIDE_COMPOSE_FAB, value);
    }

    public static int getBrowserSearchEngine() {
        ensureLoaded();
        return browserSearchEngine;
    }

    public static void setBrowserSearchEngine(int engine) {
        ensureLoaded();
        browserSearchEngine = Math.max(0, Math.min(3, engine));
        putInt(KEY_BROWSER_SEARCH_ENGINE, browserSearchEngine);
    }

    public static String getBrowserSearchEngineName() {
        switch (getBrowserSearchEngine()) {
            case SEARCH_GOOGLE:
                return "Google";
            case SEARCH_BRAVE:
                return "Brave";
            case SEARCH_STARTPAGE:
                return "Startpage";
            default:
                return "DuckDuckGo";
        }
    }

    public static String getBrowserHomeUrl() {
        switch (getBrowserSearchEngine()) {
            case SEARCH_GOOGLE:
                return "https://www.google.com";
            case SEARCH_BRAVE:
                return "https://search.brave.com";
            case SEARCH_STARTPAGE:
                return "https://www.startpage.com";
            default:
                return "https://duckduckgo.com";
        }
    }

    public static String getBrowserSearchUrl(String encodedQuery) {
        switch (getBrowserSearchEngine()) {
            case SEARCH_GOOGLE:
                return "https://www.google.com/search?q=" + encodedQuery;
            case SEARCH_BRAVE:
                return "https://search.brave.com/search?q=" + encodedQuery;
            case SEARCH_STARTPAGE:
                return "https://www.startpage.com/sp/search?query=" + encodedQuery;
            default:
                return "https://duckduckgo.com/?q=" + encodedQuery;
        }
    }

    public static boolean isMuteNonContacts() {
        ensureLoaded();
        return muteNonContacts;
    }

    public static void setMuteNonContacts(boolean value) {
        ensureLoaded();
        muteNonContacts = value;
        putBool(KEY_MUTE_NON_CONTACTS, value);
    }

    public static String getSpamKeywords() {
        ensureLoaded();
        return spamKeywords == null ? "" : spamKeywords;
    }

    public static void setSpamKeywords(String keywords) {
        ensureLoaded();
        spamKeywords = keywords == null ? "" : keywords.trim();
        if (prefs != null) {
            prefs.edit().putString(KEY_SPAM_KEYWORDS, spamKeywords).apply();
        }
        rebuildSpamTokens();
    }

    public static boolean isMessageSpam(CharSequence text) {
        ensureLoaded();
        if (cachedSpamTokens.length == 0 || TextUtils.isEmpty(text)) {
            return false;
        }
        String lower = text.toString().toLowerCase(Locale.ROOT);
        for (String token : cachedSpamTokens) {
            if (lower.contains(token)) {
                return true;
            }
        }
        return false;
    }

    // ===== Local Private Chat Notes (Telefuel-inspired, 100% local) =====

    public static ArrayList<ChatNote> getChatNotes() {
        ensureLoaded();
        ArrayList<ChatNote> list = new ArrayList<>();
        if (prefs == null) {
            return list;
        }
        String raw = prefs.getString(KEY_CHAT_NOTES_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) {
                    list.add(new ChatNote(
                            o.optString("id", ""),
                            o.optString("title", "Note"),
                            o.optString("note", ""),
                            o.optLong("updatedAt", 0L)
                    ));
                }
            }
        } catch (Throwable ignore) {
        }
        return list;
    }

    public static void saveChatNote(String id, String title, String note) {
        ensureLoaded();
        if (prefs == null) {
            return;
        }
        ArrayList<ChatNote> list = getChatNotes();
        String finalId = TextUtils.isEmpty(id) ? String.valueOf(System.currentTimeMillis()) : id.trim();
        String finalTitle = TextUtils.isEmpty(title) ? ("Chat " + finalId) : title.trim();
        String finalNote = note == null ? "" : note.trim();
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (finalId.equals(list.get(i).id)) {
                list.get(i).title = finalTitle;
                list.get(i).note = finalNote;
                list.get(i).updatedAt = System.currentTimeMillis();
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(0, new ChatNote(finalId, finalTitle, finalNote, System.currentTimeMillis()));
        }
        persistChatNotes(list);
    }

    public static void deleteChatNote(String id) {
        ensureLoaded();
        if (prefs == null || id == null) {
            return;
        }
        ArrayList<ChatNote> list = getChatNotes();
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
            }
        }
        persistChatNotes(list);
    }

    private static void persistChatNotes(ArrayList<ChatNote> list) {
        try {
            JSONArray arr = new JSONArray();
            for (ChatNote n : list) {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.title);
                o.put("note", n.note);
                o.put("updatedAt", n.updatedAt);
                arr.put(o);
            }
            prefs.edit().putString(KEY_CHAT_NOTES_JSON, arr.toString()).apply();
        } catch (Throwable ignore) {
        }
    }

    // ===== JSON Export / Import Backup =====

    public static String exportToJson() {
        ensureLoaded();
        try {
            JSONObject root = new JSONObject();
            root.put("version", 4);
            root.put(KEY_FORCE_LOW_RAM_CLASS, forceLowRamClass);
            root.put(KEY_REDUCE_BLUR_OVERHEAD, reduceBlurOverhead);
            root.put(KEY_LEAN_IMAGE_CACHE, leanImageCache);
            root.put(KEY_FAST_DOWNLOAD_BOOST, fastDownloadBoost);
            root.put(KEY_HIDE_PHONE_NUMBER, hidePhoneNumber);
            root.put(KEY_CONFIRM_BEFORE_CALL, confirmBeforeCall);
            root.put(KEY_DISABLE_DOUBLE_TAP_REACTION, disableDoubleTapReaction);
            root.put(KEY_SHOW_TIME_WITH_SECONDS, showTimeWithSeconds);
            root.put(KEY_HIDE_STORIES, hideStories);
            root.put(KEY_GLASS_STYLE, glassStyle);
            root.put(KEY_UNLOCK_LIQUID_GLASS, unlockLiquidGlass);
            root.put(KEY_SHOW_NUMERIC_ID, showNumericId);
            root.put(KEY_HEADER_TITLE_STYLE, headerTitleStyle);
            root.put(KEY_USE_SYSTEM_FONT, useSystemFont);
            root.put(KEY_DISABLE_PROXIMITY_SENSOR, disableProximitySensor);
            root.put(KEY_KEEP_SCREEN_ON_IN_CHATS, keepScreenOnInChats);
            root.put(KEY_CONFIRM_BEFORE_STICKER, confirmBeforeSticker);
            root.put(KEY_SECOND_TAB_MODE, secondTabMode);
            root.put(KEY_CLEAN_SETTINGS_MODE, cleanSettingsMode);
            root.put(KEY_AMOLED_DARK_MODE, amoledDarkMode);
            root.put(KEY_HIDE_CHAT_DIVIDERS, hideChatDividers);
            root.put(KEY_ACCENT_PRESET, accentPreset);
            root.put(KEY_BROWSER_SEARCH_ENGINE, browserSearchEngine);
            root.put(KEY_MUTE_NON_CONTACTS, muteNonContacts);
            root.put(KEY_HIDE_COMPOSE_FAB, hideComposeFab);
            root.put(KEY_SPAM_KEYWORDS, spamKeywords);
            if (prefs != null) {
                root.put(KEY_CHAT_NOTES_JSON, prefs.getString(KEY_CHAT_NOTES_JSON, "[]"));
            }
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importFromJson(String json) {
        ensureLoaded();
        if (TextUtils.isEmpty(json) || prefs == null) {
            return false;
        }
        try {
            JSONObject root = new JSONObject(json);
            if (root.has(KEY_FORCE_LOW_RAM_CLASS)) setForceLowRamClass(root.getBoolean(KEY_FORCE_LOW_RAM_CLASS));
            if (root.has(KEY_REDUCE_BLUR_OVERHEAD)) setReduceBlurOverhead(root.getBoolean(KEY_REDUCE_BLUR_OVERHEAD));
            if (root.has(KEY_LEAN_IMAGE_CACHE)) setLeanImageCache(root.getBoolean(KEY_LEAN_IMAGE_CACHE));
            if (root.has(KEY_FAST_DOWNLOAD_BOOST)) setFastDownloadBoost(root.getBoolean(KEY_FAST_DOWNLOAD_BOOST));
            if (root.has(KEY_HIDE_PHONE_NUMBER)) setHidePhoneNumber(root.getBoolean(KEY_HIDE_PHONE_NUMBER));
            if (root.has(KEY_CONFIRM_BEFORE_CALL)) setConfirmBeforeCall(root.getBoolean(KEY_CONFIRM_BEFORE_CALL));
            if (root.has(KEY_DISABLE_DOUBLE_TAP_REACTION)) setDisableDoubleTapReaction(root.getBoolean(KEY_DISABLE_DOUBLE_TAP_REACTION));
            if (root.has(KEY_SHOW_TIME_WITH_SECONDS)) setShowTimeWithSeconds(root.getBoolean(KEY_SHOW_TIME_WITH_SECONDS));
            if (root.has(KEY_HIDE_STORIES)) setHideStories(root.getBoolean(KEY_HIDE_STORIES));
            if (root.has(KEY_GLASS_STYLE)) setGlassStyle(root.getInt(KEY_GLASS_STYLE));
            if (root.has(KEY_UNLOCK_LIQUID_GLASS)) setUnlockLiquidGlass(root.getBoolean(KEY_UNLOCK_LIQUID_GLASS));
            if (root.has(KEY_SHOW_NUMERIC_ID)) setShowNumericId(root.getBoolean(KEY_SHOW_NUMERIC_ID));
            if (root.has(KEY_HEADER_TITLE_STYLE)) setHeaderTitleStyle(root.getInt(KEY_HEADER_TITLE_STYLE));
            if (root.has(KEY_USE_SYSTEM_FONT)) setUseSystemFont(root.getBoolean(KEY_USE_SYSTEM_FONT));
            if (root.has(KEY_DISABLE_PROXIMITY_SENSOR)) setDisableProximitySensor(root.getBoolean(KEY_DISABLE_PROXIMITY_SENSOR));
            if (root.has(KEY_KEEP_SCREEN_ON_IN_CHATS)) setKeepScreenOnInChats(root.getBoolean(KEY_KEEP_SCREEN_ON_IN_CHATS));
            if (root.has(KEY_CONFIRM_BEFORE_STICKER)) setConfirmBeforeSticker(root.getBoolean(KEY_CONFIRM_BEFORE_STICKER));
            if (root.has(KEY_SECOND_TAB_MODE)) setSecondTabMode(root.getInt(KEY_SECOND_TAB_MODE));
            if (root.has(KEY_CLEAN_SETTINGS_MODE)) setCleanSettingsMode(root.getBoolean(KEY_CLEAN_SETTINGS_MODE));
            if (root.has(KEY_AMOLED_DARK_MODE)) setAmoledDarkMode(root.getBoolean(KEY_AMOLED_DARK_MODE));
            if (root.has(KEY_HIDE_CHAT_DIVIDERS)) setHideChatDividers(root.getBoolean(KEY_HIDE_CHAT_DIVIDERS));
            if (root.has(KEY_ACCENT_PRESET)) setAccentPreset(root.getInt(KEY_ACCENT_PRESET));
            if (root.has(KEY_BROWSER_SEARCH_ENGINE)) setBrowserSearchEngine(root.getInt(KEY_BROWSER_SEARCH_ENGINE));
            if (root.has(KEY_MUTE_NON_CONTACTS)) setMuteNonContacts(root.getBoolean(KEY_MUTE_NON_CONTACTS));
            if (root.has(KEY_HIDE_COMPOSE_FAB)) setHideComposeFab(root.getBoolean(KEY_HIDE_COMPOSE_FAB));
            if (root.has(KEY_SPAM_KEYWORDS)) setSpamKeywords(root.getString(KEY_SPAM_KEYWORDS));
            if (root.has(KEY_CHAT_NOTES_JSON)) {
                prefs.edit().putString(KEY_CHAT_NOTES_JSON, root.getString(KEY_CHAT_NOTES_JSON)).apply();
            }
            return true;
        } catch (Throwable e) {
            return false;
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
        if (cleanSettingsMode) count++;
        if (amoledDarkMode) count++;
        if (hideChatDividers) count++;
        if (accentPreset != ACCENT_DEFAULT) count++;
        if (browserSearchEngine != SEARCH_DUCKDUCKGO) count++;
        if (muteNonContacts) count++;
        if (hideComposeFab) count++;
        if (cachedSpamTokens.length > 0) count++;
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
        setCleanSettingsMode(false);
        setAmoledDarkMode(false);
        setHideChatDividers(false);
        setAccentPreset(ACCENT_DEFAULT);
        setBrowserSearchEngine(SEARCH_DUCKDUCKGO);
        setMuteNonContacts(false);
        setHideComposeFab(false);
        setSpamKeywords("");
    }

    public static void applyUltraSmoothPreset() {
        setForceLowRamClass(true);
        setReduceBlurOverhead(true);
        setLeanImageCache(true);
        setFastDownloadBoost(true);
        setGlassStyle(GLASS_STYLE_FLAT);
        LiteMode.toggleFlag(LiteMode.FLAG_CHAT_BLUR, false);
        LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_CHAT_THANOS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_AUTOPLAY_VIDEOS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_AUTOPLAY_GIFS, false);
        LiteMode.toggleFlag(LiteMode.FLAG_ANIMATED_STICKERS_CHAT, false);
        freeMemoryNow();
    }

    /**
     * Telefuel-inspired Focus Mode: strips distractions in one tap without touching account data.
     */
    public static void applyFocusMode() {
        setHideStories(true);
        setHideComposeFab(true);
        setHideChatDividers(true);
        setCleanSettingsMode(true);
        setMuteNonContacts(true);
        setDisableDoubleTapReaction(true);
        setConfirmBeforeCall(true);
        setConfirmBeforeSticker(true);
        setGlassStyle(GLASS_STYLE_FLAT);
    }

    // ===== Browser Dark Pages & Quick Bookmarks =====

    public static boolean isBrowserDarkPages() {
        ensureLoaded();
        return browserDarkPages;
    }

    public static void setBrowserDarkPages(boolean value) {
        ensureLoaded();
        browserDarkPages = value;
        putBool(KEY_BROWSER_DARK_PAGES, value);
    }

    public static ArrayList<QuickBookmark> getQuickBookmarks() {
        ensureLoaded();
        ArrayList<QuickBookmark> list = new ArrayList<>();
        if (prefs == null) return list;
        String raw = prefs.getString(KEY_QUICK_BOOKMARKS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) {
                    String u = o.optString("url", "");
                    if (!TextUtils.isEmpty(u)) {
                        list.add(new QuickBookmark(o.optString("title", u), u));
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        return list;
    }

    public static boolean isQuickBookmarked(String url) {
        if (TextUtils.isEmpty(url)) return false;
        for (QuickBookmark b : getQuickBookmarks()) {
            if (url.equalsIgnoreCase(b.url)) return true;
        }
        return false;
    }

    public static boolean toggleQuickBookmark(String title, String url) {
        ensureLoaded();
        if (prefs == null || TextUtils.isEmpty(url)) return false;
        ArrayList<QuickBookmark> list = getQuickBookmarks();
        for (int i = 0; i < list.size(); i++) {
            if (url.equalsIgnoreCase(list.get(i).url)) {
                list.remove(i);
                persistQuickBookmarks(list);
                return false;
            }
        }
        String cleanTitle = TextUtils.isEmpty(title) ? url : title.trim();
        if (cleanTitle.length() > 28) cleanTitle = cleanTitle.substring(0, 28) + "…";
        list.add(0, new QuickBookmark(cleanTitle, url.trim()));
        persistQuickBookmarks(list);
        return true;
    }

    private static void persistQuickBookmarks(ArrayList<QuickBookmark> list) {
        try {
            JSONArray arr = new JSONArray();
            for (QuickBookmark b : list) {
                JSONObject o = new JSONObject();
                o.put("title", b.title);
                o.put("url", b.url);
                arr.put(o);
            }
            prefs.edit().putString(KEY_QUICK_BOOKMARKS_JSON, arr.toString()).apply();
        } catch (Throwable ignore) {
        }
    }

    // ===== BYOK AI Assistant Config (API key is never exported to JSON) =====

    public static int getAiProvider() {
        ensureLoaded();
        return aiProvider;
    }

    public static void setAiProvider(int provider) {
        ensureLoaded();
        aiProvider = Math.max(0, Math.min(3, provider));
        putInt(KEY_AI_PROVIDER, aiProvider);
    }

    public static String getAiProviderName() {
        switch (getAiProvider()) {
            case AI_PROVIDER_GROQ:
                return "Groq";
            case AI_PROVIDER_OPENAI:
                return "OpenAI";
            case AI_PROVIDER_OPENROUTER:
                return "OpenRouter";
            default:
                return "Gemini";
        }
    }

    public static String getAiEndpoint() {
        switch (getAiProvider()) {
            case AI_PROVIDER_GROQ:
                return "https://api.groq.com/openai/v1/chat/completions";
            case AI_PROVIDER_OPENAI:
                return "https://api.openai.com/v1/chat/completions";
            case AI_PROVIDER_OPENROUTER:
                return "https://openrouter.ai/api/v1/chat/completions";
            default:
                return "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";
        }
    }

    public static String getAiDefaultModel() {
        switch (getAiProvider()) {
            case AI_PROVIDER_GROQ:
                return "llama-3.3-70b-versatile";
            case AI_PROVIDER_OPENAI:
                return "gpt-4o-mini";
            case AI_PROVIDER_OPENROUTER:
                return "meta-llama/llama-3.3-70b-instruct:free";
            default:
                return "gemini-2.5-flash";
        }
    }

    public static String getAiEffectiveModel() {
        ensureLoaded();
        return TextUtils.isEmpty(aiModel) ? getAiDefaultModel() : aiModel.trim();
    }

    public static void setAiModel(String model) {
        ensureLoaded();
        aiModel = model == null ? "" : model.trim();
        if (prefs != null) prefs.edit().putString(KEY_AI_MODEL, aiModel).apply();
    }

    public static String getAiApiKey() {
        ensureLoaded();
        return aiApiKey == null ? "" : aiApiKey.trim();
    }

    public static void setAiApiKey(String key) {
        ensureLoaded();
        aiApiKey = key == null ? "" : key.trim();
        if (prefs != null) prefs.edit().putString(KEY_AI_API_KEY, aiApiKey).apply();
    }

    // ===== App Launcher Icon Index =====

    public static int getAppIconIndex() {
        ensureLoaded();
        return appIconIndex;
    }

    public static void setAppIconIndex(int idx) {
        ensureLoaded();
        appIconIndex = Math.max(0, Math.min(4, idx));
        putInt(KEY_APP_ICON_INDEX, appIconIndex);
    }

    public static String getAppIconName() {
        switch (getAppIconIndex()) {
            case 1:
                return "Vintage";
            case 2:
                return "Aqua";
            case 3:
                return "Turbo";
            case 4:
                return "Nox";
            default:
                return "Default";
        }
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
