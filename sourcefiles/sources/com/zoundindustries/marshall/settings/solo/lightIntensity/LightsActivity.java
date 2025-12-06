package com.zoundindustries.marshall.settings.solo.lightIntensity;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityLedAdjusterBinding;

public class LightsActivity extends UEActivityBase {
    ActivityLedAdjusterBinding mBinding;
    LightsViewModel viewModel = new LightsViewModel();

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityLedAdjusterBinding) DataBindingUtil.setContentView(this, R.layout.activity_led_adjuster);
        setupAppBar();
        enableUpNavigation();
        setTitle((CharSequence) getString(R.string.settings_lights));
        this.mBinding.setViewModel(this.viewModel);
        this.mBinding.ledAdjusterSeekBar.setOnSeekBarChangeListener(this.viewModel);
        this.mBinding.ledAdjusterSeekBar.setMotionListener(this.viewModel);
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        this.viewModel.init(this);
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

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        this.viewModel.dispose();
    }
}
