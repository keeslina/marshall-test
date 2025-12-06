package com.zoundindustries.marshall.source;

import android.databinding.DataBindingUtil;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import com.apps_lib.multiroom.presets.IPresetAnimationHandler;
import com.apps_lib.multiroom.source.IRotationHandler;
import com.apps_lib.multiroom.source.SourceFragment;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;
import com.apps_lib.multiroom.util.ui.AnimationHelper;
import com.apps_lib.multiroom.util.ui.ButtonParamsHelper;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.anim.Rotate3dAnimation;
import com.zoundindustries.marshall.databinding.FragmentSourcePresetBinding;

public class PresetSourceFragment extends SourceFragment implements IPresetAnimationHandler, IRotationHandler {
    public static final String PRESET_INDEX_KEY = "preset_index";
    /* access modifiers changed from: private */
    public FragmentSourcePresetBinding mBinding;
    private float mFadeOutAlpha = 0.0f;
    private boolean mLeftToRightAnimationIsRunning = false;
    private int mPresetIndex = 0;
    private boolean mRightToLeftAnimationIsRunning = false;
    private PresetSourceViewModel mViewModel;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentSourcePresetBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_preset, container, false);
        this.mViewModel = new PresetSourceViewModel();
        this.mBinding.setViewModel(this.mViewModel);
        View rootView = this.mBinding.getRoot();
        rootView.setEnabled(false);
        rootView.setClickable(false);
        return this.mBinding.getRoot();
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            this.mPresetIndex = bundle.getInt(PRESET_INDEX_KEY);
        }
        this.mBinding.getViewModel().init(getActivity(), this.mPresetIndex, this, this);
    }

    public void onDestroyView() {
        if (this.mBinding != null) {
            this.mBinding.getViewModel().dispose();
            this.mBinding = null;
        }
        super.onDestroyView();
    }

    public void startAnimationForPresetPlaylistDelete(AnimationEndListener animationEndListener) {
        if (getActivity() != null) {
            animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_playlist_deleted), animationEndListener);
        }
    }

    public void startAnimationForPresetRadioStationDelete(AnimationEndListener animationEndListener) {
        if (getActivity() != null) {
            animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_radio_station_deleted), animationEndListener);
        }
    }

    public void startAnimationForPresetPlaylistAdded(AnimationEndListener animationEndListener, boolean succeeded) {
        if (getActivity() != null) {
            if (succeeded) {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_success_anim), getResources().getString(R.string.preset_anim_playlist_added), animationEndListener);
            } else {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_adding_playlist_failed), animationEndListener);
            }
        }
    }

    public void startAnimationForPresetRadioStationAdded(AnimationEndListener animationEndListener, boolean succeeded) {
        if (getActivity() != null) {
            if (succeeded) {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_success_anim), getResources().getString(R.string.preset_anim_radio_station_added), animationEndListener);
            } else {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_adding_radio_station_failed), animationEndListener);
            }
        }
    }

    public void startAnimationForPlayingEmptyPreset(AnimationEndListener animationEndListener) {
        if (getActivity() != null) {
            animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_preset_is_empty), animationEndListener);
        }
    }

    public void startAnimationForUndo(AnimationEndListener animationEndListener, boolean succeeded) {
        if (getActivity() != null) {
            if (succeeded) {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_success_anim), getResources().getString(R.string.preset_anim_undo_redo_succeeded), animationEndListener);
            } else {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_undo_redo_failed), animationEndListener);
            }
        }
    }

    public void startAnimationForRedo(AnimationEndListener animationEndListener, boolean succeeded) {
        if (getActivity() != null) {
            if (succeeded) {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_success_anim), getResources().getString(R.string.preset_anim_undo_redo_succeeded), animationEndListener);
            } else {
                animatePresets(ContextCompat.getDrawable(getContext(), R.drawable.ic_preset_delete_anim), getResources().getString(R.string.preset_anim_undo_redo_failed), animationEndListener);
            }
        }
    }

    public void showUndoButton() {
        hideShowButtons(this.mBinding.addPresetButton, this.mBinding.undoAddPresetButton);
    }

    public void hideUndoButton() {
        hideShowButtons(this.mBinding.undoAddPresetButton, this.mBinding.addPresetButton);
    }

    public void showRedoButton() {
        hideShowButtons(this.mBinding.deletePresetButton, this.mBinding.redoDeletePresetButton);
    }

    public void hideRedoButton() {
        hideShowButtons(this.mBinding.redoDeletePresetButton, this.mBinding.deletePresetButton);
    }

    public void hideShowButtons(final ImageButton toBeHidden, final ImageButton toBeShown) {
        this.mBinding.fakeViewAdd.setVisibility(4);
        this.mBinding.fakeViewAdd.bringToFront();
        toBeHidden.startAnimation(AnimationHelper.getAnimationSet(getContext(), new AnimationEndListener() {
            public void onAnimationRepeat(Animation animation) {
                AnimationEndListener$$CC.onAnimationRepeat(this, animation);
            }

            public void onAnimationStart(Animation animation) {
                toBeHidden.setClickable(false);
            }

            public void onAnimationEnd(Animation animation) {
                toBeHidden.setVisibility(8);
            }
        }, R.anim.preset_undo_redo_fade_out));
        toBeShown.startAnimation(AnimationHelper.getAnimationSet(getContext(), new AnimationEndListener() {
            public void onAnimationRepeat(Animation animation) {
                AnimationEndListener$$CC.onAnimationRepeat(this, animation);
            }

            public void onAnimationStart(Animation animation) {
                toBeShown.setClickable(false);
                toBeShown.setVisibility(0);
            }

            public void onAnimationEnd(Animation animation) {
                toBeShown.setClickable(true);
                PresetSourceFragment.this.mBinding.fakeViewAdd.setVisibility(8);
            }
        }, R.anim.preset_undo_redo_fade_in));
    }

    private void animatePresets(Drawable icon, String text, AnimationEndListener finishedListener) {
        if (this.mBinding != null) {
            this.mBinding.artworkAnimationViewIcon.setImageDrawable(icon);
            this.mBinding.artworkAnimationViewTitle.setText(text);
            this.mBinding.artworkAnimationViewBackground.startAnimation(AnimationHelper.getAnimationSet(getContext(), new PresetSourceFragment$$Lambda$0(this, finishedListener), R.anim.preset_fade_in_to_alpha_70));
            this.mBinding.artworkAnimationViewForeground.startAnimation(AnimationHelper.getAnimationSet(getContext(), R.anim.preset_fade_in_to_alpha_100, R.anim.preset_scale_down_to_1px));
        }
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$animatePresets$0$PresetSourceFragment(AnimationEndListener finishedListener, Animation onAnimationEnd) {
        this.mBinding.artworkAnimationViewBackground.startAnimation(AnimationHelper.getAnimationSet(getContext(), R.anim.preset_fade_out_from_alpha_70));
        this.mBinding.artworkAnimationViewForeground.startAnimation(AnimationHelper.getAnimationSet(getContext(), finishedListener, R.anim.preset_fade_out_from_alpha_100_slower, R.anim.preset_scale_down_to_0px));
    }

    public void setFragmentAlphaForOffset(float currentOffset, SourceFragment.EFragmentPosition fragmentPosition) {
        float layoutAlpha;
        View rootView = getView();
        if (rootView != null) {
            View buttonsLayout = rootView.findViewById(R.id.buttonsLayout);
            float alpha = 1.0f - this.mFadeOutAlpha;
            if (fragmentPosition == SourceFragment.EFragmentPosition.PRIMARY) {
                layoutAlpha = 1.0f - (currentOffset * alpha);
            } else {
                layoutAlpha = (currentOffset * alpha) + this.mFadeOutAlpha;
            }
            float buttonsLayoutAlpha = ButtonParamsHelper.generateAlphaValue(currentOffset, fragmentPosition);
            rootView.setAlpha(layoutAlpha);
            buttonsLayout.setAlpha(buttonsLayoutAlpha);
            if (buttonsLayoutAlpha < 0.75f) {
                setViewClickable(false);
            } else {
                setViewClickable(true);
            }
            changeViewVisibilityIfNeeded(buttonsLayout);
            rootView.invalidate();
        }
    }

    public void setFragmentAlphaForPosition(SourceFragment.EFragmentPosition fragmentPosition) {
        View rootView = getView();
        if (rootView != null) {
            View buttonsLayout = rootView.findViewById(R.id.buttonsLayout);
            switch (fragmentPosition) {
                case PRIMARY:
                    rootView.setAlpha(1.0f);
                    buttonsLayout.setAlpha(1.0f);
                    setViewClickable(true);
                    break;
                case SECONDARY:
                    rootView.setAlpha(this.mFadeOutAlpha);
                    buttonsLayout.setAlpha(0.0f);
                    setViewClickable(false);
                    break;
            }
            changeViewVisibilityIfNeeded(buttonsLayout);
        }
    }

    public final void setFadeOutAlpha(float fadeOutAlpha, boolean adjustAlphaIfNeeded) {
        View rootView;
        this.mFadeOutAlpha = fadeOutAlpha;
        if (adjustAlphaIfNeeded && (rootView = getView()) != null) {
            float alphaDifference = rootView.getAlpha() - this.mFadeOutAlpha;
            if (Math.abs(alphaDifference) > 0.0f) {
                for (int i = 0; i < 5; i++) {
                    float nextAlpha = (alphaDifference / 5.0f) * ((float) ((5 - i) - 1));
                    if (alphaDifference > 0.0f) {
                        rootView.setAlpha(nextAlpha);
                    } else {
                        rootView.setAlpha(alphaDifference + nextAlpha);
                    }
                    rootView.invalidate();
                }
            }
            if (this.mFadeOutAlpha < 0.75f) {
                setViewClickable(false);
            }
            rootView.setAlpha(this.mFadeOutAlpha);
            changeViewVisibilityIfNeeded(rootView.findViewById(R.id.buttonsLayout));
            rootView.invalidate();
        }
    }

    public void onOffsetChanged(float offset, int offsetPixel, boolean leftToRight, boolean rightToLeft) {
        this.mBinding.buttonsLayout.setTranslationX((float) offsetPixel);
    }

    public final SourceFragment.ESourceFragmentType getFragmentType() {
        return SourceFragment.ESourceFragmentType.PRESET_SOURCE_FRAGMENT;
    }

    public void setViewClickable(boolean clickable) {
        View rootView = getView();
        if (rootView != null) {
            rootView.setEnabled(clickable);
            rootView.setClickable(clickable);
        }
    }

    public void startLeftToRightRotation(Drawable drawable) {
        if (!this.mRightToLeftAnimationIsRunning) {
            this.mLeftToRightAnimationIsRunning = true;
            float centerX = ((float) this.mBinding.artworkImageView.getWidth()) / 2.0f;
            float centerY = ((float) this.mBinding.artworkImageView.getHeight()) / 2.0f;
            Animation rotateOut = new Rotate3dAnimation(0.0f, 90.0f, centerX, centerY, 0.0f, true);
            rotateOut.setDuration(375);
            rotateOut.setFillAfter(true);
            rotateOut.setInterpolator(new LinearInterpolator());
            Animation rotateIn = new Rotate3dAnimation(-90.0f, 0.0f, centerX, centerY, 0.0f, true);
            rotateIn.setDuration(375);
            rotateIn.setFillAfter(true);
            rotateIn.setInterpolator(new LinearInterpolator());
            rotateOut.setAnimationListener(new PresetSourceFragment$$Lambda$1(this, drawable, rotateIn));
            this.mBinding.artworkImageView.startAnimation(rotateOut);
        }
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$startLeftToRightRotation$2$PresetSourceFragment(Drawable drawable, Animation rotateIn, Animation animation) {
        this.mViewModel.artwork.set(drawable);
        rotateIn.setAnimationListener(new PresetSourceFragment$$Lambda$4(this));
        this.mBinding.artworkImageView.startAnimation(rotateIn);
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$null$1$PresetSourceFragment(Animation anim) {
        this.mLeftToRightAnimationIsRunning = false;
    }

    public void startRightToLeftRotation(Drawable drawable) {
        if (!this.mLeftToRightAnimationIsRunning) {
            this.mRightToLeftAnimationIsRunning = true;
            float centerX = ((float) this.mBinding.artworkImageView.getWidth()) / 2.0f;
            float centerY = ((float) this.mBinding.artworkImageView.getHeight()) / 2.0f;
            Animation rotateOut = new Rotate3dAnimation(0.0f, -90.0f, centerX, centerY, 0.0f, true);
            rotateOut.setDuration(375);
            rotateOut.setFillAfter(true);
            rotateOut.setInterpolator(new LinearInterpolator());
            Animation rotateIn = new Rotate3dAnimation(90.0f, 0.0f, centerX, centerY, 0.0f, true);
            rotateIn.setDuration(375);
            rotateIn.setFillAfter(true);
            rotateIn.setInterpolator(new LinearInterpolator());
            rotateOut.setAnimationListener(new PresetSourceFragment$$Lambda$2(this, drawable, rotateIn));
            this.mBinding.artworkImageView.startAnimation(rotateOut);
        }
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$startRightToLeftRotation$4$PresetSourceFragment(Drawable drawable, Animation rotateIn, Animation animation) {
        this.mViewModel.artwork.set(drawable);
        rotateIn.setAnimationListener(new PresetSourceFragment$$Lambda$3(this));
        this.mBinding.artworkImageView.startAnimation(rotateIn);
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$null$3$PresetSourceFragment(Animation anim) {
        this.mRightToLeftAnimationIsRunning = false;
    }

    public final void setScaleToOffset(float currentOffset, SourceFragment.EFragmentPosition fragmentPosition) {
        View viewToScale;
        float layoutScale;
        View rootView = getView();
        if (rootView != null && (viewToScale = rootView.findViewById(R.id.artworkContainer)) != null) {
            if (fragmentPosition == SourceFragment.EFragmentPosition.PRIMARY) {
                layoutScale = 1.0f - (currentOffset * 0.100000024f);
            } else {
                layoutScale = (currentOffset * 0.100000024f) + 0.9f;
            }
            viewToScale.setScaleX(layoutScale);
            viewToScale.setScaleY(layoutScale);
            viewToScale.invalidate();
        }
    }
}
