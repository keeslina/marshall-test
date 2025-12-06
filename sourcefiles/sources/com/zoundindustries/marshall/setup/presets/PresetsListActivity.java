package com.zoundindustries.marshall.setup.presets;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetsManager;
import com.apps_lib.multiroom.setup.presets.PresetsListAdapter;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySetupPresetsListBinding;
import java.util.ArrayList;
import java.util.List;

public class PresetsListActivity extends UEActivityBase {
    private ArrayAdapter<PresetItemModel> mAdapter;
    private ActivitySetupPresetsListBinding mBinding;
    private List<PresetItemModel> mPresetsList;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupPresetsListBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_presets_list);
        setupAppBar();
        setTitle((int) R.string.f64setupmeet_your_presets);
        setupControls();
    }

    private void setupControls() {
        this.mPresetsList = new ArrayList();
        this.mAdapter = new PresetsListAdapter(this, R.layout.list_item_setup_preset, this.mPresetsList);
        this.mBinding.presetsListView.setAdapter(this.mAdapter);
        this.mBinding.buttonOk.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(PresetsListActivity.this, UsingPresetsActivity.class, NavigationHelper.AnimationType.SlideToLeft);
            }
        });
        retrievePresetsFromLastConfiguredDevice();
    }

    private void retrievePresetsFromLastConfiguredDevice() {
        List<PresetItemModel> newList = PresetsManager.getInstance().setupPresetItemModels;
        this.mPresetsList.clear();
        this.mPresetsList.addAll(newList);
        this.mAdapter.notifyDataSetChanged();
    }

    public void onBackPressed() {
    }
}
