package com.zoundindustries.marshall.connection;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.databinding.BaseObservable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.connection.IConnectToSpeakerListener;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.factory.EHomeFragmentTag;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.ISpeakerImageIdListener;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.DialogsHolder;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.zoundindustries.marshall.R;

public class ConnectionLostViewModel extends BaseObservable implements IConnectToSpeakerListener {
    public ObservableBoolean connecting = new ObservableBoolean(false);
    public ObservableField<String> disconnectedMessage = new ObservableField<>();
    public ObservableField<String> disconnectedMessageTitle = new ObservableField<>();
    /* access modifiers changed from: private */
    public Activity mActivity;
    private IRadioDiscoveryListener mRadioDiscoveryListener;
    public ObservableBoolean reconnectIsVisible = new ObservableBoolean(true);
    public ObservableField<BitmapDrawable> speakerImage = new ObservableField<>();

    public void init(Activity activity) {
        this.mActivity = activity;
        attachToDiscoveryServiceAndCheckForDisconnectedDevice();
        Radio radio = getRadioDevice();
        updateSpeakerImage(radio);
        setDisconnectMessage(radio);
        updateReconnectButtonVisibility(radio);
    }

    /* access modifiers changed from: private */
    public void updateReconnectButtonVisibility(Radio radio) {
        this.reconnectIsVisible.set(radio != null && !radio.isMissing());
    }

    private void updateSpeakerImage(Radio radio) {
        final Resources resources = this.mActivity.getResources();
        if (radio != null) {
            SpeakerManager.getInstance().retrieveImageIdForRadio(radio, ESpeakerImageSizeType.Large, new ISpeakerImageIdListener() {
                public void onImageIdRetrieved(int imageId) {
                    if (ConnectionLostViewModel.this.mActivity != null) {
                        ConnectionLostViewModel.this.setSpeakerImage(resources, imageId);
                    }
                }
            });
        } else {
            setSpeakerImage(resources, SpeakerManager.getInstance().getImageIdForSSID("", ESpeakerImageSizeType.Large));
        }
    }

    /* access modifiers changed from: private */
    public void setSpeakerImage(Resources resources, int imageId) {
        this.speakerImage.set(new BitmapDrawable(resources, BitmapFactory.decodeResource(resources, imageId)));
    }

    public void clear() {
        detachFromDiscoveryService();
    }

    private void setDisconnectMessage(Radio radio) {
        int stringId;
        int disconnectedMessageTitleId;
        if (radio != null) {
            String disconnectedSpeakerName = radio.getFriendlyName();
            if (ConnectionStateUtil.getInstance().getConnectionState() == ConnectionState.INVALID_SESSION) {
                stringId = R.string.f32msgsession_stolen;
                disconnectedMessageTitleId = R.string.session_stolen_title;
            } else {
                stringId = R.string.f29msgdisconnected;
                disconnectedMessageTitleId = R.string.disconected_message_title;
            }
            this.disconnectedMessage.set(this.mActivity.getString(stringId, new Object[]{disconnectedSpeakerName}));
            this.disconnectedMessageTitle.set(this.mActivity.getString(disconnectedMessageTitleId, new Object[]{disconnectedSpeakerName}));
            return;
        }
        this.disconnectedMessage.set(this.mActivity.getResources().getString(R.string.f34othersspeaker_disconnected));
        this.disconnectedMessageTitle.set(this.mActivity.getResources().getString(R.string.disconected_message_title));
    }

    /* access modifiers changed from: private */
    public Radio getRadioDevice() {
        Bundle extras;
        Radio radio = NetRemoteManager.getInstance().getRadioFromSN(ConnectionManager.getInstance().getLastSelectedDeviceSN());
        if (radio != null || (extras = this.mActivity.getIntent().getExtras()) == null) {
            return radio;
        }
        return NetRemoteManager.getInstance().getRadioFromSN(extras.getString("LAST_RADIO_SN", ""));
    }

    /* access modifiers changed from: package-private */
    public void attachToDiscoveryServiceAndCheckForDisconnectedDevice() {
        detachFromDiscoveryService();
        this.mRadioDiscoveryListener = new IRadioDiscoveryListener() {
            public void onRadioFound(Radio radio) {
                ConnectionLostViewModel.this.updateReconnectButtonVisibility(ConnectionLostViewModel.this.getRadioDevice());
            }

            public void onRadioLost(Radio radio) {
                ConnectionLostViewModel.this.checkIfLostRadioMatchesTheDisconnectedRadio(radio);
            }

            public void onRadioUpdated(Radio radio) {
            }
        };
        NetRemoteManager.getInstance().addRadioDiscoveryListener(this.mRadioDiscoveryListener);
    }

    /* access modifiers changed from: package-private */
    public void detachFromDiscoveryService() {
        if (this.mRadioDiscoveryListener != null) {
            NetRemoteManager.getInstance().removeRadioDiscoveryListener(this.mRadioDiscoveryListener);
            this.mRadioDiscoveryListener = null;
        }
    }

    /* access modifiers changed from: private */
    public void checkIfLostRadioMatchesTheDisconnectedRadio(Radio lostRadio) {
        Radio disconnectedRadio = getRadioDevice();
        if (disconnectedRadio == null || lostRadio.equals(disconnectedRadio)) {
            this.reconnectIsVisible.set(false);
        }
    }

    public void onGoToHomeClicked(View view) {
        NavigationHelper.goToFragment(this.mActivity, EHomeFragmentTag.ScanExistingSpeakers);
    }

    public void onReconnectClicked(View view) {
        Radio radio = getRadioDevice();
        if (radio == null) {
            showUnsuccessfulReconnectDialogError();
            return;
        }
        MultiroomDeviceModel deviceModel = MultiroomGroupManager.getInstance().getDeviceByUdn(radio.getUDN());
        if (deviceModel == null) {
            showUnsuccessfulReconnectDialogError();
        } else if (ConnectionManager.getInstance().connect(deviceModel, false, this)) {
            this.connecting.set(true);
        }
    }

    public void onConnectedToServerOrRadio(boolean connectedOk, Radio selectedRadio) {
        if (!connectedOk) {
            if (selectedRadio != null) {
                showUnsuccessfulReconnectDialogError(selectedRadio.getFriendlyName());
            } else {
                showUnsuccessfulReconnectDialogError();
            }
            this.connecting.set(false);
            return;
        }
        goToSourcesActivity();
    }

    private void goToSourcesActivity() {
        Bundle bundle = new Bundle();
        bundle.putBoolean("SPEAKER_JUST_CONNECTED", true);
        NavigationHelper.goToActivity(this.mActivity, ActivityFactory.getActivityFactory().getSourcesActivity(), NavigationHelper.AnimationType.SlideToLeft, false, bundle);
    }

    private void showUnsuccessfulReconnectDialogError(String radioName) {
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            showUnsuccessfulReconnectDialogImpl(this.mActivity.getString(R.string.cannot_reconnect_to_radio, new Object[]{radioName}));
        }
    }

    private void showUnsuccessfulReconnectDialogError() {
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            showUnsuccessfulReconnectDialogImpl(this.mActivity.getString(R.string.cannot_reconnect_to_radio_error));
        }
    }

    private void showUnsuccessfulReconnectDialogImpl(final String message) {
        this.mActivity.runOnUiThread(new Runnable() {
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(ConnectionLostViewModel.this.mActivity);
                builder.setMessage(message);
                builder.setNeutralButton(17039370, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ConnectionLostViewModel.this.onGoToHomeClicked((View) null);
                    }
                });
                AlertDialog alertDialog = builder.create();
                alertDialog.show();
                DialogsHolder.addDialogToCollection("unsuccessful_reconnect_dialog", alertDialog);
            }
        });
    }

    public void dispose() {
        this.mActivity = null;
        detachFromDiscoveryService();
    }
}
