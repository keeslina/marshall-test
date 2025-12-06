package com.spotify.sdk.android.authentication;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.v4.os.EnvironmentCompat;

public class AuthenticationResponse implements Parcelable {
    public static final Parcelable.Creator<AuthenticationResponse> CREATOR = new Parcelable.Creator<AuthenticationResponse>() {
        public AuthenticationResponse createFromParcel(Parcel source) {
            return new AuthenticationResponse(source);
        }

        public AuthenticationResponse[] newArray(int size) {
            return new AuthenticationResponse[size];
        }
    };
    private final String mAccessToken;
    private final String mCode;
    private final String mError;
    private final int mExpiresIn;
    private final String mState;
    private final Type mType;

    public enum Type {
        CODE(QueryParams.CODE),
        TOKEN("token"),
        ERROR(QueryParams.ERROR),
        EMPTY("empty"),
        UNKNOWN(EnvironmentCompat.MEDIA_UNKNOWN);
        
        private final String mType;

        private Type(String type) {
            this.mType = type;
        }

        public String toString() {
            return this.mType;
        }
    }

    static final class QueryParams {
        public static final String ACCESS_TOKEN = "access_token";
        public static final String CODE = "code";
        public static final String ERROR = "error";
        public static final String EXPIRES_IN = "expires_in";
        public static final String STATE = "state";

        QueryParams() {
        }
    }

    public static class Builder {
        private String mAccessToken;
        private String mCode;
        private String mError;
        private int mExpiresIn;
        private String mState;
        private Type mType;

        public Builder setType(Type type) {
            this.mType = type;
            return this;
        }

        public Builder setCode(String code) {
            this.mCode = code;
            return this;
        }

        public Builder setAccessToken(String accessToken) {
            this.mAccessToken = accessToken;
            return this;
        }

        public Builder setState(String state) {
            this.mState = state;
            return this;
        }

        public Builder setError(String error) {
            this.mError = error;
            return this;
        }

        public Builder setExpiresIn(int expiresIn) {
            this.mExpiresIn = expiresIn;
            return this;
        }

        public AuthenticationResponse build() {
            return new AuthenticationResponse(this.mType, this.mCode, this.mAccessToken, this.mState, this.mError, this.mExpiresIn);
        }
    }

    private AuthenticationResponse(Type type, String code, String accessToken, String state, String error, int expiresIn) {
        this.mType = type == null ? Type.UNKNOWN : type;
        this.mCode = code;
        this.mAccessToken = accessToken;
        this.mState = state;
        this.mError = error;
        this.mExpiresIn = expiresIn;
    }

    public AuthenticationResponse(Parcel source) {
        this.mExpiresIn = source.readInt();
        this.mError = source.readString();
        this.mState = source.readString();
        this.mAccessToken = source.readString();
        this.mCode = source.readString();
        this.mType = Type.values()[source.readInt()];
    }

    public static AuthenticationResponse fromUri(Uri uri) {
        Builder builder = new Builder();
        if (uri == null) {
            builder.setType(Type.EMPTY);
            return builder.build();
        }
        String possibleError = uri.getQueryParameter(QueryParams.ERROR);
        if (possibleError != null) {
            String state = uri.getQueryParameter("state");
            builder.setError(possibleError);
            builder.setState(state);
            builder.setType(Type.ERROR);
            return builder.build();
        }
        String possibleCode = uri.getQueryParameter(QueryParams.CODE);
        if (possibleCode != null) {
            String state2 = uri.getQueryParameter("state");
            builder.setCode(possibleCode);
            builder.setState(state2);
            builder.setType(Type.CODE);
            return builder.build();
        }
        String possibleImplicit = uri.getEncodedFragment();
        if (possibleImplicit == null || possibleImplicit.length() <= 0) {
            builder.setType(Type.UNKNOWN);
            return builder.build();
        }
        String accessToken = null;
        String state3 = null;
        String expiresIn = null;
        for (String part : possibleImplicit.split("&")) {
            String[] partSplit = part.split("=");
            if (partSplit.length == 2) {
                if (partSplit[0].startsWith(QueryParams.ACCESS_TOKEN)) {
                    accessToken = Uri.decode(partSplit[1]);
                }
                if (partSplit[0].startsWith("state")) {
                    state3 = Uri.decode(partSplit[1]);
                }
                if (partSplit[0].startsWith(QueryParams.EXPIRES_IN)) {
                    expiresIn = Uri.decode(partSplit[1]);
                }
            }
        }
        builder.setAccessToken(accessToken);
        builder.setState(state3);
        if (expiresIn != null) {
            try {
                builder.setExpiresIn(Integer.parseInt(expiresIn));
            } catch (NumberFormatException e) {
            }
        }
        builder.setType(Type.TOKEN);
        return builder.build();
    }

    public Type getType() {
        return this.mType;
    }

    public String getCode() {
        return this.mCode;
    }

    public String getAccessToken() {
        return this.mAccessToken;
    }

    public String getState() {
        return this.mState;
    }

    public String getError() {
        return this.mError;
    }

    public int getExpiresIn() {
        return this.mExpiresIn;
    }

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mExpiresIn);
        dest.writeString(this.mError);
        dest.writeString(this.mState);
        dest.writeString(this.mAccessToken);
        dest.writeString(this.mCode);
        dest.writeInt(this.mType.ordinal());
    }
}
