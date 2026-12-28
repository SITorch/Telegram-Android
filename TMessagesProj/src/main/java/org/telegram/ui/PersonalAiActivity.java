package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.PersonalTweaks;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * BYOK (Bring Your Own Key) AI Assistant supporting OpenAI-compatible endpoints
 * (Gemini, Groq, OpenAI, OpenRouter). Keys are stored strictly locally on device.
 */
public class PersonalAiActivity extends BaseFragment {

    private static final String[] MODES = {"Chat", "FA → EN", "EN → FA", "Summarize", "Polish"};

    private int activeMode = 0;
    private boolean busy = false;
    private LinearLayout messagesContainer;
    private ScrollView scrollView;
    private EditText promptInput;
    private TextView sendBtn;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        updateTitle();
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView = root;

        // Top config & quick modes bar
        HorizontalScrollView topScroll = new HorizontalScrollView(context);
        topScroll.setHorizontalScrollBarEnabled(false);
        topScroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        topRow.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(6));

        topRow.addView(makeChip(context, "API Key", false, v -> showConfigDialog()));
        topRow.addView(makeChip(context, "Provider: " + PersonalTweaks.getAiProviderName(), false, v -> {
            PersonalTweaks.setAiProvider((PersonalTweaks.getAiProvider() + 1) % 4);
            updateTitle();
            if (v instanceof TextView) {
                ((TextView) v).setText("Provider: " + PersonalTweaks.getAiProviderName());
            }
        }));
        topRow.addView(makeChip(context, "Clear", false, v -> {
            if (messagesContainer != null) messagesContainer.removeAllViews();
        }));
        topScroll.addView(topRow);
        root.addView(topScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Prompt mode selector strip
        HorizontalScrollView modeScroll = new HorizontalScrollView(context);
        modeScroll.setHorizontalScrollBarEnabled(false);
        modeScroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout modeRow = new LinearLayout(context);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setPadding(AndroidUtilities.dp(8), 0, AndroidUtilities.dp(8), AndroidUtilities.dp(6));
        for (int i = 0; i < MODES.length; i++) {
            final int idx = i;
            TextView chip = makeChip(context, MODES[i], idx == activeMode, v -> {
                activeMode = idx;
                for (int j = 0; j < modeRow.getChildCount(); j++) {
                    styleChip((TextView) modeRow.getChildAt(j), j == activeMode, context);
                }
            });
            modeRow.addView(chip);
        }
        modeScroll.addView(modeRow);
        root.addView(modeScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Messages area
        scrollView = new ScrollView(context);
        messagesContainer = new LinearLayout(context);
        messagesContainer.setOrientation(LinearLayout.VERTICAL);
        messagesContainer.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12));
        scrollView.addView(messagesContainer);
        root.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));

        addBubble(context, "BYOK AI Assistant ready.\nTap 'API Key' above to enter your personal key (Gemini, Groq, OpenAI, or OpenRouter). Keys stay strictly on your device. Tap any reply to copy it.", false);

        // Input bar
        LinearLayout inputBar = new LinearLayout(context);
        inputBar.setOrientation(LinearLayout.HORIZONTAL);
        inputBar.setGravity(Gravity.CENTER_VERTICAL);
        inputBar.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(8));
        inputBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        promptInput = new EditText(context);
        promptInput.setHint("Ask, paste text to translate or summarize...");
        promptInput.setMaxLines(4);
        promptInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        promptInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        promptInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        inBg.setCornerRadius(AndroidUtilities.dp(16));
        promptInput.setBackground(inBg);
        promptInput.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
        inputBar.addView(promptInput, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL, 0, 0, 6, 0));

        sendBtn = new TextView(context);
        sendBtn.setText("Send");
        sendBtn.setGravity(Gravity.CENTER);
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        sendBtn.setTypeface(AndroidUtilities.bold());
        sendBtn.setTextColor(Color.WHITE);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setColor(Theme.getColor(Theme.key_chats_actionBackground));
        sendBg.setCornerRadius(AndroidUtilities.dp(16));
        sendBtn.setBackground(sendBg);
        sendBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(9), AndroidUtilities.dp(14), AndroidUtilities.dp(9));
        sendBtn.setOnClickListener(v -> sendPrompt());
        inputBar.addView(sendBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        root.addView(inputBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        return fragmentView;
    }

    private void updateTitle() {
        if (actionBar != null) {
            actionBar.setTitle("AI · " + PersonalTweaks.getAiProviderName());
        }
    }

    private TextView makeChip(Context context, String label, boolean selected, View.OnClickListener onClick) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        styleChip(tv, selected, context);
        tv.setOnClickListener(onClick);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = AndroidUtilities.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void styleChip(TextView tv, boolean selected, Context context) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AndroidUtilities.dp(12));
        if (selected) {
            bg.setColor(Theme.getColor(Theme.key_chats_actionBackground));
            tv.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        }
        tv.setBackground(bg);
    }

    private void addBubble(Context context, String text, boolean isUser) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        tv.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(9), AndroidUtilities.dp(12), AndroidUtilities.dp(9));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AndroidUtilities.dp(14));
        if (isUser) {
            bg.setColor(Theme.getColor(Theme.key_chats_actionBackground));
            tv.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        }
        tv.setBackground(bg);
        tv.setOnClickListener(v -> {
            AndroidUtilities.addToClipboard(text);
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = isUser ? Gravity.END : Gravity.START;
        lp.bottomMargin = AndroidUtilities.dp(8);
        if (isUser) lp.leftMargin = AndroidUtilities.dp(40);
        else lp.rightMargin = AndroidUtilities.dp(40);
        messagesContainer.addView(tv, lp);
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void showConfigDialog() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        layout.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText keyInput = new EditText(ctx);
        keyInput.setHint("Paste API Key (" + PersonalTweaks.getAiProviderName() + ")");
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyInput.setText(PersonalTweaks.getAiApiKey());
        keyInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        keyInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));

        EditText modelInput = new EditText(ctx);
        modelInput.setHint("Model (default: " + PersonalTweaks.getAiDefaultModel() + ")");
        modelInput.setSingleLine(true);
        modelInput.setText(PersonalTweaks.getAiEffectiveModel());
        modelInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        modelInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));

        layout.addView(keyInput);
        layout.addView(modelInput);

        showDialog(new AlertDialog.Builder(ctx)
                .setTitle("BYOK AI Config · " + PersonalTweaks.getAiProviderName())
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    PersonalTweaks.setAiApiKey(keyInput.getText().toString());
                    PersonalTweaks.setAiModel(modelInput.getText().toString());
                    Toast.makeText(ctx, "Saved locally on device", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .create());
    }

    private void sendPrompt() {
        Context ctx = getContext();
        if (busy || ctx == null || promptInput == null) return;
        String apiKey = PersonalTweaks.getAiApiKey();
        if (TextUtils.isEmpty(apiKey)) {
            showConfigDialog();
            return;
        }
        String raw = promptInput.getText().toString().trim();
        if (TextUtils.isEmpty(raw)) return;
        promptInput.setText("");
        AndroidUtilities.hideKeyboard(promptInput);

        String finalPrompt;
        switch (activeMode) {
            case 1:
                finalPrompt = "Translate the following Persian text into natural, accurate English. Output only the translation:\n\n" + raw;
                break;
            case 2:
                finalPrompt = "Translate the following English text into natural, fluent Persian. Output only the translation:\n\n" + raw;
                break;
            case 3:
                finalPrompt = "Summarize the following text concisely in bullet points (same language as input):\n\n" + raw;
                break;
            case 4:
                finalPrompt = "Rewrite and polish the following message to be clear, natural, and professional (same language as input). Output only the rewritten message:\n\n" + raw;
                break;
            default:
                finalPrompt = raw;
                break;
        }

        addBubble(ctx, raw, true);
        busy = true;
        sendBtn.setText("…");

        final String endpoint = PersonalTweaks.getAiEndpoint();
        final String model = PersonalTweaks.getAiEffectiveModel();

        Utilities.globalQueue.postRunnable(() -> {
            String result;
            HttpURLConnection conn = null;
            try {
                JSONObject payload = new JSONObject();
                payload.put("model", model);
                JSONArray msgs = new JSONArray();
                JSONObject m = new JSONObject();
                m.put("role", "user");
                m.put("content", finalPrompt);
                msgs.put(m);
                payload.put("messages", msgs);

                conn = (HttpURLConnection) new URL(endpoint).openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                StringBuilder sb = new StringBuilder();
                if (is != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line);
                        }
                    }
                }
                if (code >= 200 && code < 300) {
                    JSONObject resp = new JSONObject(sb.toString());
                    result = resp.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")
                            .trim();
                } else {
                    result = "API Error (" + code + "): " + sb.toString();
                }
            } catch (Throwable e) {
                result = "Network error: " + e.getMessage();
            } finally {
                if (conn != null) conn.disconnect();
            }

            final String finalResult = result;
            AndroidUtilities.runOnUIThread(() -> {
                busy = false;
                if (sendBtn != null) sendBtn.setText("Send");
                if (getContext() != null && messagesContainer != null) {
                    addBubble(getContext(), finalResult, false);
                }
            });
        });
    }
}
