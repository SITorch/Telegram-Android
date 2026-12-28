package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.PersonalTweaks;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class PersonalTweaksActivity extends UniversalFragment {

    private static final int ID_ULTRA_SMOOTH_PRESET = 10;
    private static final int ID_FOCUS_MODE = 73;
    private static final int ID_FREE_RAM_NOW = 11;

    private static final int ID_AI_ASSISTANT = 74;
    private static final int ID_BROWSER_DARK_PAGES = 75;
    private static final int ID_APP_ICON = 76;

    private static final int ID_CLEAN_SETTINGS = 60;
    private static final int ID_HIDE_PHONE = 20;
    private static final int ID_SHOW_NUMERIC_ID = 36;
    private static final int ID_MUTE_NON_CONTACTS = 61;
    private static final int ID_SPAM_KEYWORDS = 62;
    private static final int ID_CONFIRM_CALL = 21;
    private static final int ID_CONFIRM_STICKER = 23;
    private static final int ID_DISABLE_DOUBLE_TAP = 22;

    private static final int ID_AMOLED_DARK = 63;
    private static final int ID_ACCENT_PRESET = 64;
    private static final int ID_GLASS_STYLE = 32;
    private static final int ID_UNLOCK_LIQUID_GLASS = 33;
    private static final int ID_HIDE_DIVIDERS = 65;
    private static final int ID_HIDE_COMPOSE_FAB = 72;
    private static final int ID_HEADER_STYLE = 34;
    private static final int ID_SECOND_TAB_MODE = 42;
    private static final int ID_BUBBLE_RADIUS = 35;

    private static final int ID_OPEN_BROWSER = 43;
    private static final int ID_SEARCH_ENGINE = 66;
    private static final int ID_CHAT_NOTES = 67;

    private static final int ID_SHOW_SECONDS = 30;
    private static final int ID_HIDE_STORIES = 31;
    private static final int ID_USE_SYSTEM_FONT = 37;
    private static final int ID_DISABLE_PROXIMITY = 38;
    private static final int ID_KEEP_SCREEN_ON = 39;
    private static final int ID_SUGGEST_STICKERS = 41;
    private static final int ID_COMPACT_CHAT_LIST = 17;
    private static final int ID_FONT_SIZE = 18;
    private static final int ID_OPEN_THEME = 6;
    private static final int ID_OPEN_LITE_MODE = 5;

    private static final int ID_FORCE_LOW_RAM = 1;
    private static final int ID_REDUCE_BLUR = 2;
    private static final int ID_LEAN_CACHE = 3;
    private static final int ID_LIQUID_GLASS = 12;
    private static final int ID_ANIMATED_STICKERS = 13;
    private static final int ID_AUTOPLAY_VIDEOS = 14;
    private static final int ID_AUTOPLAY_GIFS = 15;

    private static final int ID_FAST_DOWNLOAD = 4;
    private static final int ID_OPEN_PROXY = 16;
    private static final int ID_OPEN_DATA = 40;
    private static final int ID_OPEN_CACHE = 7;

    private static final int ID_EXPORT_JSON = 70;
    private static final int ID_IMPORT_JSON = 71;
    private static final int ID_RESET_ALL = 50;

    private static final int[] FONT_SIZES = {12, 14, 15, 16, 18, 20};
    private static final int[] BUBBLE_RADII = {8, 12, 17, 22};

    @Override
    protected CharSequence getTitle() {
        return "Personal Turbo & UI · v4";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("One-Tap Boost"));
        items.add(UItem.asButton(ID_ULTRA_SMOOTH_PRESET, R.drawable.msg_speed_superfast, "Apply Ultra-Smooth Preset"));
        items.add(UItem.asButton(ID_FOCUS_MODE, R.drawable.msg_speed_fast, "Apply Focus Mode (Minimal + Quiet)"));
        items.add(UItem.asButton(ID_FREE_RAM_NOW, R.drawable.msg_clearcache, "Free Memory Now",
                PersonalTweaks.getUsedHeapMb() + " / " + PersonalTweaks.getMaxHeapMb() + " MB"));
        items.add(UItem.asShadow("Active personal tweaks: " + PersonalTweaks.getActiveTweaksCount() +
                "  •  Switches to Flat/Minimal mode, disables blur & autoplay loops, and trims image caches."));

        items.add(UItem.asHeader("Workspace & Productivity"));
        items.add(UItem.asButton(ID_AI_ASSISTANT, R.drawable.msg_speed_superfast, "AI Assistant (BYOK)",
                PersonalTweaks.getAiProviderName()));
        items.add(UItem.asButton(ID_CHAT_NOTES, R.drawable.msg_info, "Private Chat Notes",
                PersonalTweaks.getChatNotes().size() + " saved"));
        items.add(UItem.asButton(ID_OPEN_BROWSER, R.drawable.msg_speed_fast, "Open Built-in Browser (Multi-Tab)"));
        items.add(UItem.asButton(ID_SEARCH_ENGINE, R.drawable.msg_list, "Browser Search Engine",
                PersonalTweaks.getBrowserSearchEngineName()));
        items.add(UItem.asCheck(ID_BROWSER_DARK_PAGES, "Browser Dark Web Pages")
                .setChecked(PersonalTweaks.isBrowserDarkPages()));
        items.add(UItem.asShadow("Bring-your-own-key AI (Gemini/Groq/OpenAI/OpenRouter), local private notes, and a multi-tab WebView browser."));

        items.add(UItem.asHeader("Privacy & Clean UI"));
        items.add(UItem.asCheck(ID_CLEAN_SETTINGS, "Clean Settings (Hide Upsell Rows)")
                .setChecked(PersonalTweaks.isCleanSettingsMode()));
        items.add(UItem.asCheck(ID_HIDE_PHONE, "Hide Phone Number (Settings & Profile)")
                .setChecked(PersonalTweaks.isHidePhoneNumber()));
        items.add(UItem.asCheck(ID_SHOW_NUMERIC_ID, "Show Numeric ID (Tap to Copy)")
                .setChecked(PersonalTweaks.isShowNumericId()));
        items.add(UItem.asCheck(ID_MUTE_NON_CONTACTS, "Auto-Mute Non-Contacts (Local)")
                .setChecked(PersonalTweaks.isMuteNonContacts()));
        String kw = PersonalTweaks.getSpamKeywords();
        items.add(UItem.asButton(ID_SPAM_KEYWORDS, R.drawable.msg_delete, "Spam Keyword Filter",
                TextUtils.isEmpty(kw) ? "None" : kw));
        items.add(UItem.asCheck(ID_CONFIRM_CALL, "Confirm Before Voice / Video Call")
                .setChecked(PersonalTweaks.isConfirmBeforeCall()));
        items.add(UItem.asCheck(ID_CONFIRM_STICKER, "Confirm Before Sending Stickers")
                .setChecked(PersonalTweaks.isConfirmBeforeSticker()));
        items.add(UItem.asCheck(ID_DISABLE_DOUBLE_TAP, "Disable Double-Tap Quick Reaction")
                .setChecked(PersonalTweaks.isDisableDoubleTapReaction()));
        items.add(UItem.asShadow("Hides promotional settings entries, auto-mutes strangers locally, prevents accidental calls/stickers, and protects screenshots."));

        items.add(UItem.asHeader("Theme, Glass & Layout (v4 Engine)"));
        items.add(UItem.asCheck(ID_AMOLED_DARK, "AMOLED Pure Black (Dark Theme)")
                .setChecked(PersonalTweaks.isAmoledDarkMode()));
        items.add(UItem.asButton(ID_ACCENT_PRESET, R.drawable.msg_theme, "Accent Color Preset",
                PersonalTweaks.getAccentPresetName()));
        items.add(UItem.asButton(ID_GLASS_STYLE, R.drawable.msg_theme, "Surface Style",
                PersonalTweaks.getGlassStyleName()));
        items.add(UItem.asCheck(ID_UNLOCK_LIQUID_GLASS, "Unlock Liquid Glass on Low-RAM (Android 13+)")
                .setChecked(PersonalTweaks.isUnlockLiquidGlass()));
        items.add(UItem.asCheck(ID_HIDE_DIVIDERS, "Hide Chat List Dividers (Minimal)")
                .setChecked(PersonalTweaks.isHideChatDividers()));
        items.add(UItem.asCheck(ID_HIDE_COMPOSE_FAB, "Hide Compose Pencil Button (Minimal)")
                .setChecked(PersonalTweaks.isHideComposeFab()));
        items.add(UItem.asButton(ID_HEADER_STYLE, R.drawable.msg_list, "Main Header Style",
                PersonalTweaks.getHeaderTitleStyleName()));
        items.add(UItem.asButton(ID_SECOND_TAB_MODE, R.drawable.msg_list, "Bottom Tab (Replace Contacts)",
                PersonalTweaks.getSecondTabModeName()));
        items.add(UItem.asButton(ID_BUBBLE_RADIUS, R.drawable.msg_theme, "Message Bubble Corners",
                SharedConfig.bubbleRadius + " dp"));
        items.add(UItem.asButton(ID_APP_ICON, R.drawable.msg_theme, "App Launcher Icon",
                PersonalTweaks.getAppIconName()));
        items.add(UItem.asShadow("Switch between Flat/Minimal, Classic, Frosted, and Ultra Liquid Glass. Reopen screens or restart app to apply theme/tab changes."));

        items.add(UItem.asHeader("Appearance & Chat Experience"));
        items.add(UItem.asCheck(ID_SHOW_SECONDS, "Show Exact Time With Seconds (HH:mm:ss)")
                .setChecked(PersonalTweaks.isShowTimeWithSeconds()));
        items.add(UItem.asCheck(ID_HIDE_STORIES, "Hide Stories Bar in Chat List")
                .setChecked(PersonalTweaks.isHideStories()));
        items.add(UItem.asCheck(ID_USE_SYSTEM_FONT, "Use System Font (Restart)")
                .setChecked(PersonalTweaks.isUseSystemFont()));
        items.add(UItem.asCheck(ID_DISABLE_PROXIMITY, "Disable Proximity Sensor (No Black Screen)")
                .setChecked(PersonalTweaks.isDisableProximitySensor()));
        items.add(UItem.asCheck(ID_KEEP_SCREEN_ON, "Keep Screen On Inside Chats")
                .setChecked(PersonalTweaks.isKeepScreenOnInChats()));
        String suggestName = SharedConfig.suggestStickers == 0 ? "All" : (SharedConfig.suggestStickers == 1 ? "Installed" : "Off");
        items.add(UItem.asButton(ID_SUGGEST_STICKERS, R.drawable.msg_list, "Sticker Suggestions", suggestName));
        items.add(UItem.asCheck(ID_COMPACT_CHAT_LIST, "Compact 2-Line Chat List")
                .setChecked(!SharedConfig.useThreeLinesLayout));
        items.add(UItem.asButton(ID_FONT_SIZE, R.drawable.msg_list, "Message Font Size",
                SharedConfig.fontSize + " sp"));
        items.add(UItem.asButton(ID_OPEN_THEME, R.drawable.msg_theme, "Themes & Appearance"));
        items.add(UItem.asButton(ID_OPEN_LITE_MODE, R.drawable.msg_settings, LocaleController.getString(R.string.SettingsPowerSaving)));

        items.add(UItem.asHeader("Performance & Memory"));
        items.add(UItem.asCheck(ID_FORCE_LOW_RAM, "Low-RAM Performance Profile")
                .setChecked(PersonalTweaks.isForceLowRamClass()));
        items.add(UItem.asCheck(ID_REDUCE_BLUR, "Disable Heavy Real-Time Blur")
                .setChecked(PersonalTweaks.isReduceBlurOverhead()));
        items.add(UItem.asCheck(ID_LEAN_CACHE, "Lean Bitmap & Lottie Cache (Restart)")
                .setChecked(PersonalTweaks.isLeanImageCache()));
        items.add(UItem.asCheck(ID_LIQUID_GLASS, "Liquid Glass Effect (Heavy GPU)")
                .setChecked(LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS)));
        items.add(UItem.asCheck(ID_ANIMATED_STICKERS, "Auto-Loop Animated Stickers in Chats")
                .setChecked(LiteMode.isEnabled(LiteMode.FLAG_ANIMATED_STICKERS_CHAT)));
        items.add(UItem.asCheck(ID_AUTOPLAY_VIDEOS, "Autoplay Videos")
                .setChecked(LiteMode.isEnabled(LiteMode.FLAG_AUTOPLAY_VIDEOS)));
        items.add(UItem.asCheck(ID_AUTOPLAY_GIFS, "Autoplay GIFs")
                .setChecked(LiteMode.isEnabled(LiteMode.FLAG_AUTOPLAY_GIFS)));

        items.add(UItem.asHeader("Network & Storage"));
        items.add(UItem.asCheck(ID_FAST_DOWNLOAD, "High-Throughput Downloads (512 KB / 8x)")
                .setChecked(PersonalTweaks.isFastDownloadBoost()));
        items.add(UItem.asButton(ID_OPEN_PROXY, R.drawable.msg_speed_fast, "Proxy & Connection Settings"));
        items.add(UItem.asButton(ID_OPEN_DATA, R.drawable.msg_settings, LocaleController.getString(R.string.SettingsData)));
        items.add(UItem.asButton(ID_OPEN_CACHE, R.drawable.msg_clearcache, "Storage & Cache Usage"));
        items.add(UItem.asShadow(
                "Device Class: " + SharedConfig.performanceClassName(SharedConfig.getDevicePerformanceClass()) +
                "  •  Heap Class: " + PersonalTweaks.getMemoryClassMb() + " MB" +
                "  •  Java Heap: " + PersonalTweaks.getUsedHeapMb() + "/" + PersonalTweaks.getMaxHeapMb() + " MB" +
                "  •  Low-RAM: " + (PersonalTweaks.isLowRamHardware() ? "Yes" : "No") +
                "  •  Dark: " + (Theme.isCurrentThemeDark() ? "On" : "Off")
        ));

        items.add(UItem.asHeader("Backup & Maintenance"));
        items.add(UItem.asButton(ID_EXPORT_JSON, R.drawable.msg_info, "Export Settings (Copy JSON)"));
        items.add(UItem.asButton(ID_IMPORT_JSON, R.drawable.msg_list, "Import Settings (From Clipboard)"));
        items.add(UItem.asButton(ID_RESET_ALL, R.drawable.msg_delete, "Reset All Personal Tweaks"));
        items.add(UItem.asShadow("Personal client v4.1 • Multi-Tab Browser, BYOK AI, Focus Mode & Monet."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_ULTRA_SMOOTH_PRESET:
                PersonalTweaks.applyUltraSmoothPreset();
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Ultra-Smooth preset applied. Restart app for full effect."
                ).show();
                break;
            case ID_FOCUS_MODE:
                PersonalTweaks.applyFocusMode();
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Focus Mode enabled! Restart app to update layout."
                ).show();
                break;
            case ID_AI_ASSISTANT:
                presentFragment(new PersonalAiActivity());
                break;
            case ID_BROWSER_DARK_PAGES:
                PersonalTweaks.setBrowserDarkPages(!PersonalTweaks.isBrowserDarkPages());
                listView.adapter.update(true);
                break;
            case ID_APP_ICON: {
                int nextIdx = (PersonalTweaks.getAppIconIndex() + 1) % 5;
                PersonalTweaks.setAppIconIndex(nextIdx);
                LauncherIconController.LauncherIcon[] icons = new LauncherIconController.LauncherIcon[]{
                        LauncherIconController.LauncherIcon.DEFAULT,
                        LauncherIconController.LauncherIcon.VINTAGE,
                        LauncherIconController.LauncherIcon.AQUA,
                        LauncherIconController.LauncherIcon.TURBO,
                        LauncherIconController.LauncherIcon.NOX
                };
                try {
                    LauncherIconController.setIcon(icons[nextIdx]);
                } catch (Throwable ignore) {
                }
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "App icon switched to " + PersonalTweaks.getAppIconName()
                ).show();
                break;
            }
            case ID_FREE_RAM_NOW: {
                long freedMb = Math.max(0L, PersonalTweaks.freeMemoryNow() / (1024L * 1024L));
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Memory trimmed (" + freedMb + " MB freed). Heap: " +
                                PersonalTweaks.getUsedHeapMb() + "/" + PersonalTweaks.getMaxHeapMb() + " MB"
                ).show();
                break;
            }
            case ID_CHAT_NOTES:
                presentFragment(new PersonalChatNotesActivity());
                break;
            case ID_OPEN_BROWSER:
                presentFragment(new BrowserTabFragment(false));
                break;
            case ID_SEARCH_ENGINE:
                PersonalTweaks.setBrowserSearchEngine((PersonalTweaks.getBrowserSearchEngine() + 1) % 4);
                listView.adapter.update(true);
                break;
            case ID_CLEAN_SETTINGS:
                PersonalTweaks.setCleanSettingsMode(!PersonalTweaks.isCleanSettingsMode());
                listView.adapter.update(true);
                break;
            case ID_HIDE_PHONE:
                PersonalTweaks.setHidePhoneNumber(!PersonalTweaks.isHidePhoneNumber());
                listView.adapter.update(true);
                break;
            case ID_SHOW_NUMERIC_ID:
                PersonalTweaks.setShowNumericId(!PersonalTweaks.isShowNumericId());
                listView.adapter.update(true);
                break;
            case ID_MUTE_NON_CONTACTS:
                PersonalTweaks.setMuteNonContacts(!PersonalTweaks.isMuteNonContacts());
                listView.adapter.update(true);
                break;
            case ID_SPAM_KEYWORDS:
                showSpamKeywordsDialog();
                break;
            case ID_CONFIRM_CALL:
                PersonalTweaks.setConfirmBeforeCall(!PersonalTweaks.isConfirmBeforeCall());
                listView.adapter.update(true);
                break;
            case ID_CONFIRM_STICKER:
                PersonalTweaks.setConfirmBeforeSticker(!PersonalTweaks.isConfirmBeforeSticker());
                listView.adapter.update(true);
                break;
            case ID_DISABLE_DOUBLE_TAP:
                PersonalTweaks.setDisableDoubleTapReaction(!PersonalTweaks.isDisableDoubleTapReaction());
                listView.adapter.update(true);
                break;
            case ID_AMOLED_DARK:
                PersonalTweaks.setAmoledDarkMode(!PersonalTweaks.isAmoledDarkMode());
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "AMOLED mode updated. Restart app to repaint all surfaces."
                ).show();
                break;
            case ID_ACCENT_PRESET:
                PersonalTweaks.setAccentPreset((PersonalTweaks.getAccentPreset() + 1) % 7);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Accent: " + PersonalTweaks.getAccentPresetName() + " (restart app to apply)"
                ).show();
                break;
            case ID_GLASS_STYLE:
                PersonalTweaks.setGlassStyle((PersonalTweaks.getGlassStyle() + 1) % 4);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Surface Style: " + PersonalTweaks.getGlassStyleName() + " (reopen chat list)"
                ).show();
                break;
            case ID_UNLOCK_LIQUID_GLASS:
                PersonalTweaks.setUnlockLiquidGlass(!PersonalTweaks.isUnlockLiquidGlass());
                listView.adapter.update(true);
                break;
            case ID_HIDE_DIVIDERS:
                PersonalTweaks.setHideChatDividers(!PersonalTweaks.isHideChatDividers());
                listView.adapter.update(true);
                break;
            case ID_HIDE_COMPOSE_FAB:
                PersonalTweaks.setHideComposeFab(!PersonalTweaks.isHideComposeFab());
                listView.adapter.update(true);
                break;
            case ID_HEADER_STYLE:
                PersonalTweaks.setHeaderTitleStyle((PersonalTweaks.getHeaderTitleStyle() + 1) % 3);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Header: " + PersonalTweaks.getHeaderTitleStyleName() + " (restart app)"
                ).show();
                break;
            case ID_SECOND_TAB_MODE:
                PersonalTweaks.setSecondTabMode((PersonalTweaks.getSecondTabMode() + 1) % 3);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Bottom Tab: " + PersonalTweaks.getSecondTabModeName() + " (restart app)"
                ).show();
                break;
            case ID_BUBBLE_RADIUS: {
                int next = BUBBLE_RADII[0];
                for (int i = 0; i < BUBBLE_RADII.length; i++) {
                    if (BUBBLE_RADII[i] == SharedConfig.bubbleRadius) {
                        next = BUBBLE_RADII[(i + 1) % BUBBLE_RADII.length];
                        break;
                    }
                }
                SharedConfig.bubbleRadius = next;
                SharedConfig.saveConfig();
                listView.adapter.update(true);
                break;
            }
            case ID_SHOW_SECONDS:
                PersonalTweaks.setShowTimeWithSeconds(!PersonalTweaks.isShowTimeWithSeconds());
                listView.adapter.update(true);
                break;
            case ID_HIDE_STORIES:
                PersonalTweaks.setHideStories(!PersonalTweaks.isHideStories());
                listView.adapter.update(true);
                break;
            case ID_USE_SYSTEM_FONT:
                PersonalTweaks.setUseSystemFont(!PersonalTweaks.isUseSystemFont());
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Restart the app to apply the font change."
                ).show();
                break;
            case ID_DISABLE_PROXIMITY:
                PersonalTweaks.setDisableProximitySensor(!PersonalTweaks.isDisableProximitySensor());
                listView.adapter.update(true);
                break;
            case ID_KEEP_SCREEN_ON:
                PersonalTweaks.setKeepScreenOnInChats(!PersonalTweaks.isKeepScreenOnInChats());
                listView.adapter.update(true);
                break;
            case ID_SUGGEST_STICKERS:
                SharedConfig.setSuggestStickers((SharedConfig.suggestStickers + 1) % 3);
                listView.adapter.update(true);
                break;
            case ID_COMPACT_CHAT_LIST:
                SharedConfig.useThreeLinesLayout = !SharedConfig.useThreeLinesLayout;
                SharedConfig.saveConfig();
                listView.adapter.update(true);
                break;
            case ID_FONT_SIZE: {
                int next = FONT_SIZES[0];
                for (int i = 0; i < FONT_SIZES.length; i++) {
                    if (FONT_SIZES[i] == SharedConfig.fontSize) {
                        next = FONT_SIZES[(i + 1) % FONT_SIZES.length];
                        break;
                    }
                }
                SharedConfig.fontSize = next;
                SharedConfig.fontSizeIsDefault = false;
                SharedConfig.saveConfig();
                listView.adapter.update(true);
                break;
            }
            case ID_FORCE_LOW_RAM:
                PersonalTweaks.setForceLowRamClass(!PersonalTweaks.isForceLowRamClass());
                listView.adapter.update(true);
                break;
            case ID_REDUCE_BLUR:
                PersonalTweaks.setReduceBlurOverhead(!PersonalTweaks.isReduceBlurOverhead());
                listView.adapter.update(true);
                break;
            case ID_LEAN_CACHE:
                PersonalTweaks.setLeanImageCache(!PersonalTweaks.isLeanImageCache());
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Restart the app to apply the updated memory cache size."
                ).show();
                break;
            case ID_LIQUID_GLASS:
                LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS);
                listView.adapter.update(true);
                break;
            case ID_ANIMATED_STICKERS:
                LiteMode.toggleFlag(LiteMode.FLAG_ANIMATED_STICKERS_CHAT);
                listView.adapter.update(true);
                break;
            case ID_AUTOPLAY_VIDEOS:
                LiteMode.toggleFlag(LiteMode.FLAG_AUTOPLAY_VIDEOS);
                listView.adapter.update(true);
                break;
            case ID_AUTOPLAY_GIFS:
                LiteMode.toggleFlag(LiteMode.FLAG_AUTOPLAY_GIFS);
                listView.adapter.update(true);
                break;
            case ID_FAST_DOWNLOAD:
                PersonalTweaks.setFastDownloadBoost(!PersonalTweaks.isFastDownloadBoost());
                listView.adapter.update(true);
                break;
            case ID_OPEN_PROXY:
                presentFragment(new ProxyListActivity());
                break;
            case ID_OPEN_DATA:
                presentFragment(new DataSettingsActivity());
                break;
            case ID_OPEN_THEME:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                break;
            case ID_OPEN_LITE_MODE:
                presentFragment(new LiteModeSettingsActivity());
                break;
            case ID_OPEN_CACHE:
                presentFragment(new CacheControlActivity());
                break;
            case ID_EXPORT_JSON: {
                String json = PersonalTweaks.exportToJson();
                AndroidUtilities.addToClipboard(json);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Settings JSON copied to clipboard.").show();
                break;
            }
            case ID_IMPORT_JSON: {
                Context ctx = getParentActivity();
                if (ctx == null) return;
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                String text = null;
                if (cm != null && cm.hasPrimaryClip()) {
                    ClipData clip = cm.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0 && clip.getItemAt(0).getText() != null) {
                        text = clip.getItemAt(0).getText().toString();
                    }
                }
                boolean ok = PersonalTweaks.importFromJson(text);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        ok ? "Settings imported! Restart app for full effect." : "Clipboard does not contain valid settings JSON."
                ).show();
                break;
            }
            case ID_RESET_ALL: {
                if (getParentActivity() == null) return;
                new AlertDialog.Builder(getParentActivity())
                        .setTitle("Reset Personal Tweaks")
                        .setMessage("Restore all Personal Turbo & UI v4 settings to defaults?")
                        .setPositiveButton("Reset", (d, w) -> {
                            PersonalTweaks.resetAllToDefaults();
                            listView.adapter.update(true);
                            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "All personal tweaks reset.").show();
                        })
                        .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                        .show();
                break;
            }
        }
    }

    private void showSpamKeywordsDialog() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        layout.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText input = new EditText(ctx);
        input.setHint("crypto, giveaway, casino (comma-separated)");
        input.setText(PersonalTweaks.getSpamKeywords());
        input.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        input.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        layout.addView(input);

        showDialog(new AlertDialog.Builder(ctx)
                .setTitle("Local Spam Keyword Filter")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    PersonalTweaks.setSpamKeywords(input.getText().toString());
                    listView.adapter.update(true);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Spam keywords updated.").show();
                })
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .create());
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
