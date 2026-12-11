package com.nexttv.hub;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Первый прототип Next TV Hub для проверки на конкретном устройстве Салют ТВ. */
public class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 11, 18);
    private static final int PANEL = Color.rgb(20, 24, 36);
    private static final int PANEL_2 = Color.rgb(29, 34, 49);
    private static final int TEXT = Color.rgb(245, 246, 250);
    private static final int MUTED = Color.rgb(164, 171, 190);
    private static final int ACCENT = Color.rgb(139, 92, 246);

    private FrameLayout contentFrame;
    private LinearLayout sideBar;
    private String currentPage = "Главная";
    private WebView webView;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(BG);

        sideBar = new LinearLayout(this);
        sideBar.setOrientation(LinearLayout.VERTICAL);
        sideBar.setPadding(dp(22), dp(28), dp(16), dp(22));
        sideBar.setBackgroundColor(Color.rgb(13, 16, 25));
        root.addView(sideBar, new LinearLayout.LayoutParams(dp(220), -1));

        TextView brand = text("NEXT TV", 25, TEXT, true);
        sideBar.addView(brand);
        TextView sub = text("HUB", 13, ACCENT, true);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-2, -2);
        subLp.topMargin = dp(2);
        subLp.bottomMargin = dp(34);
        sideBar.addView(sub, subLp);

        contentFrame = new FrameLayout(this);
        root.addView(contentFrame, new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(root);
        addNav("⌂", "Главная");
        addNav("▶", "Видео");
        addNav("▦", "Приложения");
        addNav("◎", "Браузер");
        addNav("⚙", "Настройки");
        showPage("Главная");
    }

    private void addNav(String symbol, String label) {
        TextView item = text(symbol + "   " + label, 17, TEXT, true);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(15), 0, dp(8), 0);
        item.setFocusable(true);
        item.setClickable(true);
        item.setMinHeight(dp(54));
        item.setBackground(makeBackground(PANEL, ACCENT, dp(12)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(54));
        lp.bottomMargin = dp(9);
        sideBar.addView(item, lp);
        item.setOnFocusChangeListener((v, focused) -> {
            v.setBackground(makeBackground(focused ? ACCENT : PANEL, ACCENT, dp(12)));
            ((TextView) v).setTextColor(focused ? Color.WHITE : TEXT);
            v.setScaleX(focused ? 1.035f : 1f);
            v.setScaleY(focused ? 1.035f : 1f);
        });
        item.setOnClickListener(v -> showPage(label));
    }

    private void showPage(String page) {
        currentPage = page;
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        contentFrame.removeAllViews();
        if ("Главная".equals(page)) showHome();
        else if ("Видео".equals(page)) showVideo();
        else if ("Приложения".equals(page)) showApps();
        else if ("Браузер".equals(page)) openWeb("https://www.youtube.com/tv");
        else showSettings();
    }

    private void showHome() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = pageColumn();
        scroll.addView(page);
        contentFrame.addView(scroll);

        TextView hello = text("Добро пожаловать в Next TV Hub", 30, TEXT, true);
        page.addView(hello);
        TextView desc = text("Единое место для видео, приложений и ваших подборок", 16, MUTED, false);
        addGap(page, 8);
        page.addView(desc);

        LinearLayout hero = panelColumn();
        hero.setPadding(dp(30), dp(25), dp(30), dp(25));
        hero.setBackground(makeBackground(Color.rgb(37, 29, 68), ACCENT, dp(22)));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(-1, dp(190));
        heroLp.topMargin = dp(26);
        page.addView(hero, heroLp);
        hero.addView(text("ВАШ ТЕЛЕВИЗОР. ВАШ КОНТЕНТ.", 24, TEXT, true));
        TextView heroDesc = text("Открывайте видеосервисы, смотрите веб-видео и запускайте установленные приложения.", 16, Color.rgb(220, 216, 240), false);
        LinearLayout.LayoutParams hdlp = new LinearLayout.LayoutParams(-1, -2);
        hdlp.topMargin = dp(12);
        hero.addView(heroDesc, hdlp);
        Button goVideo = actionButton("Открыть видео");
        LinearLayout.LayoutParams btnlp = new LinearLayout.LayoutParams(dp(190), dp(48));
        btnlp.topMargin = dp(18);
        hero.addView(goVideo, btnlp);
        goVideo.setOnClickListener(v -> showPage("Видео"));

        addSection(page, "Быстрый доступ", new String[]{"YouTube", "Приложения", "Браузер", "Настройки"}, new Runnable[]{
                () -> openWeb("https://www.youtube.com/tv"), () -> showPage("Приложения"),
                () -> showPage("Браузер"), () -> showPage("Настройки")});
        addSection(page, "Ваши разделы", new String[]{"Фильмы", "Сериалы", "Каналы", "Мои видео"}, new Runnable[]{
                () -> toast("Каталог появится после подключения источника контента"),
                () -> toast("Каталог появится после подключения источника контента"),
                () -> toast("Добавьте URL своего видеоканала в каталог"),
                () -> toast("Загрузка пользовательских видео будет добавлена в следующей версии")});

        LinearLayout ad = panelColumn();
        ad.setPadding(dp(20), dp(16), dp(20), dp(16));
        ad.setBackground(makeBackground(PANEL, Color.rgb(54, 60, 78), dp(16)));
        LinearLayout.LayoutParams adlp = new LinearLayout.LayoutParams(-1, dp(82));
        adlp.topMargin = dp(25);
        page.addView(ad, adlp);
        ad.addView(text("РЕКЛАМНОЕ МЕСТО", 13, ACCENT, true));
        ad.addView(text("Здесь будет баннер или рекламная кампания из панели управления.", 14, MUTED, false));
    }

    private void showVideo() {
        LinearLayout page = pageColumn();
        contentFrame.addView(page);
        page.addView(text("Видео", 30, TEXT, true));
        addGap(page, 8);
        page.addView(text("Выберите видеосервис или откройте веб-видео.", 16, MUTED, false));
        addGap(page, 22);
        addActionCard(page, "YouTube", "Открыть веб-версию YouTube для телевизора", () -> openWeb("https://www.youtube.com/tv"));
        addActionCard(page, "Открыть видеосайт", "Встроенный просмотрщик веб-страниц и HTML5-видео", () -> openWeb("https://www.youtube.com"));
        addActionCard(page, "Мои видеоссылки", "Добавление управляемого каталога будет подключено к серверу контента", () -> toast("Сервер каталога пока не подключён"));
    }

    private void showApps() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = pageColumn();
        scroll.addView(page);
        contentFrame.addView(scroll);
        page.addView(text("Приложения", 30, TEXT, true));
        addGap(page, 8);
        page.addView(text("Установленные на телевизоре приложения. При запуске система переключится в выбранное приложение.", 15, MUTED, false));
        addGap(page, 18);

        List<ResolveInfo> apps = findTvApps();
        if (apps.isEmpty()) {
            page.addView(text("Не удалось получить список приложений на этом устройстве.", 16, MUTED, false));
            return;
        }
        for (ResolveInfo info : apps) {
            String label = String.valueOf(info.loadLabel(getPackageManager()));
            String pkg = info.activityInfo.packageName;
            if (getPackageName().equals(pkg)) continue;
            addActionCard(page, label, pkg, () -> launchPackage(pkg));
        }
    }

    private List<ResolveInfo> findTvApps() {
        PackageManager pm = getPackageManager();
        Intent tv = new Intent(Intent.ACTION_MAIN);
        tv.addCategory("android.intent.category.LEANBACK_LAUNCHER");
        List<ResolveInfo> result = pm.queryIntentActivities(tv, 0);
        if (result == null || result.isEmpty()) {
            Intent normal = new Intent(Intent.ACTION_MAIN);
            normal.addCategory(Intent.CATEGORY_LAUNCHER);
            result = pm.queryIntentActivities(normal, 0);
        }
        if (result == null) return Collections.emptyList();
        Collections.sort(result, Comparator.comparing(a -> String.valueOf(a.loadLabel(pm)).toLowerCase()));
        return result;
    }

    private void launchPackage(String pkg) {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch == null) {
                toast("У этого приложения нет доступного значка запуска");
                return;
            }
            startActivity(launch);
        } catch (ActivityNotFoundException | SecurityException ex) {
            toast("Не удалось открыть приложение на этой прошивке");
        }
    }

    private void showSettings() {
        LinearLayout page = pageColumn();
        contentFrame.addView(page);
        page.addView(text("Настройки Next TV Hub", 29, TEXT, true));
        addGap(page, 14);
        page.addView(text("Домашний экран", 19, TEXT, true));
        page.addView(text("Приложение объявлено системе как возможный домашний экран Android. Если прошивка Салют ТВ показывает выбор домашнего приложения, выберите Next TV Hub. Возможность заменить системный лаунчер зависит от модели и версии прошивки.", 15, MUTED, false));
        addGap(page, 20);
        page.addView(text("Автозапуск", 19, TEXT, true));
        page.addView(text("Автоматический запуск после включения телевизора не гарантируется: прошивка может запрещать сторонним приложениям становиться системным экраном запуска. В этом прототипе нет обхода системных ограничений.", 15, MUTED, false));
        addGap(page, 20);
        page.addView(text("О приложении", 19, TEXT, true));
        page.addView(text("Next TV Hub · версия 0.1.0 · русский интерфейс", 15, MUTED, false));
        addGap(page, 20);
        addActionCard(page, "Открыть каталог Сбера", "Загрузка собственного APK через личный кабинет", () -> openExternal("https://apps.sber.ru/my"));
    }

    private void openWeb(String url) {
        contentFrame.removeAllViews();
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setBackgroundColor(Color.BLACK);
        TextView top = text("‹  НАЗАД       ВЕБ-ВИДЕО", 16, TEXT, true);
        top.setPadding(dp(24), dp(14), dp(24), dp(14));
        top.setFocusable(true);
        top.setBackground(makeBackground(PANEL, ACCENT, dp(8)));
        top.setOnClickListener(v -> showPage("Видео"));
        wrap.addView(top, new LinearLayout.LayoutParams(-1, dp(54)));
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl(url);
        wrap.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        contentFrame.addView(wrap);
        top.requestFocus();
    }

    private void openExternal(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (ActivityNotFoundException ex) { toast("Не найдено приложение для открытия ссылки"); }
    }

    private void addSection(LinearLayout parent, String title, String[] labels, Runnable[] actions) {
        addGap(parent, 26);
        parent.addView(text(title, 21, TEXT, true));
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final Runnable action = actions[i];
            TextView tile = text(labels[i], 17, TEXT, true);
            tile.setGravity(Gravity.CENTER);
            tile.setFocusable(true);
            tile.setClickable(true);
            tile.setBackground(makeBackground(PANEL_2, ACCENT, dp(16)));
            tile.setOnFocusChangeListener((v, focus) -> {
                v.setBackground(makeBackground(focus ? ACCENT : PANEL_2, ACCENT, dp(16)));
                v.setScaleX(focus ? 1.04f : 1f);
                v.setScaleY(focus ? 1.04f : 1f);
            });
            tile.setOnClickListener(v -> action.run());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(210), dp(105));
            lp.rightMargin = dp(14);
            lp.topMargin = dp(14);
            row.addView(tile, lp);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private void addActionCard(LinearLayout parent, String title, String subtitle, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(13), dp(18), dp(13));
        card.setFocusable(true);
        card.setClickable(true);
        card.setBackground(makeBackground(PANEL, ACCENT, dp(14)));
        card.setOnFocusChangeListener((v, focused) -> {
            v.setBackground(makeBackground(focused ? PANEL_2 : PANEL, focused ? ACCENT : PANEL_2, dp(14)));
            v.setScaleX(focused ? 1.015f : 1f);
            v.setScaleY(focused ? 1.015f : 1f);
        });
        card.setOnClickListener(v -> action.run());
        card.addView(text(title, 18, TEXT, true));
        TextView sub = text(subtitle, 13, MUTED, false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = dp(5);
        card.addView(sub, slp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(75));
        lp.bottomMargin = dp(10);
        parent.addView(card, lp);
    }

    private LinearLayout pageColumn() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(34), dp(30), dp(35), dp(34));
        column.setFocusableInTouchMode(true);
        return column;
    }

    private LinearLayout panelColumn() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setIncludeFontPadding(true);
        return view;
    }

    private Button actionButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setFocusable(true);
        button.setBackground(makeBackground(ACCENT, ACCENT, dp(12)));
        return button;
    }

    private GradientDrawable makeBackground(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(dp(1), stroke);
        return d;
    }

    private void addGap(LinearLayout parent, int height) {
        View gap = new View(this);
        parent.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (webView != null && webView.canGoBack()) { webView.goBack(); return true; }
            if (webView != null) { showPage("Видео"); return true; }
            if (!"Главная".equals(currentPage)) { showPage("Главная"); return true; }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
