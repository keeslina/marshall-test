package com.spotify.sdk.android.authentication;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.spotify.sdk.android.authentication.AuthenticationHandler;
import com.spotify.sdk.android.authentication.AuthenticationRequest;

class LoginDialog extends Dialog {
    private static final int DEFAULT_THEME = 16973840;
    private static final int MAX_HEIGHT_DP = 640;
    private static final int MAX_WIDTH_DP = 400;
    private static final String TAG = LoginDialog.class.getName();
    private static final String WEBVIEW_URIS = "^(.+\\.facebook\\.com)|(accounts\\.spotify\\.com)$";
    /* access modifiers changed from: private */
    public boolean mAttached;
    private AuthenticationHandler.OnCompleteListener mListener;
    /* access modifiers changed from: private */
    public ProgressDialog mProgressDialog;
    private boolean mResultDelivered;
    private final Uri mUri;

    public LoginDialog(Activity contextActivity, AuthenticationRequest request) {
        super(contextActivity, DEFAULT_THEME);
        this.mUri = request.toUri();
    }

    public LoginDialog(Activity contextActivity, int theme, AuthenticationRequest request) {
        super(contextActivity, theme);
        this.mUri = request.toUri();
    }

    public void setOnCompleteListener(AuthenticationHandler.OnCompleteListener listener) {
        this.mListener = listener;
    }

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mResultDelivered = false;
        this.mProgressDialog = new ProgressDialog(getContext());
        this.mProgressDialog.setMessage(getContext().getString(R.string.com_spotify_sdk_login_progress));
        this.mProgressDialog.requestWindowFeature(1);
        this.mProgressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            public void onCancel(DialogInterface dialogInterface) {
                LoginDialog.this.dismiss();
            }
        });
        requestWindowFeature(1);
        getWindow().setSoftInputMode(16);
        getWindow().setBackgroundDrawableResource(17301673);
        setContentView(R.layout.com_spotify_sdk_login_dialog);
        setLayoutSize();
        createWebView(this.mUri);
    }

    @SuppressLint({"SetJavaScriptEnabled"})
    private void createWebView(Uri uri) {
        if (!internetPermissionGranted()) {
            Log.e(TAG, "Missing INTERNET permission");
        }
        final WebView webView = (WebView) findViewById(R.id.com_spotify_sdk_login_webview);
        final LinearLayout mWebViewContainer = (LinearLayout) findViewById(R.id.com_spotify_sdk_login_webview_container);
        final String redirectUri = uri.getQueryParameter(AuthenticationRequest.QueryParams.REDIRECT_URI);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setSaveFormData(false);
        webSettings.setSavePassword(false);
        webView.setWebViewClient(new WebViewClient() {
            public void onPageFinished(WebView view, String url) {
                if (LoginDialog.this.mAttached) {
                    LoginDialog.this.mProgressDialog.dismiss();
                }
                webView.setVisibility(0);
                mWebViewContainer.setVisibility(0);
                super.onPageFinished(view, url);
            }

            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (LoginDialog.this.mAttached) {
                    LoginDialog.this.mProgressDialog.show();
                }
            }

            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Uri uri = Uri.parse(url);
                if (url.startsWith(redirectUri)) {
                    LoginDialog.this.sendComplete(uri);
                    return true;
                } else if (uri.getAuthority().matches(LoginDialog.WEBVIEW_URIS)) {
                    return false;
                } else {
                    LoginDialog.this.getContext().startActivity(new Intent("android.intent.action.VIEW", uri));
                    return true;
                }
            }

            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                LoginDialog.this.sendError(new Error(String.format("%s, code: %s, failing url: %s", new Object[]{description, Integer.valueOf(errorCode), failingUrl})));
            }
        });
        webView.loadUrl(uri.toString());
    }

    /* access modifiers changed from: private */
    public void sendComplete(Uri responseUri) {
        this.mResultDelivered = true;
        if (this.mListener != null) {
            this.mListener.onComplete(AuthenticationResponse.fromUri(responseUri));
        }
        close();
    }

    /* access modifiers changed from: private */
    public void sendError(Throwable error) {
        this.mResultDelivered = true;
        if (this.mListener != null) {
            this.mListener.onError(error);
        }
        close();
    }

    public void onAttachedToWindow() {
        this.mAttached = true;
        super.onAttachedToWindow();
    }

    public void onDetachedFromWindow() {
        this.mAttached = false;
        super.onDetachedFromWindow();
    }

    /* access modifiers changed from: protected */
    public void onStop() {
        if (!this.mResultDelivered && this.mListener != null) {
            this.mListener.onCancel();
        }
        this.mResultDelivered = true;
        this.mProgressDialog.dismiss();
        super.onStop();
    }

    public void close() {
        if (this.mAttached) {
            dismiss();
        }
    }

    private boolean internetPermissionGranted() {
        return getContext().getPackageManager().checkPermission("android.permission.INTERNET", getContext().getPackageName()) == 0;
    }

    private void setLayoutSize() {
        Display display = ((WindowManager) getContext().getSystemService("window")).getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        display.getMetrics(metrics);
        int dialogWidth = -1;
        int dialogHeight = -1;
        if (((float) metrics.widthPixels) / metrics.density > 400.0f) {
            dialogWidth = (int) (metrics.density * 400.0f);
        }
        if (((float) metrics.heightPixels) / metrics.density > 640.0f) {
            dialogHeight = (int) (metrics.density * 640.0f);
        }
        ((LinearLayout) findViewById(R.id.com_spotify_sdk_login_webview_container)).setLayoutParams(new FrameLayout.LayoutParams(dialogWidth, dialogHeight, 17));
    }

    static void clearCookies(Context context) {
        WebViewUtils.clearFacebookCookies(context);
        WebViewUtils.clearCookiesForDomain(context, "spotify.com");
        WebViewUtils.clearCookiesForDomain(context, ".spotify.com");
        WebViewUtils.clearCookiesForDomain(context, "https://spotify.com");
        WebViewUtils.clearCookiesForDomain(context, "https://.spotify.com");
    }
}
