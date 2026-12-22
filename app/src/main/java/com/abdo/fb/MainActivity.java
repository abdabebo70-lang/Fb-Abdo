package com.abdo.fb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {

    // ============================================================
    // إعدادات التحديث وقناة التلجرام (عدل هنا فقط)
    // ============================================================
    // رقم النسخة الحالية (زوده كل ما تنزل تحديث جديد)
    private static final int CURRENT_APP_VERSION = 1;

    // اسم قناتك على تلجرام بدون @ وبدون رابط
    private static final String TELEGRAM_CHANNEL_USERNAME = "YOUR_CHANNEL_USERNAME";

    // رابط القناة اللي هيتفتح للمستخدم
    private static final String TELEGRAM_CHANNEL_URL =
            "https://t.me/" + TELEGRAM_CHANNEL_USERNAME;

    // رابط فحص آخر بوستات القناة (تلقائي)
    private static final String TELEGRAM_PREVIEW_URL =
            "https://t.me/s/" + TELEGRAM_CHANNEL_USERNAME;

    private static final String HOME_URL = "https://www.facebook.com/";
    private static final String LOGIN_URL = "https://www.facebook.com/login";
    private static final String SECURITY_URL = "https://www.facebook.com/settings?tab=security";
    private static final String BOT_URL = "https://t.me/Opop4371_bot";
    private static final String DEVELOPER_WHATSAPP = "https://wa.me/201102375386";

    private static final int FILE_CHOOSER_REQUEST_CODE = 1001;

    private static final String WELCOME_MESSAGE =
            "صلي علي محمد 🤍\n\n" +
            "اللهم صلِّ وسلم وبارك على سيدنا محمد، " +
            "وعلى آله وصحبه أجمعين.\n\n" +
            "شكراً لاستخدامك تطبيق Fb Abdo ❤️";

    private WebView web;
    private ProgressBar progress;

    private LinearLayout root;
    private LinearLayout header;
    private LinearLayout navigation;

    private TextView subtitle;

    private boolean darkMode = true;
    private boolean cookiesEnabled = true;

    private MediaPlayer welcomePlayer;
    private ValueCallback<Uri[]> filePathCallback;

    private final int BLUE = Color.rgb(24, 119, 242);
    private final int BAR_COLOR = Color.rgb(14, 24, 44);
    private final int TILE_COLOR = Color.rgb(28, 46, 82);
    private final int TILE_BORDER = Color.rgb(70, 110, 170);
    private final int DARK_PANEL = Color.rgb(10, 16, 26);

    private SharedPreferences prefs;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("FbAbdo", MODE_PRIVATE);

        darkMode = prefs.getBoolean("dark", true);
        cookiesEnabled = prefs.getBoolean("cookies", true);

        CookieManager.getInstance().setAcceptCookie(cookiesEnabled);

        createInterface();

        CookieManager.getInstance().setAcceptThirdPartyCookies(
                web, cookiesEnabled
        );

        if (savedInstanceState != null) {
            if (web.restoreState(savedInstanceState) == null) {
                web.loadUrl(HOME_URL);
            }
        } else {
            web.loadUrl(HOME_URL);
        }

        // فحص التحديثات أول ما التطبيق يفتح
        checkForAppUpdate();

        showWelcomeDialogIfNeeded();
    }

    // ============================================================
    // نظام التحديث الإجباري من قناة التلجرام
    // ============================================================
    private void checkForAppUpdate() {
        new Thread(() -> {
            try {
                URL url = new URL(TELEGRAM_PREVIEW_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36"
                );

                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    conn.disconnect();
                    return;
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder html = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    html.append(line);
                }
                reader.close();
                conn.disconnect();

                // البحث عن آخر رقم نسخة مكتوب في القناة بالشكل #v2 أو #v3 ...
                Pattern pattern = Pattern.compile("#v(\\d+)", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(html.toString());

                int latestVersion = CURRENT_APP_VERSION;
                while (matcher.find()) {
                    try {
                        int found = Integer.parseInt(matcher.group(1));
                        if (found > latestVersion) {
                            latestVersion = found;
                        }
                    } catch (Exception ignored) {
                    }
                }

                if (latestVersion > CURRENT_APP_VERSION) {
                    runOnUiThread(this::showForceUpdateDialog);
                }

            } catch (Exception ignored) {
                // لو مفيش نت أو حصل خطأ يكمل التطبيق عادي
            }
        }).start();
    }

    private void showForceUpdateDialog() {
        if (isFinishing()) return;

        new AlertDialog.Builder(this)
                .setTitle("تحديث إجباري 🔄")
                .setMessage(
                        "يوجد إصدار جديد من تطبيق Fb Abdo.\n\n" +
                        "يرجى التحديث إلى أحدث نسخة من قناة التلجرام للاستمرار في استخدام التطبيق."
                )
                .setCancelable(false)
                .setPositiveButton("الانتقال لقناة التلجرام", (dialog, which) -> {
                    try {
                        Intent intent = new Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(TELEGRAM_CHANNEL_URL)
                        );
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(
                                MainActivity.this,
                                "تعذر فتح التلجرام",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                    // إعادة عرض الرسالة لو رجع للتطبيق بدون تحديث
                    showForceUpdateDialog();
                })
                .show();
    }

    // ============================================================
    // رسالة الترحيب "صلي علي محمد" - مرة واحدة كل يوم
    // ============================================================
    private void showWelcomeDialogIfNeeded() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = sdf.format(new Date());

        String lastShownDate = prefs.getString("last_welcome_date", "");

        if (today.equals(lastShownDate)) {
            return;
        }

        prefs.edit().putString("last_welcome_date", today).apply();

        playWelcomeSound();

        new AlertDialog.Builder(this)
                .setTitle("صلي علي محمد")
                .setMessage(WELCOME_MESSAGE)
                .setCancelable(false)
                .setPositiveButton("حسناً 👍", (dialog, which) -> {
                    stopWelcomeSound();
                })
                .show();
    }

    private void playWelcomeSound() {
        try {
            int resId = getResources().getIdentifier(
                    "welcome_sound", "raw", getPackageName()
            );
            if (resId != 0) {
                welcomePlayer = MediaPlayer.create(this, resId);
                if (welcomePlayer != null) {
                    welcomePlayer.start();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void stopWelcomeSound() {
        try {
            if (welcomePlayer != null) {
                if (welcomePlayer.isPlaying()) {
                    welcomePlayer.stop();
                }
                welcomePlayer.release();
                welcomePlayer = null;
            }
        } catch (Exception ignored) {
        }
    }

    private void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(DARK_PANEL);

        root.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        View topSpace = new View(this);
        topSpace.setBackgroundColor(DARK_PANEL);
        root.addView(topSpace, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(40)
        ));

        header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(6), dp(8), dp(6), dp(8));
        header.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        header.setBackground(createHeaderBackground());

        LinearLayout leftControls = new LinearLayout(this);
        leftControls.setOrientation(LinearLayout.HORIZONTAL);
        leftControls.setGravity(Gravity.CENTER);
        leftControls.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        LinearLayout rightControls = new LinearLayout(this);
        rightControls.setOrientation(LinearLayout.HORIZONTAL);
        rightControls.setGravity(Gravity.CENTER);
        rightControls.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        View idButton = makeHeaderTile("🆔", "ID");
        View botButton = makeHeaderTile("🤖", "Bot");
        View clearButton = makeHeaderTile("🗑️", "السلة");
        View cookiesButton = makeHeaderTile("🍪", "الكوكيز");

        leftControls.addView(idButton, headerTileParams());
        leftControls.addView(botButton, headerTileParams());
        rightControls.addView(clearButton, headerTileParams());
        rightControls.addView(cookiesButton, headerTileParams());

        idButton.setOnClickListener(v -> copyFacebookId());
        botButton.setOnClickListener(v -> openBot());
        clearButton.setOnClickListener(v -> confirmClearBrowsingData());
        cookiesButton.setOnClickListener(v -> copyCookies());

        LinearLayout title = new LinearLayout(this);
        title.setOrientation(LinearLayout.HORIZONTAL);
        title.setGravity(Gravity.CENTER);
        title.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        addTitleLetter(title, "F", Color.rgb(255, 95, 115));
        addTitleLetter(title, "b", Color.rgb(255, 190, 75));
        addTitleLetter(title, " ", Color.WHITE);
        addTitleLetter(title, "A", Color.rgb(75, 190, 255));
        addTitleLetter(title, "b", Color.rgb(100, 225, 155));
        addTitleLetter(title, "d", Color.rgb(190, 145, 255));
        addTitleLetter(title, "o", Color.rgb(255, 130, 190));

        header.addView(leftControls, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(60)
        ));

        header.addView(title, new LinearLayout.LayoutParams(
                0, dp(60), 1
        ));

        header.addView(rightControls, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(60)
        ));

        root.addView(header);

        subtitle = new TextView(this);
        subtitle.setText("متصفح فيسبوك الخاص بك");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.rgb(200, 220, 255));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(dp(10), dp(10), dp(10), dp(10));
        subtitle.setBackgroundColor(DARK_PANEL);

        root.addView(subtitle);

        progress = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal
        );
        progress.setMax(100);
        progress.setProgressTintList(
                android.content.res.ColorStateList.valueOf(BLUE)
        );
        root.addView(progress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)
        ));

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
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        settings.setUserAgentString(
                "Mozilla/5.0 (Linux; Android 13; SM-G991B) " +
                "AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/120.0.0.0 Mobile Safari/537.36"
        );

        web.setBackgroundColor(Color.WHITE);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(cookiesEnabled);
        cookieManager.setAcceptThirdPartyCookies(web, cookiesEnabled);

        web.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null) return false;

                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                    } catch (Exception ignored) {
                    }
                    return true;
                }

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
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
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
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                CookieManager.getInstance().flush();
                progress.setVisibility(View.GONE);
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(
                        newProgress < 100 ? View.VISIBLE : View.GONE
                );
            }

            @Override
            public boolean onShowFileChooser(
                    WebView webView,
                    ValueCallback<Uri[]> filePathCallback,
                    FileChooserParams fileChooserParams) {

                if (MainActivity.this.filePathCallback != null) {
                    MainActivity.this.filePathCallback.onReceiveValue(null);
                }
                MainActivity.this.filePathCallback = filePathCallback;

                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");

                if (fileChooserParams != null &&
                        fileChooserParams.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE) {
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                }

                Intent chooser = Intent.createChooser(intent, "اختر صورة");

                try {
                    startActivityForResult(chooser, FILE_CHOOSER_REQUEST_CODE);
                    return true;
                } catch (Exception e) {
                    MainActivity.this.filePathCallback = null;
                    Toast.makeText(
                            MainActivity.this,
                            "لا يوجد تطبيق لاختيار الصور",
                            Toast.LENGTH_SHORT
                    ).show();
                    return false;
                }
            }
        });

        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        navigation = new LinearLayout(this);
        navigation.setOrientation(LinearLayout.HORIZONTAL);
        navigation.setGravity(Gravity.CENTER);
        navigation.setPadding(dp(8), dp(12), dp(8), dp(12));
        navigation.setBackground(createNavBackground());

        Button developer = makeButton("👨‍💻  المطور");
        Button home = makeButton("⌂  الرئيسية");
        Button refresh = makeButton("⟳  تحديث");
        Button twoFa = makeButton("🔐  2FA");

        navigation.addView(developer, buttonParams());
        navigation.addView(home, buttonParams());
        navigation.addView(refresh, buttonParams());
        navigation.addView(twoFa, buttonParams());

        developer.setOnClickListener(v -> openDeveloperWhatsApp());
        home.setOnClickListener(v -> web.loadUrl(HOME_URL));
        refresh.setOnClickListener(v -> web.reload());
        twoFa.setOnClickListener(v -> openTwoFactorSettings());

        root.addView(navigation);

        setContentView(root);
        applyTheme();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FILE_CHOOSER_REQUEST_CODE) {
            if (filePathCallback == null) return;

            Uri[] results = null;

            if (resultCode == Activity.RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    ClipData clipData = data.getClipData();
                    int count = clipData.getItemCount();
                    List<Uri> uris = new ArrayList<>();
                    for (int i = 0; i < count; i++) {
                        Uri uri = clipData.getItemAt(i).getUri();
                        if (uri != null) {
                            uris.add(uri);
                        }
                    }
                    if (!uris.isEmpty()) {
                        results = uris.toArray(new Uri[0]);
                    }
                } else if (data.getData() != null) {
                    results = new Uri[]{data.getData()};
                }
            }

            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    private GradientDrawable createHeaderBackground() {
        GradientDrawable shape = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.rgb(16, 28, 52),
                        Color.rgb(22, 40, 74),
                        Color.rgb(16, 28, 52)
                }
        );
        shape.setCornerRadius(dp(0));
        return shape;
    }

    private GradientDrawable createNavBackground() {
        GradientDrawable shape = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.rgb(16, 28, 52),
                        Color.rgb(22, 40, 74),
                        Color.rgb(16, 28, 52)
                }
        );
        shape.setStroke(dp(1), Color.rgb(50, 90, 150));
        return shape;
    }

    private GradientDrawable createTileBackground() {
        GradientDrawable shape = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        Color.rgb(38, 62, 110),
                        Color.rgb(22, 38, 70)
                }
        );
        shape.setCornerRadius(dp(14));
        shape.setStroke(dp(1), TILE_BORDER);
        return shape;
    }

    private View makeHeaderTile(String emoji, String label) {

        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(2), dp(2), dp(2), dp(2));
        tile.setBackground(createTileBackground());
        tile.setClickable(true);
        tile.setFocusable(true);
        tile.setContentDescription(label);
        tile.setElevation(dp(3));

        TextView icon = new TextView(this);
        icon.setText(emoji);
        icon.setTextSize(22);
        icon.setGravity(Gravity.CENTER);

        TextView caption = new TextView(this);
        caption.setText(label);
        caption.setTextColor(Color.WHITE);
        caption.setTextSize(11);
        caption.setTypeface(Typeface.DEFAULT_BOLD);
        caption.setGravity(Gravity.CENTER);
        caption.setSingleLine(true);

        tile.addView(icon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(30)
        ));

        tile.addView(caption, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(18)
        ));

        return tile;
    }

    private LinearLayout.LayoutParams headerTileParams() {
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(52), dp(56));
        params.setMargins(dp(3), 0, dp(3), 0);
        return params;
    }

    private void addTitleLetter(
            LinearLayout title,
            String letter,
            int color) {

        TextView part = new TextView(this);
        part.setText(letter);
        part.setTextColor(color);
        part.setTextSize(30);
        part.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        part.setGravity(Gravity.CENTER);
        part.setShadowLayer(dp(4), 0, dp(2), Color.rgb(0, 0, 0));

        title.addView(part, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(60)
        ));
    }

    private Button makeButton(String text) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setPadding(dp(4), 0, dp(4), 0);
        button.setTextColor(Color.WHITE);
        button.setBackground(createTileBackground());
        button.setElevation(dp(4));

        return button;
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(56), 1);
        params.setMargins(dp(4), 0, dp(4), 0);
        return params;
    }

    private boolean isFacebookUrl(String url) {
        if (url == null || url.isEmpty()) return false;

        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();

            if (host == null) return false;

            host = host.toLowerCase();

            return host.equals("facebook.com")
                    || host.endsWith(".facebook.com")
                    || host.equals("fb.com")
                    || host.endsWith(".fb.com");
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isLoggedIn() {
        try {
            CookieManager manager = CookieManager.getInstance();
            manager.flush();

            String cookies = manager.getCookie("https://www.facebook.com");

            if (cookies == null || cookies.isEmpty()) {
                return false;
            }

            boolean hasCUser = cookies.contains("c_user=");
            boolean hasXs = cookies.contains("xs=");

            return hasCUser && hasXs;

        } catch (Exception e) {
            return false;
        }
    }

    private void copyToClipboard(String label, String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(
                Context.CLIPBOARD_SERVICE
        );
        ClipData clip = ClipData.newPlainText(label, text);
        clipboard.setPrimaryClip(clip);
    }

    private String getCUserFromCookies() {
        try {
            CookieManager manager = CookieManager.getInstance();
            manager.flush();

            String cookies = manager.getCookie("https://www.facebook.com");

            if (cookies == null || cookies.isEmpty()) return null;

            Matcher matcher = Pattern.compile("c_user=(\\d+)").matcher(cookies);

            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void copyFacebookId() {
        if (web == null) return;

        if (!isLoggedIn()) {
            Toast.makeText(
                    this,
                    "يرجى تسجيل الدخول إلى حسابك أولاً",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String id = getCUserFromCookies();

        if (id != null && !id.isEmpty()) {
            copyToClipboard("Facebook ID", id);
            Toast.makeText(
                    this,
                    "تم نسخ الـ ID: " + id,
                    Toast.LENGTH_LONG
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "تعذر استخراج الـ ID من الحساب",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void openBot() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(BOT_URL));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح البوت", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmClearBrowsingData() {
        new AlertDialog.Builder(this)
                .setTitle("مسح بيانات التصفح")
                .setMessage("هل أنت متأكد من مسح الكوكيز والكاش وبيانات الجلسة؟ سيتم تسجيل الخروج من الحساب.")
                .setPositiveButton("مسح", (dialog, which) -> clearBrowsingData())
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void clearBrowsingData() {
        try {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.removeAllCookies(null);
            cookieManager.flush();

            WebStorage.getInstance().deleteAllData();

            if (web != null) {
                web.clearCache(true);
                web.clearHistory();
                web.clearFormData();
                web.loadUrl(HOME_URL);
            }

            Toast.makeText(this, "تم مسح البيانات بنجاح", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "حدث خطأ أثناء المسح", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyCookies() {
        try {
            CookieManager manager = CookieManager.getInstance();
            manager.flush();

            String cookies = manager.getCookie("https://www.facebook.com");

            if (cookies == null || cookies.isEmpty()) {
                Toast.makeText(
                        this,
                        "لا توجد كوكيز متاحة حالياً",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            copyToClipboard("Facebook Cookies", cookies);
            Toast.makeText(
                    this,
                    "تم نسخ الكوكيز بنجاح",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Toast.makeText(this, "تعذر نسخ الكوكيز", Toast.LENGTH_SHORT).show();
        }
    }

    private void openDeveloperWhatsApp() {
        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(DEVELOPER_WHATSAPP)
            );
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح واتساب", Toast.LENGTH_SHORT).show();
        }
    }

    private void openTwoFactorSettings() {
        if (web != null) {
            web.loadUrl(SECURITY_URL);
        }
    }

    private void applyTheme() {
        if (root != null) {
            root.setBackgroundColor(darkMode ? DARK_PANEL : Color.WHITE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) {
            web.saveState(outState);
        }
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
    protected void onDestroy() {
        stopWelcomeSound();
        if (web != null) {
            web.destroy();
        }
        super.onDestroy();
    }
}
