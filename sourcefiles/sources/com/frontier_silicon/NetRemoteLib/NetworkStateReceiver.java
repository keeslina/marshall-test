package com.frontier_silicon.NetRemoteLib;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.NetworkInfo;
import com.frontier_silicon.loggerlib.LogLevel;

public class NetworkStateReceiver extends BroadcastReceiver {
    private IWifiConnection callback;
    private NetworkInfo.State lastNetworkKnownState;
    private String mPrevWiFiSSID = "";

    public NetworkStateReceiver() {
        initWifiState();
    }

    private void initWifiState() {
        if (AccessPointUtil.isConnectedToWiFi()) {
            this.mPrevWiFiSSID = AccessPointUtil.getSSIDOfCurrentConnection();
        }
    }

    public void setConnectionListener(IWifiConnection listener) {
        this.callback = listener;
    }

    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        NetworkInfo networkInfo = (NetworkInfo) intent.getParcelableExtra("networkInfo");
        if (networkInfo == null || !action.equals("android.net.wifi.STATE_CHANGE") || networkInfo.getType() != 1) {
            return;
        }
        if (networkInfo.isConnected()) {
            NetRemote.log(LogLevel.Info, "Received network NETWORK_STATE_CHANGED_ACTION true : " + networkInfo.toString());
            if (isNetworkChanged()) {
                NetRemote.log(LogLevel.Info, "Sending NETWORK_STATE_CHANGED_ACTION: " + networkInfo.toString());
                this.callback.onConnected();
                this.lastNetworkKnownState = networkInfo.getState();
            }
        } else if (!networkInfo.isConnectedOrConnecting() && networkInfo.getState() != this.lastNetworkKnownState) {
            NetRemote.log(LogLevel.Info, "Received network NETWORK_STATE_CHANGED_ACTION false : " + networkInfo.toString());
            this.mPrevWiFiSSID = "";
            this.callback.onDisconnected();
            this.lastNetworkKnownState = networkInfo.getState();
        }
    }

    private boolean isNetworkChanged() {
        String newWiFiSSID = AccessPointUtil.sanitizeSSID(AccessPointUtil.getSSIDOfCurrentConnection());
        if (!newWiFiSSID.equals(this.mPrevWiFiSSID)) {
            NetRemote.log(LogLevel.Info, "Prev:" + this.mPrevWiFiSSID + " new:" + newWiFiSSID + " isChanged");
            this.mPrevWiFiSSID = newWiFiSSID;
            return true;
        }
        NetRemote.log(LogLevel.Info, "Prev:" + this.mPrevWiFiSSID + " new:" + newWiFiSSID + " not changed");
        return false;
    }
}
