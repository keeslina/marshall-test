package com.apps_lib.multiroom.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.PowerManager;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupFinalizingBinding;
import com.apps_lib.multiroom.setup.update.EUpdateState;
import com.apps_lib.multiroom.setup.update.UpdateActivity;
import com.apps_lib.multiroom.setup.update.UpdateManager;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.components.common.FsComponentsConfig;

public class SetupFinalizingActivity extends UEActivityBase {
    private ActivitySetupFinalizingBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootview = LayoutInflater.from(this).inflate(R.layout.activity_setup_finalizing, (ViewGroup) null);
        setContentView(rootview);
        this.mBinding = (ActivitySetupFinalizingBinding) DataBindingUtil.bind(rootview);
        setupAppBar();
        setTitle(R.string.setup_android_finalizing_setup_title);
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        super.onStart();
        setupControls();
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        setupNetwork();
        PowerManager.getINSTANCE().keepScreenAlive();
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        PowerManager.getINSTANCE().removeLock();
    }

    public void onBackPressed() {
    }

    private void setupControls() {
        this.mBinding.speakerImageView.setImageResource(SpeakerManager.getInstance().getImageIdForSSID(SetupManager.getInstance().getSSIDOfConfiguredRadio(), ESpeakerImageSizeType.Large));
    }

    /* access modifiers changed from: protected */
    public synchronized void setupNetwork() {
        if (!SetupManager.getInstance().setupDeviceThreadIsRunning()) {
            resetProgressBar();
        }
        this.mBinding.settingUpAudioSystemTextView.setText(getString(R.string.setup_android_setting_up_audio_system, new Object[]{SetupManager.getInstance().getFriendlyName()}));
        SetupManager.getInstance().setupDevice(new IStateOfCheckingHeadlessSetupListener() {
            public void onStateOfCheckingHeadlessSetupChanged(final EStateOfCheckingHeadlessSetup state) {
                SetupFinalizingActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        SetupFinalizingActivity.this.onStateChanged(state);
                    }
                });
            }

            public void onProgress(final int progress) {
                SetupFinalizingActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        SetupFinalizingActivity.this.onProgressChanged(progress);
                    }
                });
            }
        });
    }

    /* access modifiers changed from: private */
    public void onStateChanged(EStateOfCheckingHeadlessSetup configState) {
        switch (configState) {
            case None:
                showProgressDescription("");
                resetProgressBar();
                return;
            case ConfiguringAudioDevice:
                showProgressDescription(getString(R.string.setup_android_configuring));
                return;
            case ConfiguringWithWPS:
                this.mBinding.setupProgressBar.setMax(FsComponentsConfig.MAX_SECOND_TO_CONFIG_WITH_WPS + FsComponentsConfig.MAX_SECONDS_TO_CONNECT_WITH_WPS);
                return;
            case NodesWereNotSetCorrectly:
                openSetupFailed();
                return;
            case ConnectingToSelectedWiFi:
                showProgressDescription(getString(R.string.setup_android_connecting_to_wifi));
                return;
            case WaitOnConnectingWithWPS:
                showProgressDescription("");
                AccessPointUtil.startAccesPointsScan();
                return;
            case CouldntConnectToWiFi:
                openSetupFailed();
                return;
            case SearchingTheAudioDevice:
                showProgressDescription(getString(R.string.setup_android_searching_configured_device));
                AccessPointUtil.startAccesPointsScan();
                return;
            case CouldntFindDeviceWithSSDP:
                openSetupFailed();
                return;
            case SuccesfullSetup:
                openSetupSuccessful();
                AccessPointUtil.startAccesPointsScan();
                return;
            default:
                return;
        }
    }

    private void showProgressDescription(String text) {
        this.mBinding.textSetupStatus.setText(text);
    }

    /* access modifiers changed from: private */
    public void onProgressChanged(int progress) {
        this.mBinding.setupProgressBar.setProgress(progress);
    }

    private void resetProgressBar() {
        onProgressChanged(0);
        this.mBinding.setupProgressBar.setMax(getMaxTimeOfNormalSetup());
    }

    private int getMaxTimeOfNormalSetup() {
        return FsComponentsConfig.MAX_SECONDS_TO_CONFIGURE_THE_DEVICE + (FsComponentsConfig.MAX_SECONDS_TO_WAIT_FOR_CONNECTING_TO_AP * 2) + FsComponentsConfig.MAX_SECONDS_TO_LOOK_FOR_CONFIGURED_RADIO;
    }

    private void openSetupSuccessful() {
        UpdateManager.getInstance().updateState.set(EUpdateState.None);
        NavigationHelper.goToActivity(this, UpdateActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    private void openSetupFailed() {
        NavigationHelper.goToActivity(this, SetupFailedActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }
}
