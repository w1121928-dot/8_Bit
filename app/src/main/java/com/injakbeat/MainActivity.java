package com.injakbeat;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

public class MainActivity extends Activity {
    private static final int PICK_SONG = 1;
    private WebView web;
    private ValueCallback<Uri[]> picker;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (picker != null) picker.onReceiveValue(null);
                picker = callback;
                Intent pick = new Intent(Intent.ACTION_GET_CONTENT)
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("audio/*");
                try {
                    startActivityForResult(pick, PICK_SONG);
                } catch (android.content.ActivityNotFoundException e) {
                    picker = null;
                    return false;
                }
                return true;
            }
        });
        setContentView(web);
        try (InputStream in = getAssets().open("index.html")) {
            String html = new Scanner(in, "UTF-8").useDelimiter("\\A").next();
            // Alamat https palsu: supaya fetch dan penyimpanan rekor jalan normal.
            web.loadDataWithBaseURL("https://injakbeat.local/", html, "text/html", "UTF-8", null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request != PICK_SONG || picker == null) return;
        picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
        picker = null;
    }

    @Override
    protected void onPause() {
        web.evaluateJavascript("typeof pause==='function'&&pause()", null);
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    public void onBackPressed() {
        // Saat main: tombol kembali = jeda, bukan keluar.
        web.evaluateJavascript("playing?(paused?toMenu():pause(),true):false", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }
}
