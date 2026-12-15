package com.masjidbaitussalam.signage;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "https://bangjoker900.pythonanywhere.com/display";

    private WebView webView;
    private boolean isRenderingErrorShown = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Jaga layar tetap menyala selama aplikasi aktif
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.activity_main);
        enableFullScreenMode();

        webView = findViewById(R.id.webViewSignage);
        webView.setBackgroundColor(Color.BLACK);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                isRenderingErrorShown = false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.post(() -> {
                    if (webView != null) {
                        webView.requestLayout();
                        webView.invalidate();
                    }
                });
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame() && !isRenderingErrorShown) {
                    isRenderingErrorShown = true;
                    tampilkanHalamanError(view, "Periksa koneksi internet/jaringan lalu muat ulang halaman.");
                }
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && detail != null && !detail.didCrash()) {
                    // Proses renderer dihentikan sistem: coba muat ulang halaman secara bersih
                    if (webView != null) {
                        webView.loadUrl(TARGET_URL);
                    }
                    return true;
                }

                if (webView != null) {
                    tampilkanHalamanError(view, "Tampilan WebView di perangkat STB terhenti. Tekan Muat Ulang.");
                    return true;
                }
                return super.onRenderProcessGone(view, detail);
            }
        });

        // Selalu muat TARGET_URL langsung saat dibuka agar tidak terjebak state kosong/hitam
        webView.loadUrl(TARGET_URL);
    }

    private void tampilkanHalamanError(WebView view, String pesanDetail) {
        if (view == null) return;
        String htmlError = "<html><body style='background:#111;color:#fff;font-family:sans-serif;"
                + "display:flex;flex-direction:column;justify-content:center;align-items:center;"
                + "height:100vh;margin:0;text-align:center;padding:24px;'>"
                + "<h2>Koneksi Terputus atau Halaman Gagal Dimuat</h2>"
                + "<p style='color:#bbb;'>" + pesanDetail + "</p>"
                + "<button onclick='location.reload()' style='padding:12px 24px;font-size:16px;"
                + "border:none;border-radius:8px;background:#16a34a;color:#fff;'>Muat Ulang</button>"
                + "</body></html>";
        view.loadDataWithBaseURL(null, htmlError, "text/html", "UTF-8", null);
    }

    private void enableFullScreenMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            View decorView = getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            decorView.setSystemUiVisibility(uiOptions);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enableFullScreenMode();
            if (webView != null) {
                webView.requestLayout();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            webView.resumeTimers();
        }
        enableFullScreenMode();
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            webView.onPause();
            webView.pauseTimers();
        }
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
