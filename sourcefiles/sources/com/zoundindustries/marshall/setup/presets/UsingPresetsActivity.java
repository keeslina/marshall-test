package com.zoundindustries.marshall.setup.presets;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.github.sahasbhop.apngview.ApngImageLoader;
import com.zoundindustries.marshall.GuiUtilsMarshall;
import com.zoundindustries.marshall.R;

public class UsingPresetsActivity extends UEActivityBase {
    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((int) R.layout.activity_using_presets);
        setupAppBar();
        setTitle((int) R.string.using_presets_title);
        setupControls();
        startAnimation();
    }

    private void startAnimation() {
        ImageView presetImage = (ImageView) findViewById(R.id.blinkingLedsImageAnimated);
        ImageView knobLabels = (ImageView) findViewById(R.id.knobLabels);
        GuiUtilsMarshall.rescaleImagesBasedOnScreenDensity(this, knobLabels, presetImage);
        ApngImageLoader.getInstance().init(this);
        ApngImageLoader.getInstance().displayApng("assets://apng/presets_tutorial.png", presetImage, new ApngImageLoader.ApngConfig(0, true));
        knobLabels.setVisibility(0);
    }

    private void setupControls() {
        findViewById(R.id.buttonDone).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(UsingPresetsActivity.this, AllFinishedActivity.class, NavigationHelper.AnimationType.SlideToLeft);
            }
        });
    }

    /* access modifiers changed from: protected */
    public void onStop() {
        super.onStop();
        ApngImageLoader.getInstance().stop();
    }
}
