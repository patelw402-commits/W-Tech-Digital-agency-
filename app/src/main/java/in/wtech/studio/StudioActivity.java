package in.wtech.studio;

import android.app.Activity;
import android.os.Bundle;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public final class StudioActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            web.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.ime()
                    | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return android.view.WindowInsets.CONSUMED;
            });
        }
        getWindow().setStatusBarColor(0xfffff8ef);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        web.setBackgroundColor(0xfffff8ef);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handle(Uri.parse(url));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handle(request.getUrl());
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    private boolean handle(Uri uri) {
        if ("file".equals(uri.getScheme()) && "/android_asset/index.html".equals(uri.getPath())) return false;
        Intent intent;
        if ("https".equals(uri.getScheme()) && "wa.me".equals(uri.getHost())) {
            intent = new Intent(Intent.ACTION_VIEW, uri);
        } else if ("wtech".equals(uri.getScheme()) && "share".equals(uri.getHost())) {
            intent = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, uri.getQueryParameter("text"));
            intent = Intent.createChooser(intent, "Share project enquiry");
        } else return true;
        try { startActivity(intent); }
        catch (ActivityNotFoundException missing) {
            Toast.makeText(this, "Open a messaging app or copy the enquiry text.", Toast.LENGTH_LONG).show();
        }
        return true;
    }
    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
