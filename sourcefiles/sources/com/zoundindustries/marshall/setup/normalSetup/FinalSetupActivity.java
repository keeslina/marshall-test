package com.zoundindustries.marshall.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeMiscNvsData;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySetupFinalBinding;

public class FinalSetupActivity extends UEActivityBase {
    private ActivitySetupFinalBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupFinalBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_final);
        setupAppBar();
        setTitle((int) R.string.all_done);
        setupControls();
        markOnBoardingFinished();
    }

    private void setupControls() {
        this.mBinding.buttonNext.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToHomeAndClearActivityStack(FinalSetupActivity.this);
            }
        });
    }

    public void onBackPressed() {
    }

    public void markOnBoardingFinished() {
        Radio radio = SetupManager.getInstance().getRadioForPresets();
        if (radio != null) {
            radio.setNode(new NodeMiscNvsData("{\"s\":1}"), false);
        }
    }
}
