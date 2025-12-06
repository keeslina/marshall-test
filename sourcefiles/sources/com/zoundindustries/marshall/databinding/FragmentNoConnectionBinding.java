package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.connection.ConnectionLostViewModel;

public class FragmentNoConnectionBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonReconnect;
    @NonNull
    public final Button buttonShowHome;
    @NonNull
    public final TextView connectionLostTitle;
    @NonNull
    public final TextView disconnectedTextMessage;
    private long mDirtyFlags = -1;
    @Nullable
    private ConnectionLostViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnGoToHomeClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl1 mViewModelOnReconnectClickedAndroidViewViewOnClickListener;
    @NonNull
    private final FrameLayout mboundView0;
    @NonNull
    private final PercentRelativeLayout mboundView1;
    @NonNull
    private final PercentRelativeLayout mboundView6;
    @NonNull
    public final ProgressBar progressBarConnecting;

    static {
        sViewsWithIds.put(R.id.progressBarConnecting, 7);
    }

    public FragmentNoConnectionBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 5);
        Object[] bindings = mapBindings(bindingComponent, root, 8, sIncludes, sViewsWithIds);
        this.buttonReconnect = (Button) bindings[4];
        this.buttonReconnect.setTag((Object) null);
        this.buttonShowHome = (Button) bindings[5];
        this.buttonShowHome.setTag((Object) null);
        this.connectionLostTitle = (TextView) bindings[2];
        this.connectionLostTitle.setTag((Object) null);
        this.disconnectedTextMessage = (TextView) bindings[3];
        this.disconnectedTextMessage.setTag((Object) null);
        this.mboundView0 = (FrameLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView1 = (PercentRelativeLayout) bindings[1];
        this.mboundView1.setTag((Object) null);
        this.mboundView6 = (PercentRelativeLayout) bindings[6];
        this.mboundView6.setTag((Object) null);
        this.progressBarConnecting = (ProgressBar) bindings[7];
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 32;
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
        setViewModel((ConnectionLostViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable ConnectionLostViewModel ViewModel) {
        updateRegistration(4, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public ConnectionLostViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelConnecting((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelDisconnectedMessageTitle((ObservableField) object, fieldId);
            case 2:
                return onChangeViewModelDisconnectedMessage((ObservableField) object, fieldId);
            case 3:
                return onChangeViewModelReconnectIsVisible((ObservableBoolean) object, fieldId);
            case 4:
                return onChangeViewModel((ConnectionLostViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelConnecting(ObservableBoolean ViewModelConnecting, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelDisconnectedMessageTitle(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelDisconnectedMessage(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelReconnectIsVisible(ObservableBoolean ViewModelReconnectIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModel(ConnectionLostViewModel ViewModel, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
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
        View.OnClickListener viewModelOnGoToHomeClickedAndroidViewViewOnClickListener = null;
        boolean viewModelReconnectIsVisibleGet = false;
        OnClickListenerImpl1 onClickListenerImpl12 = null;
        ObservableBoolean viewModelConnecting = null;
        boolean viewModelConnectingGet = false;
        ObservableField<String> viewModelDisconnectedMessageTitle = null;
        int viewModelConnectingViewVISIBLEViewGONE = 0;
        String viewModelDisconnectedMessageTitleGet = null;
        int viewModelReconnectIsVisibleViewVISIBLEViewGONE = 0;
        ObservableField<String> viewModelDisconnectedMessage = null;
        String viewModelDisconnectedMessageGet = null;
        int viewModelConnectingViewGONEViewVISIBLE = 0;
        ObservableBoolean viewModelReconnectIsVisible = null;
        ConnectionLostViewModel viewModel = this.mViewModel;
        if ((63 & dirtyFlags) != 0) {
            if (!((48 & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnGoToHomeClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnGoToHomeClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnGoToHomeClickedAndroidViewViewOnClickListener;
                }
                viewModelOnGoToHomeClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(viewModel);
                if (this.mViewModelOnReconnectClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl1 = new OnClickListenerImpl1();
                    this.mViewModelOnReconnectClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                } else {
                    onClickListenerImpl1 = this.mViewModelOnReconnectClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl12 = onClickListenerImpl1.setValue(viewModel);
            }
            if ((49 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelConnecting = viewModel.connecting;
                }
                updateRegistration(0, (Observable) viewModelConnecting);
                if (viewModelConnecting != null) {
                    viewModelConnectingGet = viewModelConnecting.get();
                }
                if ((49 & dirtyFlags) != 0) {
                    if (viewModelConnectingGet) {
                        dirtyFlags = dirtyFlags | 128 | PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                    } else {
                        dirtyFlags = dirtyFlags | 64 | 1024;
                    }
                }
                viewModelConnectingViewVISIBLEViewGONE = viewModelConnectingGet ? 0 : 8;
                viewModelConnectingViewGONEViewVISIBLE = viewModelConnectingGet ? 8 : 0;
            }
            if ((50 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelDisconnectedMessageTitle = viewModel.disconnectedMessageTitle;
                }
                updateRegistration(1, (Observable) viewModelDisconnectedMessageTitle);
                if (viewModelDisconnectedMessageTitle != null) {
                    viewModelDisconnectedMessageTitleGet = viewModelDisconnectedMessageTitle.get();
                }
            }
            if ((52 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelDisconnectedMessage = viewModel.disconnectedMessage;
                }
                updateRegistration(2, (Observable) viewModelDisconnectedMessage);
                if (viewModelDisconnectedMessage != null) {
                    viewModelDisconnectedMessageGet = viewModelDisconnectedMessage.get();
                }
            }
            if ((56 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelReconnectIsVisible = viewModel.reconnectIsVisible;
                }
                updateRegistration(3, (Observable) viewModelReconnectIsVisible);
                if (viewModelReconnectIsVisible != null) {
                    viewModelReconnectIsVisibleGet = viewModelReconnectIsVisible.get();
                }
                if ((56 & dirtyFlags) != 0) {
                    if (viewModelReconnectIsVisibleGet) {
                        dirtyFlags |= 512;
                    } else {
                        dirtyFlags |= 256;
                    }
                }
                viewModelReconnectIsVisibleViewVISIBLEViewGONE = viewModelReconnectIsVisibleGet ? 0 : 8;
            }
        }
        if ((48 & dirtyFlags) != 0) {
            this.buttonReconnect.setOnClickListener(onClickListenerImpl12);
            this.buttonShowHome.setOnClickListener(viewModelOnGoToHomeClickedAndroidViewViewOnClickListener);
        }
        if ((56 & dirtyFlags) != 0) {
            this.buttonReconnect.setVisibility(viewModelReconnectIsVisibleViewVISIBLEViewGONE);
        }
        if ((50 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.connectionLostTitle, viewModelDisconnectedMessageTitleGet);
        }
        if ((52 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.disconnectedTextMessage, viewModelDisconnectedMessageGet);
        }
        if ((49 & dirtyFlags) != 0) {
            this.mboundView1.setVisibility(viewModelConnectingViewGONEViewVISIBLE);
            this.mboundView6.setVisibility(viewModelConnectingViewVISIBLEViewGONE);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private ConnectionLostViewModel value;

        public OnClickListenerImpl setValue(ConnectionLostViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onGoToHomeClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private ConnectionLostViewModel value;

        public OnClickListenerImpl1 setValue(ConnectionLostViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onReconnectClicked(arg0);
        }
    }

    @NonNull
    public static FragmentNoConnectionBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNoConnectionBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentNoConnectionBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_connection, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentNoConnectionBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNoConnectionBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_no_connection, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentNoConnectionBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNoConnectionBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_no_connection_0".equals(view.getTag())) {
            return new FragmentNoConnectionBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
