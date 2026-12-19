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
        cookies.setAcceptThirdPartyCookies(
                nullSafeWebView(), true
        );

        createInterface();

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl("https://www.facebook.com/");
        }
    }

    private WebView nullSafeWebView() {
        return new WebView(this);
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
        subtitle.setTextColor(Color.DKGRAY
