package com.daralkanun.mosagherpdf;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int REQ_CREATE_PDF = 2417;
    private static final int REQ_PICK_PDF = 2418;
    private static final String HOST = "appassets.androidplatform.net";
    private static final String START_URL = "https://" + HOST + "/assets/index.html";

    private WebView webView;
    private File tmpFile;
    private String pendingName = "compressed.pdf";
    private ValueCallback<Uri[]> fileCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.parseColor("#0F2444"));
        getWindow().setNavigationBarColor(Color.parseColor("#0F2444"));
        tmpFile = new File(getCacheDir(), "pending_output.pdf");

        webView = new WebView(this);
        webView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setBlockNetworkLoads(false);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                // نخدم ملفات assets فقط، ونمنع أي طلب خارجي (التطبيق يعمل بدون إنترنت)
                if (!HOST.equals(u.getHost()) || !u.getPath().startsWith("/assets/")) {
                    return response(403, "text/plain", new byte[0]);
                }
                String path = u.getPath().substring("/assets/".length());
                try {
                    InputStream in = getAssets().open(path);
                    WebResourceResponse r = new WebResourceResponse(mime(path), null, in);
                    return r;
                } catch (IOException e) {
                    return response(404, "text/plain", new byte[0]);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/pdf");
                try {
                    startActivityForResult(intent, REQ_PICK_PDF);
                } catch (Exception e) {
                    fileCallback = null;
                    Toast.makeText(MainActivity.this, "تعذّر فتح مدير الملفات", Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }
        });

        if (state == null) webView.loadUrl(START_URL);
        else webView.restoreState(state);
    }

    private static WebResourceResponse response(int code, String mime, byte[] body) {
        Map<String, String> h = new HashMap<>();
        return new WebResourceResponse(mime, "utf-8", code, code == 404 ? "Not Found" : "Forbidden",
                h, new ByteArrayInputStream(body));
    }

    private static String mime(String p) {
        p = p.toLowerCase();
        if (p.endsWith(".html")) return "text/html";
        if (p.endsWith(".js") || p.endsWith(".mjs")) return "text/javascript";
        if (p.endsWith(".css")) return "text/css";
        if (p.endsWith(".json")) return "application/json";
        if (p.endsWith(".svg")) return "image/svg+xml";
        if (p.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }

    /** جسر JS ← Android: يستقبل الملف على دفعات صغيرة لتفادي حدود الذاكرة مع الملفات الكبيرة */
    private class AndroidBridge {
        @JavascriptInterface
        public void beginSave(String filename) {
            pendingName = (filename == null || filename.isEmpty()) ? "compressed.pdf"
                    : filename.replaceAll("[\\\\/:*?\"<>|]", "_");
            if (tmpFile.exists()) tmpFile.delete();
        }

        @JavascriptInterface
        public boolean appendChunk(String base64) {
            try (FileOutputStream fos = new FileOutputStream(tmpFile, true)) {
                fos.write(Base64.decode(base64, Base64.DEFAULT));
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void commitSave() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/pdf");
                intent.putExtra(Intent.EXTRA_TITLE, pendingName);
                try {
                    startActivityForResult(intent, REQ_CREATE_PDF);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "تعذّر فتح نافذة الحفظ", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_PDF) {
            if (fileCallback != null) {
                Uri[] r = (resultCode == RESULT_OK && data != null && data.getData() != null)
                        ? new Uri[]{data.getData()} : null;
                fileCallback.onReceiveValue(r);
                fileCallback = null;
            }
        } else if (requestCode == REQ_CREATE_PDF && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            try (InputStream in = new java.io.FileInputStream(tmpFile);
                 OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                if (out == null) throw new IOException("no stream");
                byte[] buf = new byte[64 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.flush();
                Toast.makeText(this, "تم حفظ ملف PDF", Toast.LENGTH_LONG).show();
            } catch (IOException e) {
                Toast.makeText(this, "فشل حفظ الملف", Toast.LENGTH_LONG).show();
            } finally {
                tmpFile.delete();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
