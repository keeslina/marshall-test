package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.presets.FailedToSavePresetViewModel;

public class FailedPresetDialogBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonBack;
    @NonNull
    public final Button buttonReadMore;
    @NonNull
    public final TextView contentTextMsgP1;
    @NonNull
    public final TextView contentTextMsgP2;
    @NonNull
    public final TextView contentTextMsgP3;
    private long mDirtyFlags = -1;
    @Nullable
    private FailedToSavePresetViewModel mViewModel;
    private OnClickListenerImpl1 mViewModelOnBackClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl mViewModelOnReadMoreClickedAndroidViewViewOnClickListener;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    public final TextView titleTextMsg;

    static {
        sViewsWithIds.put(R.id.titleTextMsg, 3);
        sViewsWithIds.put(R.id.contentTextMsgP1, 4);
        sViewsWithIds.put(R.id.contentTextMsgP2, 5);
        sViewsWithIds.put(R.id.contentTextMsgP3, 6);
    }

    public FailedPresetDialogBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 7, sIncludes, sViewsWithIds);
        this.buttonBack = (Button) bindings[2];
        this.buttonBack.setTag((Object) null);
        this.buttonReadMore = (Button) bindings[1];
        this.buttonReadMore.setTag((Object) null);
        this.contentTextMsgP1 = (TextView) bindings[4];
        this.contentTextMsgP2 = (TextView) bindings[5];
        this.contentTextMsgP3 = (TextView) bindings[6];
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.titleTextMsg = (TextView) bindings[3];
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 2;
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
        setViewModel((FailedToSavePresetViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable FailedToSavePresetViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public FailedToSavePresetViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        return false;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        OnClickListenerImpl onClickListenerImpl;
        OnClickListenerImpl1 onClickListenerImpl1;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        View.OnClickListener viewModelOnReadMoreClickedAndroidViewViewOnClickListener = null;
        View.OnClickListener viewModelOnBackClickedAndroidViewViewOnClickListener = null;
        FailedToSavePresetViewModel viewModel = this.mViewModel;
        if (!((dirtyFlags & 3) == 0 || viewModel == null)) {
            if (this.mViewModelOnReadMoreClickedAndroidViewViewOnClickListener == null) {
                onClickListenerImpl = new OnClickListenerImpl();
                this.mViewModelOnReadMoreClickedAndroidViewViewOnClickListener = onClickListenerImpl;
            } else {
                onClickListenerImpl = this.mViewModelOnReadMoreClickedAndroidViewViewOnClickListener;
            }
            viewModelOnReadMoreClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(viewModel);
            if (this.mViewModelOnBackClickedAndroidViewViewOnClickListener == null) {
                onClickListenerImpl1 = new OnClickListenerImpl1();
                this.mViewModelOnBackClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
            } else {
                onClickListenerImpl1 = this.mViewModelOnBackClickedAndroidViewViewOnClickListener;
            }
            viewModelOnBackClickedAndroidViewViewOnClickListener = onClickListenerImpl1.setValue(viewModel);
        }
        if ((dirtyFlags & 3) != 0) {
            this.buttonBack.setOnClickListener(viewModelOnBackClickedAndroidViewViewOnClickListener);
            this.buttonReadMore.setOnClickListener(viewModelOnReadMoreClickedAndroidViewViewOnClickListener);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private FailedToSavePresetViewModel value;

        public OnClickListenerImpl setValue(FailedToSavePresetViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onReadMoreClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private FailedToSavePresetViewModel value;

        public OnClickListenerImpl1 setValue(FailedToSavePresetViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onBackClicked(arg0);
        }
    }

    @NonNull
    public static FailedPresetDialogBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FailedPresetDialogBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FailedPresetDialogBinding) DataBindingUtil.inflate(inflater, R.layout.failed_preset_dialog, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FailedPresetDialogBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FailedPresetDialogBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.failed_preset_dialog, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FailedPresetDialogBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FailedPresetDialogBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/failed_preset_dialog_0".equals(view.getTag())) {
            return new FailedPresetDialogBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
