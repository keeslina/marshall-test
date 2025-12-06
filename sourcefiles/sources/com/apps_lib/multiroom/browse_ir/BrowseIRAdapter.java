package com.apps_lib.multiroom.browse_ir;

import android.content.Context;
import android.databinding.DataBindingUtil;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.browse_ir.model.BrowseIRManager;
import com.apps_lib.multiroom.databinding.ListItemBrowseIrBinding;

public class BrowseIRAdapter extends RecyclerView.Adapter<BrowseItemViewHolder> {
    private final Context mContext;
    private String mLoadingText;

    public class BrowseItemViewHolder extends RecyclerView.ViewHolder {
        ListItemBrowseIrBinding mBinding;

        public BrowseItemViewHolder(ListItemBrowseIrBinding binding) {
            super(binding.getRoot());
            this.mBinding = binding;
        }
    }

    public BrowseIRAdapter(Context context) {
        this.mContext = context;
        this.mLoadingText = context.getString(R.string.loading_list_item);
    }

    public BrowseItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new BrowseItemViewHolder((ListItemBrowseIrBinding) DataBindingUtil.inflate(LayoutInflater.from(parent.getContext()), R.layout.list_item_browse_ir, parent, false));
    }

    public void onBindViewHolder(BrowseItemViewHolder holder, int position) {
        holder.mBinding.setViewModel(new BrowseListItemViewModel(this.mLoadingText, position, this.mContext));
    }

    public void onViewRecycled(BrowseItemViewHolder holder) {
        BrowseListItemViewModel viewModel = holder.mBinding.getViewModel();
        if (viewModel != null) {
            viewModel.dispose();
            holder.mBinding.setViewModel((BrowseListItemViewModel) null);
        }
    }

    public int getItemCount() {
        return BrowseIRManager.getInstance().getTotalCountForCurrentList();
    }
}
