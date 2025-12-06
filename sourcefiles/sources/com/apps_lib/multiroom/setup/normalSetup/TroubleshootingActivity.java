package com.apps_lib.multiroom.setup.normalSetup;

import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivityTroubleshootingBinding;

public class TroubleshootingActivity extends UEActivityBase {
    private static final String SUPPORT_EMAIL_ADDRESS = "support@urbanears.com";
    private ActivityTroubleshootingBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_troubleshooting, (ViewGroup) null);
        this.mBinding = (ActivityTroubleshootingBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setupControls();
    }

    private void setupControls() {
        this.mBinding.buttonRestartApp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.startSetupActivity(TroubleshootingActivity.this);
            }
        });
        this.mBinding.buttonContactSupport.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                TroubleshootingActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        Intent intent = new Intent("android.intent.action.SENDTO");
                        intent.setData(Uri.parse("mailto:support@urbanears.com"));
                        TroubleshootingActivity.this.startActivity(intent);
                    }
                });
            }
        });
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                NavigationHelper.goToHomeAndReconnectToInitialWiFi(TroubleshootingActivity.this);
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
