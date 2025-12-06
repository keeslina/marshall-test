package com.frontier_silicon.components.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class CommonPreferences {
    public static final long SPOTIFY_TOKEN_EXPIRATION_TIME_DEFAULT_VALUE = -1;
    private static CommonPreferences mInstance;
    private final String CAST_TOS_ACCEPTANCE_KEY = "CAST_TOS_ACCEPTANCE_KEY";
    private final String CURRENT_THEME_KEY = "CURRENT_THEME_KEY";
    private final String LAST_CONNECTED_SPEAKER_SERIAL_NUMBER_KEY = "LAST_CONNECTED_SPEAKER_SERIAL_NUMBER_KEY";
    private final String LOGGING_ENABLED_KEY = "LOGGING_ENABLED_KEY";
    private final String SPOTIFY_ACCESS_TOKEN_KEY = "SPOTIFY_ACCESS_TOKEN_KEY";
    private final String SPOTIFY_REFRESH_TOKEN_KEY = "SPOTIFY_REFRESH_TOKEN_KEY";
    private final String SPOTIFY_TOKEN_EXPIRATION_TIME_KEY = "SPOTIFY_TOKEN_EXPIRATION_TIME_KEY";
    private final String SPOTIFY_TOKEN_TYPE_KEY = "SPOTIFY_TOKEN_TYPE_KEY";
    private final String UNLOCKED_SPEAKERS_CHECKING_DATE = "UNLOCKED_SPEAKERS_CHECKIND_DATE";
    private Context mContext;

    public static CommonPreferences getInstance() {
        if (mInstance == null) {
            mInstance = new CommonPreferences();
        }
        return mInstance;
    }

    public void init(Context context) {
        this.mContext = context;
    }

    private SharedPreferences getPreferences() {
        return PreferenceManager.getDefaultSharedPreferences(this.mContext);
    }

    private SharedPreferences.Editor getEditor() {
        return PreferenceManager.getDefaultSharedPreferences(this.mContext).edit();
    }

    public int getCurrentThemeIndex() {
        return getPreferences().getInt("CURRENT_THEME_KEY", 0);
    }

    public void setCurrentThemeIndex(int themeIndex) {
        getEditor().putInt("CURRENT_THEME_KEY", themeIndex).commit();
    }

    public boolean getLoggingEnabled() {
        return getPreferences().getBoolean("LOGGING_ENABLED_KEY", false);
    }

    public void setLoggingEnabled(boolean enabled) {
        getEditor().putBoolean("LOGGING_ENABLED_KEY", enabled).commit();
    }

    public void setSpotifyAccessToken(String accessToken) {
        getEditor().putString("SPOTIFY_ACCESS_TOKEN_KEY", accessToken).apply();
    }

    public String getSpotifyAccessToken() {
        return getPreferences().getString("SPOTIFY_ACCESS_TOKEN_KEY", "");
    }

    public void setSpotifyRefreshToken(String refreshToken) {
        getEditor().putString("SPOTIFY_REFRESH_TOKEN_KEY", refreshToken).apply();
    }

    public String getSpotifyRefreshToken() {
        return getPreferences().getString("SPOTIFY_REFRESH_TOKEN_KEY", "");
    }

    public void setSpotifyTokenExpirationTime(long time) {
        SharedPreferences.Editor editor = getEditor();
        editor.putLong("SPOTIFY_TOKEN_EXPIRATION_TIME_KEY", time);
        editor.apply();
    }

    public long getSpotifyTokenExpirationTime() {
        return getPreferences().getLong("SPOTIFY_TOKEN_EXPIRATION_TIME_KEY", -1);
    }

    public void setSpotifyTokenType(String tokenType) {
        SharedPreferences.Editor editor = getEditor();
        editor.putString("SPOTIFY_TOKEN_TYPE_KEY", tokenType);
        editor.apply();
    }

    public String getSpotifyTokenType() {
        return getPreferences().getString("SPOTIFY_TOKEN_TYPE_KEY", "");
    }

    public void putString(String key, String value) {
        getEditor().putString(key, value).commit();
    }

    public String getString(String key) {
        return getPreferences().getString(key, "");
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return getPreferences().getBoolean(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        getEditor().putBoolean(key, value).commit();
    }

    public void setCastTosAcceptance(boolean enable) {
        getEditor().putBoolean("CAST_TOS_ACCEPTANCE_KEY", enable).commit();
    }

    public boolean getCastTosAcceptance() {
        return getPreferences().getBoolean("CAST_TOS_ACCEPTANCE_KEY", false);
    }

    public void setLastConnectedDeviceSN(String serialNumber) {
        getEditor().putString("LAST_CONNECTED_SPEAKER_SERIAL_NUMBER_KEY", serialNumber).apply();
    }

    public String getLastConnectedDeviceSN() {
        return getPreferences().getString("LAST_CONNECTED_SPEAKER_SERIAL_NUMBER_KEY", "");
    }

    public void setCheckingDateForUnlockedSpeakers(String key, String value) {
        getEditor().putString("UNLOCKED_SPEAKERS_CHECKIND_DATE" + key, value).apply();
    }

    public String getCheckingDateForUnlocekdSpeakers(String key) {
        return getPreferences().getString("UNLOCKED_SPEAKERS_CHECKIND_DATE" + key, "");
    }
}
