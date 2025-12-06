package com.apps_lib.multiroom.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupSuccessBinding;
import com.apps_lib.multiroom.setup.presets.ChoosePresetsTypeActivity;
import com.apps_lib.multiroom.setup.tutorial.SetupTutorialActivity;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;

public class SetupSuccessActivity extends UEActivityBase {
    private ActivitySetupSuccessBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_setup_success, (ViewGroup) null);
        this.mBinding = (ActivitySetupSuccessBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setupAppBar();
        setTitle(R.string.setup_android_title_success);
        setupControls();
    }

    public void onBackPressed() {
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHomeAndClearActivityStack(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void setupControls() {
        this.mBinding.buttonSkip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(SetupSuccessActivity.this, ChoosePresetsTypeActivity.class, NavigationHelper.AnimationType.SlideToLeft);
            }
        });
        this.mBinding.goToCloudTutorialButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(SetupSuccessActivity.this, SetupTutorialActivity.class, NavigationHelper.AnimationType.SlideToLeft);
            }
        });
        String nameOfSpeaker = SetupManager.getInstance().getFriendlyName();
        if (!TextUtils.isEmpty(nameOfSpeaker)) {
            this.mBinding.nameOfSpeakerTextView.setText(nameOfSpeaker);
        }
        this.mBinding.speakerImageView.setImageResource(SpeakerManager.getInstance().getImageIdForSSID(SetupManager.getInstance().getSSIDOfConfiguredRadio(), ESpeakerImageSizeType.Large));
    }
}
