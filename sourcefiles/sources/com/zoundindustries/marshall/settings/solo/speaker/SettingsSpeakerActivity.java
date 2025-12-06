package com.zoundindustries.marshall.settings.solo.speaker;

import android.app.Activity;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.myHome.speakers.SpeakerNameManager;
import com.apps_lib.multiroom.settings.RadioFromBundleExtractor;
import com.apps_lib.multiroom.settings.solo.speaker.IRetrieveTaskListener;
import com.apps_lib.multiroom.settings.solo.speaker.SpeakerSettingModel;
import com.apps_lib.multiroom.settings.solo.speaker.SpeakerSettingType;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.ISpeakerImageIdListener;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySettingsSpeakerBinding;
import com.zoundindustries.marshall.settings.solo.SettingsViewModel;
import com.zoundindustries.marshall.settings.solo.aboutSpeaker.AboutSpeakerActivity;
import com.zoundindustries.marshall.settings.solo.lightIntensity.LightIntensityManager;
import com.zoundindustries.marshall.settings.solo.lightIntensity.LightsActivity;
import java.util.ArrayList;
import java.util.List;

public class SettingsSpeakerActivity extends UEActivityBase {
    /* access modifiers changed from: private */
    public boolean clicked = false;
    private boolean handleDispose = false;
    ImageView imageView = null;
    private Activity mActivity = this;
    /* access modifiers changed from: private */
    public ActivitySettingsSpeakerBinding mBinding;
    /* access modifiers changed from: private */
    public Radio mRadio;
    private SettingsViewModel mSettingsViewModel;
    ProgressBar progressBar = null;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySettingsSpeakerBinding) DataBindingUtil.setContentView(this, R.layout.activity_settings_speaker);
        setupAppBar();
        enableUpNavigation();
        this.mRadio = RadioFromBundleExtractor.extractRadio(getIntent().getExtras(), SettingsSpeakerActivity.class);
        this.mSettingsViewModel = new SettingsViewModel(this, this.mRadio);
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            setupControls();
            if (this.mRadio != null) {
                setTitle((CharSequence) this.mRadio.getFriendlyName());
            }
        }
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        super.onStart();
        updateSpeakerNameIfChanged();
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        initEvents();
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        this.mSettingsViewModel.stopListening();
    }

    /* access modifiers changed from: protected */
    public void onStop() {
        super.onStop();
        if (this.handleDispose) {
            dispose();
        }
    }

    private void setupControls() {
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            final SettingsSpeakerAdapter adapter = new SettingsSpeakerAdapter(this, R.layout.list_item_settings_speaker, getSpeakerSettings());
            this.mBinding.settingsListView.setAdapter(adapter);
            this.mBinding.settingsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                    SpeakerSettingModel model = (SpeakerSettingModel) adapter.getItem(position);
                    if (!SettingsSpeakerActivity.this.clicked) {
                        SettingsSpeakerActivity.this.onSpeakerSettingClicked(model, view);
                        boolean unused = SettingsSpeakerActivity.this.clicked = true;
                    }
                }
            });
            updateSpeakerImage();
        }
    }

    private void updateSpeakerImage() {
        SpeakerManager.getInstance().retrieveImageIdForRadio(this.mRadio, ESpeakerImageSizeType.Large, new ISpeakerImageIdListener() {
            public void onImageIdRetrieved(int imageId) {
                if (!SettingsSpeakerActivity.this.isFinishing()) {
                    SettingsSpeakerActivity.this.mBinding.speakerImageView.setImageResource(imageId);
                }
            }
        });
    }

    private List<SpeakerSettingModel> getSpeakerSettings() {
        ArrayList<SpeakerSettingModel> speakerSettingTypeList = new ArrayList<>();
        SpeakerSettingModel aboutSetting = new SpeakerSettingModel();
        aboutSetting.speakerSettingType = SpeakerSettingType.About;
        aboutSetting.name = getString(R.string.about_this_speaker);
        speakerSettingTypeList.add(aboutSetting);
        SpeakerSettingModel changeNameSetting = new SpeakerSettingModel();
        changeNameSetting.speakerSettingType = SpeakerSettingType.ChangeName;
        changeNameSetting.name = getString(R.string.change_name);
        speakerSettingTypeList.add(changeNameSetting);
        SpeakerSettingModel equalizerSetting = new SpeakerSettingModel();
        equalizerSetting.speakerSettingType = SpeakerSettingType.LedAdjuster;
        equalizerSetting.name = getString(R.string.settings_lights);
        speakerSettingTypeList.add(equalizerSetting);
        return speakerSettingTypeList;
    }

    /* access modifiers changed from: private */
    public void onSpeakerSettingClicked(SpeakerSettingModel model, View view) {
        if (model != null && model.speakerSettingType != null) {
            switch (model.speakerSettingType) {
                case About:
                    openSubSettingActivity(AboutSpeakerActivity.class);
                    return;
                case ChangeName:
                    openGoogleHomeToRenameSpeaker();
                    return;
                case LedAdjuster:
                    retrieveDataAndOpenLightIntensityActivity(view);
                    return;
                default:
                    return;
            }
        }
    }

    private void retrieveDataAndOpenLightIntensityActivity(View view) {
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            this.handleDispose = true;
            initButtons(view);
            LightIntensityManager lightIntensityManager = LightIntensityManager.getInstance();
            lightIntensityManager.init(this.mActivity, this.mRadio);
            lightIntensityManager.startLightIntensityTask(new IRetrieveTaskListener() {
                public void onFinish() {
                    SettingsSpeakerActivity.this.openSubSettingActivity(LightsActivity.class);
                }
            });
        }
    }

    private void initButtons(View view) {
        this.progressBar = (ProgressBar) view.findViewById(R.id.progressActivating);
        this.imageView = (ImageView) view.findViewById(R.id.imageViewChevron);
        this.imageView.setVisibility(4);
        this.progressBar.setVisibility(0);
    }

    private void dispose() {
        if (this.imageView != null && this.progressBar != null) {
            this.imageView.setVisibility(0);
            this.progressBar.setVisibility(8);
        }
    }

    /* access modifiers changed from: private */
    public void openSubSettingActivity(Class subSettingActivityClass) {
        if (!this.mSettingsViewModel.startHomeActivityIfNeeded()) {
            Bundle bundle = new Bundle();
            bundle.putString(NavigationHelper.RADIO_UDN_ARG, this.mRadio.getUDN());
            NavigationHelper.goToActivity(this, subSettingActivityClass, NavigationHelper.AnimationType.SlideToLeft, false, bundle);
        }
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

    private void openGoogleHomeToRenameSpeaker() {
        ExternalAppsOpener.openGoogleHomeForSpeakerSettings(this, this.mRadio);
    }

    private void initEvents() {
        this.handleDispose = false;
        this.mSettingsViewModel.startListeningToDiscovery();
        this.clicked = false;
    }

    private void updateSpeakerNameIfChanged() {
        if (this.mRadio != null) {
            this.mRadio.getNode(NodeSysInfoFriendlyName.class, false, new IGetNodeCallback() {
                public void getNodeResult(NodeInfo node) {
                    NodeSysInfoFriendlyName nodeSysInfoFriendlyName = (NodeSysInfoFriendlyName) node;
                    if (nodeSysInfoFriendlyName != null) {
                        SettingsSpeakerActivity.this.setTitle((CharSequence) SpeakerNameManager.getInstance().generateNameForDevice(SpeakerManager.getInstance().getSpeakerModelFromModelName(SettingsSpeakerActivity.this.mRadio.getModelName()), SettingsSpeakerActivity.this.mRadio.getUDN(), nodeSysInfoFriendlyName.getValue()));
                    }
                }

                public void getNodeError(Class nodeType, NodeErrorResponse error) {
                }
            });
        }
    }
}
