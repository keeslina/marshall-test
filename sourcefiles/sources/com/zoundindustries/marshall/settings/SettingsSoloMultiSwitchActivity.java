package com.zoundindustries.marshall.settings;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySettingsBinding;
import com.zoundindustries.marshall.databinding.ListItemSettingsActivitySoloMultiBinding;
import com.zoundindustries.marshall.settings.multi.MultiSpeakersActivity;
import com.zoundindustries.marshall.settings.solo.speakerList.SoloSpeakersActivity;

public class SettingsSoloMultiSwitchActivity extends UEActivityBase {
    private ActivitySettingsBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySettingsBinding) DataBindingUtil.setContentView(this, R.layout.activity_settings);
        setupAppBar();
        enableUpNavigation();
        setTitle((int) R.string.settings_menu_title);
        setup();
    }

    private void setup() {
        final String[] menuContent = {getResources().getString(R.string.settings_menu_single_speakers), getResources().getString(R.string.settings_menu_multi_speakers)};
        this.mBinding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.mBinding.recyclerView.setAdapter(new RecyclerView.Adapter() {
            public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                return new SettingsViewHolder((ListItemSettingsActivitySoloMultiBinding) DataBindingUtil.inflate(LayoutInflater.from(SettingsSoloMultiSwitchActivity.this), R.layout.list_item_settings_activity_solo_multi, parent, true));
            }

            public void onBindViewHolder(final RecyclerView.ViewHolder holder, int position) {
                SettingsViewHolder viewHolder = (SettingsViewHolder) holder;
                viewHolder.mBinding.titleTextView.setText(menuContent[position]);
                viewHolder.mBinding.containerLayout.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        switch (holder.getAdapterPosition()) {
                            case 0:
                                NavigationHelper.goToActivity(SettingsSoloMultiSwitchActivity.this, SoloSpeakersActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                                return;
                            case 1:
                                NavigationHelper.goToActivity(SettingsSoloMultiSwitchActivity.this, MultiSpeakersActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                                return;
                            default:
                                return;
                        }
                    }
                });
            }

            public int getItemCount() {
                return menuContent.length;
            }
        });
    }

    private class SettingsViewHolder extends RecyclerView.ViewHolder {
        /* access modifiers changed from: private */
        public ListItemSettingsActivitySoloMultiBinding mBinding;

        SettingsViewHolder(ListItemSettingsActivitySoloMultiBinding binding) {
            super(binding.getRoot());
            this.mBinding = binding;
        }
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
