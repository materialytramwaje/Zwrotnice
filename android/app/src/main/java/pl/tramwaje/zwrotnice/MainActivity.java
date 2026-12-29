package pl.tramwaje.zwrotnice;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.browser.customtabs.CustomTabsIntent;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    static volatile MainActivity aktywnosc;
    WebView webView;
    private TextToSpeech tts;
    private boolean ttsGotowe = false;
    private String oczekujacyTekst = null;
    private static final int REQ_UPRAWNIENIA = 101;
    private static final String ADRES_LOGOWANIA = "https://materialytramwaje.github.io/Zwrotnice/auth.html";
    private boolean stronaGotowa = false;
    private String oczekujacyToken = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        aktywnosc = this;
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            WebView.setWebContentsDebuggingEnabled(true);
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.forLanguageTag("pl-PL"));
                ttsGotowe = true;
                if (oczekujacyTekst != null) {
                    String t = oczekujacyTekst;
                    oczekujacyTekst = null;
                    mow(t);
                }
            }
        });

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                stronaGotowa = true;
                if (oczekujacyToken != null) wstrzyknijToken();
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new Most(), "AndroidZwrotnice");
        webView.setBackgroundColor(0xFFFFFFFF);
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
        obsluzIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        obsluzIntent(intent);
    }

    /* link zwrotnice://auth?idToken=... z przeglądarki po zalogowaniu Google */
    private void obsluzIntent(Intent intent) {
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return;
        Uri dane = intent.getData();
        if (dane == null || !"zwrotnice".equalsIgnoreCase(dane.getScheme()) || !"auth".equalsIgnoreCase(dane.getHost())) return;
        String idToken = dane.getQueryParameter("idToken");
        String accessToken = dane.getQueryParameter("accessToken");
        if ((idToken == null || idToken.isEmpty()) && (accessToken == null || accessToken.isEmpty())) return;
        oczekujacyToken = (idToken == null ? "" : idToken) + "\n" + (accessToken == null ? "" : accessToken);
        if (stronaGotowa) wstrzyknijToken();
    }

    private void wstrzyknijToken() {
        final String token = oczekujacyToken;
        if (webView == null || token == null) return;
        wstrzyknijToken(token, 0);
    }

    private void wstrzyknijToken(final String token, final int proba) {
        if (webView == null || token == null) return;
        final String[] czesci = token.split("\n", 2);
        final String idToken = czesci.length > 0 ? czesci[0] : "";
        final String accessToken = czesci.length > 1 ? czesci[1] : "";
        final String argumenty = JSONObject.quote(idToken) + "," + JSONObject.quote(accessToken);
        webView.post(() -> {
            if (webView == null) return;
            webView.evaluateJavascript("typeof window.__apkZaloguj === 'function' ? 'gotowe' : 'czekaj'", wynik -> {
                if ("\"gotowe\"".equals(wynik)) {
                    oczekujacyToken = null;
                    webView.evaluateJavascript("window.__apkZaloguj(" + argumenty + ")", null);
                } else if (proba < 20 && webView != null) {
                    webView.postDelayed(() -> wstrzyknijToken(token, proba + 1), 250);
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            webView.resumeTimers();
        }
    }

    @Override
    protected void onDestroy() {
        if (aktywnosc == this) aktywnosc = null;
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        if (webView != null) {
            webView.removeJavascriptInterface("AndroidZwrotnice");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private void mow(String tekst) {
        runOnUiThread(() -> {
            if (tekst == null || tekst.isEmpty()) return;
            if (!ttsGotowe || tts == null) {
                oczekujacyTekst = tekst;
                return;
            }
            tts.setLanguage(Locale.forLanguageTag("pl-PL"));
            tts.speak(tekst, TextToSpeech.QUEUE_FLUSH, null, "zwrotnice");
        });
    }

    private boolean maLokalizacje() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    void zacznijLokalizacje() {
        if (maLokalizacje()) {
            Intent i = new Intent(this, LokalizacjaService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i);
            else startService(i);
            return;
        }
        List<String> upr = new ArrayList<>();
        upr.add(Manifest.permission.ACCESS_FINE_LOCATION);
        upr.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= 33) upr.add(Manifest.permission.POST_NOTIFICATIONS);
        requestPermissions(upr.toArray(new String[0]), REQ_UPRAWNIENIA);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_UPRAWNIENIA) {
            if (maLokalizacje()) {
                zacznijLokalizacje();
            } else {
                Toast.makeText(this, "Bez zgody na dokładną lokalizację GPS nie zadziała.", Toast.LENGTH_LONG).show();
            }
        }
    }

    static void wyslijGps(final android.location.Location loc) {
        final MainActivity a = aktywnosc;
        if (a == null || a.webView == null || loc == null) return;
        a.runOnUiThread(() -> {
            if (aktywnosc != a || a.webView == null) return;
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("window.gps&&gps({coords:{latitude:").append(fmt(loc.getLatitude()))
                        .append(",longitude:").append(fmt(loc.getLongitude()))
                        .append(",accuracy:").append(loc.hasAccuracy() ? fmt(loc.getAccuracy()) : "10");
                if (loc.hasSpeed()) sb.append(",speed:").append(fmt(Math.max(0f, loc.getSpeed())));
                if (loc.hasBearing() && (!loc.hasSpeed() || loc.getSpeed() > 0.8f)) {
                    sb.append(",heading:").append(fmt(loc.getBearing()));
                }
                sb.append("}})");
                a.webView.evaluateJavascript(sb.toString(), null);
            } catch (Exception ignored) {}
        });
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.7f", v);
    }

    private class Most {
        @JavascriptInterface
        public void mow(String tekst) {
            MainActivity.this.mow(tekst);
        }

        @JavascriptInterface
        public void stopMowy() {
            runOnUiThread(() -> {
                if (tts != null) tts.stop();
                oczekujacyTekst = null;
            });
        }

        @JavascriptInterface
        public void zacznijGps() {
            runOnUiThread(MainActivity.this::zacznijLokalizacje);
        }

        @JavascriptInterface
        public void zalogujGoogle() {
            runOnUiThread(() -> {
                Uri adres = Uri.parse(ADRES_LOGOWANIA);
                try {
                    new CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(MainActivity.this, adres);
                } catch (ActivityNotFoundException e) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, adres));
                    } catch (ActivityNotFoundException e2) {
                        Toast.makeText(MainActivity.this, "Nie znaleziono przeglądarki do logowania Google.", Toast.LENGTH_LONG).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void zalogowano(boolean ok, String opis) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this,
                    opis == null || opis.isEmpty() ? (ok ? "Zalogowano." : "Logowanie nieudane.") : opis,
                    Toast.LENGTH_LONG).show());
        }
    }
}
