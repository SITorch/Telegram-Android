package org.telegram.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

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

public class BrowserTabFragment extends BaseFragment {

    private static final String HOME_URL = "https://duckduckgo.com";

    private WebView webView;
    private EditText urlInput;
    private ProgressBar progressBar;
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
        actionBar.setTitle("Browser");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1 && !hasMainTabs) {
                    finishFragment();
                }
            }
        });

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView = root;

        // Sleek top address & quick toolbar
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(6));
        topBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        urlInput = new EditText(context);
        urlInput.setSingleLine(true);
        urlInput.setMaxLines(1);
        urlInput.setHint("Search or enter URL...");
        urlInput.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        urlInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        urlInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        urlInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        urlInput.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        inputBg.setCornerRadius(AndroidUtilities.dp(14));
        urlInput.setBackground(inputBg);
        urlInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                loadUserInput(urlInput.getText().toString().trim());
                AndroidUtilities.hideKeyboard(urlInput);
                return true;
            }
            return false;
        });

        topBar.addView(urlInput, LayoutHelper.createLinear(0, 38, 1f, Gravity.CENTER_VERTICAL, 0, 0, 6, 0));

        TextView goBtn = makeToolButton(context, "Go");
        goBtn.setOnClickListener(v -> {
            loadUserInput(urlInput.getText().toString().trim());
            AndroidUtilities.hideKeyboard(urlInput);
        });
        topBar.addView(goBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, 36, 0, 0, 0, 0));

        root.addView(topBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Slim controls bar
        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(2), AndroidUtilities.dp(6), AndroidUtilities.dp(4));
        controls.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        TextView backBtn = makeToolButton(context, "←");
        backBtn.setOnClickListener(v -> {
            if (webView != null && webView.canGoBack()) {
                webView.goBack();
            }
        });
        TextView fwdBtn = makeToolButton(context, "→");
        fwdBtn.setOnClickListener(v -> {
            if (webView != null && webView.canGoForward()) {
                webView.goForward();
            }
        });
        TextView reloadBtn = makeToolButton(context, "↻");
        reloadBtn.setOnClickListener(v -> {
            if (webView != null) {
                webView.reload();
            }
        });
        TextView homeBtn = makeToolButton(context, "⌂");
        homeBtn.setOnClickListener(v -> {
            if (webView != null) {
                webView.loadUrl(HOME_URL);
            }
        });
        TextView bookmarksBtn = makeToolButton(context, "★ Bookmarks");
        bookmarksBtn.setOnClickListener(v -> {
            final BookmarksFragment[] ref = new BookmarksFragment[1];
            ref[0] = new BookmarksFragment(null, url -> {
                if (url != null && webView != null) {
                    webView.loadUrl(url);
                }
                if (ref[0] != null) {
                    ref[0].finishFragment();
                }
            });
            presentFragment(ref[0]);
        });
        TextView historyBtn = makeToolButton(context, "History");
        historyBtn.setOnClickListener(v -> {
            final HistoryFragment[] ref = new HistoryFragment[1];
            ref[0] = new HistoryFragment(null, entry -> {
                if (entry != null && entry.url != null && webView != null) {
                    webView.loadUrl(entry.url);
                }
                if (ref[0] != null) {
                    ref[0].finishFragment();
                }
            });
            presentFragment(ref[0]);
        });

        controls.addView(backBtn, LayoutHelper.createLinear(0, 32, 0.7f));
        controls.addView(fwdBtn, LayoutHelper.createLinear(0, 32, 0.7f));
        controls.addView(reloadBtn, LayoutHelper.createLinear(0, 32, 0.7f));
        controls.addView(homeBtn, LayoutHelper.createLinear(0, 32, 0.7f));
        controls.addView(bookmarksBtn, LayoutHelper.createLinear(0, 32, 1.4f));
        controls.addView(historyBtn, LayoutHelper.createLinear(0, 32, 1.0f));

        root.addView(controls, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        progressBar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        root.addView(progressBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 3));

        // System WebView container (uses Android's built-in Chromium — zero extra APK size)
        FrameLayout webContainer = new FrameLayout(context);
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

            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    return false;
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    if (urlInput != null && url != null) {
                        urlInput.setText(url);
                    }
                    if (progressBar != null) {
                        progressBar.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                    if (actionBar != null && view != null && !TextUtils.isEmpty(view.getTitle())) {
                        actionBar.setTitle(view.getTitle());
                    }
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

            webContainer.addView(webView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            webView.loadUrl(HOME_URL);
        } catch (Throwable e) {
            TextView err = new TextView(context);
            err.setGravity(Gravity.CENTER);
            err.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            err.setText("System WebView is unavailable on this device.");
            webContainer.addView(err, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }

        int bottomPad = hasMainTabs ? AndroidUtilities.dp(72) : 0;
        root.addView(webContainer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f, 0, 0, 0, bottomPad));
        return fragmentView;
    }

    private TextView makeToolButton(Context context, String label) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        btn.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(4), AndroidUtilities.dp(8), AndroidUtilities.dp(4));
        return btn;
    }

    private void loadUserInput(String input) {
        if (webView == null || TextUtils.isEmpty(input)) {
            return;
        }
        String url;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            url = input;
        } else if (input.contains(".") && !input.contains(" ")) {
            url = "https://" + input;
        } else {
            try {
                url = HOME_URL + "/?q=" + URLEncoder.encode(input, "UTF-8");
            } catch (Exception e) {
                url = HOME_URL;
            }
        }
        webView.loadUrl(url);
    }

    @Override
    public boolean onBackPressed(boolean invoked) {
        if (webView != null && webView.canGoBack()) {
            if (invoked) {
                webView.goBack();
            }
            return false;
        }
        return super.onBackPressed(invoked);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (webView != null) {
            webView.onPause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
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
