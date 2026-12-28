package com.lokivelli.passport;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.DocumentsContract;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;
import androidx.webkit.WebViewAssetLoader;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;

/** The Android side of app/index.html: storage key, files, printing, dialer, back button. It keeps no records of its own. */
public final class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net", HOME = "https://" + HOST + "/app/index.html";
    private static final int SAVE = 1, PICK = 2;

    private FrameLayout frame;
    private WebView web;
    private byte[] toSave;                    // waiting for the person to choose where it goes
    private ValueCallback<Uri[]> toPick;      // the page is waiting for a file
    private boolean systemScreen;             // a save, print or file screen is on top because the page asked for it

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // Keep the app out of the recent-apps picture.
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(false);
        else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);

        frame = new FrameLayout(this);
        frame.setBackgroundColor(getColor(R.color.ground));
        frame.setOnApplyWindowInsetsListener((v, in) -> { // keep clear of the clock, the camera hole, the gesture bar and the keyboard
            if (Build.VERSION.SDK_INT >= 30) {
                Insets i = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
                return WindowInsets.CONSUMED;
            }
            v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(), in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
            return in.consumeSystemWindowInsets();
        });
        setContentView(frame);
        if (Build.VERSION.SDK_INT >= 33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);

        try { web = new PageView(this); } catch (RuntimeException noWebView) { tooOld(); return; }
        setUp(web);
        frame.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.loadUrl(HOME);
    }

    private void setUp(WebView w) {
        WebView.setWebContentsDebuggingEnabled((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);
        CookieManager.getInstance().setAcceptCookie(false);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setGeolocationEnabled(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setTextZoom(100); // the page has its own text size setting, 16 to 40
        s.setDisabledActionModeMenuItems(WebSettings.MENU_ITEM_WEB_SEARCH); // selected words never go to a search engine
        w.setBackgroundColor(getColor(R.color.ground));
        w.addJavascriptInterface(new Bridge(new PhoneKey(this)), "PassportNative");
        w.setWebViewClient(new Pages(new WebViewAssetLoader.Builder().setDomain(HOST).addPathHandler("/app/", new WebViewAssetLoader.AssetsPathHandler(this)).build()));
        w.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (toPick != null) toPick.onReceiveValue(null);
                toPick = cb;
                // Every type: many phones don't label a .json file as JSON and would grey the backup out. The page checks what it gets.
                if (!open(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), PICK)) { toPick = null; return false; }
                return true;
            }
        });
    }

    /** Serves app/ and nothing else. */
    private final class Pages extends WebViewClient {
        private final WebViewAssetLoader loader;
        Pages(WebViewAssetLoader l) { loader = l; }

        @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
            WebResourceResponse ours = loader.shouldInterceptRequest(r.getUrl());
            if (ours != null) return ours;
            return new WebResourceResponse("text/plain", "utf-8", 403, "Refused", null, new ByteArrayInputStream(new byte[0]));
        }

        @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            String url = r.getUrl().toString();
            // These open the dialer or the message screen with the number filled in. The person still has to press call or send.
            if (url.startsWith("tel:")) reach(Intent.ACTION_DIAL, "tel", url);
            else if (url.startsWith("sms:")) reach(Intent.ACTION_SENDTO, "smsto", url);
            else return !url.startsWith("https://" + HOST + "/app/");
            return true;
        }

        @Override public void onPageFinished(WebView v, String url) {
            v.evaluateJavascript("typeof passportBack==='function'&&typeof Object.hasOwn==='function'", ok -> { if (!"true".equals(ok)) tooOld(); });
        }

        @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
            if (v == web) { web = null; frame.removeAllViews(); v.destroy(); recreate(); }
            return true;
        }
    }

    /** What the page can ask the phone to do. See docs/HANDOFF.md. Called on a background thread. */
    private final class Bridge {
        private final PhoneKey key;
        Bridge(PhoneKey k) { key = k; }

        // A thrown exception reaches the page as an error, which is what it expects.
        @JavascriptInterface public String wrap(String b64) throws Exception { return text(key.wrap(bytes(b64))); }
        @JavascriptInterface public String unwrap(String b64) throws Exception { return text(key.unwrap(bytes(b64))); }

        @JavascriptInterface public void saveFile(String name, String mime, String b64) {
            byte[] b = bytes(b64);
            runOnUiThread(() -> {
                toSave = b;
                if (!open(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE, name), SAVE)) toSave = null;
            });
        }

        @JavascriptInterface public void print(String job) {
            runOnUiThread(() -> {
                if (web == null) return;
                systemScreen = true;
                try { getSystemService(PrintManager.class).print(job, new Paper(web.createPrintDocumentAdapter(job)), new PrintAttributes.Builder().build()); }
                catch (RuntimeException e) { systemScreen = false; tell(getString(R.string.cannot_open)); }
            });
        }

        private byte[] bytes(String s) { return Base64.decode(s, Base64.NO_WRAP); }
        private String text(byte[] b) { return Base64.encodeToString(b, Base64.NO_WRAP); }
    }

    /** The web view's own printing, plus telling the page when it's over so it clears the printed copy from the screen. */
    private final class Paper extends PrintDocumentAdapter {
        private final PrintDocumentAdapter real;
        Paper(PrintDocumentAdapter a) { real = a; }
        @Override public void onStart() { real.onStart(); }
        @Override public void onLayout(PrintAttributes was, PrintAttributes now, CancellationSignal stop, LayoutResultCallback cb, Bundle extra) { real.onLayout(was, now, stop, cb, extra); }
        @Override public void onWrite(PageRange[] pages, ParcelFileDescriptor to, CancellationSignal stop, WriteResultCallback cb) { real.onWrite(pages, to, stop, cb); }
        @Override public void onFinish() { real.onFinish(); if (web != null) web.evaluateJavascript("dispatchEvent(new Event('afterprint'))", null); }
    }

    private boolean open(Intent i, int code) {
        systemScreen = true;
        try { startActivityForResult(i, code); return true; }
        catch (ActivityNotFoundException e) { systemScreen = false; tell(getString(R.string.cannot_open)); return false; }
    }

    private void reach(String action, String scheme, String url) {
        String number = Uri.decode(url.substring(4));
        try { startActivity(new Intent(action, Uri.fromParts(scheme, number, null))); }
        catch (ActivityNotFoundException e) { tell(getString(R.string.no_phone_app, number)); }
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        Uri at = result == RESULT_OK && data != null ? data.getData() : null;
        if (code == PICK) {
            ValueCallback<Uri[]> cb = toPick; toPick = null;
            if (cb != null) cb.onReceiveValue(at == null ? null : new Uri[] { at });
        } else if (code == SAVE) {
            byte[] b = toSave; toSave = null;
            if (at == null) tell(getString(R.string.file_not_saved));
            else new Thread(() -> { boolean ok = write(at, b); runOnUiThread(() -> tell(getString(ok ? R.string.file_saved : R.string.file_failed))); }).start();
        }
    }

    private boolean write(Uri at, byte[] b) {
        try (OutputStream o = getContentResolver().openOutputStream(at, "wt")) { o.write(b); o.flush(); return true; }
        catch (Exception e) { // half a backup, or an empty one, is worse than none
            try { DocumentsContract.deleteDocument(getContentResolver(), at); } catch (Exception ignored) { }
            return false;
        }
    }

    @Override protected void onResume() { super.onResume(); systemScreen = false; }

    // Home, recent apps, or another app opening. Android can take a second to call the page hidden, and someone who comes right back would find it open.
    @Override protected void onUserLeaveHint() { super.onUserLeaveHint(); lockPage(); }

    // The page also locks itself when it's hidden. This is the second lock on the same door.
    @Override protected void onStop() { super.onStop(); lockPage(); }

    private void lockPage() {
        if (web != null && !systemScreen) web.evaluateJavascript("typeof lock==='function'&&lock('Locked while you were gone.')", null);
    }

    @Override protected void onDestroy() {
        if (toPick != null) { toPick.onReceiveValue(null); toPick = null; }
        if (web != null) { frame.removeAllViews(); web.destroy(); web = null; }
        super.onDestroy();
    }

    // Android 12 and older. Newer phones use the callback registered in onCreate, which is what this lint check asks for.
    @SuppressLint("GestureBackNavigation") @SuppressWarnings("deprecation") @Override public void onBackPressed() { back(); }

    private void back() {
        if (web == null) { finish(); return; }
        // Going to the background instead of closing gives half-written words time to be saved.
        web.evaluateJavascript("window.passportBack?window.passportBack():false", went -> { if (!"true".equals(went)) { lockPage(); moveTaskToBack(true); } });
    }

    private void tooOld() {
        frame.removeAllViews();
        if (web != null) { web.destroy(); web = null; }
        TextView t = new TextView(this);
        t.setText(R.string.old_web_view);
        t.setTextSize(22);
        t.setTextColor(0xFFF4FF00);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        t.setPadding(pad, pad, pad, pad);
        frame.addView(t);
    }

    private void tell(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
