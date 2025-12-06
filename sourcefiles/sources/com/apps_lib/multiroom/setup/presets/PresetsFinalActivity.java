package com.apps_lib.multiroom.setup.presets;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupPresetsFinalBinding;
import com.apps_lib.multiroom.factory.ActivityFactory;

public class PresetsFinalActivity extends UEActivityBase {
    private ActivitySetupPresetsFinalBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupPresetsFinalBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_presets_final);
        setupAppBar();
        setTitle(R.string.easy_peasy);
        setupControls();
    }

    private void setupControls() {
        this.mBinding.buttonOk.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(PresetsFinalActivity.this, ActivityFactory.getActivityFactory().getFinalSetupActivity(), NavigationHelper.AnimationType.SlideToLeft);
            }
        });
    }

    public void onBackPressed() {
    }
}
