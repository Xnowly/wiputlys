package com.wiputlys.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.util.Scanner;

public class MainActivity extends Activity {
  private ValueCallback<Uri[]> pick;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    WebView w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.getSettings().setMediaPlaybackRequiresUserGesture(false);
    w.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception ignored) {}
        return true;
      }
    });
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (pick != null) pick.onReceiveValue(null);
        pick = cb;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType("audio/*")
            .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(i, 1);
        return true;
      }
    });
    setContentView(w);
    try (Scanner s = new Scanner(getAssets().open("index.html"), "UTF-8")) {
      w.loadDataWithBaseURL("https://wiputlys.local/", s.useDelimiter("\\A").next(), "text/html", "UTF-8", null);
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  @Override protected void onActivityResult(int req, int res, Intent d) {
    if (req != 1 || pick == null) return;
    Uri[] out = null;
    if (res == RESULT_OK && d != null) {
      if (d.getClipData() != null) {
        out = new Uri[d.getClipData().getItemCount()];
        for (int i = 0; i < out.length; i++) out[i] = d.getClipData().getItemAt(i).getUri();
      } else if (d.getData() != null) out = new Uri[] { d.getData() };
    }
    pick.onReceiveValue(out);
    pick = null;
  }

  @Override public void onBackPressed() { moveTaskToBack(true); }
}
