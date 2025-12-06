package com.apps_lib.multiroom.myHome.speakers;

import android.app.Activity;
import android.support.v7.util.DiffUtil;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.browse_ir.events.ShowLoadingProgressEvent;
import com.apps_lib.multiroom.myHome.HomeRefreshManager;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.ArrayList;
import java.util.List;
import org.greenrobot.eventbus.EventBus;

public abstract class SpeakersAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    protected Activity mActivity;
    protected boolean mMasterIsPresent = true;
    protected RecyclerView mRecyclerView;
    public List<SpeakerModel> mSpeakerModels = new ArrayList();

    public class DividerViewHolder extends RecyclerView.ViewHolder {
        public DividerViewHolder(View view) {
            super(view);
        }
    }

    public class ModeHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ModeHeaderViewHolder(View view) {
            super(view);
            this.textView = (TextView) view.findViewById(R.id.text);
        }
    }

    public class NoSpeakersHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public NoSpeakersHeaderViewHolder(View view) {
            super(view);
            this.textView = (TextView) view.findViewById(R.id.text);
        }
    }

    public SpeakersAdapter(Activity activity) {
        this.mActivity = activity;
    }

    public void swapItems(List<SpeakerModel> newList) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new SpeakerModelDiffCallback(this.mSpeakerModels, newList));
        this.mSpeakerModels.clear();
        this.mSpeakerModels.addAll(newList);
        diffResult.dispatchUpdatesTo((RecyclerView.Adapter) this);
        if (HomeRefreshManager.isIsManuallyRefresh()) {
            EventBus.getDefault().post(new ShowLoadingProgressEvent());
        }
    }

    public int getItemViewType(int position) {
        return this.mSpeakerModels.get(position).type.ordinal();
    }

    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (SpeakerType.values()[viewType]) {
            case ModeHeader:
                return new ModeHeaderViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_home_speaker_mode_header, parent, false));
            case NoSpeakersHeader:
                return new NoSpeakersHeaderViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_home_speaker_no_speaker_header, parent, false));
            default:
                return null;
        }
    }

    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        SpeakerModel homeSpeakerModel = this.mSpeakerModels.get(position);
        switch (homeSpeakerModel.type) {
            case ModeHeader:
                ((ModeHeaderViewHolder) holder).textView.setText(homeSpeakerModel.name);
                return;
            case NoSpeakersHeader:
                ((NoSpeakersHeaderViewHolder) holder).textView.setText(homeSpeakerModel.name);
                return;
            default:
                return;
        }
    }

    public int getItemCount() {
        return this.mSpeakerModels.size();
    }

    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.mRecyclerView = recyclerView;
    }

    public void onDetachedFromRecyclerView(RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        this.mRecyclerView = null;
    }

    public void dispose() {
        FsLogger.log("SpeakersAdapter: dispose");
        this.mActivity = null;
        this.mRecyclerView = null;
        this.mSpeakerModels.clear();
    }

    /* access modifiers changed from: protected */
    public void checkIfMasterIsPresent(List<SpeakerModel> newList) {
        for (SpeakerModel speakerModel : newList) {
            if (speakerModel.deviceModel != null) {
                this.mMasterIsPresent |= speakerModel.deviceModel.isServer();
            }
        }
    }

    /* access modifiers changed from: protected */
    public boolean isGroupPresent(List<SpeakerModel> newList) {
        for (SpeakerModel speakerModel : newList) {
            if (speakerModel.deviceModel != null && (speakerModel.deviceModel.isClient() || speakerModel.deviceModel.isServer())) {
                return true;
            }
        }
        return false;
    }
}
