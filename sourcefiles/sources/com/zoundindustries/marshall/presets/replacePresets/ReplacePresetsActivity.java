package com.zoundindustries.marshall.presets.replacePresets;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.source.IPresetStatus;
import com.apps_lib.multiroom.source.SourcesManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityReplacePresetsBinding;
import java.util.ArrayList;
import java.util.List;

public class ReplacePresetsActivity extends UEActivityBase implements IConnectionStateListener {
    /* access modifiers changed from: private */
    public ReplacePresetsListAdapter mAdapter;
    /* access modifiers changed from: private */
    public View mBackgroundView = null;
    private ActivityReplacePresetsBinding mBinding;
    /* access modifiers changed from: private */
    public View mForegroundView = null;
    private List<PresetItemModel> mPresetsList;
    private ProgressBar mProgressBar;
    /* access modifiers changed from: private */
    public int mReplacedPresetPosition = -1;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityReplacePresetsBinding) DataBindingUtil.setContentView(this, R.layout.activity_replace_presets);
        setupAppBar();
        setTitle((int) R.string.adding_preset_caps);
        attachActivityToVolumePopup();
        setupControls();
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        ConnectionStateUtil.getInstance().addListener(this, true);
        SourcesManager.getInstance().setPresetStatusListener(new IPresetStatus() {
            public void onPresetResponse(boolean success) {
                ReplacePresetsActivity.this.mAdapter.presetWasReplacedAt(ReplacePresetsActivity.this.mReplacedPresetPosition);
                ReplacePresetsActivity.this.onPresetReplaced(success);
            }
        });
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        SourcesManager.getInstance().setPresetStatusListener((IPresetStatus) null);
        ConnectionStateUtil.getInstance().removeListener(this);
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        super.onDestroy();
        this.mAdapter.onDestroy();
    }

    private void setupControls() {
        this.mPresetsList = new ArrayList();
        this.mAdapter = new ReplacePresetsListAdapter(this, R.layout.list_item_setup_preset, this.mPresetsList);
        this.mBinding.presetsListView.setAdapter(this.mAdapter);
        this.mBinding.presetsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                if (view != null) {
                    int unused = ReplacePresetsActivity.this.mReplacedPresetPosition = position;
                    View unused2 = ReplacePresetsActivity.this.mBackgroundView = view.findViewById(R.id.artworkAnimationViewBackground);
                    View unused3 = ReplacePresetsActivity.this.mForegroundView = view.findViewById(R.id.artworkAnimationViewForeground);
                    ReplacePresetsActivity.this.saveCurrentlyPlayingToPosition(position, view);
                }
            }
        });
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ReplacePresetsActivity.this.onBackPressed();
            }
        });
        retrievePresets();
    }

    /* access modifiers changed from: private */
    public void saveCurrentlyPlayingToPosition(int position, View view) {
        showLoadingSpinner(view);
        addCurrentlyPlayingSourceToPreset(position);
    }

    private void addCurrentlyPlayingSourceToPreset(final int position) {
        SourcesManager.getInstance().addCurrentlyPlayingSourceToPreset(position, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(boolean success) {
                ReplacePresetsActivity.this.hideLoadingSpinner();
                if (!success) {
                    ReplacePresetsActivity.this.onPresetReplaced(false);
                } else {
                    ReplacePresetsActivity.this.mAdapter.presetWasReplacedAt(position);
                }
            }
        });
    }

    private void retrievePresets() {
        List<PresetItemModel> newList = SourcesManager.getInstance().mPresetItemModels;
        this.mPresetsList.clear();
        this.mPresetsList.addAll(newList);
        this.mAdapter.notifyDataSetChanged();
    }

    private void showLoadingSpinner(View view) {
        this.mProgressBar = (ProgressBar) view.findViewById(R.id.progressActivating);
        this.mProgressBar.setVisibility(0);
    }

    /* access modifiers changed from: private */
    public void hideLoadingSpinner() {
        if (this.mProgressBar != null) {
            this.mProgressBar.setVisibility(8);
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

    public void onStateUpdate(ConnectionState newState) {
        switch (newState) {
            case DISCONNECTED:
            case INVALID_SESSION:
            case NOT_CONNECTED_TO_RADIO:
            case NO_WIFI_OR_ETHERNET:
                NavigationHelper.goToHome(this);
                return;
            default:
                return;
        }
    }

    private void animateModifiedPreset(View backgroundView, View foregroundView) {
        Animation fadeInAnimationTo70 = AnimationUtils.loadAnimation(this, R.anim.preset_fade_in_to_alpha_70);
        Animation fadeInAnimationTo100 = AnimationUtils.loadAnimation(this, R.anim.preset_fade_in_to_alpha_100);
        Animation scaleDownTo1 = AnimationUtils.loadAnimation(this, R.anim.preset_scale_down_to_1px);
        AnimationSet animationSet70 = new AnimationSet(false);
        animationSet70.addAnimation(fadeInAnimationTo70);
        AnimationSet animationSet100 = new AnimationSet(false);
        animationSet100.addAnimation(fadeInAnimationTo100);
        animationSet100.addAnimation(scaleDownTo1);
        animationSet70.setAnimationListener(new ReplacePresetsActivity$$Lambda$0(this, backgroundView, foregroundView));
        if (backgroundView != null && foregroundView != null) {
            backgroundView.startAnimation(animationSet70);
            foregroundView.startAnimation(animationSet100);
        }
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$animateModifiedPreset$0$ReplacePresetsActivity(View backgroundView, View foregroundView, Animation animation) {
        Animation fadeOutAnimationFrom70 = AnimationUtils.loadAnimation(this, R.anim.preset_fade_out_from_alpha_70);
        Animation fadeOutSlowerAnimationFrom100 = AnimationUtils.loadAnimation(this, R.anim.preset_fade_out_from_alpha_100_slower);
        Animation scaleDownAnimationTo0 = AnimationUtils.loadAnimation(this, R.anim.preset_scale_down_to_0px);
        AnimationSet animationSet1001 = new AnimationSet(false);
        animationSet1001.addAnimation(fadeOutSlowerAnimationFrom100);
        animationSet1001.addAnimation(scaleDownAnimationTo0);
        backgroundView.startAnimation(fadeOutAnimationFrom70);
        foregroundView.startAnimation(animationSet1001);
    }

    /* access modifiers changed from: private */
    public void onPresetReplaced(boolean replaced) {
        int imageID = R.drawable.ic_preset_failed;
        if (replaced) {
            retrievePresets();
            imageID = R.drawable.ic_preset_succeeded;
        }
        ImageView imageView = (ImageView) this.mForegroundView;
        if (imageView != null) {
            imageView.setImageDrawable(ContextCompat.getDrawable(this, imageID));
        }
        animateModifiedPreset(this.mBackgroundView, this.mForegroundView);
    }
}
