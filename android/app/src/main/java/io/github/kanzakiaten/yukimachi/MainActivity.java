package io.github.kanzakiaten.yukimachi;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * ゆきまち開拓記の Android 版。
 * GitHub Pages で公開しているゲームをそのまま全画面で表示する。
 * ゲームの更新はサイトに反映すれば、アプリを入れ直さなくても届く。
 */
public class MainActivity extends Activity {
    static final String GAME = "https://kanzakiaten.github.io/yukimachi/";
    WebView web;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.WHITE);
        setContentView(web);
        immersive();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);           // セーブ(localStorage)
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); // BGM・効果音
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " YukimachiApp/1");
        web.addJavascriptInterface(new Bridge(), "Yuki");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String h = u.getHost() == null ? "" : u.getHost();
                // ゲーム本体とログイン(GitHub・Supabase)はアプリの中で開く。それ以外は外部ブラウザへ
                if (h.equals("kanzakiaten.github.io") || h.equals("github.com") || h.endsWith(".github.com")
                        || h.endsWith(".supabase.co") || h.equals("appassets.androidplatform.net")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadUrl("file:///android_asset/offline.html");
            }
        });
        if (saved != null) web.restoreState(saved);
        else web.loadUrl(GAME);
    }

    class Bridge {
        @JavascriptInterface
        public void retry() { runOnUiThread(() -> web.loadUrl(GAME)); }
    }

    void immersive() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(true);
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                boolean land = getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
                // 横画面のときは上のステータスバーも隠して広く使う
                if (land) c.hide(WindowInsets.Type.systemBars());
                else { c.show(WindowInsets.Type.statusBars()); c.hide(WindowInsets.Type.navigationBars()); }
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            boolean land = getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | (land ? View.SYSTEM_UI_FLAG_FULLSCREEN : 0));
        }
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration c) { super.onConfigurationChanged(c); immersive(); }

    @Override
    public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) immersive(); }

    @Override
    protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }

    @Override
    protected void onPause() { super.onPause(); web.onPause(); web.evaluateJavascript("try{save&&save()}catch(e){}", null); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }

    @Override
    public void onBackPressed() {
        String u = web.getUrl();
        if (web.canGoBack() && u != null && !u.startsWith(GAME)) web.goBack();
        else moveTaskToBack(true); // ゲーム中の戻るボタンで終了せず、裏に回すだけ
    }
}
