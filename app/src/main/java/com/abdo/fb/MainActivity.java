package com.abdo.fb;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String HOME_URL =
            "https://www.facebook.com/";

    private static final String TWO_FA_URL =
            "https://www.facebook.com/security/2fac/setup/intro";

    private static final String BOT_URL =
            "https://t.me/Opop4371_bot";

    private WebView web;
    private ProgressBar progress;

    private LinearLayout root;
    private LinearLayout header;
    private LinearLayout navigation;
    private LinearLayout leftControls;
    private LinearLayout rightControls;

    private TextView subtitle;
    private TextView title;

    private boolean darkMode = false;
    private boolean cookiesEnabled = true;

    private final int BLUE = Color.rgb(24, 119, 242);

    // ألوان التصميم
    private final int BAR_DARK =
            Color.rgb(13, 27, 54);

    private final int BAR_LIGHT =
            Color.rgb(25, 51, 88);

    private final int TILE_DARK =
            Color.rgb(25, 43, 70);

    private final int TILE_LIGHT =
            Color.rgb(37, 59, 91);

    private final int LIGHT_BACKGROUND =
            Color.rgb(245, 247, 250);

    private final int DARK_PANEL =
            Color.rgb(20, 29, 44);

    private SharedPreferences prefs;

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
                "FbAbdo", MODE_PRIVATE
        );

        darkMode = prefs.getBoolean("dark", false);
        cookiesEnabled = prefs.getBoolean("cookies", true);

        CookieManager.getInstance()
                .setAcceptCookie(cookiesEnabled);

        createInterface();

        CookieManager.getInstance()
                .setAcceptThirdPartyCookies(
                        web, cookiesEnabled
                );

        if (savedInstanceState != null) {

            if (web.restoreState(savedInstanceState) == null) {
                web.loadUrl(HOME_URL);
            }

        } else {

            web.loadUrl(HOME_URL);
        }
    }

    private void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        root.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );

        // =========================
        // TOP SPACING
        // =========================

        View topSpace = new View(this);

        root.addView(
                topSpace,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(7)
                )
        );

        // =========================
        // HEADER
        // =========================

        header = new LinearLayout(this);

        header.setOrientation(
                LinearLayout.HORIZONTAL
        );

        header.setGravity(
                Gravity.CENTER_VERTICAL
        );

        header.setPadding(
                dp(5), dp(4), dp(5), dp(4)
        );

        header.setLayoutDirection(
                View.LAYOUT_DIRECTION_LTR
        );

        header.setBackground(createBarBackground());

        // LEFT CONTROLS

        leftControls = new LinearLayout(this);

        leftControls.setOrientation(
                LinearLayout.HORIZONTAL
        );

        leftControls.setGravity(Gravity.CENTER);

        leftControls.setLayoutDirection(
                View.LAYOUT_DIRECTION_LTR
        );

        View darkButton =
                makeHeaderTile(
                        "🌙",
                        "داكن",
                        Color.rgb(100, 190, 255)
                );

        View botButton =
                makeHeaderTile(
                        "🤖",
                        "Bot",
                        Color.rgb(75, 220, 175)
                );

        leftControls.addView(
                darkButton, headerTileParams()
        );

        leftControls.addView(
                botButton, headerTileParams()
        );

        darkButton.setOnClickListener(
                v -> toggleDarkMode()
        );

        botButton.setOnClickListener(
                v -> openBot()
        );

        // CENTER TITLE

        title = new TextView(this);

        SpannableString coloredTitle =
                new SpannableString("Fb Abdo");

        int[] titleColors = {
                Color.rgb(255, 105, 125),
                Color.rgb(255, 190, 90),
                Color.rgb(255, 255, 255),
                Color.rgb(80, 190, 255),
                Color.rgb(95, 225, 170),
                Color.rgb(190, 145, 255),
                Color.rgb(255, 130, 195)
        };

        for (int i = 0; i < coloredTitle.length(); i++) {

            int color = titleColors[i];

            coloredTitle.setSpan(
                    new ForegroundColorSpan(color),
                    i,
                    i + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }

        title.setText(coloredTitle);

        title.setTextSize(23);

        title.setTypeface(
                Typeface.create(
                        "sans-serif",
                        Typeface.BOLD
                )
        );

        title.setGravity(Gravity.CENTER);

        title.setSingleLine(true);

        // RIGHT CONTROLS

        rightControls = new LinearLayout(this);

        rightControls.setOrientation(
                LinearLayout.HORIZONTAL
        );

        rightControls.setGravity(Gravity.CENTER);

        rightControls.setLayoutDirection(
                View.LAYOUT_DIRECTION_LTR
        );

        View clearButton =
                makeHeaderTile(
                        "🗑️",
                        "السلة",
                        Color.rgb(255, 105, 145)
                );

        View cookiesButton =
                makeHeaderTile(
                        "🍪",
                        "الكوكيز",
                        Color.rgb(255, 190, 90)
                );

        rightControls.addView(
                clearButton, headerTileParams()
        );

        rightControls.addView(
                cookiesButton, headerTileParams()
        );

        clearButton.setOnClickListener(
                v -> confirmClearBrowsingData()
        );

        cookiesButton.setOnClickListener(
                v -> showCookiesDialog()
        );

        // HEADER LAYOUT

        header.addView(
                leftControls,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(57)
                )
        );

        header.addView(
                title,
                new LinearLayout.LayoutParams(
                        0,
                        dp(57),
                        1
                )
        );

        header.addView(
                rightControls,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(57)
                )
        );

        LinearLayout.LayoutParams headerParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(65)
                );

        headerParams.setMargins(
                dp(7), 0, dp(7), dp(5)
        );

        root.addView(header, headerParams);

        // =========================
        // SUBTITLE
        // =========================

        subtitle = new TextView(this);

        subtitle.setText(
                "متصفح فيسبوك الخاص بك"
        );

        subtitle.setTextSize(13);

        subtitle.setGravity(Gravity.CENTER);

        subtitle.setPadding(
                dp(8), dp(9), dp(8), dp(9)
        );

        root.addView(subtitle);

        // =========================
        // PROGRESS
        // =========================

        progress = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(100);

        progress.setProgressTintList(
                android.content.res.ColorStateList.valueOf(
                        BLUE
                )
        );

        root.addView(
                progress,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(3)
                )
        );

        // =========================
        // WEBVIEW
        // =========================

        web = new WebView(this);

        WebSettings settings = web.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);

        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);

        web.setBackgroundColor(Color.WHITE);

        CookieManager cookieManager =
                CookieManager.getInstance();

        cookieManager.setAcceptCookie(
                cookiesEnabled
        );

        cookieManager.setAcceptThirdPartyCookies(
                web, cookiesEnabled
        );

        web.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    String url) {

                if (url == null) return false;

                Uri uri = Uri.parse(url);

                String host = uri.getHost();

                if (host != null &&
                        (host.equalsIgnoreCase("facebook.com") ||
                         host.endsWith(".facebook.com") ||
                         host.equalsIgnoreCase("fb.com") ||
                         host.endsWith(".fb.com"))) {

                    return false;
                }

                if ("http".equalsIgnoreCase(uri.getScheme()) ||
                        "https".equalsIgnoreCase(uri.getScheme())) {

                    try {

                        startActivity(
                                new Intent(
                                        Intent.ACTION_VIEW,
                                        uri
                                )
                        );

                        return true;

                    } catch (Exception ignored) {

                        return false;
                    }
                }

                return false;
            }

            @Override
            public void onPageStarted(
                    WebView view,
                    String url,
                    android.graphics.Bitmap favicon) {

                progress.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(
                    WebView view,
                    String url) {

                super.onPageFinished(view, url);

                CookieManager.getInstance().flush();

                progress.setVisibility(View.GONE);
            }
        });

        web.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onProgressChanged(
                    WebView view,
                    int newProgress) {

                progress.setProgress(newProgress);

                progress.setVisibility(
                        newProgress < 100
                                ? View.VISIBLE
                                : View.GONE
                );
            }
        });

        root.addView(
                web,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        // =========================
        // BOTTOM NAVIGATION
        // =========================

        navigation = new LinearLayout(this);

        navigation.setOrientation(
                LinearLayout.HORIZONTAL
        );

        navigation.setGravity(Gravity.CENTER);

        navigation.setPadding(
                dp(5), dp(7), dp(5), dp(7)
        );

        navigation.setBackground(
                createBarBackground()
        );

        Button back = makeButton("‹  رجوع");
        Button home = makeButton("⌂  الرئيسية");
        Button refresh = makeButton("⟳  تحديث");
        Button twoFa = makeButton("🔐  2FA");

        navigation.addView(back, buttonParams());
        navigation.addView(home, buttonParams());
        navigation.addView(refresh, buttonParams());
        navigation.addView(twoFa, buttonParams());

        back.setOnClickListener(v -> {

            if (web != null && web.canGoBack()) {

                web.goBack();

            } else {

                Toast.makeText(
                        this,
                        "لا توجد صفحة سابقة",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        home.setOnClickListener(
                v -> web.loadUrl(HOME_URL)
        );

        refresh.setOnClickListener(
                v -> web.reload()
        );

        twoFa.setOnClickListener(
                v -> openTwoFactorSettings()
        );

        root.addView(navigation);

        setContentView(root);

        applyTheme();
    }

    // =========================
    // HEADER TILE
    // =========================

    private View makeHeaderTile(
            String emoji,
            String label,
            int accentColor) {

        LinearLayout tile = new LinearLayout(this);

        tile.setOrientation(
                LinearLayout.VERTICAL
        );

        tile.setGravity(Gravity.CENTER);

        tile.setPadding(
                dp(2), dp(3), dp(2), dp(3)
        );

        tile.setBackground(
                createHeaderTileBackground(accentColor)
        );

        tile.setClickable(true);
        tile.setFocusable(true);

        TextView icon = new TextView(this);

        icon.setText(emoji);
        icon.setTextSize(21);
        icon.setGravity(Gravity.CENTER);

        TextView caption = new TextView(this);

        caption.setText(label);
        caption.setTextColor(accentColor);
        caption.setTextSize(10);

        caption.setTypeface(
                Typeface.DEFAULT_BOLD
        );

        caption.setGravity(Gravity.CENTER);
        caption.setSingleLine(true);

        tile.addView(
                icon,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(32)
                )
        );

        tile.addView(
                caption,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(17)
                )
        );

        return tile;
    }

    private GradientDrawable createHeaderTileBackground(
            int accentColor) {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(
                darkMode
                        ? TILE_DARK
                        : TILE_LIGHT
        );

        shape.setCornerRadius(dp(15));

        shape.setStroke(
                dp(1),
                accentColor
        );

        return shape;
    }

    private LinearLayout.LayoutParams headerTileParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(49),
                        dp(53)
                );

        params.setMargins(
                dp(3), 0, dp(3), 0
        );

        return params;
    }

    // =========================
    // BAR BACKGROUND
    // =========================

    private GradientDrawable createBarBackground() {

        GradientDrawable shape = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        BAR_DARK,
                        BAR_LIGHT,
                        BAR_DARK
                }
        );

        shape.setCornerRadius(dp(13));

        return shape;
    }

    // =========================
    // BOTTOM BUTTONS
    // =========================

    private Button makeButton(String text) {

        Button button = new Button(this);

        button.setText(text);

        button.setTextSize(11);

        button.setTypeface(
                Typeface.DEFAULT_BOLD
        );

        button.setAllCaps(false);

        button.setPadding(
                dp(2), 0, dp(2), 0
        );

        button.setBackground(
                createTileBackground()
        );

        button.setElevation(dp(2));

        return button;
    }

    private GradientDrawable createTileBackground() {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(
                darkMode
                        ? TILE_DARK
                        : Color.WHITE
        );

        shape.setCornerRadius(dp(10));

        shape.setStroke(
                dp(1),
                darkMode
                        ? Color.rgb(75, 110, 155)
                        : Color.rgb(210, 220, 235)
        );

        return shape;
    }

    private LinearLayout.LayoutParams buttonParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1
                );

        params.setMargins(
                dp(3), 0, dp(3), 0
        );

        return params;
    }

    // =========================
    // CLEAR BROWSING DATA
    // =========================

    private void confirmClearBrowsingData() {

        new AlertDialog.Builder(this)

                .setTitle("مسح بيانات التصفح")

                .setMessage(
                        "سيتم مسح ذاكرة التخزين المؤقت وسجل الرجوع فقط. لن يتم حذف الكوكيز أو تسجيل الدخول."
                )

                .setNegativeButton("إلغاء", null)

                .setPositiveButton(
                        "مسح",
                        (dialog, which) -> {

                            if (web != null) {

                                web.clearCache(true);
                                web.clearHistory();
                                web.clearFormData();
                            }

                            Toast.makeText(
                                    this,
                                    "تم مسح بيانات التصفح مع الاحتفاظ بتسجيل الدخول",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                )

                .show();
    }

    // =========================
    // COOKIES
    // =========================

    private void showCookiesDialog() {

        String message = cookiesEnabled
                ? "الكوكيز مفعّلة. تعطيلها قد يؤثر على تسجيل الدخول."
                : "الكوكيز معطّلة. تفعيلها يساعد على الاحتفاظ بتسجيل الدخول.";

        new AlertDialog.Builder(this)

                .setTitle("التحكم في الكوكيز 🍪")

                .setMessage(message)

                .setNegativeButton("إلغاء", null)

                .setPositiveButton(
                        cookiesEnabled
                                ? "تعطيل الكوكيز"
                                : "تفعيل الكوكيز",

                        (dialog, which) -> {

                            cookiesEnabled = !cookiesEnabled;

                            prefs.edit()
                                    .putBoolean(
                                            "cookies",
                                            cookiesEnabled
                                    )
                                    .apply();

                            CookieManager manager =
                                    CookieManager.getInstance();

                            manager.setAcceptCookie(
                                    cookiesEnabled
                            );

                            if (web != null) {

                                manager.setAcceptThirdPartyCookies(
                                        web,
                                        cookiesEnabled
                                );
                            }

                            Toast.makeText(
                                    this,
                                    cookiesEnabled
                                            ? "تم تفعيل الكوكيز"
                                            : "تم تعطيل قبول الكوكيز الجديدة",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                )

                .show();
    }

    // =========================
    // DARK MODE
    // =========================

    private void toggleDarkMode() {

        darkMode = !darkMode;

        prefs.edit()
                .putBoolean("dark", darkMode)
                .apply();

        applyTheme();
    }

    private void applyTheme() {

        if (root == null) return;

        int background = darkMode
                ? DARK_PANEL
                : Color.WHITE;

        int panel = darkMode
                ? DARK_PANEL
                : LIGHT_BACKGROUND;

        int text = darkMode
                ? Color.WHITE
                : Color.rgb(35, 39, 45);

        root.setBackgroundColor(background);

        header.setBackground(createBarBackground());

        navigation.setBackground(createBarBackground());

        if (subtitle != null) {

            subtitle.setBackgroundColor(panel);

            subtitle.setTextColor(text);
        }

        updateHeaderTiles(leftControls);
        updateHeaderTiles(rightControls);

        for (int i = 0;
             i < navigation.getChildCount();
             i++) {

            View child = navigation.getChildAt(i);

            if (child instanceof Button) {

                Button button = (Button) child;

                button.setTextColor(
                        darkMode
                                ? Color.WHITE
                                : BLUE
                );

                button.setBackground(
                        createTileBackground()
                );
            }
        }
    }

    private void updateHeaderTiles(LinearLayout controls) {

        if (controls == null) return;

        for (int i = 0; i < controls.getChildCount(); i++) {

            View tile = controls.getChildAt(i);

            if (tile instanceof LinearLayout) {

                LinearLayout layout = (LinearLayout) tile;

                TextView caption =
                        (TextView) layout.getChildAt(1);

                int accent = Color.WHITE;

                String label = caption.getText().toString();

                if (label.equals("داكن")) {
                    accent = Color.rgb(100, 190, 255);
                } else if (label.equals("Bot")) {
                    accent = Color.rgb(75, 220, 175);
                } else if (label.equals("السلة")) {
                    accent = Color.rgb(255, 105, 145);
                } else if (label.equals("الكوكيز")) {
                    accent = Color.rgb(255, 190, 90);
                }

                layout.setBackground(
                        createHeaderTileBackground(accent)
                );
            }
        }
    }

    // =========================
    // BOT
    // =========================

    private void openBot() {

        try {

            startActivity(
                    new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(BOT_URL)
                    )
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "تعذر فتح Telegram أو رابط البوت",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =========================
    // TWO FACTOR
    // =========================

    private void openTwoFactorSettings() {

        new AlertDialog.Builder(this)

                .setTitle("المصادقة الثنائية 2FA")

                .setMessage(
                        "سيتم فتح إعدادات الأمان الرسمية في فيسبوك. أكمل الإعداد بنفسك داخل فيسبوك."
                )

                .setNegativeButton("إلغاء", null)

                .setPositiveButton(
                        "فتح إعدادات 2FA",
                        (dialog, which) ->
                                web.loadUrl(TWO_FA_URL)
                )

                .show();
    }

    // =========================
    // SAVE STATE
    // =========================

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        if (web != null) {
            web.saveState(outState);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {

        if (web != null && web.canGoBack()) {

            web.goBack();

        } else {

            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {

        if (web != null) {

            CookieManager.getInstance().flush();

            web.onPause();
        }

        super.onPause();
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (web != null) {
            web.onResume();
        }
    }

    @Override
    protected void onDestroy() {

        if (web != null) {

            CookieManager.getInstance().flush();

            web.destroy();

            web = null;
        }

        super.onDestroy();
    }
}
