package com.spotify.sdk.android.authentication;

import android.net.Uri;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import com.spotify.sdk.android.authentication.AuthenticationResponse;
import java.util.HashMap;
import java.util.Map;

public class AuthenticationRequest implements Parcelable {
    static final String ACCOUNTS_AUTHORITY = "accounts.spotify.com";
    static final String ACCOUNTS_PATH = "authorize";
    static final String ACCOUNTS_SCHEME = "https";
    public static final Parcelable.Creator<AuthenticationRequest> CREATOR = new Parcelable.Creator<AuthenticationRequest>() {
        public AuthenticationRequest createFromParcel(Parcel source) {
            return new AuthenticationRequest(source);
        }

        public AuthenticationRequest[] newArray(int size) {
            return new AuthenticationRequest[size];
        }
    };
    static final String SCOPES_SEPARATOR = " ";
    private final String mClientId;
    private final Map<String, String> mCustomParams;
    private final String mRedirectUri;
    private final String mResponseType;
    private final String[] mScopes;
    private final String mState;

    static final class QueryParams {
        public static final String CLIENT_ID = "client_id";
        public static final String REDIRECT_URI = "redirect_uri";
        public static final String RESPONSE_TYPE = "response_type";
        public static final String SCOPE = "scope";
        public static final String SHOW_DIALOG = "show_dialog";
        public static final String STATE = "state";

        QueryParams() {
        }
    }

    public static class Builder {
        private final String mClientId;
        private final Map<String, String> mCustomParams = new HashMap();
        private final String mRedirectUri;
        private final AuthenticationResponse.Type mResponseType;
        private String[] mScopes;
        private String mState;

        public Builder(String clientId, AuthenticationResponse.Type responseType, String redirectUri) {
            if (clientId == null) {
                throw new IllegalArgumentException("Client ID can't be null");
            } else if (responseType == null) {
                throw new IllegalArgumentException("Response type can't be null");
            } else if (redirectUri == null || redirectUri.length() == 0) {
                throw new IllegalArgumentException("Redirect URI can't be null or empty");
            } else {
                this.mClientId = clientId;
                this.mResponseType = responseType;
                this.mRedirectUri = redirectUri;
            }
        }

        public Builder setState(String state) {
            this.mState = state;
            return this;
        }

        public Builder setScopes(String[] scopes) {
            this.mScopes = scopes;
            return this;
        }

        public Builder setCustomParam(String key, String value) {
            if (key == null || key.isEmpty()) {
                throw new IllegalArgumentException("Custom parameter key can't be null or empty");
            } else if (value == null || value.isEmpty()) {
                throw new IllegalArgumentException("Custom parameter value can't be null or empty");
            } else {
                this.mCustomParams.put(key, value);
                return this;
            }
        }

        public AuthenticationRequest build() {
            return new AuthenticationRequest(this.mClientId, this.mResponseType, this.mRedirectUri, this.mState, this.mScopes, this.mCustomParams);
        }
    }

    public AuthenticationRequest(Parcel source) {
        this.mClientId = source.readString();
        this.mResponseType = source.readString();
        this.mRedirectUri = source.readString();
        this.mState = source.readString();
        this.mScopes = source.createStringArray();
        this.mCustomParams = new HashMap();
        Bundle bundle = source.readBundle(getClass().getClassLoader());
        for (String key : bundle.keySet()) {
            this.mCustomParams.put(key, bundle.getString(key));
        }
    }

    public String getClientId() {
        return this.mClientId;
    }

    public String getResponseType() {
        return this.mResponseType;
    }

    public String getRedirectUri() {
        return this.mRedirectUri;
    }

    public String getState() {
        return this.mState;
    }

    public String[] getScopes() {
        return this.mScopes;
    }

    public String getCustomParam(String key) {
        return this.mCustomParams.get(key);
    }

    private AuthenticationRequest(String clientId, AuthenticationResponse.Type responseType, String redirectUri, String state, String[] scopes, Map<String, String> customParams) {
        this.mClientId = clientId;
        this.mResponseType = responseType.toString();
        this.mRedirectUri = redirectUri;
        this.mState = state;
        this.mScopes = scopes;
        this.mCustomParams = customParams;
    }

    public Uri toUri() {
        Uri.Builder uriBuilder = new Uri.Builder();
        uriBuilder.scheme(ACCOUNTS_SCHEME).authority(ACCOUNTS_AUTHORITY).appendPath(ACCOUNTS_PATH).appendQueryParameter(QueryParams.CLIENT_ID, this.mClientId).appendQueryParameter(QueryParams.RESPONSE_TYPE, this.mResponseType).appendQueryParameter(QueryParams.REDIRECT_URI, this.mRedirectUri).appendQueryParameter(QueryParams.SHOW_DIALOG, "true");
        if (this.mScopes != null && this.mScopes.length > 0) {
            uriBuilder.appendQueryParameter(QueryParams.SCOPE, scopesToString());
        }
        if (this.mState != null) {
            uriBuilder.appendQueryParameter("state", this.mState);
        }
        if (this.mCustomParams.size() > 0) {
            for (Map.Entry<String, String> entry : this.mCustomParams.entrySet()) {
                uriBuilder.appendQueryParameter(entry.getKey(), entry.getValue());
            }
        }
        return uriBuilder.build();
    }

    private String scopesToString() {
        StringBuilder concatScopes = new StringBuilder();
        for (String scope : this.mScopes) {
            concatScopes.append(scope);
            concatScopes.append(SCOPES_SEPARATOR);
        }
        return concatScopes.toString().trim();
    }

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.mClientId);
        dest.writeString(this.mResponseType);
        dest.writeString(this.mRedirectUri);
        dest.writeString(this.mState);
        dest.writeStringArray(this.mScopes);
        Bundle bundle = new Bundle();
        for (Map.Entry<String, String> entry : this.mCustomParams.entrySet()) {
            bundle.putString(entry.getKey(), entry.getValue());
        }
        dest.writeBundle(bundle);
    }
}
