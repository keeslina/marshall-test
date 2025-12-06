package com.apps_lib.multiroom.webview;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.databinding.ActivityEmbeddedWebViewBinding;

public class EmbeddedWebViewActivity extends Activity {
    public static final String EMBEDDED_URL = "EMBEDDED_URL";
    /* access modifiers changed from: private */
    public ActivityEmbeddedWebViewBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_embedded_web_view, (ViewGroup) null);
        this.mBinding = (ActivityEmbeddedWebViewBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setTitle(R.string.app_name);
        setupControls();
    }

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getAction() == 0) {
            switch (keyCode) {
                case 4:
                    if (this.mBinding.webView.canGoBack()) {
                        this.mBinding.webView.goBack();
                    } else {
                        finish();
                    }
                    return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @SuppressLint({"SetJavaScriptEnabled"})
    private void setupControls() {
        Intent intent = getIntent();
        String url = null;
        if (intent != null) {
            url = intent.getStringExtra(EMBEDDED_URL);
        }
        if (url == null) {
            Toast.makeText(this, getResources().getString(R.string.something_went_wrong), 0).show();
            finish();
        }
        WebSettings webSettings = this.mBinding.webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        this.mBinding.webView.setBackgroundColor(0);
        this.mBinding.webView.setWebViewClient(new EmbeddedWebViewClient());
        this.mBinding.webView.setWebChromeClient(new EmbeddedWebChromeClient());
        this.mBinding.webView.loadUrl(url);
    }

    private class EmbeddedWebViewClient extends WebViewClient {
        private EmbeddedWebViewClient() {
        }

        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return false;
        }

        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            EmbeddedWebViewActivity.this.mBinding.progressLoading.setProgress(0);
            EmbeddedWebViewActivity.this.mBinding.progressLoading.setVisibility(0);
        }

        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            EmbeddedWebViewActivity.this.mBinding.progressLoading.setVisibility(4);
        }
    }

    private class EmbeddedWebChromeClient extends WebChromeClient {
        private EmbeddedWebChromeClient() {
        }

        public void onProgressChanged(WebView view, int newProgress) {
            super.onProgressChanged(view, newProgress);
            EmbeddedWebViewActivity.this.mBinding.progressLoading.setProgress(newProgress);
        }
    }
}
