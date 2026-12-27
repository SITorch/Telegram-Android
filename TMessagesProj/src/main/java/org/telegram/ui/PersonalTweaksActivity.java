package org.telegram.ui;

import android.view.View;

import org.telegram.messenger.LiteMode;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.PersonalTweaks;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class PersonalTweaksActivity extends UniversalFragment {

    private static final int ID_ULTRA_SMOOTH_PRESET = 10;
    private static final int ID_FREE_RAM_NOW = 11;

    private static final int ID_FORCE_LOW_RAM = 1;
    private static final int ID_REDUCE_BLUR = 2;
    private static final int ID_LEAN_CACHE = 3;
    private static final int ID_LIQUID_GLASS = 12;
    private static final int ID_ANIMATED_STICKERS = 13;
    private static final int ID_AUTOPLAY_VIDEOS = 14;
    private static final int ID_AUTOPLAY_GIFS = 15;

    private static final int ID_FAST_DOWNLOAD = 4;
    private static final int ID_OPEN_PROXY = 16;

    private static final int ID_COMPACT_CHAT_LIST = 17;
    private static final int ID_FONT_SIZE = 18;
    private static final int ID_OPEN_THEME = 6;
    private static final int ID_OPEN_LITE_MODE = 5;
    private static final int ID_OPEN_CACHE = 7;

    private static final int[] FONT_SIZES = {14, 15, 16, 18};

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
        items.add(UItem.asShadow("Disables GPU blur, Liquid Glass, heavy autoplay loops, and trims in-memory image caches."));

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
        items.add(UItem.asShadow("Turning off Liquid Glass, blur, and autoplay drastically reduces CPU load and prevents OutOfMemoryError crashes on 3–4 GB RAM phones."));

        items.add(UItem.asHeader("Network Speed"));
        items.add(UItem.asCheck(ID_FAST_DOWNLOAD, "High-Throughput Downloads (512 KB / 8x)")
                .setChecked(PersonalTweaks.isFastDownloadBoost()));
        items.add(UItem.asButton(ID_OPEN_PROXY, R.drawable.msg_speed_fast, "Proxy & Connection Settings"));
        items.add(UItem.asShadow("Uses larger chunk size and 8 parallel requests for faster standard media downloads."));

        items.add(UItem.asHeader("Appearance & Customization"));
        items.add(UItem.asCheck(ID_COMPACT_CHAT_LIST, "Compact 2-Line Chat List")
                .setChecked(!SharedConfig.useThreeLinesLayout));
        items.add(UItem.asButton(ID_FONT_SIZE, R.drawable.msg_list, "Message Font Size",
                SharedConfig.fontSize + " sp"));
        items.add(UItem.asButton(ID_OPEN_THEME, R.drawable.msg_theme, "Themes & Appearance"));
        items.add(UItem.asButton(ID_OPEN_LITE_MODE, R.drawable.msg_settings, LocaleController.getString(R.string.SettingsPowerSaving)));
        items.add(UItem.asButton(ID_OPEN_CACHE, R.drawable.msg_clearcache, "Storage & Cache Usage"));
        items.add(UItem.asShadow(
                "Device Class: " + SharedConfig.performanceClassName(SharedConfig.getDevicePerformanceClass()) +
                "  •  Heap Class: " + PersonalTweaks.getMemoryClassMb() + " MB" +
                "  •  Java Heap: " + PersonalTweaks.getUsedHeapMb() + "/" + PersonalTweaks.getMaxHeapMb() + " MB" +
                "  •  Low-RAM: " + (PersonalTweaks.isLowRamHardware() ? "Yes" : "No") +
                "  •  Dark: " + (Theme.isCurrentThemeDark() ? "On" : "Off")
        ));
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
            case ID_OPEN_THEME:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                break;
            case ID_OPEN_LITE_MODE:
                presentFragment(new LiteModeSettingsActivity());
                break;
            case ID_OPEN_CACHE:
                presentFragment(new CacheControlActivity());
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
