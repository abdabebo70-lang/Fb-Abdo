package com.abdo.fb;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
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

    private WebView web;
    private ProgressBar progress;
    private LinearLayout root;
    private LinearLayout header;
    private LinearLayout bottomBar;

    private boolean darkMode = false;
    private boolean cookiesEnabled = true;

    private final int BLUE = Color.rgb(24, 119, 242);
    private final int DARK = Color.rgb(22, 29, 38);

    private SharedPreferences prefs;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("FbAbdo", MODE_PRIVATE);

        darkMode = prefs.getBoolean("dark", false);
        cookiesEnabled = prefs.getBoolean("cookies", true);

        CookieManager.getInstance().setAcceptCookie(cookiesEnabled);

        createInterface();

        CookieManager.getInstance()
                .setAcceptThirdPartyCookies(web, cookiesEnabled);

        if (savedInstanceState != null) {
            if (web.restoreState(savedInstanceState) == null) {
                web.loadUrl("https://www.facebook.com/");
            }
        } else {
            web.loadUrl("https://www.facebook.com/");
        }
    }

    private void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        // Header
        header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), dp(8), dp(12), dp(8));
        header.setBackgroundColor(DARK);

        TextView title = new TextView(this);
        title.setText("FB ABDO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);

        header.addView(title, new LinearLayout.LayoutParams(
                0, dp(48), 1
        ));

        TextView trash = new TextView(this);
        trash.setText("🗑️");
        trash.setTextSize(25);
        trash.setGravity(Gravity.CENTER);
        trash.setContentDescription("مسح بيانات التصفح");

        header.addView(trash, new LinearLayout.LayoutParams(
                dp(48), dp(48)
        ));

        trash.setOnClickListener(v -> confirmClearData());

        root.addView(header);

        // Subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("متصفح فيسبوك الخاص بك");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(dp(8), dp(9), dp(8), dp(9));

        root.addView(subtitle);

        // Progress
        progress = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(100);

        root.addView(progress, new LinearLayout.LayoutParams(
                -1, dp(3)
        ));

        // Navigation
        LinearLayout navigation = new LinearLayout(this);
        navigation.setOrientation(LinearLayout.HORIZONTAL);
        navigation.setGravity(Gravity.CENTER);
        navigation.setBackgroundColor(Color.rgb(245, 247, 250));

        Button back = makeButton("رجوع");
        Button home = makeButton("الرئيسية");
        Button refresh = makeButton("تحديث");
        Button help = makeButton("2FA");

        navigation.addView(back, buttonParams());
        navigation.addView(home, buttonParams());
        navigation.addView(refresh, buttonParams());
        navigation.addView(help, buttonParams());

        root.addView(navigation);

        // WebView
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

        CookieManager manager = CookieManager.getInstance();
        manager.setAcceptCookie(cookiesEnabled);
        manager.setAcceptThirdPartyCookies(web, cookiesEnabled);

        web.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, String url) {
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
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
