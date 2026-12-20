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
    private TextView subtitle;

    private boolean darkMode = false;
    private boolean cookiesEnabled = true;

    private final int BLUE = Color.rgb(24, 119, 242);

    // لون موحد للشريطين
    private final int BAR_COLOR = Color.rgb(48, 66, 88);

    private final int TILE_COLOR = Color.rgb(38, 53, 72);

    private final int LIGHT_BACKGROUND =
            Color.rgb(245, 247, 250);

    private final int DARK_PANEL =
            Color.rgb(31, 41, 55);

    private SharedPreferences prefs;

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("FbAbdo", MODE_PRIVATE);

        darkMode = prefs.getBoolean("dark", false);
        cookiesEnabled = prefs.getBoolean("cookies", true);

        CookieManager.getInstance()
                .setAcceptCookie(cookiesEnabled);

        createInterface();

        CookieManager.getInstance()
                .setAcceptThirdPartyCookies(web, cookiesEnabled);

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

        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // =========================
        // HEADER
        // =========================

        header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        // تقليل الحجم وإنزال الشريط قليلاً
        header.setPadding(
                dp(5), dp(6), dp(5), dp(5)
        );

        header.setLayoutDirection(
                View.LAYOUT_DIRECTION_LTR
        );

        header.setBackgroundColor(BAR_COLOR);

        LinearLayout leftControls = new LinearLayout(this);
        leftControls.setOrientation(LinearLayout.HORIZONTAL);
        leftControls.setGravity(Gravity.CENTER);
        leftControls.setLayoutDirection(
                View.LAYOUT_DIRECTION_LTR
        );

        LinearLayout rightControls = new LinearLayout(this);
        rightControls.setOrientation(LinearLayout.HORIZONTAL);
        rightControls.setGravity(Gravity.CENTER);
        rightControls.setLayoutDirection(
                View.LAYOUT_DIRECTION_LTR
        );

        // أزرار اليسار

        View darkButton =
                makeHeaderTile("🌙", "داكن");

        View botButton =
                makeHeaderTile("🤖", "Bot");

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

        // الاسم في المنتصف

        TextView title = new TextView(this);

        title.setText("FB ABDO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(21);

        title.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);

        // أزرار اليمين

        View clearButton =
                makeHeaderTile("🗑️", "السلة");

        View cookiesButton =
                makeHeaderTile("🍪", "الكوكيز");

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

        // تجميع الشريط

        header.addView(leftControls,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(53)
                ));

        header.addView(title,
                new LinearLayout.LayoutParams(
                        0,
                        dp(53),
                        1
                ));

        header.addView(rightControls,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(53)
                ));

        root.addView(header);

        // =========================
        // SUBTITLE
        // =========================

        subtitle = new TextView(this);

        subtitle.setText("متصفح فيسبوك الخاص بك");
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);

        subtitle.setPadding(
                dp(8), dp(8), dp(8), dp(8)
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
                android.content.res.ColorStateList.valueOf(BLUE)
        );

        root.addView(progress,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(3)
                ));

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

        cookieManager.setAcceptCookie(cookiesEnabled);

        cookieManager.setAcceptThirdPartyCookies(
                web, cookiesEnabled
        );

        web.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, String url) {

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
                                        Intent.ACTION_VIEW, uri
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
                    WebView view, int newProgress) {

                progress.setProgress(newProgress);

                progress.setVisibility(
                        newProgress < 100
                                ? View.VISIBLE
                                : View.GONE
                );
            }
        });

        root.addView(web,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                ));

        // =========================
        // BOTTOM NAVIGATION
        // =========================

        navigation = new LinearLayout(this);

        navigation.setOrientation(
                LinearLayout.HORIZONTAL
        );

        navigation.setGravity(Gravity.CENTER);

        navigation.setPadding(
                dp(5), dp(6), dp(5), dp(6)
        );

        // نفس لون الشريط العلوي
        navigation.setBackgroundColor(BAR_COLOR);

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
    // HEADER BUTTONS
    // =========================

    private View makeHeaderTile(
            String emoji,
            String label) {

        LinearLayout tile = new LinearLayout(this);

        tile.setOrientation(
                LinearLayout.VERTICAL
        );

        tile.setGravity(Gravity.CENTER);

        tile.setPadding(
                dp(2), dp(2), dp(2), dp(2)
        );

        tile.setBackground(
                createTileBackground()
        );

        tile.setClickable(true);
        tile.setFocusable(true);

        tile.setContentDescription(label);

        TextView icon = new TextView(this);

        icon.setText(emoji);
        icon.setTextSize(18);
        icon.setGravity(Gravity.CENTER);

        TextView caption = new TextView(this);

        caption.setText(label);
        caption.setTextColor(Color.WHITE);
        caption.setTextSize(9);
        caption.setGravity(Gravity.CENTER);
        caption.setSingleLine(true);

        tile.addView(icon,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(27)
                ));

        tile.addView(caption,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(15)
                ));

        return tile;
    }

    private LinearLayout.LayoutParams headerTileParams() {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(43),
                        dp(47)
                );

        params.setMargins(
                dp(2), 0, dp(2), 0
        );

        return params;
    }

    // =========================
    // SHARED BUTTON STYLE
    // =========================

    private GradientDrawable createTileBackground() {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(
                darkMode ? DARK_PANEL : Color.WHITE
        );

        shape.setCornerRadius(dp(5));

        shape.setStroke(
                dp(1),
                darkMode
                        ? Color.rgb(65, 80, 100)
                        : Color.rgb(220, 225, 232)
        );

        return shape;
    }

    private Button makeButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(11);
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

                .setPositiveButton("مسح",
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
                        })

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
                        })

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

        header.setBackgroundColor(BAR_COLOR);

        navigation.setBackgroundColor(BAR_COLOR);

        if (subtitle != null) {

            subtitle.setBackgroundColor(panel);

            subtitle.setTextColor(text);
        }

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
