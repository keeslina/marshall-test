package com.zoundindustries.marshall.settings.solo.aboutSpeaker;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.MenuItem;
import android.view.View;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.settings.RadioFromBundleExtractor;
import com.apps_lib.multiroom.setup.update.CheckForUpdateRunnable;
import com.apps_lib.multiroom.setup.update.ICheckForUpdateListener;
import com.apps_lib.multiroom.util.DisposableTimerTask;
import com.frontier_silicon.NetRemoteLib.Node.NodeCastVersion;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoBuildVersion;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanConnectedSSID;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanMacAddress;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanRssi;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySettingsAboutSpeakerBinding;
import com.zoundindustries.marshall.settings.solo.SettingsViewModel;
import com.zoundindustries.marshall.settings.solo.speaker.SpeakerUpdateNoteFragment;
import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.util.Map;
import java.util.Timer;

public class AboutSpeakerActivity extends UEActivityBase {
    public static final int EXTRA_SHIFT_FOR_WIFI_TEXT = 4;
    private boolean mActivityWasCreated;
    /* access modifiers changed from: private */
    public ActivitySettingsAboutSpeakerBinding mBinding;
    private Radio mRadio;
    /* access modifiers changed from: private */
    public SettingsViewModel mSettingsViewModel;
    private Timer mTimer;
    private DisposableTimerTask mTimerTask;
    /* access modifiers changed from: private */
    public String mWifiNetworkName;
    private CheckForUpdateRunnable runnable;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySettingsAboutSpeakerBinding) DataBindingUtil.setContentView(this, R.layout.activity_settings_about_speaker);
        setupAppBar();
        enableUpNavigation();
        setTitle((int) R.string.about_this_speaker_caps);
        this.mRadio = RadioFromBundleExtractor.extractRadio(getIntent().getExtras(), AboutSpeakerActivity.class);
        this.mSettingsViewModel = new SettingsViewModel(this, this.mRadio);
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            setupControls();
            this.mActivityWasCreated = true;
            checkForUpdate();
        }
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        this.mSettingsViewModel.startListeningToDiscovery();
        if (this.mActivityWasCreated) {
            this.mActivityWasCreated = false;
        } else {
            startStrengthTimer();
        }
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        this.mSettingsViewModel.stopListening();
        stopStrengthTimer();
        super.onPause();
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        if (this.runnable != null) {
            this.runnable.resetListener();
        }
        super.onDestroy();
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                super.onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void setupControls() {
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            setSpeakerName();
            RadioNodeUtil.getNodesFromRadioAsync(this.mRadio, new Class[]{NodeCastVersion.class, NodeSysNetWlanConnectedSSID.class, NodeSysNetWlanRssi.class, NodeSysNetWlanMacAddress.class, NodeSysInfoBuildVersion.class}, false, new RadioNodeUtil.INodesResultListener() {
                public void onNodesResult(Map<Class, NodeInfo> nodes) {
                    NodeSysNetWlanConnectedSSID ssidNode = (NodeSysNetWlanConnectedSSID) nodes.get(NodeSysNetWlanConnectedSSID.class);
                    if (ssidNode != null) {
                        String unused = AboutSpeakerActivity.this.mWifiNetworkName = RadioNodeUtil.getHumanReadableSSID(ssidNode.getValue());
                    }
                    NodeSysNetWlanRssi signalStrengthNode = (NodeSysNetWlanRssi) nodes.get(NodeSysNetWlanRssi.class);
                    if (signalStrengthNode != null) {
                        AboutSpeakerActivity.this.showWifiWithStrength(signalStrengthNode.getValue().longValue());
                    }
                    AboutSpeakerActivity.this.startStrengthTimer();
                    AboutSpeakerActivity.this.setIPAddress();
                    AboutSpeakerActivity.this.setMACAddress((NodeSysNetWlanMacAddress) nodes.get(NodeSysNetWlanMacAddress.class));
                    AboutSpeakerActivity.this.setModelName();
                    AboutSpeakerActivity.this.setFirmwareVersion((NodeSysInfoBuildVersion) nodes.get(NodeSysInfoBuildVersion.class));
                    AboutSpeakerActivity.this.setGoogleCastVersion((NodeCastVersion) nodes.get(NodeCastVersion.class));
                }
            });
            setUpdateButton();
        }
    }

    /* access modifiers changed from: package-private */
    public void setSpeakerName() {
        this.mBinding.speakerNameTextView.setText(getSpan(getResources().getString(R.string.speaker_name_with_value, new Object[]{this.mRadio.getFriendlyName()}), getShiftForSpans(this.mRadio.getFriendlyName())));
    }

    private void setUpdateButton() {
        this.mBinding.buttonUpdate.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                SpeakerUpdateNoteFragment.newInstance(AboutSpeakerActivity.this.mSettingsViewModel).show(AboutSpeakerActivity.this.getSupportFragmentManager(), "OldUpdateWarningDialogFragment");
            }
        });
    }

    /* access modifiers changed from: private */
    public void setGoogleCastVersion(NodeCastVersion nodeCastVersion) {
        if (nodeCastVersion != null) {
            this.mBinding.googleCastVersionTextView.setText(getSpan(getString(R.string.chromecast_built_in_version_with_value, new Object[]{nodeCastVersion.getValue()}), getShiftForSpans(nodeCastVersion.getValue())));
            this.mBinding.googleCastVersionTextView.setVisibility(0);
            return;
        }
        this.mBinding.googleCastVersionTextView.setVisibility(8);
    }

    /* access modifiers changed from: private */
    public void setModelName() {
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            this.mBinding.speakerModelTextView.setText(getSpan(getString(R.string.model_name_with_value, new Object[]{getModelNameWithoutUnderscore(this.mRadio.getModelName())}), getModelNameWithoutUnderscore(this.mRadio.getModelName()).length()));
        }
    }

    private String getModelNameWithoutUnderscore(String modelName) {
        StringBuilder builder = new StringBuilder();
        builder.append("Marshall ");
        if (modelName.contains(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR)) {
            String[] array = modelName.split(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR);
            int length = array.length;
            for (int i = 0; i < length; i++) {
                if (i == 0) {
                    builder.append(array[i] + " Multi-Room ");
                } else {
                    builder.append(array[i]);
                }
            }
        } else {
            builder.delete(0, builder.length());
            builder.append(modelName);
        }
        return builder.toString();
    }

    /* access modifiers changed from: private */
    public void setMACAddress(NodeSysNetWlanMacAddress nodeSysNetWlanMacAddress) {
        if (nodeSysNetWlanMacAddress != null) {
            this.mBinding.speakerMACTextView.setText(getSpan(getString(R.string.mac_address_with_value, new Object[]{nodeSysNetWlanMacAddress.getValue()}), getShiftForSpans(nodeSysNetWlanMacAddress.getValue())));
        }
    }

    /* access modifiers changed from: private */
    public void setIPAddress() {
        this.mBinding.speakerIpTextView.setText(getSpan(getString(R.string.ip_address_with_value, new Object[]{this.mRadio.getIpAddress()}), getShiftForSpans(this.mRadio.getIpAddress())));
    }

    /* access modifiers changed from: private */
    public void setFirmwareVersion(NodeSysInfoBuildVersion nodeSysInfoBuildVersion) {
        if (nodeSysInfoBuildVersion != null) {
            this.mBinding.firmwareVersionTextView.setText(getSpan(getString(R.string.system_firmware_version_with_value, new Object[]{nodeSysInfoBuildVersion.getValue()}), getShiftForSpans(nodeSysInfoBuildVersion.getValue())));
        }
    }

    /* access modifiers changed from: private */
    public void startStrengthTimer() {
        stopStrengthTimer();
        this.mTimerTask = new WiFiStrengthTimerTask();
        this.mTimer = new Timer();
        this.mTimer.schedule(this.mTimerTask, 3000, 3000);
    }

    private void stopStrengthTimer() {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer.purge();
            this.mTimer = null;
        }
        if (this.mTimerTask != null) {
            this.mTimerTask.cancel();
            this.mTimerTask.dispose();
            this.mTimerTask = null;
        }
    }

    private class WiFiStrengthTimerTask extends DisposableTimerTask {
        private WiFiStrengthTimerTask() {
        }

        public void run() {
            if (this.mIsDisposed) {
                cancel();
            } else if (!AboutSpeakerActivity.this.isFinishing()) {
                AboutSpeakerActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        AboutSpeakerActivity.this.getWifiStrengthAndShowIt();
                    }
                });
            }
        }
    }

    /* access modifiers changed from: private */
    public void getWifiStrengthAndShowIt() {
        if (!isFinishing() && !this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            RadioNodeUtil.getNodeFromRadioAsync(this.mRadio, NodeSysNetWlanRssi.class, new RadioNodeUtil.INodeResultListener() {
                public void onNodeResult(NodeInfo node) {
                    NodeSysNetWlanRssi signalStrengthNode = (NodeSysNetWlanRssi) node;
                    if (signalStrengthNode != null) {
                        AboutSpeakerActivity.this.showWifiWithStrength(signalStrengthNode.getValue().longValue());
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void showWifiWithStrength(long rawWiFiStrength) {
        this.mBinding.wifiNetworkNameTextView.setText(getSpan(getString(R.string.wifi_network_name_with_value, new Object[]{this.mWifiNetworkName, Long.valueOf(rawWiFiStrength)}), getSpanShiftForWifiStrength(rawWiFiStrength)));
    }

    private int getSpanShiftForWifiStrength(long rawWiFiStrength) {
        return getShiftForSpans(this.mWifiNetworkName) + Long.toString(rawWiFiStrength).length() + 4;
    }

    private int getShiftForSpans(String resourceArgument) {
        if (resourceArgument == null) {
            return 0;
        }
        return resourceArgument.length();
    }

    private Spannable getSpan(String textWithValue, int shiftValue) {
        Spannable spannable = new SpannableString(textWithValue);
        spannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.secondaryText)), spannable.length() - shiftValue, spannable.length(), 33);
        return spannable;
    }

    private void checkForUpdate() {
        this.runnable = new CheckForUpdateRunnable(this.mRadio, new ICheckForUpdateListener() {
            public void onAvailableUpdate() {
                AboutSpeakerActivity.this.runOnUiThread(new AboutSpeakerActivity$4$$Lambda$0(this));
            }

            /* access modifiers changed from: package-private */
            public final /* synthetic */ void lambda$onAvailableUpdate$0$AboutSpeakerActivity$4() {
                if (AboutSpeakerActivity.this.mBinding != null) {
                    AboutSpeakerActivity.this.mBinding.buttonUpdate.setVisibility(0);
                }
            }

            public void onNoAvailableUpdate() {
            }

            public void onCheckFailed() {
            }
        });
        new Thread(this.runnable).start();
    }
}
