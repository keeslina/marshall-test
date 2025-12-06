package com.spotify.sdk.android.authentication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import com.spotify.sdk.android.authentication.AuthenticationHandler;
import com.spotify.sdk.android.authentication.AuthenticationResponse;
import java.util.ArrayList;
import java.util.List;

public class AuthenticationClient {
    private AuthenticationClientListener mAuthenticationClientListener;
    private List<AuthenticationHandler> mAuthenticationHandlers = new ArrayList();
    private boolean mAuthenticationPending;
    private AuthenticationHandler mCurrentHandler;
    private final Activity mLoginActivity;

    interface AuthenticationClientListener {
        void onClientCancelled();

        void onClientComplete(AuthenticationResponse authenticationResponse);
    }

    public static void openLoginInBrowser(Activity contextActivity, AuthenticationRequest request) {
        contextActivity.startActivity(new Intent("android.intent.action.VIEW", request.toUri()));
    }

    public static Intent createLoginActivityIntent(Activity contextActivity, AuthenticationRequest request) {
        return LoginActivity.getAuthIntent(contextActivity, request);
    }

    public static void openLoginActivity(Activity contextActivity, int requestCode, AuthenticationRequest request) {
        contextActivity.startActivityForResult(createLoginActivityIntent(contextActivity, request), requestCode);
    }

    public static void stopLoginActivity(Activity contextActivity, int requestCode) {
        contextActivity.finishActivity(requestCode);
    }

    public static void clearCookies(Context context) {
        LoginDialog.clearCookies(context);
    }

    public static AuthenticationResponse getResponse(int resultCode, Intent intent) {
        if (resultCode != -1 || LoginActivity.getResponseFromIntent(intent) == null) {
            return new AuthenticationResponse.Builder().setType(AuthenticationResponse.Type.EMPTY).build();
        }
        return LoginActivity.getResponseFromIntent(intent);
    }

    public AuthenticationClient(Activity activity) {
        this.mLoginActivity = activity;
        this.mAuthenticationHandlers.add(new SpotifyAuthHandler());
        this.mAuthenticationHandlers.add(new CustomTabAuthHandler());
        this.mAuthenticationHandlers.add(new WebViewAuthHandler());
    }

    /* access modifiers changed from: package-private */
    public void setOnCompleteListener(AuthenticationClientListener listener) {
        this.mAuthenticationClientListener = listener;
    }

    /* access modifiers changed from: package-private */
    public void authenticate(AuthenticationRequest request) {
        if (!this.mAuthenticationPending) {
            this.mAuthenticationPending = true;
            for (AuthenticationHandler authHandler : this.mAuthenticationHandlers) {
                if (tryAuthenticationHandler(authHandler, request)) {
                    this.mCurrentHandler = authHandler;
                    return;
                }
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void cancel() {
        if (this.mAuthenticationPending) {
            this.mAuthenticationPending = false;
            closeAuthenticationHandler(this.mCurrentHandler);
            if (this.mAuthenticationClientListener != null) {
                this.mAuthenticationClientListener.onClientCancelled();
                this.mAuthenticationClientListener = null;
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void complete(AuthenticationResponse response) {
        sendComplete(this.mCurrentHandler, response);
    }

    /* access modifiers changed from: private */
    public void sendComplete(AuthenticationHandler authHandler, AuthenticationResponse response) {
        this.mAuthenticationPending = false;
        closeAuthenticationHandler(authHandler);
        if (this.mAuthenticationClientListener != null) {
            this.mAuthenticationClientListener.onClientComplete(response);
            this.mAuthenticationClientListener = null;
        }
    }

    private boolean tryAuthenticationHandler(final AuthenticationHandler authHandler, AuthenticationRequest request) {
        authHandler.setOnCompleteListener(new AuthenticationHandler.OnCompleteListener() {
            public void onComplete(AuthenticationResponse response) {
                AuthenticationClient.this.sendComplete(authHandler, response);
            }

            public void onCancel() {
                AuthenticationClient.this.sendComplete(authHandler, new AuthenticationResponse.Builder().setType(AuthenticationResponse.Type.EMPTY).build());
            }

            public void onError(Throwable error) {
                AuthenticationClient.this.sendComplete(authHandler, new AuthenticationResponse.Builder().setType(AuthenticationResponse.Type.ERROR).setError(error.getMessage()).build());
            }
        });
        if (authHandler.start(this.mLoginActivity, request)) {
            return true;
        }
        closeAuthenticationHandler(authHandler);
        return false;
    }

    private void closeAuthenticationHandler(AuthenticationHandler authHandler) {
        if (authHandler != null) {
            authHandler.setOnCompleteListener((AuthenticationHandler.OnCompleteListener) null);
            authHandler.stop();
        }
    }
}
