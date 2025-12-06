package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.settings.multi.streamingQuality.StreamingQualityViewModel;

public class ActivityStreamingQualityBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    private long mDirtyFlags = -1;
    @Nullable
    private StreamingQualityViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl1 mViewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final ImageView radioButtonHigh;
    @NonNull
    public final ImageView radioButtonLow;
    @NonNull
    public final TextView textViewDescription1;
    @NonNull
    public final TextView textViewDescription2;
    @NonNull
    public final TextView textViewHighRadioBtn;
    @NonNull
    public final TextView textViewLowRadioBtn;

    static {
        sViewsWithIds.put(R.id.textViewDescription_1, 5);
        sViewsWithIds.put(R.id.textViewDescription_2, 6);
    }

    public ActivityStreamingQualityBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 1);
        Object[] bindings = mapBindings(bindingComponent, root, 7, sIncludes, sViewsWithIds);
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.radioButtonHigh = (ImageView) bindings[4];
        this.radioButtonHigh.setTag((Object) null);
        this.radioButtonLow = (ImageView) bindings[2];
        this.radioButtonLow.setTag((Object) null);
        this.textViewDescription1 = (TextView) bindings[5];
        this.textViewDescription2 = (TextView) bindings[6];
        this.textViewHighRadioBtn = (TextView) bindings[3];
        this.textViewHighRadioBtn.setTag((Object) null);
        this.textViewLowRadioBtn = (TextView) bindings[1];
        this.textViewLowRadioBtn.setTag((Object) null);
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
        setViewModel((StreamingQualityViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable StreamingQualityViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public StreamingQualityViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelIsHighStreamingQualityChecked((ObservableBoolean) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelIsHighStreamingQualityChecked(ObservableBoolean ViewModelIsHighStreamingQualityChecked, int fieldId) {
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
        OnClickListenerImpl1 onClickListenerImpl1;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        View.OnClickListener viewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener = null;
        View.OnClickListener viewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener = null;
        int viewModelIsHighStreamingQualityCheckedViewVISIBLEViewGONE = 0;
        int ViewModelIsHighStreamingQualityCheckedViewVISIBLEViewGONE1 = 0;
        boolean viewModelIsHighStreamingQualityCheckedGet = false;
        ObservableBoolean ViewModelIsHighStreamingQualityChecked1 = null;
        StreamingQualityViewModel viewModel = this.mViewModel;
        if ((7 & dirtyFlags) != 0) {
            if (!((6 & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener;
                }
                viewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(viewModel);
                if (this.mViewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl1 = new OnClickListenerImpl1();
                    this.mViewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                } else {
                    onClickListenerImpl1 = this.mViewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener;
                }
                viewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener = onClickListenerImpl1.setValue(viewModel);
            }
            if (viewModel != null) {
                ViewModelIsHighStreamingQualityChecked1 = viewModel.isHighStreamingQualityChecked;
            }
            updateRegistration(0, (Observable) ViewModelIsHighStreamingQualityChecked1);
            if (ViewModelIsHighStreamingQualityChecked1 != null) {
                viewModelIsHighStreamingQualityCheckedGet = ViewModelIsHighStreamingQualityChecked1.get();
            }
            if ((7 & dirtyFlags) != 0) {
                if (viewModelIsHighStreamingQualityCheckedGet) {
                    dirtyFlags |= 64;
                } else {
                    dirtyFlags |= 32;
                }
            }
            boolean viewModelIsHighStreamingQualityChecked = !viewModelIsHighStreamingQualityCheckedGet;
            ViewModelIsHighStreamingQualityCheckedViewVISIBLEViewGONE1 = viewModelIsHighStreamingQualityCheckedGet ? 0 : 8;
            if ((7 & dirtyFlags) != 0) {
                if (viewModelIsHighStreamingQualityChecked) {
                    dirtyFlags |= 16;
                } else {
                    dirtyFlags |= 8;
                }
            }
            viewModelIsHighStreamingQualityCheckedViewVISIBLEViewGONE = viewModelIsHighStreamingQualityChecked ? 0 : 8;
        }
        if ((6 & dirtyFlags) != 0) {
            this.radioButtonHigh.setOnClickListener(viewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener);
            this.radioButtonLow.setOnClickListener(viewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener);
            this.textViewHighRadioBtn.setOnClickListener(viewModelOnHighStreamingQualityButtonClickedAndroidViewViewOnClickListener);
            this.textViewLowRadioBtn.setOnClickListener(viewModelOnLowStreamingQualityButtonClickedAndroidViewViewOnClickListener);
        }
        if ((7 & dirtyFlags) != 0) {
            this.radioButtonHigh.setVisibility(ViewModelIsHighStreamingQualityCheckedViewVISIBLEViewGONE1);
            this.radioButtonLow.setVisibility(viewModelIsHighStreamingQualityCheckedViewVISIBLEViewGONE);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private StreamingQualityViewModel value;

        public OnClickListenerImpl setValue(StreamingQualityViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onHighStreamingQualityButtonClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private StreamingQualityViewModel value;

        public OnClickListenerImpl1 setValue(StreamingQualityViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onLowStreamingQualityButtonClicked(arg0);
        }
    }

    @NonNull
    public static ActivityStreamingQualityBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityStreamingQualityBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityStreamingQualityBinding) DataBindingUtil.inflate(inflater, R.layout.activity_streaming_quality, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityStreamingQualityBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityStreamingQualityBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_streaming_quality, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityStreamingQualityBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityStreamingQualityBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_streaming_quality_0".equals(view.getTag())) {
            return new ActivityStreamingQualityBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
