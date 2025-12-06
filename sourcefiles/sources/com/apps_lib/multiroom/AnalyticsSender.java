package com.apps_lib.multiroom;

import com.apps_lib.multiroom.connection.ConnectionManager;
import com.crashlytics.android.answers.Answers;
import com.crashlytics.android.answers.CustomEvent;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;

public class AnalyticsSender implements IConnectionStateListener {
    private static AnalyticsSender mInstance;

    public enum ConnectionLostReason {
        SPEAKER_MISSING,
        DISCONNECTED,
        NOTIFICATION_TIMEOUT,
        SESSION_STOLEN
    }

    private AnalyticsSender() {
    }

    public static AnalyticsSender getInstance() {
        if (mInstance == null) {
            mInstance = new AnalyticsSender();
        }
        return mInstance;
    }

    public void startListeningToConnectionStateEvents() {
        ConnectionStateUtil.getInstance().addListener(this, false);
    }

    public void onStateUpdate(ConnectionState newState) {
        ConnectionLostReason connectionLostReason = null;
        switch (newState) {
            case DISCONNECTED:
                Radio radio = NetRemoteManager.getInstance().getRadioFromSN(ConnectionManager.getInstance().getLastSelectedDeviceSN());
                if (radio != null && !radio.isMissing()) {
                    if (!ConnectionStateUtil.getInstance().getConnectionStateModel().mNotificationTimeout) {
                        connectionLostReason = ConnectionLostReason.DISCONNECTED;
                        break;
                    } else {
                        connectionLostReason = ConnectionLostReason.NOTIFICATION_TIMEOUT;
                        break;
                    }
                } else {
                    connectionLostReason = ConnectionLostReason.SPEAKER_MISSING;
                    break;
                }
                break;
            case INVALID_SESSION:
                connectionLostReason = ConnectionLostReason.SESSION_STOLEN;
                break;
        }
        if (connectionLostReason != null) {
            sendConnectionLostAnalytics(connectionLostReason);
        }
    }

    public static void sendRefreshingScreenAnalytics() {
        Answers.getInstance().logCustom(new CustomEvent("ForceRefreshHomeScreen"));
    }

    public static void sendConnectionLostAnalytics(ConnectionLostReason reason) {
        CustomEvent customEvent = new CustomEvent(NavigationHelper.CONNECTION_LOST_ARG);
        switch (reason) {
            case SPEAKER_MISSING:
                customEvent.putCustomAttribute("Reason", "Speaker missing");
                break;
            case DISCONNECTED:
                customEvent.putCustomAttribute("Reason", "Disconnected");
                break;
            case NOTIFICATION_TIMEOUT:
                customEvent.putCustomAttribute("Reason", "Notification Timeout");
                break;
            case SESSION_STOLEN:
                customEvent.putCustomAttribute("Reason", "Session stolen");
                break;
        }
        Answers.getInstance().logCustom(customEvent);
    }

    public static void sendConnectedFromHomeScreenAnalytics(boolean success, long duration) {
        CustomEvent customEvent = (CustomEvent) new CustomEvent("ConnectedFromHomeScreen").putCustomAttribute("Status", success ? "Connected" : "Failed");
        if (success) {
            customEvent.putCustomAttribute("Duration", (Number) Long.valueOf(duration));
        }
        Answers.getInstance().logCustom(customEvent);
    }
}
