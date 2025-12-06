package com.apps_lib.multiroom.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupFailedBinding;

public class SetupFailedActivity extends UEActivityBase {
    private ActivitySetupFailedBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_setup_failed, (ViewGroup) null);
        setContentView(rootView);
        this.mBinding = (ActivitySetupFailedBinding) DataBindingUtil.bind(rootView);
        setupAppBar();
        setTitle(R.string.empty_string);
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        setupControls();
        super.onStart();
    }

    public void onBackPressed() {
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHomeAndReconnectToInitialWiFi(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void setupControls() {
        this.mBinding.exitSetup.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToHomeAndReconnectToInitialWiFi(SetupFailedActivity.this);
            }
        });
    }
}
