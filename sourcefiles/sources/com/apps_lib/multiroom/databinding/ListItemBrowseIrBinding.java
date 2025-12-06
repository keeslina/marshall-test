package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.apps_lib.multiroom.browse_ir.BrowseListItemViewModel;
import com.zoundindustries.marshall.R;

public class ListItemBrowseIrBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = null;
    private long mDirtyFlags = -1;
    @Nullable
    private BrowseListItemViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnListItemClickedAndroidViewViewOnClickListener;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    private final TextView mboundView1;

    public ListItemBrowseIrBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 1);
        Object[] bindings = mapBindings(bindingComponent, root, 2, sIncludes, sViewsWithIds);
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView1 = (TextView) bindings[1];
        this.mboundView1.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 4;
        }
        requestRebind();
    }

    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return false;
        }
    }

    public boolean setVariable(int variableId, @Nullable Object variable) {
        if (4 != variableId) {
            return false;
        }
        setViewModel((BrowseListItemViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable BrowseListItemViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public BrowseListItemViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelName((ObservableField) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelName(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        OnClickListenerImpl onClickListenerImpl;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        View.OnClickListener viewModelOnListItemClickedAndroidViewViewOnClickListener = null;
        ObservableField<String> viewModelName = null;
        String viewModelNameGet = null;
        BrowseListItemViewModel viewModel = this.mViewModel;
        if ((dirtyFlags & 7) != 0) {
            if (!((dirtyFlags & 6) == 0 || viewModel == null)) {
                if (this.mViewModelOnListItemClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnListItemClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnListItemClickedAndroidViewViewOnClickListener;
                }
                viewModelOnListItemClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(viewModel);
            }
            if (viewModel != null) {
                viewModelName = viewModel.name;
            }
            updateRegistration(0, (Observable) viewModelName);
            if (viewModelName != null) {
                viewModelNameGet = viewModelName.get();
            }
        }
        if ((dirtyFlags & 6) != 0) {
            this.mboundView0.setOnClickListener(viewModelOnListItemClickedAndroidViewViewOnClickListener);
        }
        if ((dirtyFlags & 7) != 0) {
            TextViewBindingAdapter.setText(this.mboundView1, viewModelNameGet);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private BrowseListItemViewModel value;

        public OnClickListenerImpl setValue(BrowseListItemViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onListItemClicked(arg0);
        }
    }

    @NonNull
    public static ListItemBrowseIrBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemBrowseIrBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemBrowseIrBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_browse_ir, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemBrowseIrBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemBrowseIrBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_browse_ir, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemBrowseIrBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemBrowseIrBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_browse_ir_0".equals(view.getTag())) {
            return new ListItemBrowseIrBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
