package com.abdo.fb;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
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

    private final int BLUE = Color.rgb(24, 119, 242);
    private final int DARK = Color.rgb(22, 29, 38);

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);

        createInterface();

        cookies.setAcceptThirdPartyCookies(web, true);

        if (savedInstanceState != null) {
            if (web.restoreState(savedInstanceState) == null) {
                web.loadUrl("https://www.facebook.com/");
            }
        } else {
            web.loadUrl("https://www.facebook.com/");
        }
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(12), dp(16), dp(12));
        header.setBackgroundColor(DARK);

        TextView title = new TextView(this);
        title.setText("FB ABDO");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);

        header.addView(title, new LinearLayout.LayoutParams(
                0, dp(52), 1
        ));

        TextView logo = new TextView(this);
        logo.setText("f");
        logo.setTextSize(35);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setTextColor(BLUE);
        logo.setGravity(Gravity.CENTER);
        logo.setBackgroundColor(Color.WHITE);

        header.addView(logo, new LinearLayout.LayoutParams(
                dp(48), dp(48)
        ));

        root.addView(header);

        // Subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("متصفح فيسبوك الخاص بك");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(dp(8), dp(10), dp(8), dp(10));

        root.addView(subtitle);

        // Progress
        progress = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(100);
        progress.setProgress(0);

        root.addView(progress, new LinearLayout.LayoutParams(
                -1, dp(3)
        ));

        // Navigation buttons
        LinearLayout navigation = new LinearLayout(this);
        navigation.setOrientation(LinearLayout.HORIZONTAL);
        navigation.setGravity(Gravity.CENTER);
        navigation.setPadding(dp(5), dp(6), dp(5), dp(6));
        navigation.setBackgroundColor(Color.rgb(245, 247, 250));

        Button back = new Button(this);
        back.setText("رجوع");
        back.setAllCaps(false);

        Button home = new Button(this);
        home.setText("الرئيسية");
        home.setAllCaps(false);

        Button refresh = new Button(this);
        refresh.setText("تحديث");
        refresh.setAllCaps(false);

        Button help = new Button(this);
        help.setText("2FA");
        help.setAllCaps(false);

        navigation.addView(back, new LinearLayout.LayoutParams(
                0, dp(45), 1
        ));

        navigation.addView(home, new LinearLayout.LayoutParams(
                0, dp(45), 1
        ));

        navigation.addView(refresh, new LinearLayout.LayoutParams(
                0, dp(45), 1
        ));

        navigation.addView(help, new LinearLayout.LayoutParams(
                0, dp(45), 1
        ));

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

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance()
                .setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, String url) {
                return false;
            }

            @Override
            public void onPageFinished(
                    WebView view, String url) {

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

        root.addView(web, new LinearLayout.LayoutParams(
                -1, 0, 1
        ));

        // Button actions
        back.setOnClickListener(v -> {

            if (web.canGoBack()) {
                web.goBack();
            } else {
                Toast.makeText(
                        this,
                        "لا توجد صفحة سابقة",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        home.setOnClickListener(v -> {
            web.loadUrl("https://www.facebook.com/");
        });

        refresh.setOnClickListener(v -> {
            web.reload();
        });

        help.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("المصادقة الثنائية 2FA")
                    .setMessage(
                            "يمكنك استخدام هذه المساعدة " +
                            "لإعداد المصادقة الثنائية لحسابك.\n\n" +
                            "افتح إعدادات الأمان في فيسبوك، " +
                            "واتبع خطوات إعداد المصادقة الثنائية.\n\n" +
                            "أدخل رموز التحقق بنفسك داخل " +
                            "صفحة فيسبوك الرسمية."
                    )
                    .setPositiveButton("حسناً", null)
                    .show();
        });

        setContentView(root);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        if (web != null) {
            web.saveState(outState);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (web != null) {
            CookieManager.getInstance().flush();
            web.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (web != null) {
            web.onResume();
        }
    }

    @Override
    public void onBackPressed() {

        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("FB ABDO")
                    .setMessage("هل تريد الخروج من التطبيق؟")
                    .setPositiveButton("خروج", (dialog, which) -> {
                        finish();
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        }
    }

    @Override
    protected void onDestroy() {

        if (web != null) {
            web.stopLoading();
            web.destroy();
            web = null;
        }

        super.onDestroy();
    }
}
