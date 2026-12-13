package com.semtechnology.nabiz;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {

    /** Kaç oyun sonunda bir reklam gösterilir. */
    private static final int GAMES_PER_AD = 5;
    /** İki reklam arasında en az bu kadar süre geçer (çok hızlı ölen oyuncuyu bunaltmamak için). */
    private static final long MIN_AD_GAP_MS = 90_000;

    private WebView web;
    private SharedPreferences prefs;
    private ConsentInformation consent;
    private InterstitialAd interstitial;
    private final AtomicBoolean adsStarted = new AtomicBoolean(false);
    private long lastAdAt = -MIN_AD_GAP_MS;
    private boolean loading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("nabiz", MODE_PRIVATE);

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(10, 13, 22));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // rekor, görevler, ses tercihi
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "NabizApp");
        setContentView(web);
        hideBars();
        web.loadUrl("file:///android_asset/index.html");

        setupConsentThenAds();
    }

    /* ---------- Onay (AB/Birleşik Krallık vb. için zorunlu) ve reklamlar ---------- */

    private void setupConsentThenAds() {
        consent = UserMessagingPlatform.getConsentInformation(this);
        ConsentRequestParameters params = new ConsentRequestParameters.Builder().build();
        consent.requestConsentInfoUpdate(this, params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(this, formError -> {
                    if (consent.canRequestAds()) startAds();
                }),
                requestError -> { if (consent.canRequestAds()) startAds(); });
        // Önceki oturumda onay alınmışsa beklemeden başla.
        if (consent.canRequestAds()) startAds();
    }

    private void startAds() {
        if (adsStarted.getAndSet(true)) return;
        new Thread(() -> {
            MobileAds.initialize(this, status -> { });
            runOnUiThread(this::loadAd);
        }).start();
    }

    private void loadAd() {
        if (interstitial != null || loading || isFinishing()) return;
        loading = true;
        InterstitialAd.load(this, getString(R.string.admob_interstitial_id), new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        loading = false;
                        interstitial = ad;
                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override public void onAdShowedFullScreenContent() { js("window.nabizAdOpened&&nabizAdOpened()"); }
                            @Override public void onAdDismissedFullScreenContent() { afterAd(); }
                            @Override public void onAdFailedToShowFullScreenContent(@NonNull AdError e) { afterAd(); }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError e) {
                        loading = false;
                        interstitial = null;
                        web.postDelayed(MainActivity.this::loadAd, 60_000);   // bir dakika sonra tekrar dene
                    }
                });
    }

    private void afterAd() {
        interstitial = null;
        js("window.nabizAdClosed&&nabizAdClosed()");
        loadAd();
    }

    /** Oyun her bittiğinde çağrılır. Sayaç uygulama kapansa da korunur. */
    private void onGameOver() {
        int games = prefs.getInt("games_since_ad", 0) + 1;
        long now = SystemClock.elapsedRealtime();
        if (games >= GAMES_PER_AD && interstitial != null && now - lastAdAt >= MIN_AD_GAP_MS) {
            games = 0;
            lastAdAt = now;
            interstitial.show(this);
        } else if (interstitial == null) {
            loadAd();
        }
        prefs.edit().putInt("games_since_ad", games).apply();
    }

    private void js(String code) { if (web != null) web.post(() -> web.evaluateJavascript(code, null)); }

    /** Oyunun (JavaScript) çağırdığı yöntemler. */
    private class Bridge {
        @JavascriptInterface public void gameOver() { runOnUiThread(MainActivity.this::onGameOver); }

        @JavascriptInterface public boolean privacyRequired() {
            return consent != null && consent.getPrivacyOptionsRequirementStatus()
                    == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
        }

        @JavascriptInterface public void privacyOptions() {
            runOnUiThread(() -> UserMessagingPlatform.showPrivacyOptionsForm(MainActivity.this, e -> { }));
        }
    }

    /* ---------- Tam ekran ve yaşam döngüsü ---------- */

    private void hideBars() {
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideBars(); }
    @Override protected void onPause() { super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
