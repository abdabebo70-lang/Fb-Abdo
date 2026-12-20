package com.abdo.fb;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {

    private static final String HOME_URL =
            "https://www.facebook.com/";

    private static final String LOGIN_URL =
            "https://www.facebook.com/login";

    private static final String SECURITY_URL =
            "https://www.facebook.com/settings?tab=security";

    private static final String BOT_URL =
            "https://t.me/Opop4371_bot";

    private static final String DEVELOPER_WHATSAPP =
            "https://wa.me/201102375386";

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

    private final int BLUE = Color.rgb(24, 119, 242);
    private final int BAR_COLOR = Color.rgb(14, 24, 44);
    private final int TILE_COLOR = Color.rgb(28, 46, 82);
    private final int TILE_BORDER = Color.rgb(70, 110, 170);
    private final int DARK_PANEL = Color.rgb(10, 16, 26);

    private SharedPreferences prefs;

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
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

        showWelcomeDialogIfNeeded();
    }

    // ============================================================
    // رسالة الترحيب "صلي علي محمد" - مرة واحدة كل يوم
    // ============================================================
    private void showWelcomeDialogIfNeeded() {

        SimpleDateFormat sdf =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = sdf.format(new Date());

        String lastShownDate = prefs.getString("last_welcome_date", "");

        if (today.equals(lastShownDate)) {
            return;
        }

        prefs.edit()
                .putString("last_welcome_date", today)
                .apply();

        // تشغيل الصوت (اختياري - إذا الملف موجود)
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

    // تشغيل الصوت من res/raw/welcome_sound.mp3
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

        // مسافة 40dp فوق الشريط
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

        // العنوان الملون: Fb Abdo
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
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);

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

    // ============ خلفيات ============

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

    // ============ دوال مساعدة ============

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

    // ============ زر ID ============

    private void copyFacebookId() {

        if (web == null) return;

        if (!isLoggedIn()) {
            Toast.makeText(this,
                    "يرجى تسجيل الدخول إلى حسابك أولاً",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String currentUrl = web.getUrl();
        String facebookId = extractIdFromUrl(currentUrl);

        if (facebookId != null) {
            copyToClipboard("Facebook ID", facebookId);
            Toast.makeText(this,
                    "تم نسخ Facebook ID: " + facebookId,
                    Toast.LENGTH_LONG).show();
            return;
        }

        String cUserId = getCUserFromCookies();
        if (cUserId != null) {
            copyToClipboard("Facebook ID", cUserId);
            Toast.makeText(this,
                    "تم نسخ Facebook ID: " + cUserId,
                    Toast.LENGTH_LONG).show();
            return;
        }

        web.evaluateJavascript(
                "(function(){" +
                "  try {" +
                "    var html = document.documentElement.innerHTML;" +
                "    var patterns = [" +
                "      /\"userID\"\\s*:\\s*\"(\\d+)\"/," +
                "      /\"profile_id\"\\s*:\\s*\"(\\d+)\"/," +
                "      /\"user_id\"\\s*:\\s*\"(\\d+)\"/," +
                "      /\"account_id\"\\s*:\\s*\"(\\d+)\"/," +
                "      /\"uid\"\\s*:\\s*\"(\\d+)\"/," +
                "      /facebook\\.com\\/profile\\.php\\?id=(\\d+)/," +
                "      /fb:\\/\\/profile\\/(\\d+)/," +
                "      /\"actor_id\"\\s*:\\s*\"(\\d+)\"/," +
                "      /\"entity_id\"\\s*:\\s*\"(\\d+)\"/," +
                "      /\"identifier\"\\s*:\\s*\"(\\d+)\"/" +
                "    ];" +
                "    for (var i=0;i<patterns.length;i++){" +
                "      var m = html.match(patterns[i]);" +
                "      if (m && m[1]) return m[1];" +
                "    }" +
                "    var metas = document.querySelectorAll('meta');" +
                "    for (var j=0;j<metas.length;j++){" +
                "      var c = metas[j].getAttribute('content') || '';" +
                "      var mm = c.match(/profile\\/(\\d+)/) || c.match(/profile\\.php\\?id=(\\d+)/);" +
                "      if (mm && mm[1]) return mm[1];" +
                "    }" +
                "    var links = document.querySelectorAll('a[href*=\"profile.php?id=\"]');" +
                "    for (var k=0;k<links.length;k++){" +
                "      var href = links[k].getAttribute('href') || '';" +
                "      var mm2 = href.match(/id=(\\d+)/);" +
                "      if (mm2 && mm2[1]) return mm2[1];" +
                "    }" +
                "  } catch(e){}" +
                "  return '';" +
                "})()",
                value -> {

                    if (value == null) {
                        Toast.makeText(this,
                                "لم يتم العثور على ID رقمي",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String id = value.replace("\"", "").trim();

                    if (id.matches("[0-9]+")) {
                        copyToClipboard("Facebook ID", id);
                        Toast.makeText(this,
                                "تم نسخ Facebook ID: " + id,
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "لم يتم العثور على ID رقمي في الصفحة الحالية",
                                Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private String extractIdFromUrl(String url) {
        try {
            if (url == null) return null;

            Uri uri = Uri.parse(url);

            String queryId = uri.getQueryParameter("id");
            if (queryId != null && queryId.matches("[0-9]+")) {
                return queryId;
            }

            String path = uri.getPath();
            if (path != null) {
                Matcher matcher = Pattern.compile(
                        "^/([0-9]+)(/.*)?$"
                ).matcher(path);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // ============ زر الكوكيز ============

    private void copyCookies() {

        if (web == null) {
            Toast.makeText(this,
                    "المتصفح غير جاهز",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isLoggedIn()) {
            Toast.makeText(this,
                    "يرجى تسجيل الدخول إلى حسابك أولاً",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String currentUrl = web.getUrl();

        if (!isFacebookUrl(currentUrl)) {
            Toast.makeText(this,
                    "يجب الدخول إلى صفحة فيسبوك أولاً لنسخ الكوكيز",
                    Toast.LENGTH_LONG).show();
            return;
        }

        CookieManager manager = CookieManager.getInstance();
        manager.flush();

        String cookies = manager.getCookie(currentUrl);

        if (cookies == null || cookies.isEmpty()) {
            cookies = manager.getCookie("https://www.facebook.com");
        }

        if (cookies == null || cookies.isEmpty()) {
            Toast.makeText(this,
                    "لا توجد كوكيز. سجّل الدخول أولاً ثم أعد المحاولة",
                    Toast.LENGTH_LONG).show();
            return;
        }

        copyToClipboard("Facebook Cookies", cookies);

        int count = cookies.split(";").length;

        Toast.makeText(this,
                "تم نسخ كوكيز الصفحة (" + count + " كوكيز)",
                Toast.LENGTH_LONG).show();
    }

    // ============ مسح البيانات والخروج ============

    private void confirmClearBrowsingData() {

        new AlertDialog.Builder(this)
                .setTitle("مسح البيانات والخروج")
                .setMessage("سيتم مسح الكوكيز وبيانات التصفح بالكامل وتسجيل خروجك من فيسبوك، ثم سيتم توجيهك لصفحة تسجيل الدخول. هل أنت متأكد؟")
                .setNegativeButton("إلغاء", null)
                .setPositiveButton("مسح وخروج", (dialog, which) -> {
                    clearAllAndLogout();
                })
                .show();
    }

    private void clearAllAndLogout() {

        try {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.removeAllCookies(null);
            cookieManager.flush();

            if (web != null) {
                web.clearCache(true);
                web.clearHistory();
                web.clearFormData();
                web.clearSslPreferences();
                WebStorage.getInstance().deleteAllData();

                web.loadUrl("about:blank");
                web.loadUrl(LOGIN_URL);
            }

            Toast.makeText(this,
                    "تم مسح جميع البيانات وتسجيل الخروج",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "حدث خطأ أثناء المسح",
                    Toast.LENGTH_LONG).show();
        }
    }

    // ============ روابط خارجية ============

    private void openBot() {
        try {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(BOT_URL)
            ));
        } catch (Exception e) {
            Toast.makeText(this,
                    "تعذر فتح Telegram",
                    Toast.LENGTH_LONG).show();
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
            Toast.makeText(this,
                    "تعذر فتح واتساب",
                    Toast.LENGTH_LONG).show();
        }
    }

    // ============ 2FA ============

    private void openTwoFactorSettings() {

        if (web == null) {
            Toast.makeText(this,
                    "المتصفح غير جاهز",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isLoggedIn()) {
            Toast.makeText(this,
                    "يرجى تسجيل الدخول إلى حسابك أولاً",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String currentUrl = web.getUrl();

        if (!isFacebookUrl(currentUrl)) {
            Toast.makeText(this,
                    "يجب الدخول إلى صفحة فيسبوك أولاً لفتح إعدادات 2FA",
                    Toast.LENGTH_LONG).show();
            return;
        }

        web.loadUrl(SECURITY_URL);

        Toast.makeText(this,
                "جاري فتح إعدادات الأمان... اختر المصادقة الثنائية",
                Toast.LENGTH_LONG).show();
    }

    // ============ الثيم ============

    private void applyTheme() {

        if (root == null) return;

        root.setBackgroundColor(DARK_PANEL);

        if (subtitle != null) {
            subtitle.setBackgroundColor(DARK_PANEL);
            subtitle.setTextColor(Color.rgb(200, 220, 255));
        }

        if (navigation != null) {
            for (int i = 0; i < navigation.getChildCount(); i++) {
                View child = navigation.getChildAt(i);
                if (child instanceof Button) {
                    Button button = (Button) child;
                    button.setTextColor(Color.WHITE);
                    button.setBackground(createTileBackground());
                }
            }
        }
    }

    // ============ دورة الحياة ============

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

        stopWelcomeSound();

        if (web != null) {
            CookieManager.getInstance().flush();
            web.destroy();
            web = null;
        }

        super.onDestroy();
    }
}
