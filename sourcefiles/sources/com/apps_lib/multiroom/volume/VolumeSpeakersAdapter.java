package com.apps_lib.multiroom.volume;

import android.app.Activity;
import android.databinding.DataBindingUtil;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.SeekBar;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.databinding.ListItemVolumeMasterBinding;
import com.apps_lib.multiroom.databinding.ListItemVolumeSpeakerBinding;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.myHome.speakers.SpeakerType;
import com.apps_lib.multiroom.myHome.speakers.SpeakersAdapter;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.List;

public class VolumeSpeakersAdapter extends SpeakersAdapter {

    public class VolumeSpeakerViewHolder extends RecyclerView.ViewHolder {
        ListItemVolumeSpeakerBinding mBinding;

        public VolumeSpeakerViewHolder(ListItemVolumeSpeakerBinding listItemBinding) {
            super(listItemBinding.getRoot());
            this.mBinding = listItemBinding;
        }
    }

    public class MasterVolumeViewHolder extends RecyclerView.ViewHolder {
        ListItemVolumeMasterBinding mBinding;

        public MasterVolumeViewHolder(ListItemVolumeMasterBinding listItemBinding) {
            super(listItemBinding.getRoot());
            this.mBinding = listItemBinding;
        }
    }

    public VolumeSpeakersAdapter(Activity activity) {
        super(activity);
    }

    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (SpeakerType.values()[viewType]) {
            case Speaker:
                return new VolumeSpeakerViewHolder((ListItemVolumeSpeakerBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_item_volume_speaker, parent, false));
            case MasterVolume:
                return new MasterVolumeViewHolder((ListItemVolumeMasterBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_item_volume_master, parent, false));
            case Divider:
                return new SpeakersAdapter.DividerViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_volume_speaker_divider, parent, false));
            case ModeHeader:
            case NoSpeakersHeader:
                return super.onCreateViewHolder(parent, viewType);
            default:
                return null;
        }
    }

    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        SpeakerModel speakerModel = (SpeakerModel) this.mSpeakerModels.get(position);
        switch (speakerModel.type) {
            case Speaker:
                ListItemVolumeSpeakerBinding binding = ((VolumeSpeakerViewHolder) holder).mBinding;
                VolumeSpeakerViewModel viewModel = new VolumeSpeakerViewModel(this.mActivity, speakerModel, binding);
                binding.setViewModel(viewModel);
                binding.volumeSeekBar.setOnSeekBarChangeListener(viewModel);
                return;
            case MasterVolume:
                ListItemVolumeMasterBinding masterBinding = ((MasterVolumeViewHolder) holder).mBinding;
                MasterVolumeViewModel masterVolumeViewModel = new MasterVolumeViewModel(speakerModel, this.mMasterIsPresent, masterBinding, this.mActivity);
                masterBinding.setViewModel(masterVolumeViewModel);
                masterBinding.masterVolumeSeekBar.setOnSeekBarChangeListener(masterVolumeViewModel);
                return;
            case ModeHeader:
            case NoSpeakersHeader:
                super.onBindViewHolder(holder, position);
                return;
            default:
                return;
        }
    }

    public void onViewRecycled(RecyclerView.ViewHolder holder) {
        int position = holder.getAdapterPosition();
        FsLogger.log("recycled from position " + String.valueOf(position));
        if (position != -1) {
            SpeakerModel speakerModel = (SpeakerModel) this.mSpeakerModels.get(position);
            if (speakerModel.type == SpeakerType.Speaker) {
                disposeVolumeSpeakerViewHolder((VolumeSpeakerViewHolder) holder);
            } else if (speakerModel.type == SpeakerType.MasterVolume) {
                disposeMasterVolumeViewHolder((MasterVolumeViewHolder) holder);
            }
        } else if (holder instanceof VolumeSpeakerViewHolder) {
            disposeVolumeSpeakerViewHolder((VolumeSpeakerViewHolder) holder);
        } else if (holder instanceof MasterVolumeViewHolder) {
            disposeMasterVolumeViewHolder((MasterVolumeViewHolder) holder);
        }
        super.onViewRecycled(holder);
    }

    private void disposeMasterVolumeViewHolder(MasterVolumeViewHolder masterVolumeViewHolder) {
        MasterVolumeViewModel masterVolumeViewModel = masterVolumeViewHolder.mBinding.getViewModel();
        if (masterVolumeViewModel != null) {
            masterVolumeViewModel.dispose();
            masterVolumeViewHolder.mBinding.masterVolumeSeekBar.setOnSeekBarChangeListener((SeekBar.OnSeekBarChangeListener) null);
            masterVolumeViewHolder.mBinding.setViewModel((MasterVolumeViewModel) null);
        }
    }

    private void disposeVolumeSpeakerViewHolder(VolumeSpeakerViewHolder volumeSpeakerViewHolder) {
        VolumeSpeakerViewModel volumeSpeakerViewModel = volumeSpeakerViewHolder.mBinding.getViewModel();
        if (volumeSpeakerViewModel != null) {
            volumeSpeakerViewModel.dispose();
            volumeSpeakerViewHolder.mBinding.volumeSeekBar.setOnSeekBarChangeListener((SeekBar.OnSeekBarChangeListener) null);
            volumeSpeakerViewHolder.mBinding.setViewModel((VolumeSpeakerViewModel) null);
        }
    }

    public void swapItems(List<SpeakerModel> newList) {
        if (isGroupPresent(newList)) {
            this.mMasterIsPresent = false;
            checkIfMasterIsPresent(newList);
        }
        super.swapItems(newList);
    }
}
