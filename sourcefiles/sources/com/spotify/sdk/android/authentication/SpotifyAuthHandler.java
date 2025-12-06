package com.spotify.sdk.android.authentication;

import android.app.Activity;
import android.util.Log;
import com.spotify.sdk.android.authentication.AuthenticationHandler;

class SpotifyAuthHandler implements AuthenticationHandler {
    private static String TAG = SpotifyAuthHandler.class.getSimpleName();
    private SpotifyAuthActivity mSpotifyAuthActivity;

    SpotifyAuthHandler() {
    }

    public boolean start(Activity contextActivity, AuthenticationRequest request) {
        Log.d(TAG, "start");
        this.mSpotifyAuthActivity = new SpotifyAuthActivity(contextActivity, request);
        return this.mSpotifyAuthActivity.startAuthActivity();
    }

    public void stop() {
        Log.d(TAG, "stop");
        if (this.mSpotifyAuthActivity != null) {
            this.mSpotifyAuthActivity.stopAuthActivity();
        }
    }

    public void setOnCompleteListener(AuthenticationHandler.OnCompleteListener listener) {
    }
}
