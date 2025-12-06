package com.spotify.sdk.android.authentication;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;

public class SpotifyAuthActivity {
    static final String EXTRA_ERROR = "ERROR";
    static final String EXTRA_REPLY = "REPLY";
    private static final String EXTRA_VERSION = "VERSION";
    static final String KEY_ACCESS_TOKEN = "ACCESS_TOKEN";
    static final String KEY_AUTHORIZATION_CODE = "AUTHORIZATION_CODE";
    static final String KEY_CLIENT_ID = "CLIENT_ID";
    static final String KEY_EXPIRES_IN = "EXPIRES_IN";
    static final String KEY_REDIRECT_URI = "REDIRECT_URI";
    static final String KEY_REQUESTED_SCOPES = "SCOPES";
    static final String KEY_RESPONSE_TYPE = "RESPONSE_TYPE";
    private static final int PROTOCOL_VERSION = 1;
    static final String RESPONSE_TYPE_CODE = "code";
    static final String RESPONSE_TYPE_TOKEN = "token";
    private static final String SPOTIFY_AUTH_ACTIVITY_ACTION = "com.spotify.sso.action.START_AUTH_FLOW";
    private static final String SPOTIFY_PACKAGE_NAME = "com.spotify.music";
    private static final String[] SPOTIFY_PACKAGE_SUFFIXES = {".debug", ".canary", ".partners", ""};
    private Activity mContextActivity;
    private AuthenticationRequest mRequest;

    public SpotifyAuthActivity(Activity contextActivity, AuthenticationRequest request) {
        this.mContextActivity = contextActivity;
        this.mRequest = request;
    }

    public boolean startAuthActivity() {
        Intent intent = createAuthActivityIntent();
        if (intent == null) {
            return false;
        }
        intent.putExtra(EXTRA_VERSION, 1);
        intent.putExtra(KEY_CLIENT_ID, this.mRequest.getClientId());
        intent.putExtra(KEY_REDIRECT_URI, this.mRequest.getRedirectUri());
        intent.putExtra(KEY_RESPONSE_TYPE, this.mRequest.getResponseType());
        intent.putExtra(KEY_REQUESTED_SCOPES, this.mRequest.getScopes());
        try {
            this.mContextActivity.startActivityForResult(intent, LoginActivity.REQUEST_CODE);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }

    private Intent createAuthActivityIntent() {
        Intent intent = null;
        String[] strArr = SPOTIFY_PACKAGE_SUFFIXES;
        int length = strArr.length;
        for (int i = 0; i < length; i++) {
            intent = tryResolveActivity(SPOTIFY_PACKAGE_NAME + strArr[i]);
            if (intent != null) {
                break;
            }
        }
        return intent;
    }

    private Intent tryResolveActivity(String packageName) {
        Intent intent = new Intent(SPOTIFY_AUTH_ACTIVITY_ACTION);
        intent.setPackage(packageName);
        if (intent.resolveActivity(this.mContextActivity.getPackageManager()) == null) {
            return null;
        }
        return intent;
    }

    public void stopAuthActivity() {
        this.mContextActivity.finishActivity(LoginActivity.REQUEST_CODE);
    }
}
