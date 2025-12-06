package com.zoundindustries.marshall.castTos;

import android.databinding.DataBindingUtil;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.frontier_silicon.components.common.CommonPreferences;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityIntroductionBinding;

public class CastTosIntroductionActivity extends UEActivityBase {
    private ActivityIntroductionBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(1024, 1024);
        this.mBinding = (ActivityIntroductionBinding) DataBindingUtil.setContentView(this, R.layout.activity_introduction);
        setupControls();
        startAnimation();
    }

    private void startAnimation() {
        View titleView = findViewById(R.id.introductionTitle);
        View buttonView = findViewById(R.id.buttonAccept);
        View tosIntroductionView = findViewById(R.id.textTosIntroduction);
        Animation animTo100 = AnimationUtils.loadAnimation(this, R.anim.tos_anim_fade_in_100);
        Animation animTo90 = AnimationUtils.loadAnimation(this, R.anim.tos_anim_fade_in_90);
        titleView.startAnimation(animTo100);
        buttonView.startAnimation(animTo90);
        tosIntroductionView.startAnimation(animTo100);
    }

    private void setupControls() {
        setupAcceptButton();
    }

    private void setupAcceptButton() {
        this.mBinding.buttonAccept.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                CommonPreferences.getInstance().setCastTosAcceptance(true);
                NavigationHelper.goToActivity(CastTosIntroductionActivity.this, ActivityFactory.getActivityFactory().getHomeActivity(), NavigationHelper.AnimationType.SlideToLeft);
                CastTosIntroductionActivity.this.finish();
            }
        });
    }

    public void onBackPressed() {
        if (Build.VERSION.SDK_INT >= 16) {
            finishAffinity();
            return;
        }
        Process.killProcess(Process.myPid());
        System.exit(0);
    }
}
