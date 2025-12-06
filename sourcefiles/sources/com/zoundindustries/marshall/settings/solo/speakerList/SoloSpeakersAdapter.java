package com.zoundindustries.marshall.settings.solo.speakerList;

import android.content.Context;
import android.databinding.DataBindingUtil;
import android.support.v7.util.SortedList;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.util.SortedListAdapterCallback;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import com.apps_lib.multiroom.myHome.speakers.SpeakerNameManager;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.FsLogger;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ListItemSettingsSpeakersBinding;

class SoloSpeakersAdapter extends RecyclerView.Adapter<SoloSpeakerViewHolder> {
    private Context mContext;
    SortedList<Radio> mSortedRadios;

    class SoloSpeakerViewHolder extends RecyclerView.ViewHolder {
        ListItemSettingsSpeakersBinding mBinding;

        SoloSpeakerViewHolder(ListItemSettingsSpeakersBinding listItemSettingsSpeakerBinding) {
            super(listItemSettingsSpeakerBinding.getRoot());
            this.mBinding = listItemSettingsSpeakerBinding;
        }
    }

    SoloSpeakersAdapter(Context context) {
        this.mContext = context;
        initSortedList();
    }

    private void initSortedList() {
        this.mSortedRadios = new SortedList<>(Radio.class, new SortedListAdapterCallback<Radio>(this) {
            public int compare(Radio o1, Radio o2) {
                if (o1 == o2) {
                    return 0;
                }
                int retValue = o1.getFriendlyName().compareToIgnoreCase(o2.getFriendlyName());
                if (retValue == 0) {
                    retValue = SpeakerManager.getInstance().getSpeakerModelFromModelName(o1.getModelName()).name().compareToIgnoreCase(SpeakerManager.getInstance().getSpeakerModelFromModelName(o2.getModelName()).name());
                }
                if (retValue == 0) {
                    String o1InternalName = SpeakerNameManager.getInstance().getNameForRadio(o1);
                    String o2InternalName = SpeakerNameManager.getInstance().getNameForRadio(o2);
                    if (!(o1InternalName == null || o2InternalName == null)) {
                        retValue = o1InternalName.compareToIgnoreCase(o2InternalName);
                    }
                }
                if (retValue == 0) {
                    return o1.getUDN().compareToIgnoreCase(o2.getUDN());
                }
                return retValue;
            }

            public boolean areContentsTheSame(Radio oldItem, Radio newItem) {
                return oldItem.compareTo(newItem) == 0;
            }

            public boolean areItemsTheSame(Radio item1, Radio item2) {
                return item1.equals(item2);
            }
        });
    }

    public SoloSpeakerViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new SoloSpeakerViewHolder((ListItemSettingsSpeakersBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_item_settings_speakers, parent, false));
    }

    public void onBindViewHolder(SoloSpeakerViewHolder holder, int position) {
        if (position < this.mSortedRadios.size()) {
            holder.mBinding.setViewModel(new SettingsSpeakersItemViewModel(this.mContext, this.mSortedRadios.get(position)));
            return;
        }
        FsLogger.log("MyHomeSpeakersAdapter: a speaker was requested from out of upper bound");
    }

    public int getItemCount() {
        return this.mSortedRadios.size();
    }

    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    public void onDetachedFromRecyclerView(RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
    }
}
