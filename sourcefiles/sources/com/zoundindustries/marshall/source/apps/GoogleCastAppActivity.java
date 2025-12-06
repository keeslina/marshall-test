package com.zoundindustries.marshall.source.apps;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityAppsGoogleCastBinding;

public class GoogleCastAppActivity extends UEActivityBase {
    ActivityAppsGoogleCastBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityAppsGoogleCastBinding) DataBindingUtil.setContentView(this, R.layout.activity_apps_google_cast);
        setupAppBar();
        setTitle((CharSequence) "");
        setupControls();
        attachActivityToVolumePopup();
    }

    private void setupControls() {
        this.mBinding.buttonFindCastApps.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.openWebViewActivityForURL(GoogleCastAppActivity.this, NavigationHelper.AnimationType.Normal, GoogleCastAppActivity.this.getString(R.string.google_cast_apps_link));
            }
        });
        this.mBinding.firstAppLayout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ExternalAppsOpener.openDeezer(GoogleCastAppActivity.this);
            }
        });
        this.mBinding.secondAppLayout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ExternalAppsOpener.openPandora(GoogleCastAppActivity.this);
            }
        });
        this.mBinding.thirdAppLayout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ExternalAppsOpener.openTidal(GoogleCastAppActivity.this);
            }
        });
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                GoogleCastAppActivity.this.onBackPressed();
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
