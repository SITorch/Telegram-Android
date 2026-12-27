package org.telegram.ui;

import android.view.View;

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
    private static final int ID_FREE_RAM_NOW = 11;

    private static final int ID_HIDE_PHONE = 20;
    private static final int ID_CONFIRM_CALL = 21;
    private static final int ID_DISABLE_DOUBLE_TAP = 22;
    private static final int ID_CONFIRM_STICKER = 23;

    private static final int ID_SHOW_SECONDS = 30;
    private static final int ID_HIDE_STORIES = 31;
    private static final int ID_GLASS_STYLE = 32;
    private static final int ID_UNLOCK_LIQUID_GLASS = 33;
    private static final int ID_HEADER_STYLE = 34;
    private static final int ID_BUBBLE_RADIUS = 35;
    private static final int ID_SHOW_NUMERIC_ID = 36;
    private static final int ID_USE_SYSTEM_FONT = 37;
    private static final int ID_DISABLE_PROXIMITY = 38;
    private static final int ID_KEEP_SCREEN_ON = 39;
    private static final int ID_SUGGEST_STICKERS = 41;
    private static final int ID_SECOND_TAB_MODE = 42;
    private static final int ID_OPEN_BROWSER = 43;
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

    private static final int ID_RESET_ALL = 50;

    private static final int[] FONT_SIZES = {12, 14, 15, 16, 18, 20};
    private static final int[] BUBBLE_RADII = {8, 12, 17, 22};

    @Override
    protected CharSequence getTitle() {
        return "Personal Turbo & UI";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("One-Tap Boost"));
        items.add(UItem.asButton(ID_ULTRA_SMOOTH_PRESET, R.drawable.msg_speed_superfast, "Apply Ultra-Smooth Preset"));
        items.add(UItem.asButton(ID_FREE_RAM_NOW, R.drawable.msg_clearcache, "Free Memory Now",
                PersonalTweaks.getUsedHeapMb() + " / " + PersonalTweaks.getMaxHeapMb() + " MB"));
        items.add(UItem.asShadow("Active personal tweaks: " + PersonalTweaks.getActiveTweaksCount() +
                "  •  Disables blur, Liquid Glass, autoplay loops, and trims in-memory image caches."));

        items.add(UItem.asHeader("Privacy & Protection"));
        items.add(UItem.asCheck(ID_HIDE_PHONE, "Hide Phone Number (Settings & Profile)")
                .setChecked(PersonalTweaks.isHidePhoneNumber()));
        items.add(UItem.asCheck(ID_SHOW_NUMERIC_ID, "Show Numeric ID in Profiles")
                .setChecked(PersonalTweaks.isShowNumericId()));
        items.add(UItem.asCheck(ID_CONFIRM_CALL, "Confirm Before Voice / Video Call")
                .setChecked(PersonalTweaks.isConfirmBeforeCall()));
        items.add(UItem.asCheck(ID_CONFIRM_STICKER, "Confirm Before Sending Stickers")
                .setChecked(PersonalTweaks.isConfirmBeforeSticker()));
        items.add(UItem.asCheck(ID_DISABLE_DOUBLE_TAP, "Disable Double-Tap Quick Reaction")
                .setChecked(PersonalTweaks.isDisableDoubleTapReaction()));
        items.add(UItem.asShadow("Prevents accidental calls, unwanted reactions while scrolling, shows numeric User/Chat IDs, and hides your phone number."));

        items.add(UItem.asHeader("Liquid Glass & Visual Style"));
        items.add(UItem.asButton(ID_GLASS_STYLE, R.drawable.msg_theme, "Glass Surface Style",
                PersonalTweaks.getGlassStyleName()));
        items.add(UItem.asCheck(ID_UNLOCK_LIQUID_GLASS, "Unlock Liquid Glass on Low-RAM (Android 13+)")
                .setChecked(PersonalTweaks.isUnlockLiquidGlass()));
        items.add(UItem.asButton(ID_HEADER_STYLE, R.drawable.msg_list, "Main Header Style",
                PersonalTweaks.getHeaderTitleStyleName()));
        items.add(UItem.asButton(ID_SECOND_TAB_MODE, R.drawable.msg_list, "Bottom Tab (Replace Contacts)",
                PersonalTweaks.getSecondTabModeName()));
        items.add(UItem.asButton(ID_OPEN_BROWSER, R.drawable.msg_speed_fast, "Open Built-in Browser (WebView)"));
        items.add(UItem.asButton(ID_BUBBLE_RADIUS, R.drawable.msg_theme, "Message Bubble Corners",
                SharedConfig.bubbleRadius + " dp"));
        items.add(UItem.asShadow("Applies frosted/crystal translucency, specular rim borders, and deeper shadows across tabs and top panels. Reopen screens to see updated glass/header styles."));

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
        items.add(UItem.asShadow("Customize timestamps, chat density, typography, and theme presets. Reopen chats to see timestamp format changes."));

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
        items.add(UItem.asShadow("Tuned to prevent GC pauses, GPU stalls, and OutOfMemoryError crashes on 3–4 GB RAM devices."));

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

        items.add(UItem.asHeader("Maintenance"));
        items.add(UItem.asButton(ID_RESET_ALL, R.drawable.msg_delete, "Reset All Personal Tweaks"));
        items.add(UItem.asShadow("Personal client v3.0 • Liquid Glass, UI Polish & Official Telegram 13.4.6."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_ULTRA_SMOOTH_PRESET:
                PersonalTweaks.applyUltraSmoothPreset();
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Ultra-Smooth preset applied. Restart app for full cache effect."
                ).show();
                break;
            case ID_FREE_RAM_NOW: {
                long freedBytes = PersonalTweaks.freeMemoryNow();
                long freedMb = Math.max(0L, freedBytes / (1024L * 1024L));
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Memory trimmed (" + freedMb + " MB freed). Heap: " +
                                PersonalTweaks.getUsedHeapMb() + "/" + PersonalTweaks.getMaxHeapMb() + " MB"
                ).show();
                break;
            }
            case ID_HIDE_PHONE:
                PersonalTweaks.setHidePhoneNumber(!PersonalTweaks.isHidePhoneNumber());
                listView.adapter.update(true);
                break;
            case ID_SHOW_NUMERIC_ID:
                PersonalTweaks.setShowNumericId(!PersonalTweaks.isShowNumericId());
                listView.adapter.update(true);
                break;
            case ID_GLASS_STYLE:
                PersonalTweaks.setGlassStyle((PersonalTweaks.getGlassStyle() + 1) % 3);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Glass Style: " + PersonalTweaks.getGlassStyleName() + " (reopen chat list to apply)"
                ).show();
                break;
            case ID_UNLOCK_LIQUID_GLASS:
                PersonalTweaks.setUnlockLiquidGlass(!PersonalTweaks.isUnlockLiquidGlass());
                listView.adapter.update(true);
                break;
            case ID_HEADER_STYLE:
                PersonalTweaks.setHeaderTitleStyle((PersonalTweaks.getHeaderTitleStyle() + 1) % 3);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Header Style: " + PersonalTweaks.getHeaderTitleStyleName() + " (reopen app to apply)"
                ).show();
                break;
            case ID_SECOND_TAB_MODE:
                PersonalTweaks.setSecondTabMode((PersonalTweaks.getSecondTabMode() + 1) % 3);
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(
                        R.raw.info,
                        "Bottom Tab: " + PersonalTweaks.getSecondTabModeName() + " (restart app to apply)"
                ).show();
                break;
            case ID_OPEN_BROWSER:
                presentFragment(new BrowserTabFragment(false));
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
            case ID_SHOW_SECONDS:
                PersonalTweaks.setShowTimeWithSeconds(!PersonalTweaks.isShowTimeWithSeconds());
                listView.adapter.update(true);
                break;
            case ID_HIDE_STORIES:
                PersonalTweaks.setHideStories(!PersonalTweaks.isHideStories());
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
            case ID_RESET_ALL: {
                if (getParentActivity() == null) {
                    return;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle("Reset Personal Tweaks");
                builder.setMessage("Restore all Personal Turbo & UI settings to defaults?");
                builder.setPositiveButton("Reset", (d, w) -> {
                    PersonalTweaks.resetAllToDefaults();
                    listView.adapter.update(true);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "All personal tweaks reset.").show();
                });
                builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
                showDialog(builder.create());
                break;
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
