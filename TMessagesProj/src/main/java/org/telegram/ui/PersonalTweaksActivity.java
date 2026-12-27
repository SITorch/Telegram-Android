package org.telegram.ui;

import android.view.View;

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

    private static final int ID_FORCE_LOW_RAM = 1;
    private static final int ID_REDUCE_BLUR = 2;
    private static final int ID_LEAN_CACHE = 3;
    private static final int ID_FAST_DOWNLOAD = 4;
    private static final int ID_OPEN_LITE_MODE = 5;
    private static final int ID_OPEN_THEME = 6;
    private static final int ID_OPEN_CACHE = 7;

    @Override
    protected CharSequence getTitle() {
        return "Personal Turbo & UI";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Performance & Memory"));
        items.add(UItem.asCheck(ID_FORCE_LOW_RAM, "Low-RAM Performance Profile")
                .setChecked(PersonalTweaks.isForceLowRamClass()));
        items.add(UItem.asCheck(ID_REDUCE_BLUR, "Disable Heavy Real-Time Blur")
                .setChecked(PersonalTweaks.isReduceBlurOverhead()));
        items.add(UItem.asCheck(ID_LEAN_CACHE, "Lean Bitmap & Lottie Cache (Restart)")
                .setChecked(PersonalTweaks.isLeanImageCache()));
        items.add(UItem.asShadow("Reduces GC pauses, GPU stalls, and OutOfMemoryError risk on 3–4 GB RAM devices."));

        items.add(UItem.asHeader("Network Speed"));
        items.add(UItem.asCheck(ID_FAST_DOWNLOAD, "High-Throughput Downloads (512 KB / 8x)")
                .setChecked(PersonalTweaks.isFastDownloadBoost()));
        items.add(UItem.asShadow("Uses larger chunk size and more parallel requests for faster standard media downloads."));

        items.add(UItem.asHeader("Appearance & Quick Tools"));
        items.add(UItem.asButton(ID_OPEN_THEME, R.drawable.msg_theme, "Themes & Appearance"));
        items.add(UItem.asButton(ID_OPEN_LITE_MODE, R.drawable.msg_settings, LocaleController.getString(R.string.SettingsPowerSaving)));
        items.add(UItem.asButton(ID_OPEN_CACHE, R.drawable.msg_clearcache, "Storage & Cache Usage"));
        items.add(UItem.asShadow(
                "Device Class: " + SharedConfig.performanceClassName(SharedConfig.getDevicePerformanceClass()) +
                "  •  Heap Class: " + PersonalTweaks.getMemoryClassMb() + " MB" +
                "  •  Low-RAM Flag: " + (PersonalTweaks.isLowRamHardware() ? "Yes" : "No") +
                "  •  Dark Theme: " + (Theme.isCurrentThemeDark() ? "On" : "Off")
        ));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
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
            case ID_FAST_DOWNLOAD:
                PersonalTweaks.setFastDownloadBoost(!PersonalTweaks.isFastDownloadBoost());
                listView.adapter.update(true);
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
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
