package com.zoundindustries.marshall.setup.presets;

import android.os.Bundle;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeMiscNvsData;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.zoundindustries.marshall.R;

public class AllFinishedActivity extends UEActivityBase {
    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((int) R.layout.activity_all_finished);
        setupControls();
        markOnBoardingFinished();
    }

    private void setupControls() {
        findViewById(R.id.buttonDone).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToHome(AllFinishedActivity.this);
            }
        });
    }

    public void markOnBoardingFinished() {
        Radio radio = SetupManager.getInstance().getRadioForPresets();
        if (radio != null) {
            radio.setNode(new NodeMiscNvsData("{\"s\":1}"), false);
        }
    }
}
