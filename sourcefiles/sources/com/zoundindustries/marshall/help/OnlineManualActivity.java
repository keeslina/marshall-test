package com.zoundindustries.marshall.help;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityOnlineManualBinding;

public class OnlineManualActivity extends UEActivityBase {
    private ActivityOnlineManualBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_online_manual, (ViewGroup) null);
        this.mBinding = (ActivityOnlineManualBinding) DataBindingUtil.bind(rootView);
        setContentView(rootView);
        setupAppBar();
        enableUpNavigation();
        setTitle((CharSequence) getResources().getString(R.string.online_manual_caps));
        init();
    }

    private void init() {
        this.mBinding.buttonGoToWebSite.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.openWebViewActivityForURL(OnlineManualActivity.this, NavigationHelper.AnimationType.SlideToLeft, OnlineManualActivity.this.getResources().getString(R.string.link_marshall_user_manual));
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
