package com.apps_lib.multiroom.persistence;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PersistenceMgr {
    private static PersistenceMgr mInstance;
    private final String LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE = "LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE";
    private final String SHOWING_UPDATE_SPEAKER_AVAILABLE_DATE = "SHOWING_UPDATE_SPEAKER_AVAILABLE_DATE";
    private final String UNLOCKED_SPEAKERS_CHECKING_DATE = "UNLOCKED_SPEAKERS_CHECKIND_DATE";
    private final String UPDATE_SPEAKER_AVAILABLE_DATE = "UPDATE_SPEAKER_AVAILABLE_DATE";
    private Context mContext;

    public static PersistenceMgr getInstance() {
        if (mInstance == null) {
            mInstance = new PersistenceMgr();
        }
        return mInstance;
    }

    private PersistenceMgr() {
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

    public void setCheckingDateForUnlockedSpeakers(String key, String value) {
        getEditor().putString("UNLOCKED_SPEAKERS_CHECKIND_DATE" + key, value).apply();
    }

    public String getCheckingDateForUnlocekdSpeakers(String key) {
        return getPreferences().getString("UNLOCKED_SPEAKERS_CHECKIND_DATE" + key, "");
    }

    public void setMomentOfTheLastSpeakerUpdateCheck(String key, String value) {
        getEditor().putString("UPDATE_SPEAKER_AVAILABLE_DATE" + key, value).apply();
    }

    public String getMomentOfTheLastSpeakerUpdateCheck(String key) {
        return getPreferences().getString("UPDATE_SPEAKER_AVAILABLE_DATE" + key, "");
    }

    public void saveListOfUpdatebleSpeaker(List<String> serialNumbers) {
        Set<String> oldSetOfSerialNumbers = getPreferences().getStringSet("LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE", (Set) null);
        Set<String> newSetOfSerialNumbers = new HashSet<>(serialNumbers);
        if (oldSetOfSerialNumbers != null) {
            newSetOfSerialNumbers.addAll(oldSetOfSerialNumbers);
        }
        getEditor().putStringSet("LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE", newSetOfSerialNumbers).apply();
    }

    public boolean checkIfSpeakerIsUpdatable(String serialNumber) {
        Set<String> oldSetOfSerialNumbers = getPreferences().getStringSet("LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE", (Set) null);
        return oldSetOfSerialNumbers != null && oldSetOfSerialNumbers.contains(serialNumber);
    }

    public void setMomentOfShowingTheUpdateSpeakerMsg(String key, String value) {
        getEditor().putString("SHOWING_UPDATE_SPEAKER_AVAILABLE_DATE" + key, value).apply();
    }

    public String getMomentOfShowingTheUpdateSpeakerMsg(String key) {
        return getPreferences().getString("SHOWING_UPDATE_SPEAKER_AVAILABLE_DATE" + key, "");
    }

    public void removeSpeakerFromUpdateList(String serialNumber) {
        Set<String> serialNumbers = getPreferences().getStringSet("LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE", (Set) null);
        serialNumbers.remove(serialNumber);
        getEditor().putStringSet("LIST_OF_SPEAKERS_WITH_UPDATE_AVAILABLE", serialNumbers).apply();
    }
}
