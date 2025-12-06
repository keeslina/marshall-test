package com.apps_lib.multiroom.presets.spotify;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.components.common.CommonPreferences;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.spotify.sdk.android.authentication.AuthenticationClient;
import com.spotify.sdk.android.authentication.AuthenticationRequest;
import com.spotify.sdk.android.authentication.AuthenticationResponse;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

public class SpotifyAuthenticator {
    private static final int ACTIVITY_REQUEST_RESULT_CODE = 4242;
    /* access modifiers changed from: private */
    public String mAccessToken;
    private String mClientID;
    private long mExpirationTime;
    private String mRedirectURL;
    private String mRefreshToken;
    private String mServerEndpoint;
    /* access modifiers changed from: private */
    public String mTokenType;

    private enum RefreshType {
        Swap,
        Refresh
    }

    public void init(String redirectURL, String clientID, String serverEndpoint) {
        this.mRedirectURL = redirectURL;
        this.mClientID = clientID;
        this.mServerEndpoint = serverEndpoint;
        this.mAccessToken = CommonPreferences.getInstance().getSpotifyAccessToken();
        this.mRefreshToken = CommonPreferences.getInstance().getSpotifyRefreshToken();
        this.mExpirationTime = CommonPreferences.getInstance().getSpotifyTokenExpirationTime();
        this.mTokenType = CommonPreferences.getInstance().getSpotifyTokenType();
    }

    public void loginSpotify(Activity activity) {
        AuthenticationRequest.Builder builder = new AuthenticationRequest.Builder(this.mClientID, AuthenticationResponse.Type.CODE, this.mRedirectURL);
        builder.setScopes(new String[]{"streaming", "user-read-private"});
        AuthenticationClient.openLoginActivity(activity, ACTIVITY_REQUEST_RESULT_CODE, builder.build());
    }

    public void onSpotifyAuthenticationResponseReceived(int requestCode, int resultCode, Intent intent, ISpotifyRefreshAuthorizationListener listener) {
        AuthenticationResponse response;
        if (requestCode == ACTIVITY_REQUEST_RESULT_CODE) {
            switch (AuthenticationClient.getResponse(resultCode, intent).getType()) {
                case CODE:
                    swapAccessToken(response.getCode(), listener);
                    return;
                default:
                    listener.onAccessTokenRefreshed(false);
                    return;
            }
        }
    }

    public boolean isSpotifyAccountExpired() {
        return System.currentTimeMillis() > this.mExpirationTime;
    }

    public void refreshToken(ISpotifyRefreshAuthorizationListener listener) {
        requestRefreshToken(listener);
    }

    private void swapAccessToken(String code, ISpotifyRefreshAuthorizationListener listener) {
        doRequest(RefreshType.Swap, code, listener);
    }

    /* access modifiers changed from: package-private */
    public void getAccessTokenAsync(final IAccessTokenListener listener) {
        refreshTokenIfNeeded(new ISpotifyRefreshAuthorizationListener() {
            public void onAccessTokenRefreshed(boolean result) {
                listener.onAccessTokenRetrieved(SpotifyAuthenticator.this.mTokenType + " " + SpotifyAuthenticator.this.mAccessToken);
            }
        });
    }

    public boolean isSpotifyLinked() {
        return !TextUtils.isEmpty(this.mRefreshToken);
    }

    /* access modifiers changed from: private */
    public void parseRefreshTokenResponse(String jsonResponse) {
        try {
            JSONObject jsonObject = new JSONObject(jsonResponse);
            String accessToken = jsonObject.getString(AuthenticationResponse.QueryParams.ACCESS_TOKEN);
            this.mAccessToken = accessToken;
            CommonPreferences.getInstance().setSpotifyAccessToken(accessToken);
            String tokenType = jsonObject.getString("token_type");
            this.mTokenType = tokenType;
            CommonPreferences.getInstance().setSpotifyTokenType(tokenType);
            if (jsonObject.has("refresh_token")) {
                String refreshToken = jsonObject.getString("refresh_token");
                this.mRefreshToken = refreshToken;
                CommonPreferences.getInstance().setSpotifyRefreshToken(refreshToken);
            }
            this.mExpirationTime = ((long) ((jsonObject.getInt(AuthenticationResponse.QueryParams.EXPIRES_IN) - 30) * 1000)) + System.currentTimeMillis();
            CommonPreferences.getInstance().setSpotifyTokenExpirationTime(this.mExpirationTime);
        } catch (JSONException e) {
            ThrowableExtension.printStackTrace(e);
        }
    }

    private void refreshTokenIfNeeded(ISpotifyRefreshAuthorizationListener listener) {
        if (System.currentTimeMillis() > this.mExpirationTime) {
            requestRefreshToken(listener);
        } else {
            listener.onAccessTokenRefreshed(true);
        }
    }

    private void requestRefreshToken(ISpotifyRefreshAuthorizationListener listener) {
        doRequest(RefreshType.Refresh, this.mRefreshToken, listener);
    }

    private void doRequest(RefreshType refreshType, String paramValue, final ISpotifyRefreshAuthorizationListener listener) {
        String url = getRefreshUrl(refreshType);
        NetRemote.getOkHttpClient().newCall(new Request.Builder().url(url).post(getParamDependantToRefreshType(refreshType, paramValue)).build()).enqueue(new Callback() {
            public void onFailure(Call call, IOException e) {
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        if (listener != null) {
                            listener.onAccessTokenRefreshed(false);
                        }
                    }
                }, true);
            }

            public void onResponse(Call call, final Response response) throws IOException {
                final String result = response.isSuccessful() ? response.body().string() : "";
                response.close();
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        if (response.isSuccessful()) {
                            SpotifyAuthenticator.this.parseRefreshTokenResponse(result);
                            if (listener != null) {
                                listener.onAccessTokenRefreshed(true);
                            }
                        } else if (listener != null) {
                            listener.onAccessTokenRefreshed(false);
                        }
                    }
                }, true);
            }
        });
    }

    private RequestBody getParamDependantToRefreshType(RefreshType refreshType, String paramValue) {
        FormBody.Builder formBody = new FormBody.Builder();
        switch (refreshType) {
            case Swap:
                formBody.add(AuthenticationResponse.QueryParams.CODE, paramValue);
                break;
            case Refresh:
                formBody.add("refresh_token", paramValue);
                break;
        }
        return formBody.build();
    }

    private String getRefreshUrl(RefreshType refreshType) {
        switch (refreshType) {
            case Swap:
                return this.mServerEndpoint + "/swap";
            case Refresh:
                return this.mServerEndpoint + "/refresh";
            default:
                return null;
        }
    }

    /* access modifiers changed from: package-private */
    public String getAccessToken() {
        return this.mAccessToken;
    }

    public void dispose() {
        this.mAccessToken = "";
        this.mRefreshToken = "";
        this.mExpirationTime = 0;
        this.mTokenType = "";
        CommonPreferences.getInstance().setSpotifyAccessToken("");
        CommonPreferences.getInstance().setSpotifyTokenType("");
        CommonPreferences.getInstance().setSpotifyRefreshToken("");
    }
}
