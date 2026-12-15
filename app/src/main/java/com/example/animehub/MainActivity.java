package com.example.animehub;

import android.app.PictureInPictureParams;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.util.Rational;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("https://animehub.devs.surf");
    }

    private void setPipLayout(boolean isInPip) {
        if (webView == null) return;

        String js;
        if (isInPip) {
            js = "(function() {" +
                 "  var style = document.getElementById('pip-focus-style');" +
                 "  if (!style) {" +
                 "    style = document.createElement('style');" +
                 "    style.id = 'pip-focus-style';" +
                 "    document.head.appendChild(style);" +
                 "  }" +
                 "  style.textContent = `" +
                 "    html, body { margin: 0 !important; padding: 0 !important; width: 100vw !important; height: 100vh !important; overflow: hidden !important; background: #000 !important; }" +
                 "    body > *:not(.video-js):not(video) { visibility: hidden !important; }" +
                 "    video, .video-js { position: fixed !important; top: 0 !important; left: 0 !important; width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important; object-fit: contain !important; z-index: 2147483647 !important; visibility: visible !important; background: #000 !important; }" +
                 "  `;" +
                 "  var v = document.querySelector('video');" +
                 "  if (v && v.paused) { v.play().catch(function(){}); }" +
                 "})();";
        } else {
            js = "(function() {" +
                 "  var style = document.getElementById('pip-focus-style');" +
                 "  if (style) style.remove();" +
                 "})();";
        }

        webView.evaluateJavascript(js, null);
    }

    private void enterVideoPipIfPlaying() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || webView == null || isInPictureInPictureMode()) {
            return;
        }

        String checkVideoPlayingJs = "(function() {" +
                "  var videos = Array.from(document.querySelectorAll('video'));" +
                "  return videos.some(function(v) {" +
                "    return !v.paused && !v.ended && v.readyState > 2;" +
                "  });" +
                "})();";

        webView.evaluateJavascript(checkVideoPlayingJs, value -> {
            if ("true".equals(value)) {
                PictureInPictureParams params = new PictureInPictureParams.Builder()
                        .setAspectRatio(new Rational(16, 9))
                        .build();
                enterPictureInPictureMode(params);
            }
        });
    }

    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode, Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
        setPipLayout(isInPictureInPictureMode);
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
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        enterVideoPipIfPlaying();
    }
}
