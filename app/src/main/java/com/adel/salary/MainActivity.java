package com.adel.salary;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView webView;

    // Page colours (same as --bg in index.html)
    private static final int LIGHT_BG = Color.parseColor("#F0F1F3");
    private static final int DARK_BG = Color.parseColor("#0B0D0F");

    private void applyBars(final boolean dark) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Window w = getWindow();
                int c = dark ? DARK_BG : LIGHT_BG;
                w.setStatusBarColor(c);
                w.setNavigationBarColor(c);
                if (webView != null) webView.setBackgroundColor(c);
                if (Build.VERSION.SDK_INT >= 23) {
                    View d = w.getDecorView();
                    int f = d.getSystemUiVisibility();
                    // light bars need dark icons
                    if (dark) {
                        f &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    } else {
                        f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    }
                    if (Build.VERSION.SDK_INT >= 26) {
                        if (dark) {
                            f &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                        } else {
                            f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                        }
                    }
                    d.setSystemUiVisibility(f);
                }
            }
        });
    }

    public class ThemeBridge {
        @JavascriptInterface
        public void set(boolean dark) {
            applyBars(dark);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        webView.addJavascriptInterface(new ThemeBridge(), "AndroidTheme");
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/www/index.html");
        setContentView(webView);
        applyBars(true);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
