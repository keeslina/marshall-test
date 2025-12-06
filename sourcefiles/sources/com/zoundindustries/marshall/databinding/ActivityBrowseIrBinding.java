package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.browse_ir.BrowseIRViewModel;

public class ActivityBrowseIrBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final RelativeLayout actionBar;
    @NonNull
    public final RecyclerView browseRecyclerView;
    @NonNull
    public final ImageButton buttonBack;
    @NonNull
    public final ImageButton buttonDown;
    @NonNull
    public final FrameLayout cancelButtonFrameLayout;
    @NonNull
    public final LinearLayout focusableLayout;
    @NonNull
    public final ProgressBar loadingListProgressBar;
    private long mDirtyFlags = -1;
    @Nullable
    private BrowseIRViewModel mViewModel;
    @NonNull
    public final FrameLayout recyclerViewLayout;
    @NonNull
    public final EditTextWithBackEvent searchEditText;
    @NonNull
    public final TextView titleTextView;

    static {
        sViewsWithIds.put(R.id.actionBar, 4);
        sViewsWithIds.put(R.id.titleTextView, 5);
        sViewsWithIds.put(R.id.buttonDown, 6);
        sViewsWithIds.put(R.id.searchEditText, 7);
        sViewsWithIds.put(R.id.cancelButtonFrameLayout, 8);
        sViewsWithIds.put(R.id.recyclerViewLayout, 9);
    }

    public ActivityBrowseIrBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 3);
        Object[] bindings = mapBindings(bindingComponent, root, 10, sIncludes, sViewsWithIds);
        this.actionBar = (RelativeLayout) bindings[4];
        this.browseRecyclerView = (RecyclerView) bindings[2];
        this.browseRecyclerView.setTag((Object) null);
        this.buttonBack = (ImageButton) bindings[1];
        this.buttonBack.setTag((Object) null);
        this.buttonDown = (ImageButton) bindings[6];
        this.cancelButtonFrameLayout = (FrameLayout) bindings[8];
        this.focusableLayout = (LinearLayout) bindings[0];
        this.focusableLayout.setTag((Object) null);
        this.loadingListProgressBar = (ProgressBar) bindings[3];
        this.loadingListProgressBar.setTag((Object) null);
        this.recyclerViewLayout = (FrameLayout) bindings[9];
        this.searchEditText = (EditTextWithBackEvent) bindings[7];
        this.titleTextView = (TextView) bindings[5];
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 16;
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
        setViewModel((BrowseIRViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable BrowseIRViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public BrowseIRViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelShowLoadingProgress((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelBackButtonIsEnabled((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelShowList((ObservableBoolean) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelShowLoadingProgress(ObservableBoolean ViewModelShowLoadingProgress, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelBackButtonIsEnabled(ObservableBoolean ViewModelBackButtonIsEnabled, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelShowList(ObservableBoolean ViewModelShowList, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        int viewModelShowLoadingProgressViewVISIBLEViewGONE = 0;
        boolean viewModelBackButtonIsEnabledGet = false;
        float viewModelBackButtonIsEnabledFloat10fFloat04f = 0.0f;
        ObservableBoolean viewModelShowLoadingProgress = null;
        ObservableBoolean viewModelBackButtonIsEnabled = null;
        int viewModelShowListViewVISIBLEViewGONE = 0;
        boolean viewModelShowLoadingProgressGet = false;
        boolean viewModelShowListGet = false;
        BrowseIRViewModel viewModel = this.mViewModel;
        ObservableBoolean viewModelShowList = null;
        if ((31 & dirtyFlags) != 0) {
            if ((25 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelShowLoadingProgress = viewModel.showLoadingProgress;
                }
                updateRegistration(0, (Observable) viewModelShowLoadingProgress);
                if (viewModelShowLoadingProgress != null) {
                    viewModelShowLoadingProgressGet = viewModelShowLoadingProgress.get();
                }
                if ((25 & dirtyFlags) != 0) {
                    if (viewModelShowLoadingProgressGet) {
                        dirtyFlags |= 64;
                    } else {
                        dirtyFlags |= 32;
                    }
                }
                viewModelShowLoadingProgressViewVISIBLEViewGONE = viewModelShowLoadingProgressGet ? 0 : 8;
            }
            if ((26 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelBackButtonIsEnabled = viewModel.backButtonIsEnabled;
                }
                updateRegistration(1, (Observable) viewModelBackButtonIsEnabled);
                if (viewModelBackButtonIsEnabled != null) {
                    viewModelBackButtonIsEnabledGet = viewModelBackButtonIsEnabled.get();
                }
                if ((26 & dirtyFlags) != 0) {
                    if (viewModelBackButtonIsEnabledGet) {
                        dirtyFlags |= 256;
                    } else {
                        dirtyFlags |= 128;
                    }
                }
                viewModelBackButtonIsEnabledFloat10fFloat04f = viewModelBackButtonIsEnabledGet ? 1.0f : 0.4f;
            }
            if ((28 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelShowList = viewModel.showList;
                }
                updateRegistration(2, (Observable) viewModelShowList);
                if (viewModelShowList != null) {
                    viewModelShowListGet = viewModelShowList.get();
                }
                if ((28 & dirtyFlags) != 0) {
                    if (viewModelShowListGet) {
                        dirtyFlags |= 1024;
                    } else {
                        dirtyFlags |= 512;
                    }
                }
                viewModelShowListViewVISIBLEViewGONE = viewModelShowListGet ? 0 : 8;
            }
        }
        if ((28 & dirtyFlags) != 0) {
            this.browseRecyclerView.setVisibility(viewModelShowListViewVISIBLEViewGONE);
        }
        if ((26 & dirtyFlags) != 0) {
            if (getBuildSdkInt() >= 11) {
                this.buttonBack.setAlpha(viewModelBackButtonIsEnabledFloat10fFloat04f);
            }
            this.buttonBack.setEnabled(viewModelBackButtonIsEnabledGet);
        }
        if ((25 & dirtyFlags) != 0) {
            this.loadingListProgressBar.setVisibility(viewModelShowLoadingProgressViewVISIBLEViewGONE);
        }
    }

    @NonNull
    public static ActivityBrowseIrBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityBrowseIrBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityBrowseIrBinding) DataBindingUtil.inflate(inflater, R.layout.activity_browse_ir, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityBrowseIrBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityBrowseIrBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_browse_ir, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityBrowseIrBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityBrowseIrBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_browse_ir_0".equals(view.getTag())) {
            return new ActivityBrowseIrBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
