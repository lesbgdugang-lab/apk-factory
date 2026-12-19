package com.factory.app;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JsResult;
import android.webkit.JsPromptResult;
import android.widget.EditText;
public class MainActivity extends Activity {
  WebView w;
  ValueCallback<Uri[]> cb;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    w.setWebViewClient(new WebViewClient());
    w.setDownloadListener((url, ua, cd, mime, len) -> {
      try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
    });
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        if (cb != null) cb.onReceiveValue(null);
        cb = c;
        try { startActivityForResult(p.createIntent(), 1); }
        catch (Exception e) { cb = null; return false; }
        return true;
      }
      @Override public boolean onJsAlert(WebView v, String u, String m, JsResult r) {
        new AlertDialog.Builder(MainActivity.this).setMessage(m).setCancelable(false)
          .setPositiveButton("OK", (d, i) -> r.confirm()).show();
        return true;
      }
      @Override public boolean onJsConfirm(WebView v, String u, String m, JsResult r) {
        new AlertDialog.Builder(MainActivity.this).setMessage(m).setCancelable(false)
          .setPositiveButton("OK", (d, i) -> r.confirm())
          .setNegativeButton("Cancel", (d, i) -> r.cancel()).show();
        return true;
      }
      @Override public boolean onJsPrompt(WebView v, String u, String m, String def, JsPromptResult r) {
        EditText e = new EditText(MainActivity.this);
        e.setText(def);
        new AlertDialog.Builder(MainActivity.this).setMessage(m).setView(e).setCancelable(false)
          .setPositiveButton("OK", (d, i) -> r.confirm(e.getText().toString()))
          .setNegativeButton("Cancel", (d, i) -> r.cancel()).show();
        return true;
      }
    });
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == 1 && cb != null) {
      cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      cb = null;
    }
    super.onActivityResult(req, res, data);
  }
  @Override public void onBackPressed() {
    if (w.canGoBack()) w.goBack(); else super.onBackPressed();
  }
}
