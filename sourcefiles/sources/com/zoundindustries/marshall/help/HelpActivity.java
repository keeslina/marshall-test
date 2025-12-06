package com.zoundindustries.marshall.help;

import android.content.res.Resources;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityHelpBinding;

public class HelpActivity extends UEActivityBase {
    private ActivityHelpBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_help, (ViewGroup) null);
        this.mBinding = (ActivityHelpBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setupAppBar();
        enableUpNavigation();
        setTitle((int) R.string.f24hamburgerhelp);
        setupControls();
    }

    private void setupControls() {
        Resources res = getResources();
        ArrayAdapter<String> listAdapter = new HelpScreenListAdapter(this, R.layout.list_item_help_screen, new String[]{res.getString(R.string.help_quick_guide), res.getString(R.string.help_online_manual), res.getString(R.string.help_contact)});
        addHeaderViewAndFooterView();
        this.mBinding.helpListView.setAdapter(listAdapter);
        this.mBinding.helpListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                switch (position) {
                    case 1:
                        NavigationHelper.goToActivity(HelpActivity.this, QuickGuideActivity.class, NavigationHelper.AnimationType.SlideToLeft, false);
                        return;
                    case 2:
                        NavigationHelper.goToActivity(HelpActivity.this, OnlineManualActivity.class, NavigationHelper.AnimationType.SlideToLeft, false);
                        return;
                    case 3:
                        NavigationHelper.goToActivity(HelpActivity.this, ContactActivity.class, NavigationHelper.AnimationType.SlideToLeft, false);
                        return;
                    default:
                        return;
                }
            }
        });
    }

    public void addHeaderViewAndFooterView() {
        View listHeaderView = LayoutInflater.from(this).inflate(R.layout.list_item_header, (ViewGroup) null);
        View listFooterView = LayoutInflater.from(this).inflate(R.layout.list_item_footer, (ViewGroup) null);
        this.mBinding.helpListView.addHeaderView(listHeaderView, (Object) null, false);
        this.mBinding.helpListView.addFooterView(listFooterView, (Object) null, false);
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
