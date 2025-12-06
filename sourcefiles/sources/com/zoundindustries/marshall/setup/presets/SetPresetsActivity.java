package com.zoundindustries.marshall.setup.presets;

import android.databinding.DataBindingUtil;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.presets.ESetupPresetsType;
import com.apps_lib.multiroom.presets.IPresetsRetrieverListener;
import com.apps_lib.multiroom.presets.IPresetsUploadListener;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetsManager;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.TaskHelper;
import com.github.sahasbhop.apngview.ApngImageLoader;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.GuiUtilsMarshall;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySetupPresetsSetBinding;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class SetPresetsActivity extends UEActivityBase implements IPresetsUploadListener {
    /* access modifiers changed from: private */
    public ActivitySetupPresetsSetBinding mBinding;
    /* access modifiers changed from: private */
    public AnimationSet mPresetDescriptionAnimationSet;
    /* access modifiers changed from: private */
    public AnimationSet mPresetNumberAnimationSet;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupPresetsSetBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_presets_set);
        setupAppBar();
        setTitle((int) R.string.f36setupadding_presets);
        setupControls();
        startPresetsSetup();
    }

    private void startPresetsSetup() {
        if (PresetsManager.getInstance().setupPresetsType == ESetupPresetsType.Spotify) {
            this.mBinding.textViewRetrievingPresets.setText(getResources().getString(R.string.retrieving_recommended_playlists));
        } else {
            this.mBinding.textViewRetrievingPresets.setText(getResources().getString(R.string.retrieving_presets_data));
        }
        this.mBinding.progressActivating.setVisibility(0);
        PresetsManager.getInstance().retrievePresetsForUpload(new IPresetsRetrieverListener() {
            public void onPresetsRetrieved(List<PresetItemModel> presets) {
                PresetsManager.getInstance().uploadPresetToRadio(presets, SetPresetsActivity.this.getRadio(), SetPresetsActivity.this);
            }
        }, this);
    }

    private void setupControls() {
        Animation inAlpha = AnimationUtils.loadAnimation(this, R.anim.preset_alpha_in_anim);
        Animation outAlpha = AnimationUtils.loadAnimation(this, R.anim.preset_alpha_out_anim);
        Animation tNumberIn = AnimationUtils.loadAnimation(this, R.anim.preset_number_in_translate_anim);
        Animation tNameIn = AnimationUtils.loadAnimation(this, R.anim.preset_name_in_translate_anim);
        Animation tNumberOut = AnimationUtils.loadAnimation(this, R.anim.preset_number_out_translate_anim);
        Animation tNameOut = AnimationUtils.loadAnimation(this, R.anim.preset_name_out_translate_anim);
        this.mPresetNumberAnimationSet = new AnimationSet(true);
        this.mPresetNumberAnimationSet.addAnimation(inAlpha);
        this.mPresetNumberAnimationSet.addAnimation(tNumberIn);
        this.mPresetNumberAnimationSet.addAnimation(tNumberOut);
        this.mPresetNumberAnimationSet.addAnimation(outAlpha);
        this.mPresetDescriptionAnimationSet = new AnimationSet(true);
        this.mPresetDescriptionAnimationSet.addAnimation(inAlpha);
        this.mPresetDescriptionAnimationSet.addAnimation(tNameIn);
        this.mPresetDescriptionAnimationSet.addAnimation(tNameOut);
        this.mPresetDescriptionAnimationSet.addAnimation(outAlpha);
    }

    public void onUploadingPreset(PresetItemModel presetItemModel, int presetIndex) {
    }

    public void onComplete(final List<PresetItemModel> presetItemModelList, final boolean result) {
        if (!isFinishing()) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (result) {
                        SetPresetsActivity.this.mBinding.progressActivating.setVisibility(8);
                        SetPresetsActivity.this.mBinding.presetsKnob.setVisibility(0);
                        TaskHelper.execute(new AnimationTask(presetItemModelList));
                        SetPresetsActivity.this.addAnimation();
                        return;
                    }
                    NavigationHelper.goToActivity(SetPresetsActivity.this, ActivityFactory.getActivityFactory().getPresetAddingFailedActivity(), NavigationHelper.AnimationType.SlideToLeft);
                }
            });
        }
    }

    public void onAnimationFinished() {
        sendAccessTokenToSpeakerIfNeeded();
        NavigationHelper.goToActivity(this, PresetsListActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    private void sendAccessTokenToSpeakerIfNeeded() {
        Radio radio = getRadio();
        if (radio != null) {
            SpotifyManager.getInstance().sendAccessTokenToRadioIfNeededAsync(radio, new RadioNodeUtil.INodeSetResultListener() {
                public void onNodeSetResult(boolean success) {
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public Radio getRadio() {
        Radio radio = SetupManager.getInstance().getFoundRadioAfterSetup();
        if (radio == null) {
            radio = NetRemoteManager.getInstance().getCurrentRadio();
        }
        if (radio == null) {
            return SetupManager.getInstance().getRadioForPresets();
        }
        return radio;
    }

    public void onBackPressed() {
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHomeAndClearActivityStack(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    /* access modifiers changed from: private */
    public void addAnimation() {
        GuiUtilsMarshall.rescaleImagesBasedOnScreenDensity(this, this.mBinding.knobLabels, this.mBinding.presetsKnob);
        ApngImageLoader.getInstance().init(this);
        ApngImageLoader.getInstance().displayApng("assets://apng/presets_loading.png", this.mBinding.presetsKnob, new ApngImageLoader.ApngConfig(1, true));
        this.mBinding.knobLabels.setVisibility(0);
        this.mBinding.presetsKnob.setVisibility(0);
    }

    private class AnimationTask extends AsyncTask<Void, Void, Void> {
        private List<PresetItemModel> mPresetItemModelList;

        private AnimationTask(List<PresetItemModel> presetItemModelList) {
            this.mPresetItemModelList = presetItemModelList;
        }

        /* access modifiers changed from: protected */
        public Void doInBackground(Void... params) {
            try {
                showClearTextsAnimation();
            } catch (InterruptedException e) {
                ThrowableExtension.printStackTrace(e);
            }
            for (int i = 0; i < this.mPresetItemModelList.size(); i++) {
                final PresetItemModel presetItemModel = this.mPresetItemModelList.get(i);
                if (!SetPresetsActivity.this.isFinishing()) {
                    SetPresetsActivity.this.runOnUiThread(new Runnable() {
                        public void run() {
                            if (!SetPresetsActivity.this.isFinishing()) {
                                AnimationTask.this.updateTextViews(presetItemModel);
                            }
                        }
                    });
                }
                try {
                    animateTextViews();
                } catch (InterruptedException e2) {
                    ThrowableExtension.printStackTrace(e2);
                }
            }
            try {
                showDoneAnimation();
                return null;
            } catch (InterruptedException e3) {
                ThrowableExtension.printStackTrace(e3);
                return null;
            }
        }

        /* access modifiers changed from: protected */
        public void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            SetPresetsActivity.this.onAnimationFinished();
        }

        /* access modifiers changed from: private */
        public void updateTextViews(PresetItemModel presetItemModel) {
            SetPresetsActivity.this.mBinding.textViewPresetNumber.setText(String.valueOf(presetItemModel.getFriendlyPresetIndex()));
            SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription.setText(SetPresetsActivity.this.getString(R.string.f73setuppresets_adding_description_and_number, new Object[]{presetItemModel.presetName.get(), String.valueOf(presetItemModel.getFriendlyPresetIndex())}));
        }

        private void animateTextViews() throws InterruptedException {
            CountDownLatch countDownLatch = new CountDownLatch(2);
            TargetAnimationHandler targetAnimationHandler1 = new TargetAnimationHandler(countDownLatch, SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription);
            TargetAnimationHandler targetAnimationHandler2 = new TargetAnimationHandler(countDownLatch, SetPresetsActivity.this.mBinding.textViewPresetNumber);
            SetPresetsActivity.this.mPresetDescriptionAnimationSet.setAnimationListener(targetAnimationHandler1);
            SetPresetsActivity.this.mPresetNumberAnimationSet.setAnimationListener(targetAnimationHandler2);
            SetPresetsActivity.this.runOnUiThread(new Runnable() {
                public void run() {
                    SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription.startAnimation(SetPresetsActivity.this.mPresetDescriptionAnimationSet);
                    SetPresetsActivity.this.mBinding.textViewPresetNumber.startAnimation(SetPresetsActivity.this.mPresetNumberAnimationSet);
                }
            });
            countDownLatch.await();
        }

        private void showDoneAnimation() throws InterruptedException {
            final String done = SetPresetsActivity.this.getResources().getString(R.string.presets_pre_populating_done);
            CountDownLatch countDownLatch = new CountDownLatch(1);
            final Animation doneAnimation = AnimationUtils.loadAnimation(SetPresetsActivity.this, R.anim.presets_done_anim);
            doneAnimation.setAnimationListener(new TargetAnimationHandler(countDownLatch, SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription));
            SetPresetsActivity.this.runOnUiThread(new Runnable() {
                public void run() {
                    SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription.setText(done);
                    SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription.startAnimation(doneAnimation);
                }
            });
            countDownLatch.await();
        }

        private void showClearTextsAnimation() throws InterruptedException {
            CountDownLatch countDownLatch = new CountDownLatch(1);
            final Animation animation = AnimationUtils.loadAnimation(SetPresetsActivity.this, R.anim.preset_alpha_out_anim);
            animation.setAnimationListener(new TargetAnimationHandler(countDownLatch, SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription));
            SetPresetsActivity.this.runOnUiThread(new Runnable() {
                public void run() {
                    SetPresetsActivity.this.mBinding.textViewAddingPresetsDescription.startAnimation(animation);
                }
            });
            countDownLatch.await();
        }
    }

    private class TargetAnimationHandler implements Animation.AnimationListener {
        private CountDownLatch mCountDownLatch;
        private View mTargetView;

        TargetAnimationHandler(CountDownLatch countDownLatch, View targetView) {
            this.mCountDownLatch = countDownLatch;
            this.mTargetView = targetView;
        }

        public void onAnimationStart(Animation animation) {
            this.mTargetView.setVisibility(0);
        }

        public void onAnimationEnd(Animation animation) {
            this.mTargetView.setVisibility(4);
            this.mCountDownLatch.countDown();
        }

        public void onAnimationRepeat(Animation animation) {
        }
    }

    /* access modifiers changed from: protected */
    public void onStop() {
        super.onStop();
    }
}
