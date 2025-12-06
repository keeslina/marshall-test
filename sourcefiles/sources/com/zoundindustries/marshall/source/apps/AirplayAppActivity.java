package com.zoundindustries.marshall.source.apps;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityAppsAirplayBinding;

public class AirplayAppActivity extends UEActivityBase {
    private ActivityAppsAirplayBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityAppsAirplayBinding) DataBindingUtil.setContentView(this, R.layout.activity_apps_airplay);
        setupAppBar();
        setTitle((CharSequence) "");
        attachActivityToVolumePopup();
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                AirplayAppActivity.this.onBackPressed();
            }
        });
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
}
