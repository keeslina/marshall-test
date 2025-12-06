package com.zoundindustries.marshall.setup.presets;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySetupSpotifyLinkingSuccessBinding;

public class SpotifyLinkingSuccessActivity extends UEActivityBase {
    private ActivitySetupSpotifyLinkingSuccessBinding mBinding;
    /* access modifiers changed from: private */
    public boolean mIsOpenedFromNormalApp;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupSpotifyLinkingSuccessBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_spotify_linking_success);
        extractBundleInfo();
        setupControls();
    }

    private void extractBundleInfo() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            this.mIsOpenedFromNormalApp = bundle.getBoolean(NavigationHelper.EXTERNAL_SPOTIFY_LINKING);
        }
    }

    private void setupControls() {
        String accountName = SpotifyManager.getInstance().getAccountName();
        this.mBinding.userTextView.setText(getResources().getString(R.string.spotify_all_done_content, new Object[]{accountName}));
        this.mBinding.buttonContinue.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (SpotifyLinkingSuccessActivity.this.mIsOpenedFromNormalApp) {
                    NavigationHelper.goToHome(SpotifyLinkingSuccessActivity.this);
                } else {
                    NavigationHelper.goToActivity(SpotifyLinkingSuccessActivity.this, ActivityFactory.getActivityFactory().getSetPresetsActivity(), NavigationHelper.AnimationType.SlideToLeft);
                }
            }
        });
    }

    public void onBackPressed() {
    }
}
