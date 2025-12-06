package com.zoundindustries.marshall.about;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityFreeAndOpenSourceSoftwareBinding;

public class FreeAndOpenSourceSoftwareActivity extends UEActivityBase {
    private ActivityFreeAndOpenSourceSoftwareBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_free_and_open_source_software, (ViewGroup) null);
        this.mBinding = (ActivityFreeAndOpenSourceSoftwareBinding) DataBindingUtil.bind(rootView);
        setContentView(rootView);
        setupAppBar();
        enableUpNavigation();
        setTitle((CharSequence) getResources().getString(R.string.about_open_source_software_caps));
        init();
    }

    private void init() {
        this.mBinding.buttonGoToWebSite.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.openWebViewActivityForURL(FreeAndOpenSourceSoftwareActivity.this, NavigationHelper.AnimationType.SlideToLeft, FreeAndOpenSourceSoftwareActivity.this.getResources().getString(R.string.link_marshall_foss));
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
