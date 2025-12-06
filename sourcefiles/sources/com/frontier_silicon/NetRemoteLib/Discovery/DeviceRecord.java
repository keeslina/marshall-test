package com.frontier_silicon.NetRemoteLib.Discovery;

public class DeviceRecord {
    public String ID = null;
    public String IP = null;
    public String UDN = null;
    public String deviceInfoLocation = null;
    public String firmwareVersion = null;
    public String friendlyName = null;
    public String fsApiLocation = null;
    public boolean hasAVS = false;
    public boolean hasGoogleCast = false;
    public String imageURL = null;
    public volatile boolean invalidated = true;
    public boolean isMinuet = false;
    public boolean isMultiroomCapable = false;
    public boolean isSG = false;
    public boolean isStereoCapable = false;
    public boolean isVenice = false;
    public String modelName = null;
    public String modelNumber = null;
    public String multiroomVersion = null;
    public String serialNumber = null;
    private long timeStamp = System.currentTimeMillis();
    public Boolean transportOptimized = null;
    public String vendorID = "";

    public boolean isReadyToLookupName() {
        return (this.ID == null || this.deviceInfoLocation == null || this.fsApiLocation == null) ? false : true;
    }

    public boolean isComplete() {
        return (!isReadyToLookupName() || this.friendlyName == null || this.serialNumber == null || this.UDN == null) ? false : true;
    }

    public boolean hasTimedOut() {
        return System.currentTimeMillis() - this.timeStamp > 40000;
    }

    public void refreshTimeStamp() {
        this.timeStamp = System.currentTimeMillis();
    }

    public String toString() {
        return "DeviceRecord for: " + this.friendlyName + " " + this.fsApiLocation;
    }
}
