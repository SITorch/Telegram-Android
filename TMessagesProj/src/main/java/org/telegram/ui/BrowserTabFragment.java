package org.telegram.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.PersonalTweaks;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.web.BookmarksFragment;
import org.telegram.ui.web.HistoryFragment;

import java.net.URLEncoder;
import java.util.ArrayList;

/**
 * Lightweight, memory-efficient Multi-Tab Browser powered by Android System WebView (Chromium).
 * Uses a single shared WebView with lightweight tab state objects to stay fast on 3-4 GB RAM devices.
 */
public class BrowserTabFragment extends BaseFragment {

    private static final String DESKTOP_UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private static class BrowserTab {
        String url;
        String title;
        boolean desktopMode;

        BrowserTab(String url, String title) {
            this.url = url;
            this.title = title;
        }
    }

    private final ArrayList<BrowserTab> tabs = new ArrayList<>();
    private int activeTabIndex = 0;

    private LinearLayout tabStripContent;
    private HorizontalScrollView tabStripScroll;
    private EditText urlInput;
    private TextView lockBadge;
    private ProgressBar progressBar;
    private LinearLayout findBar;
    private EditText findInput;
    private ScrollView speedDialView;
    private WebView webView;
    private TextView desktopBtn;
    private TextView darkBtn;
    private TextView bookmarkToggleBtn;
    private String defaultMobileUa;
    private boolean hasMainTabs;

    public BrowserTabFragment() {
        this(false);
    }

    public BrowserTabFragment(boolean hasMainTabs) {
        super();
        this.hasMainTabs = hasMainTabs;
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(hasMainTabs ? 0 : R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Browser · " + PersonalTweaks.getBrowserSearchEngineName());
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1 && !hasMainTabs) {
                    finishFragment();
                }
            }
        });

        if (tabs.isEmpty()) {
            tabs.add(new BrowserTab("", "New Tab"));
            activeTabIndex = 0;
        }

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView = root;

        // 1. REAL BROWSER TAB STRIP (Horizontal scrollable pill tabs + New Tab button)
        LinearLayout tabBarRow = new LinearLayout(context);
        tabBarRow.setOrientation(LinearLayout.HORIZONTAL);
        tabBarRow.setGravity(Gravity.CENTER_VERTICAL);
        tabBarRow.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(5), AndroidUtilities.dp(6), AndroidUtilities.dp(3));
        tabBarRow.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        tabStripScroll = new HorizontalScrollView(context);
        tabStripScroll.setHorizontalScrollBarEnabled(false);
        tabStripContent = new LinearLayout(context);
        tabStripContent.setOrientation(LinearLayout.HORIZONTAL);
        tabStripContent.setGravity(Gravity.CENTER_VERTICAL);
        tabStripScroll.addView(tabStripContent, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tabBarRow.addView(tabStripScroll, LayoutHelper.createLinear(0, 34, 1f));

        TextView newTabBtn = makePillButton(context, "+", true);
        newTabBtn.setOnClickListener(v -> addNewTab("", "New Tab"));
        tabBarRow.addView(newTabBtn, LayoutHelper.createLinear(34, 30, Gravity.CENTER_VERTICAL, 6, 0, 0, 0));
        root.addView(tabBarRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 2. SMART OMNIBOX (HTTPS lock indicator + URL/Search input + Clear + Go)
        LinearLayout addressRow = new LinearLayout(context);
        addressRow.setOrientation(LinearLayout.HORIZONTAL);
        addressRow.setGravity(Gravity.CENTER_VERTICAL);
        addressRow.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(4), AndroidUtilities.dp(8), AndroidUtilities.dp(4));
        addressRow.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout omnibox = new LinearLayout(context);
        omnibox.setOrientation(LinearLayout.HORIZONTAL);
        omnibox.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable omniBg = new GradientDrawable();
        omniBg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        omniBg.setCornerRadius(AndroidUtilities.dp(16));
        omnibox.setBackground(omniBg);
        omnibox.setPadding(AndroidUtilities.dp(10), 0, AndroidUtilities.dp(6), 0);

        lockBadge = new TextView(context);
        lockBadge.setText("🌐");
        lockBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        omnibox.addView(lockBadge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 6, 0));

        urlInput = new EditText(context);
        urlInput.setSingleLine(true);
        urlInput.setMaxLines(1);
        urlInput.setBackground(null);
        urlInput.setHint("URL or search (" + PersonalTweaks.getBrowserSearchEngineName() + ")...");
        urlInput.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        urlInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        urlInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        urlInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        urlInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                loadUserInput(urlInput.getText().toString().trim());
                AndroidUtilities.hideKeyboard(urlInput);
                return true;
            }
            return false;
        });
        omnibox.addView(urlInput, LayoutHelper.createLinear(0, 36, 1f));

        TextView clearBtn = makeToolButton(context, "×");
        clearBtn.setOnClickListener(v -> {
            urlInput.setText("");
            urlInput.requestFocus();
        });
        omnibox.addView(clearBtn, LayoutHelper.createLinear(28, 32));

        addressRow.addView(omnibox, LayoutHelper.createLinear(0, 36, 1f, Gravity.CENTER_VERTICAL, 0, 0, 6, 0));

        TextView goBtn = makePillButton(context, "Go", true);
        goBtn.setOnClickListener(v -> {
            loadUserInput(urlInput.getText().toString().trim());
            AndroidUtilities.hideKeyboard(urlInput);
        });
        addressRow.addView(goBtn, LayoutHelper.createLinear(42, 32));
        root.addView(addressRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 3. SCROLLABLE POWER CONTROLS BAR
        HorizontalScrollView controlsScroll = new HorizontalScrollView(context);
        controlsScroll.setHorizontalScrollBarEnabled(false);
        controlsScroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(1), AndroidUtilities.dp(6), AndroidUtilities.dp(4));

        controls.addView(makeActionChip(context, "←", v -> {
            if (webView != null && webView.canGoBack()) {
                webView.goBack();
            } else {
                showSpeedDial();
            }
        }));
        controls.addView(makeActionChip(context, "→", v -> {
            if (webView != null && webView.canGoForward()) webView.goForward();
        }));
        controls.addView(makeActionChip(context, "↻", v -> {
            if (webView != null && !TextUtils.isEmpty(currentTab().url)) webView.reload();
        }));
        controls.addView(makeActionChip(context, "⌂", v -> showSpeedDial()));
        desktopBtn = makeActionChip(context, "PC", v -> toggleDesktopMode());
        controls.addView(desktopBtn);
        darkBtn = makeActionChip(context, PersonalTweaks.isBrowserDarkPages() ? "Dark✓" : "Dark", v -> toggleDarkPages(context));
        controls.addView(darkBtn);
        bookmarkToggleBtn = makeActionChip(context, "+★", v -> {
            String cur = getCurrentUrl();
            if (TextUtils.isEmpty(cur)) {
                Toast.makeText(context, "Open a page first", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean added = PersonalTweaks.toggleQuickBookmark(currentTab().title, cur);
            updateBookmarkBtn();
            Toast.makeText(context, added ? "Saved to Quick Access" : "Removed bookmark", Toast.LENGTH_SHORT).show();
        });
        controls.addView(bookmarkToggleBtn);
        controls.addView(makeActionChip(context, "Find", v -> toggleFindBar()));
        controls.addView(makeActionChip(context, "Copy", v -> {
            String cur = getCurrentUrl();
            if (!TextUtils.isEmpty(cur)) {
                AndroidUtilities.addToClipboard(cur);
                Toast.makeText(context, "URL copied", Toast.LENGTH_SHORT).show();
            }
        }));
        controls.addView(makeActionChip(context, "Share", v -> {
            String cur = getCurrentUrl();
            if (!TextUtils.isEmpty(cur) && getParentActivity() != null) {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, cur);
                getParentActivity().startActivity(Intent.createChooser(i, "Share URL"));
            }
        }));
        controls.addView(makeActionChip(context, "↗", v -> {
            String cur = getCurrentUrl();
            if (!TextUtils.isEmpty(cur) && getParentActivity() != null) {
                try {
                    getParentActivity().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(cur)));
                } catch (Throwable ignore) {
                }
            }
        }));
        controls.addView(makeActionChip(context, "★", v -> {
            final BookmarksFragment[] ref = new BookmarksFragment[1];
            ref[0] = new BookmarksFragment(null, url -> {
                if (!TextUtils.isEmpty(url)) {
                    navigateTo(url);
                }
                if (ref[0] != null) ref[0].finishFragment();
            });
            presentFragment(ref[0]);
        }));
        controls.addView(makeActionChip(context, "Hist", v -> {
            final HistoryFragment[] ref = new HistoryFragment[1];
            ref[0] = new HistoryFragment(null, entry -> {
                if (entry != null && !TextUtils.isEmpty(entry.url)) {
                    navigateTo(entry.url);
                }
                if (ref[0] != null) ref[0].finishFragment();
            });
            presentFragment(ref[0]);
        }));
        controls.addView(makeActionChip(context, "Clean", v -> clearBrowserData(context)));
        controlsScroll.addView(controls);
        root.addView(controlsScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // 4. FIND IN PAGE BAR (toggleable)
        findBar = new LinearLayout(context);
        findBar.setOrientation(LinearLayout.HORIZONTAL);
        findBar.setGravity(Gravity.CENTER_VERTICAL);
        findBar.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(4), AndroidUtilities.dp(8), AndroidUtilities.dp(4));
        findBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        findBar.setVisibility(View.GONE);

        findInput = new EditText(context);
        findInput.setSingleLine(true);
        findInput.setHint("Find in page...");
        findInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        findInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        findInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        findInput.setOnEditorActionListener((v, actionId, event) -> {
            if (webView != null) {
                webView.findAllAsync(findInput.getText().toString());
            }
            return true;
        });
        findBar.addView(findInput, LayoutHelper.createLinear(0, 34, 1f));
        findBar.addView(makeActionChip(context, "▲", v -> {
            if (webView != null) webView.findNext(false);
        }));
        findBar.addView(makeActionChip(context, "▼", v -> {
            if (webView != null) webView.findNext(true);
        }));
        findBar.addView(makeActionChip(context, "×", v -> toggleFindBar()));
        root.addView(findBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        progressBar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 3));

        // 5. CONTENT AREA (Speed Dial Home + Shared WebView)
        FrameLayout contentArea = new FrameLayout(context);
        speedDialView = buildSpeedDial(context);
        contentArea.addView(speedDialView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        try {
            webView = new WebView(context);
            webView.setBackgroundColor(Theme.isCurrentThemeDark() ? Color.BLACK : Color.WHITE);
            WebSettings s = webView.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setLoadWithOverviewMode(true);
            s.setUseWideViewPort(true);
            s.setBuiltInZoomControls(true);
            s.setDisplayZoomControls(false);
            s.setCacheMode(PersonalTweaks.isLeanImageCache() ? WebSettings.LOAD_DEFAULT : WebSettings.LOAD_CACHE_ELSE_NETWORK);
            defaultMobileUa = s.getUserAgentString();

            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    return false;
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    BrowserTab t = currentTab();
                    if (url != null) {
                        t.url = url;
                        if (urlInput != null) urlInput.setText(url);
                        if (lockBadge != null) lockBadge.setText(url.startsWith("https://") ? "🔒" : "⚠️");
                    }
                    if (speedDialView != null) speedDialView.setVisibility(View.GONE);
                    if (webView != null) webView.setVisibility(View.VISIBLE);
                    if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
                    rebuildTabStrip(context);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (view != null && !TextUtils.isEmpty(view.getTitle())) {
                        String pageTitle = view.getTitle();
                        currentTab().title = pageTitle;
                        if (actionBar != null) actionBar.setTitle(pageTitle);
                        rebuildTabStrip(context);
                    }
                    updateBookmarkBtn();
                    applyDarkFilterIfNeeded();
                }
            });

            webView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (progressBar != null) {
                        progressBar.setProgress(newProgress);
                        progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
                    }
                }
            });

            webView.setVisibility(View.GONE);
            contentArea.addView(webView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } catch (Throwable e) {
            TextView err = new TextView(context);
            err.setGravity(Gravity.CENTER);
            err.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            err.setText("System WebView is unavailable on this device.");
            contentArea.addView(err, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }

        int bottomPad = hasMainTabs ? AndroidUtilities.dp(72) : 0;
        root.addView(contentArea, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f, 0, 0, 0, bottomPad));

        rebuildTabStrip(context);
        loadActiveTab();
        return fragmentView;
    }

    private ScrollView buildSpeedDial(Context context) {
        ScrollView sv = new ScrollView(context);
        sv.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(24), AndroidUtilities.dp(16), AndroidUtilities.dp(24));

        TextView heading = new TextView(context);
        heading.setText("Quick Access");
        heading.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        heading.setTypeface(AndroidUtilities.bold());
        heading.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        container.addView(heading, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        TextView sub = new TextView(context);
        sub.setText("Type any URL or search term above · Engine: " + PersonalTweaks.getBrowserSearchEngineName());
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        sub.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        container.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        String[][] sites = new String[][]{
                {"Google", "https://www.google.com"},
                {"DuckDuckGo", "https://duckduckgo.com"},
                {"GitHub", "https://github.com"},
                {"Wikipedia", "https://en.wikipedia.org"},
                {"StackOverflow", "https://stackoverflow.com"},
                {"Reddit", "https://www.reddit.com"},
                {"YouTube", "https://m.youtube.com"},
                {"Brave Search", "https://search.brave.com"}
        };

        for (int i = 0; i < sites.length; i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 2 && (i + j) < sites.length; j++) {
                final String name = sites[i + j][0];
                final String url = sites[i + j][1];
                TextView card = new TextView(context);
                card.setText(name);
                card.setGravity(Gravity.CENTER);
                card.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                card.setTypeface(AndroidUtilities.bold());
                card.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
                bg.setCornerRadius(AndroidUtilities.dp(14));
                card.setBackground(bg);
                card.setOnClickListener(v -> navigateTo(url));
                row.addView(card, LayoutHelper.createLinear(0, 56, 1f, Gravity.CENTER, j == 0 ? 0 : 6, 0, j == 0 ? 6 : 0, 10));
            }
            container.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        }

        sv.addView(container);
        return sv;
    }

    private BrowserTab currentTab() {
        if (tabs.isEmpty()) {
            tabs.add(new BrowserTab("", "New Tab"));
            activeTabIndex = 0;
        }
        if (activeTabIndex < 0 || activeTabIndex >= tabs.size()) {
            activeTabIndex = 0;
        }
        return tabs.get(activeTabIndex);
    }

    private void addNewTab(String url, String title) {
        tabs.add(new BrowserTab(url, title));
        activeTabIndex = tabs.size() - 1;
        Context ctx = getContext();
        if (ctx != null) rebuildTabStrip(ctx);
        loadActiveTab();
        if (tabStripScroll != null) {
            tabStripScroll.post(() -> tabStripScroll.fullScroll(View.FOCUS_RIGHT));
        }
    }

    private void closeTab(int index) {
        if (tabs.size() <= 1) {
            tabs.get(0).url = "";
            tabs.get(0).title = "New Tab";
            activeTabIndex = 0;
        } else {
            tabs.remove(index);
            if (activeTabIndex >= tabs.size()) {
                activeTabIndex = tabs.size() - 1;
            }
        }
        Context ctx = getContext();
        if (ctx != null) rebuildTabStrip(ctx);
        loadActiveTab();
    }

    private void rebuildTabStrip(Context context) {
        if (tabStripContent == null) return;
        tabStripContent.removeAllViews();
        int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText);
        for (int i = 0; i < tabs.size(); i++) {
            final int idx = i;
            BrowserTab t = tabs.get(i);
            boolean active = (i == activeTabIndex);

            LinearLayout chip = new LinearLayout(context);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(AndroidUtilities.dp(10), 0, AndroidUtilities.dp(6), 0);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(active ? Theme.getColor(Theme.key_windowBackgroundWhite) : Color.TRANSPARENT);
            bg.setCornerRadius(AndroidUtilities.dp(12));
            if (active) {
                bg.setStroke(AndroidUtilities.dp(1), accent);
            }
            chip.setBackground(bg);

            String label = TextUtils.isEmpty(t.title) ? "New Tab" : t.title;
            if (label.length() > 14) label = label.substring(0, 14) + "…";
            TextView tv = new TextView(context);
            tv.setText(label);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            tv.setTypeface(active ? AndroidUtilities.bold() : null);
            tv.setTextColor(active ? accent : Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            chip.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 6, 0));

            TextView closeTv = new TextView(context);
            closeTv.setText("×");
            closeTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            closeTv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            closeTv.setPadding(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(2), 0);
            closeTv.setOnClickListener(v -> closeTab(idx));
            chip.addView(closeTv);

            chip.setOnClickListener(v -> {
                if (activeTabIndex != idx) {
                    activeTabIndex = idx;
                    rebuildTabStrip(context);
                    loadActiveTab();
                }
            });

            tabStripContent.addView(chip, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, 28, Gravity.CENTER_VERTICAL, 0, 0, 6, 0));
        }
    }

    private void loadActiveTab() {
        BrowserTab t = currentTab();
        if (desktopBtn != null) {
            desktopBtn.setText(t.desktopMode ? "PC✓" : "PC");
        }
        if (webView != null && defaultMobileUa != null) {
            webView.getSettings().setUserAgentString(t.desktopMode ? DESKTOP_UA : defaultMobileUa);
        }
        if (TextUtils.isEmpty(t.url)) {
            showSpeedDial();
        } else {
            if (urlInput != null) urlInput.setText(t.url);
            if (lockBadge != null) lockBadge.setText(t.url.startsWith("https://") ? "🔒" : "⚠️");
            if (speedDialView != null) speedDialView.setVisibility(View.GONE);
            if (webView != null) {
                webView.setVisibility(View.VISIBLE);
                if (!t.url.equals(webView.getUrl())) {
                    webView.loadUrl(t.url);
                }
            }
            if (actionBar != null) actionBar.setTitle(TextUtils.isEmpty(t.title) ? "Browser" : t.title);
        }
    }

    private void showSpeedDial() {
        currentTab().url = "";
        currentTab().title = "New Tab";
        if (urlInput != null) urlInput.setText("");
        if (lockBadge != null) lockBadge.setText("🌐");
        if (webView != null) webView.setVisibility(View.GONE);
        if (speedDialView != null) speedDialView.setVisibility(View.VISIBLE);
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        if (actionBar != null) actionBar.setTitle("Browser · " + PersonalTweaks.getBrowserSearchEngineName());
        Context ctx = getContext();
        if (ctx != null) rebuildTabStrip(ctx);
    }

    private void navigateTo(String url) {
        if (TextUtils.isEmpty(url)) return;
        currentTab().url = url;
        if (urlInput != null) urlInput.setText(url);
        if (speedDialView != null) speedDialView.setVisibility(View.GONE);
        if (webView != null) {
            webView.setVisibility(View.VISIBLE);
            webView.loadUrl(url);
        }
    }

    private void toggleDarkPages(Context context) {
        boolean next = !PersonalTweaks.isBrowserDarkPages();
        PersonalTweaks.setBrowserDarkPages(next);
        if (darkBtn != null) darkBtn.setText(next ? "Dark✓" : "Dark");
        applyDarkFilterIfNeeded();
        if (!next && webView != null && !TextUtils.isEmpty(currentTab().url)) {
            webView.reload();
        }
        Toast.makeText(context, next ? "Dark web pages ON" : "Dark web pages OFF", Toast.LENGTH_SHORT).show();
    }

    private void applyDarkFilterIfNeeded() {
        if (webView == null || !PersonalTweaks.isBrowserDarkPages()) return;
        String js = "(function(){if(document.getElementById('tg_dark_filter'))return;var s=document.createElement('style');s.id='tg_dark_filter';s.innerHTML='html{filter:invert(0.92) hue-rotate(180deg)!important;background:#111!important;}img,video,picture,canvas,svg{filter:invert(1) hue-rotate(180deg)!important;}';document.head.appendChild(s);})();";
        try {
            webView.evaluateJavascript(js, null);
        } catch (Throwable ignore) {
        }
    }

    private void updateBookmarkBtn() {
        if (bookmarkToggleBtn != null) {
            bookmarkToggleBtn.setText(PersonalTweaks.isQuickBookmarked(getCurrentUrl()) ? "★✓" : "+★");
        }
    }

    private void toggleDesktopMode() {
        if (webView == null || defaultMobileUa == null) return;
        BrowserTab t = currentTab();
        t.desktopMode = !t.desktopMode;
        webView.getSettings().setUserAgentString(t.desktopMode ? DESKTOP_UA : defaultMobileUa);
        if (desktopBtn != null) desktopBtn.setText(t.desktopMode ? "PC✓" : "PC");
        if (!TextUtils.isEmpty(t.url)) webView.reload();
        if (getContext() != null) {
            Toast.makeText(getContext(), t.desktopMode ? "Desktop mode ON" : "Mobile mode ON", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleFindBar() {
        if (findBar == null) return;
        boolean show = findBar.getVisibility() != View.VISIBLE;
        findBar.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            findInput.requestFocus();
        } else if (webView != null) {
            webView.clearMatches();
            AndroidUtilities.hideKeyboard(findInput);
        }
    }

    private void clearBrowserData(Context context) {
        try {
            if (webView != null) webView.clearCache(true);
            CookieManager.getInstance().removeAllCookies(null);
            Toast.makeText(context, "Browser cache & cookies cleared", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignore) {
        }
    }

    private String getCurrentUrl() {
        if (webView != null && !TextUtils.isEmpty(webView.getUrl())) return webView.getUrl();
        return urlInput != null ? urlInput.getText().toString().trim() : "";
    }

    private TextView makeToolButton(Context context, String label) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        return btn;
    }

    private TextView makePillButton(Context context, String label, boolean accentBg) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        btn.setTypeface(AndroidUtilities.bold());
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(accentBg ? Theme.getColor(Theme.key_chats_actionBackground) : Theme.getColor(Theme.key_windowBackgroundWhite));
        bg.setCornerRadius(AndroidUtilities.dp(12));
        btn.setBackground(bg);
        btn.setTextColor(accentBg ? Color.WHITE : Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        return btn;
    }

    private TextView makeActionChip(Context context, String label, View.OnClickListener onClick) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setGravity(Gravity.CENTER);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        chip.setTypeface(AndroidUtilities.bold());
        chip.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        chip.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        bg.setCornerRadius(AndroidUtilities.dp(10));
        chip.setBackground(bg);
        chip.setOnClickListener(onClick);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, AndroidUtilities.dp(28));
        lp.rightMargin = AndroidUtilities.dp(5);
        chip.setLayoutParams(lp);
        return chip;
    }

    private void loadUserInput(String input) {
        if (TextUtils.isEmpty(input)) return;
        String url;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            url = input;
        } else if (input.contains(".") && !input.contains(" ")) {
            url = "https://" + input;
        } else {
            try {
                url = PersonalTweaks.getBrowserSearchUrl(URLEncoder.encode(input, "UTF-8"));
            } catch (Exception e) {
                url = PersonalTweaks.getBrowserHomeUrl();
            }
        }
        navigateTo(url);
    }

    @Override
    public boolean onBackPressed(boolean invoked) {
        if (findBar != null && findBar.getVisibility() == View.VISIBLE) {
            if (invoked) toggleFindBar();
            return false;
        }
        if (webView != null && webView.getVisibility() == View.VISIBLE && webView.canGoBack()) {
            if (invoked) webView.goBack();
            return false;
        }
        return super.onBackPressed(invoked);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (webView != null) webView.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (webView != null) {
            try {
                webView.stopLoading();
                webView.destroy();
            } catch (Throwable ignore) {
            }
            webView = null;
        }
    }
}
