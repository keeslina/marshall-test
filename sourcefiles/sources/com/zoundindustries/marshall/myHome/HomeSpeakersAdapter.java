package com.zoundindustries.marshall.myHome;

import android.app.Activity;
import android.databinding.DataBindingUtil;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import com.apps_lib.multiroom.myHome.SpeakerSelectedEvent;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.myHome.speakers.SpeakerType;
import com.apps_lib.multiroom.myHome.speakers.SpeakersAdapter;
import com.apps_lib.multiroom.widgets.other.BarAnimator;
import com.frontier_silicon.loggerlib.FsLogger;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ListItemHomeSpeakerBinding;
import com.zoundindustries.marshall.widgets.AnimationFreeSwitch;
import java.util.List;
import org.greenrobot.eventbus.EventBus;

public class HomeSpeakersAdapter extends SpeakersAdapter {
    private boolean mMasterIsMissing = false;
    private boolean mNotifyNeeded = true;

    private class HomeSpeakerViewHolder extends RecyclerView.ViewHolder {
        ListItemHomeSpeakerBinding mBinding;

        private HomeSpeakerViewHolder(ListItemHomeSpeakerBinding listItemBinding) {
            super(listItemBinding.getRoot());
            this.mBinding = listItemBinding;
        }
    }

    HomeSpeakersAdapter(Activity activity) {
        super(activity);
    }

    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (SpeakerType.values()[viewType]) {
            case Speaker:
                return new HomeSpeakerViewHolder((ListItemHomeSpeakerBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_item_home_speaker, parent, false));
            case Divider:
                return new SpeakersAdapter.DividerViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_home_speaker_divider, parent, false));
            case ModeHeader:
            case NoSpeakersHeader:
                return super.onCreateViewHolder(parent, viewType);
            default:
                return null;
        }
    }

    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        boolean z;
        boolean z2 = true;
        SpeakerModel homeSpeakerModel = (SpeakerModel) this.mSpeakerModels.get(position);
        switch (homeSpeakerModel.type) {
            case Speaker:
                HomeSpeakerViewHolder homeSpeakerViewHolder = (HomeSpeakerViewHolder) holder;
                Activity activity = this.mActivity;
                ListItemHomeSpeakerBinding listItemHomeSpeakerBinding = homeSpeakerViewHolder.mBinding;
                if (homeSpeakerModel.deviceModel == null || homeSpeakerModel.deviceModel.isLonely() || this.mMasterIsPresent) {
                    z = true;
                } else {
                    z = false;
                }
                final HomeSpeakerViewModel viewModel = new HomeSpeakerViewModel(activity, listItemHomeSpeakerBinding, homeSpeakerModel, z);
                ListItemHomeSpeakerBinding binding = homeSpeakerViewHolder.mBinding;
                binding.switchGrouping.setOnCheckedChangeListener(viewModel);
                AnimationFreeSwitch animationFreeSwitch = binding.switchGrouping;
                if (viewModel.mIsMultiMode) {
                    z2 = false;
                }
                animationFreeSwitch.setChecked(z2, false);
                binding.setViewModel(viewModel);
                binding.imageViewChevron.setOnTouchListener(new View.OnTouchListener() {
                    private boolean mDefaultRetValue = false;

                    public boolean onTouch(View v, MotionEvent event) {
                        if (v.getId() != R.id.imageViewChevron || this.mDefaultRetValue) {
                            return this.mDefaultRetValue;
                        }
                        EventBus.getDefault().post(new SpeakerSelectedEvent(viewModel.mHomeSpeakerModel.deviceModel, SpeakerSelectedEvent.EventType.SPEAKER_CONNECT_TO_SHOW_SETTINGS));
                        this.mDefaultRetValue = true;
                        return true;
                    }
                });
                return;
            case ModeHeader:
            case NoSpeakersHeader:
                super.onBindViewHolder(holder, position);
                return;
            default:
                return;
        }
    }

    public void onViewAttachedToWindow(RecyclerView.ViewHolder holder) {
        try {
            ListItemHomeSpeakerBinding binding = ((HomeSpeakerViewHolder) holder).mBinding;
            new BarAnimator(binding.leftAudioBar, 1100, true).animate();
            new BarAnimator(binding.midleAudioBar, 850, true).animate();
            new BarAnimator(binding.rightAudioBar, 1000, true).animate();
        } catch (Exception e) {
            ThrowableExtension.printStackTrace(e);
        }
        super.onViewAttachedToWindow(holder);
    }

    public void onViewRecycled(RecyclerView.ViewHolder holder) {
        FsLogger.log("recycled from position " + String.valueOf(holder.getAdapterPosition()));
        if (holder instanceof HomeSpeakerViewHolder) {
            disposeSpeakerViewHolder((HomeSpeakerViewHolder) holder);
        }
        super.onViewRecycled(holder);
    }

    private void disposeSpeakerViewHolder(HomeSpeakerViewHolder homeSpeakerViewHolder) {
        homeSpeakerViewHolder.mBinding.switchGrouping.setOnCheckedChangeListener((CompoundButton.OnCheckedChangeListener) null);
        HomeSpeakerViewModel viewModel = homeSpeakerViewHolder.mBinding.getViewModel();
        if (viewModel != null) {
            viewModel.dispose();
            homeSpeakerViewHolder.mBinding.setViewModel((HomeSpeakerViewModel) null);
        }
    }

    public void swapItems(List<SpeakerModel> newList) {
        super.swapItems(newList);
        boolean isGroupPresent = isGroupPresent(newList);
        if (isGroupPresent) {
            this.mMasterIsPresent = false;
            checkIfMasterIsPresent(newList);
            if (!this.mMasterIsPresent) {
                this.mMasterIsMissing = true;
                if (this.mNotifyNeeded) {
                    for (int i = 0; i < this.mSpeakerModels.size(); i++) {
                        notifyItemChanged(i);
                    }
                    this.mNotifyNeeded = false;
                }
            }
        }
        if (isGroupPresent && this.mMasterIsMissing && this.mMasterIsPresent) {
            this.mMasterIsMissing = false;
            for (int i2 = 0; i2 < this.mSpeakerModels.size(); i2++) {
                notifyItemChanged(i2);
            }
            this.mNotifyNeeded = true;
        }
    }
}
