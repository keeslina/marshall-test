package com.zoundindustries.marshall.about;

import android.content.res.Resources;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityAboutScreenBinding;
import java.util.ArrayList;
import java.util.Arrays;

public class AboutScreenActivity extends UEActivityBase {
    private ActivityAboutScreenBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_about_screen, (ViewGroup) null);
        this.mBinding = (ActivityAboutScreenBinding) DataBindingUtil.bind(rootView);
        setContentView(rootView);
        setupAppBar();
        enableUpNavigation();
        setTitle((CharSequence) getResources().getString(R.string.hamburger_menu_about));
        initAboutListView();
        setVersion();
    }

    private void initAboutListView() {
        Resources res = getResources();
        String[] aboutMenuItems = {res.getString(R.string.about_eula), res.getString(R.string.about_foss), res.getString(R.string.about_privacy_policy)};
        ArrayList<String> aboutMenuItemList = new ArrayList<>();
        aboutMenuItemList.addAll(Arrays.asList(aboutMenuItems));
        AboutScreenListAdapter aboutScreenListAdapter = new AboutScreenListAdapter(this, R.layout.list_item_about_screen, aboutMenuItemList);
        View listHeaderView = LayoutInflater.from(this).inflate(R.layout.list_item_header, (ViewGroup) null);
        View listFooterView = LayoutInflater.from(this).inflate(R.layout.list_item_footer, (ViewGroup) null);
        this.mBinding.aboutListView.addHeaderView(listHeaderView, (Object) null, false);
        this.mBinding.aboutListView.addFooterView(listFooterView, (Object) null, false);
        this.mBinding.aboutListView.setAdapter(aboutScreenListAdapter);
        this.mBinding.aboutListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                switch (i) {
                    case 1:
                        NavigationHelper.goToActivity(AboutScreenActivity.this, EndUserLicenceActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                        return;
                    case 2:
                        NavigationHelper.goToActivity(AboutScreenActivity.this, FreeAndOpenSourceSoftwareActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                        return;
                    case 3:
                        NavigationHelper.openWebViewActivityForURL(AboutScreenActivity.this, NavigationHelper.AnimationType.SlideToLeft, AboutScreenActivity.this.getResources().getString(R.string.link_connected_privacy_policy_marshall));
                        return;
                    default:
                        return;
                }
            }
        });
    }

    private void setVersion() {
        try {
            this.mBinding.textViewVersion.setText(this.mBinding.textViewVersion.getText() + " " + getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
        } catch (Exception e) {
            ThrowableExtension.printStackTrace(e);
        }
    }
}
