package com.apps_lib.multiroom.setup.normalSetup;

import android.net.wifi.ScanResult;
import java.util.Comparator;

public class AccessPointModel {
    private boolean mIsGroupHeader = false;
    private ScanResult mScanResult = null;
    private String mSpeakerName;
    private String mTitle = null;

    public AccessPointModel(String title) {
        this.mTitle = title;
        this.mIsGroupHeader = true;
    }

    AccessPointModel(ScanResult scanResult) {
        this.mScanResult = scanResult;
        this.mIsGroupHeader = false;
    }

    public AccessPointModel(String title, boolean fakeItem) {
        this.mTitle = title;
        this.mIsGroupHeader = false;
    }

    /* access modifiers changed from: package-private */
    public boolean getIsGroupHeader() {
        return this.mIsGroupHeader;
    }

    public String getTitle() {
        return this.mTitle;
    }

    public ScanResult getScanResult() {
        return this.mScanResult;
    }

    /* access modifiers changed from: package-private */
    public void setSpeakerName(String speakerName) {
        this.mSpeakerName = speakerName;
    }

    public String getSpeakerName() {
        return this.mSpeakerName;
    }

    public static class NameComparator implements Comparator<AccessPointModel> {
        public int compare(AccessPointModel o1, AccessPointModel o2) {
            return o1.getSpeakerName().compareTo(o2.getSpeakerName());
        }
    }
}
