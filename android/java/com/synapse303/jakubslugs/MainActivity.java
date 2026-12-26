package com.synapse303.jakubslugs;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.IOException;
import java.util.Locale;

/** Shows the game, which is bundled in the app, full screen. The app has no internet permission. */
public class MainActivity extends Activity {
    // A made-up address: every request to it is answered from the app's own files.
    private static final String HOME = "https://game.invalid/";
    private WebView web;
    private TextToSpeech tts;
    private volatile boolean canSpeak;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS || tts == null) return;
            int r = tts.setLanguage(Locale.UK);
            if (r < TextToSpeech.LANG_AVAILABLE) r = tts.setLanguage(Locale.ENGLISH);
            canSpeak = r >= TextToSpeech.LANG_AVAILABLE;
        });

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(20, 26, 51));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100);
        web.addJavascriptInterface(new Voice(), "JakubVoice");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest q) {
                String url = q.getUrl().toString();
                if (!url.startsWith(HOME)) return new WebResourceResponse("text/plain", "utf-8", null);
                String name = q.getUrl().getLastPathSegment();
                if (name == null) name = "index.html";
                try {
                    String type = name.endsWith(".html") ? "text/html" : name.endsWith(".woff2") ? "font/woff2" : "application/octet-stream";
                    return new WebResourceResponse(type, name.endsWith(".html") ? "utf-8" : null, getAssets().open(name));
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "utf-8", null);
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest q) {
                return !q.getUrl().toString().startsWith(HOME);
            }
        });
        // Keep the game clear of camera cut-outs
        if (Build.VERSION.SDK_INT >= 28) {
            web.setOnApplyWindowInsetsListener((v, in) -> {
                android.view.DisplayCutout c = in.getDisplayCutout();
                android.widget.FrameLayout.LayoutParams p = (android.widget.FrameLayout.LayoutParams) v.getLayoutParams();
                if (c == null) p.setMargins(0, 0, 0, 0);
                else p.setMargins(c.getSafeInsetLeft(), c.getSafeInsetTop(), c.getSafeInsetRight(), c.getSafeInsetBottom());
                v.setLayoutParams(p);
                return in;
            });
        }
        android.widget.FrameLayout box = new android.widget.FrameLayout(this);
        box.setBackgroundColor(Color.rgb(20, 26, 51));
        box.addView(web, new android.widget.FrameLayout.LayoutParams(-1, -1));
        setContentView(box);
        fullScreen();
        web.loadUrl(HOME + "index.html");
    }

    @SuppressWarnings("deprecation")
    private void fullScreen() {
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController c = getWindow().getDecorView().getWindowInsetsController();
            getWindow().setDecorFitsSystemWindows(false);
            if (c != null) {
                c.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                c.hide(WindowInsets.Type.systemBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) fullScreen();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("window.jakubBack?window.jakubBack():0", r -> {
            if (!"1".equals(r)) finish();
        });
    }

    @Override
    protected void onPause() {
        if (tts != null) tts.stop();
        web.evaluateJavascript("document.getElementById('bPause').hidden||window.jakubBack()", null);
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        web.destroy();
        super.onDestroy();
    }

    /** Lets the slugs talk with the tablet's own text-to-speech voice. */
    private class Voice {
        @JavascriptInterface
        public boolean say(String text, float pitch, boolean boss) {
            if (!canSpeak) return false;
            if (tts.isSpeaking() && !boss) return true;
            tts.setPitch(pitch);
            tts.setSpeechRate(1.1f);
            return tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "slug") == TextToSpeech.SUCCESS;
        }

        @JavascriptInterface
        public void stop() {
            if (canSpeak) tts.stop();
        }
    }
}
