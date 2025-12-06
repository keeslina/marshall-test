package com.zoundindustries.marshall.volume;

import android.support.v7.widget.RecyclerView;
import com.zoundindustries.marshall.databinding.ListItemVolumeScreenSpeakerBinding;

public class VolumeSpeakerViewHolder extends RecyclerView.ViewHolder {
    ListItemVolumeScreenSpeakerBinding mBinding;
    boolean mIsExpanded = false;

    public VolumeSpeakerViewHolder(ListItemVolumeScreenSpeakerBinding binding) {
        super(binding.getRoot());
        this.mBinding = binding;
    }

    public boolean isExpanded() {
        return this.mIsExpanded;
    }

    public void setExpanded(boolean isExpanded) {
        this.mIsExpanded = isExpanded;
    }
}
