package com.example.nexapos;

import android.os.Bundle;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class HelpActivity extends AppCompatActivity {
    private WebView web;
    private boolean offline;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_help);
        UiInsets.apply(this);
        web = findViewById(R.id.webHelp);
        web.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE); // no old copy
        web.setWebViewClient(new WebViewClient() { // links stay inside the app
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    offline = true;
                    view.loadUrl("file:///android_asset/help_offline.html");
                }
            }
        });
        web.loadUrl(getString(R.string.api_base_url) + "help.html");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!offline && web.canGoBack()) web.goBack();
                else finish();
            }
        });
    }
}
