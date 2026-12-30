
package com.ffmax.panel;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public class MainActivity extends Activity {

    private WebView web;
    private static final String GAME_PACKAGE = "com.dts.freefiremax";

    private void openGame() {
        try {
            Intent intent = getPackageManager()
                    .getLaunchIntentForPackage(GAME_PACKAGE);

            if (intent != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this,
                        "Free Fire MAX nahi mila. Package check karo.",
                        Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this,
                    "Game open nahi hua: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        web = new WebView(this);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);

        web.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, String url) {

                if (url.startsWith("intent://")) {
                    try {
                        Intent i = Intent.parseUri(
                                url, Intent.URI_INTENT_SCHEME);

                        if (i.resolveActivity(getPackageManager()) != null) {
                            startActivity(i);
                        } else {
                            openGame();
                        }
                    } catch (Exception e) {
                        openGame();
                    }
                    return true;
                }

                if (url.startsWith("game://")) {
                    openGame();
                    return true;
                }

                if (url.startsWith("https://") ||
                    url.startsWith("http://")) {
                    startActivity(new Intent(
                            Intent.ACTION_VIEW, Uri.parse(url)));
                    return true;
                }

                return false;
            }
        });

        web.setWebChromeClient(new WebChromeClient());
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
