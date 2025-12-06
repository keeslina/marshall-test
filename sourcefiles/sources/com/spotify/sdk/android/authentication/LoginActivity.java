package com.spotify.sdk.android.authentication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.os.EnvironmentCompat;
import android.util.Log;
import com.spotify.sdk.android.authentication.AuthenticationClient;
import com.spotify.sdk.android.authentication.AuthenticationResponse;

public class LoginActivity extends Activity implements AuthenticationClient.AuthenticationClientListener {
    static final String EXTRA_AUTH_REQUEST = "EXTRA_AUTH_REQUEST";
    static final String EXTRA_AUTH_RESPONSE = "EXTRA_AUTH_RESPONSE";
    private static final String NO_CALLER_ERROR = "Can't use LoginActivity with a null caller. Possible reasons: calling activity has a singleInstance mode or LoginActivity is in a singleInstance/singleTask mode";
    private static final String NO_REQUEST_ERROR = "No authentication request";
    public static final int REQUEST_CODE = 1138;
    public static final String REQUEST_KEY = "request";
    public static final String RESPONSE_KEY = "response";
    private static final int RESULT_ERROR = -2;
    private static final String TAG = LoginActivity.class.getName();
    private AuthenticationClient mAuthenticationClient = new AuthenticationClient(this);
    private boolean mBackgrounded;
    private AuthenticationRequest mRequest;

    public static Intent getAuthIntent(Activity contextActivity, AuthenticationRequest request) {
        if (contextActivity == null || request == null) {
            throw new IllegalArgumentException("Context activity or request can't be null");
        }
        Bundle bundle = new Bundle();
        bundle.putParcelable(REQUEST_KEY, request);
        Intent intent = new Intent(contextActivity, LoginActivity.class);
        intent.putExtra(EXTRA_AUTH_REQUEST, bundle);
        return intent;
    }

    static AuthenticationResponse getResponseFromIntent(Intent intent) {
        Bundle responseBundle;
        if (intent == null || (responseBundle = intent.getBundleExtra(EXTRA_AUTH_RESPONSE)) == null) {
            return null;
        }
        return (AuthenticationResponse) responseBundle.getParcelable(RESPONSE_KEY);
    }

    /* access modifiers changed from: protected */
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.mAuthenticationClient.complete(AuthenticationResponse.fromUri(intent.getData()));
    }

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.com_spotify_sdk_login_activity);
        this.mRequest = getRequestFromIntent();
        this.mAuthenticationClient.setOnCompleteListener(this);
        if (getCallingActivity() == null) {
            Log.e(TAG, NO_CALLER_ERROR);
            finish();
        } else if (this.mRequest == null) {
            Log.e(TAG, NO_REQUEST_ERROR);
            setResult(0);
            finish();
        } else {
            Log.d(TAG, this.mRequest.toUri().toString());
            this.mAuthenticationClient.authenticate(this.mRequest);
        }
    }

    private AuthenticationRequest getRequestFromIntent() {
        Bundle requestBundle = getIntent().getBundleExtra(EXTRA_AUTH_REQUEST);
        if (requestBundle == null) {
            return null;
        }
        return (AuthenticationRequest) requestBundle.getParcelable(REQUEST_KEY);
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        if (this.mBackgrounded) {
            this.mBackgrounded = false;
            onClientCancelled();
        }
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        this.mBackgrounded = true;
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        this.mAuthenticationClient.cancel();
        this.mAuthenticationClient.setOnCompleteListener((AuthenticationClient.AuthenticationClientListener) null);
        super.onDestroy();
    }

    /* access modifiers changed from: protected */
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        String errorMessage;
        char c = 65535;
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == 1138) {
            AuthenticationResponse.Builder response = new AuthenticationResponse.Builder();
            if (resultCode == -2) {
                Log.d(TAG, "Error authenticating");
                response.setType(AuthenticationResponse.Type.ERROR);
                if (intent == null) {
                    errorMessage = "Invalid message format";
                } else {
                    errorMessage = intent.getStringExtra("ERROR");
                }
                if (errorMessage == null) {
                    errorMessage = "Unknown error";
                }
                response.setError(errorMessage);
            } else if (resultCode == -1) {
                Bundle data = (Bundle) intent.getParcelableExtra("REPLY");
                if (data != null) {
                    String responseType = data.getString("RESPONSE_TYPE", EnvironmentCompat.MEDIA_UNKNOWN);
                    Log.d(TAG, "Response: " + responseType);
                    switch (responseType.hashCode()) {
                        case 3059181:
                            if (responseType.equals(AuthenticationResponse.QueryParams.CODE)) {
                                c = 1;
                                break;
                            }
                            break;
                        case 110541305:
                            if (responseType.equals("token")) {
                                c = 0;
                                break;
                            }
                            break;
                    }
                    switch (c) {
                        case 0:
                            String token = data.getString("ACCESS_TOKEN");
                            int expiresIn = data.getInt("EXPIRES_IN");
                            response.setType(AuthenticationResponse.Type.TOKEN);
                            response.setAccessToken(token);
                            response.setExpiresIn(expiresIn);
                            break;
                        case 1:
                            String code = data.getString("AUTHORIZATION_CODE");
                            response.setType(AuthenticationResponse.Type.CODE);
                            response.setCode(code);
                            break;
                        default:
                            response.setType(AuthenticationResponse.Type.UNKNOWN);
                            break;
                    }
                } else {
                    response.setType(AuthenticationResponse.Type.ERROR);
                    response.setError("Missing response data");
                }
            } else {
                response.setType(AuthenticationResponse.Type.EMPTY);
            }
            this.mAuthenticationClient.setOnCompleteListener(this);
            this.mAuthenticationClient.complete(response.build());
        }
    }

    public void onClientComplete(AuthenticationResponse response) {
        Intent resultIntent = new Intent();
        Bundle bundle = new Bundle();
        bundle.putParcelable(RESPONSE_KEY, response);
        resultIntent.putExtra(EXTRA_AUTH_RESPONSE, bundle);
        setResult(-1, resultIntent);
        finish();
    }

    public void onClientCancelled() {
        setResult(0);
        finish();
    }
}
