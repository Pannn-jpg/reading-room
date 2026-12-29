package com.readingroom.app;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.util.Scanner;

public class MainActivity extends Activity {
  private WebView web;
  private ValueCallback<Uri[]> pick;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (pick != null) pick.onReceiveValue(null);
        pick = cb;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        startActivityForResult(i, 1);
        return true;
      }
    });
    setContentView(web);
    try (Scanner s = new Scanner(getAssets().open("reader.html"), "UTF-8")) {
      web.loadDataWithBaseURL("https://appassets.androidplatform.net/", s.useDelimiter("\\A").next(), "text/html", "UTF-8", null);
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == 1 && pick != null) {
      pick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      pick = null;
    }
  }

  @Override public void onBackPressed() {
    web.evaluateJavascript("(()=>{if(!menu_.hidden){menu(false);return 1}if(!page.hidden&&chapters.length){view(true);return 1}return 0})()"
      .replace("menu_", "document.getElementById('menu')"), r -> { if (!"1".equals(r)) finish(); });
  }
}
