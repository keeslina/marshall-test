package com.zoundindustries.marshall.settings.solo.sounds;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySoundsBinding;

public class SoundsActivity extends UEActivityBase {
    private ActivitySoundsBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySoundsBinding) DataBindingUtil.setContentView(this, R.layout.activity_sounds);
        setupAppBar();
        enableUpNavigation();
        setTitle((int) R.string.settings_sounds);
        setupControls();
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
    }
}
