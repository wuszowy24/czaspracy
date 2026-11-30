package com.czaspracy.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private static final int REQ_FILE = 1;

    private WebView web;
    private ValueCallback<Uri[]> filePathCallback;
    private boolean pendingQr;

    private void showQrFromWidget() {
        web.evaluateJavascript("window.widgetQr && window.widgetQr()", null);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("qr", false)) {
            showQrFromWidget();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.parseColor("#0E1217"));
        getWindow().setNavigationBarColor(Color.parseColor("#0E1217"));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0E1217"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);

        web.addJavascriptInterface(new Bridge(), "Android");
        pendingQr = getIntent() != null && getIntent().getBooleanExtra("qr", false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (pendingQr) {
                    pendingQr = false;
                    showQrFromWidget();
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                try {
                    startActivityForResult(Intent.createChooser(intent, "Wybierz obraz z kodem QR"), REQ_FILE);
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }
        });

        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_FILE && filePathCallback != null) {
            filePathCallback.onReceiveValue(
                    WebChromeClient.FileChooserParams.parseResult(resultCode, data));
            filePathCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.handleBack ? window.handleBack() : false", value -> {
            if (!"true".equals(value)) {
                MainActivity.super.onBackPressed();
            }
        });
    }

    /** Wywoływane ze strony: pełna jasność i niegasnący ekran, gdy pokazujesz kod QR. */
    private class Bridge {
        /** Zapisuje stan pracy dla widgetu: chwila startu (0 gdy nie pracujesz) i norma dzienna w ms. */
        @JavascriptInterface
        public void syncWidget(final double startMs, final double normMs) {
            getSharedPreferences(QrWidget.PREFS, MODE_PRIVATE).edit()
                    .putLong("start", (long) startMs).putLong("norm", (long) normMs).apply();
            QrWidget.updateAll(getApplicationContext());
        }

        /** Zapisuje obraz kodu QR dla widgetu (data URL) albo go usuwa, gdy pusty. */
        @JavascriptInterface
        public void saveQr(final String dataUrl) {
            java.io.File f = new java.io.File(getFilesDir(), QrWidget.QR_FILE);
            try {
                if (dataUrl == null || dataUrl.isEmpty() || !dataUrl.contains(",")) {
                    f.delete();
                } else {
                    byte[] bytes = android.util.Base64.decode(dataUrl.substring(dataUrl.indexOf(',') + 1), android.util.Base64.DEFAULT);
                    java.io.FileOutputStream out = new java.io.FileOutputStream(f);
                    out.write(bytes);
                    out.close();
                }
            } catch (Exception ignored) { }
            QrWidget.updateAll(getApplicationContext());
        }

        /** Udostępnia tekst (kopia zapasowa albo CSV): zapis do Dysku, notatek, wysyłka mailem itd. */
        @JavascriptInterface
        public void share(final String text, final String title) {
            runOnUiThread(() -> {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, title);
                send.putExtra(Intent.EXTRA_TEXT, text);
                try {
                    startActivity(Intent.createChooser(send, "Zapisz lub wyślij"));
                } catch (Exception ignored) { }
            });
        }

        @JavascriptInterface
        public void qrMode(final boolean on) {
            runOnUiThread(() -> {
                WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.screenBrightness = on ? 1f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                getWindow().setAttributes(lp);
                if (on) {
                    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                } else {
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }
    }
}
