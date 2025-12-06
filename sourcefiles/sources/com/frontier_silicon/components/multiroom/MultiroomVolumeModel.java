package com.frontier_silicon.components.multiroom;

public class MultiroomVolumeModel {
    public long mClientId;
    public String mClientUDN;
    public boolean mEqualizerSupported = false;
    public boolean mInTouchMode = false;
    public boolean mMute = false;
    public String mRadioFriendlyName;
    public boolean mSyncEnabled = false;
    public int mVolume = 50;

    public boolean isServer() {
        return this.mClientId == 255;
    }

    public boolean canChangeVolume() {
        return !this.mInTouchMode;
    }
}
