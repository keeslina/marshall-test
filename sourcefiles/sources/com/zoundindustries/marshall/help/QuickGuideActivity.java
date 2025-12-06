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
import com.zoundindustries.marshall.databinding.ActivityQuickGuideBinding;

public class QuickGuideActivity extends UEActivityBase {
    private ActivityQuickGuideBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_quick_guide, (ViewGroup) null);
        this.mBinding = (ActivityQuickGuideBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setupAppBar();
        enableUpNavigation();
        setTitle((CharSequence) getResources().getString(R.string.help_quick_guide));
        setupControls();
    }

    private void setupControls() {
        Resources res = getResources();
        final String[] array = {res.getString(R.string.help_speaker_knobs), res.getString(R.string.help_presets), res.getString(R.string.help_single_multi)};
        ArrayAdapter<String> listAdapter = new HelpScreenListAdapter(this, R.layout.list_item_help_screen, array);
        addHeaderViewAndFooterView();
        this.mBinding.helpListView.setAdapter(listAdapter);
        this.mBinding.helpListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                Bundle bundle = new Bundle();
                bundle.putString("PAGE_TO_LOAD", array[position - 1]);
                NavigationHelper.goToActivity(QuickGuideActivity.this, PresentationActivity.class, NavigationHelper.AnimationType.SlideToLeft, false, bundle);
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
