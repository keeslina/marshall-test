package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
import android.databinding.adapters.ViewBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.source.BluetoothSourceViewModel;

public class FragmentSourceBluetoothBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final ProgressBar activatingParingMode;
    @NonNull
    public final ProgressBar activatingProgress;
    @NonNull
    public final LinearLayout activePart;
    @NonNull
    public final TextView bluetoothNotificationMsgText;
    @NonNull
    public final Button buttonActivate;
    @NonNull
    public final Button buttonPairingMode;
    @NonNull
    public final TextView connectedToTextView;
    @NonNull
    public final LinearLayout enterParingModeLayout;
    private long mDirtyFlags = -1;
    @Nullable
    private BluetoothSourceViewModel mViewModel;
    private OnClickListenerImpl1 mViewModelOnActivateClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl mViewModelOnEnterPairingModeClickedAndroidViewViewOnClickListener;
    @NonNull
    private final LinearLayout mboundView3;
    @NonNull
    public final TextView nameOfConnectedBluetoothDeviceTextView;
    @NonNull
    public final TextView textPairingMode;

    static {
        sViewsWithIds.put(R.id.connectedToTextView, 8);
        sViewsWithIds.put(R.id.activatingParingMode, 9);
        sViewsWithIds.put(R.id.textPairingMode, 10);
    }

    public FragmentSourceBluetoothBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 9);
        Object[] bindings = mapBindings(bindingComponent, root, 11, sIncludes, sViewsWithIds);
        this.activatingParingMode = (ProgressBar) bindings[9];
        this.activatingProgress = (ProgressBar) bindings[7];
        this.activatingProgress.setTag((Object) null);
        this.activePart = (LinearLayout) bindings[0];
        this.activePart.setTag((Object) null);
        this.bluetoothNotificationMsgText = (TextView) bindings[5];
        this.bluetoothNotificationMsgText.setTag((Object) null);
        this.buttonActivate = (Button) bindings[1];
        this.buttonActivate.setTag((Object) null);
        this.buttonPairingMode = (Button) bindings[2];
        this.buttonPairingMode.setTag((Object) null);
        this.connectedToTextView = (TextView) bindings[8];
        this.enterParingModeLayout = (LinearLayout) bindings[6];
        this.enterParingModeLayout.setTag((Object) null);
        this.mboundView3 = (LinearLayout) bindings[3];
        this.mboundView3.setTag((Object) null);
        this.nameOfConnectedBluetoothDeviceTextView = (TextView) bindings[4];
        this.nameOfConnectedBluetoothDeviceTextView.setTag((Object) null);
        this.textPairingMode = (TextView) bindings[10];
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 512;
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
        setViewModel((BluetoothSourceViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable BluetoothSourceViewModel ViewModel) {
        updateRegistration(8, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 256;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public BluetoothSourceViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelConnectedDeviceText((ObservableField) object, fieldId);
            case 1:
                return onChangeViewModelPairingModeButtonEnabled((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelIsConnectedDeviceAvailable((ObservableBoolean) object, fieldId);
            case 3:
                return onChangeViewModelIsClickable((ObservableBoolean) object, fieldId);
            case 4:
                return onChangeViewModelModeActivatingOrCheckingIfActivated((ObservableBoolean) object, fieldId);
            case 5:
                return onChangeViewModelConnectionNotificationMsg((ObservableField) object, fieldId);
            case 6:
                return onChangeViewModelIsParingModeEnabled((ObservableBoolean) object, fieldId);
            case 7:
                return onChangeViewModelModeActivated((ObservableBoolean) object, fieldId);
            case 8:
                return onChangeViewModel((BluetoothSourceViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelConnectedDeviceText(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelPairingModeButtonEnabled(ObservableBoolean ViewModelPairingModeButtonEnabled, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelIsConnectedDeviceAvailable(ObservableBoolean ViewModelIsConnectedDeviceAvailable, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelIsClickable(ObservableBoolean ViewModelIsClickable, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelModeActivatingOrCheckingIfActivated(ObservableBoolean ViewModelModeActivatingOrCheckingIfActivated, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    private boolean onChangeViewModelConnectionNotificationMsg(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        return true;
    }

    private boolean onChangeViewModelIsParingModeEnabled(ObservableBoolean ViewModelIsParingModeEnabled, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 64;
        }
        return true;
    }

    private boolean onChangeViewModelModeActivated(ObservableBoolean ViewModelModeActivated, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 128;
        }
        return true;
    }

    private boolean onChangeViewModel(BluetoothSourceViewModel ViewModel, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 256;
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
        OnClickListenerImpl onClickListenerImpl2 = null;
        int viewModelModeActivatingOrCheckingIfActivatedViewVISIBLEViewINVISIBLE = 0;
        String viewModelConnectedDeviceTextGet = null;
        boolean viewModelModeActivated = false;
        String viewModelModeActivatedButtonActivateAndroidStringBtnActivatedButtonActivateAndroidStringBtnActivate = null;
        String viewModelConnectionNotificationMsgGet = null;
        boolean viewModelIsParingModeEnabledGet = false;
        ObservableField<String> viewModelConnectedDeviceText = null;
        int viewModelModeActivatedViewModelIsConnectedDeviceAvailableBooleanFalseViewVISIBLEViewINVISIBLE = 0;
        int viewModelIsConnectedDeviceAvailableViewVISIBLEViewINVISIBLE = 0;
        ObservableBoolean viewModelPairingModeButtonEnabled = null;
        boolean viewModelIsConnectedDeviceAvailableGet = false;
        ObservableBoolean viewModelIsConnectedDeviceAvailable = null;
        boolean viewModelModeActivatingOrCheckingIfActivated = false;
        int viewModelPairingModeButtonEnabledViewVISIBLEViewGONE = 0;
        boolean viewModelModeActivatedGet = false;
        boolean viewModelPairingModeButtonEnabledGet = false;
        ObservableBoolean viewModelIsClickable = null;
        boolean ViewModelIsConnectedDeviceAvailable1 = false;
        OnClickListenerImpl1 onClickListenerImpl12 = null;
        boolean viewModelModeActivatedViewModelModeActivatingOrCheckingIfActivatedBooleanFalse = false;
        boolean viewModelIsClickableGet = false;
        ObservableBoolean ViewModelModeActivatingOrCheckingIfActivated1 = null;
        int viewModelIsParingModeEnabledViewVISIBLEViewGONE = 0;
        ObservableField<String> viewModelConnectionNotificationMsg = null;
        ObservableBoolean viewModelIsParingModeEnabled = null;
        boolean viewModelModeActivatingOrCheckingIfActivatedGet = false;
        ObservableBoolean ViewModelModeActivated1 = null;
        BluetoothSourceViewModel viewModel = this.mViewModel;
        if ((1023 & dirtyFlags) != 0) {
            if ((776 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    if (this.mViewModelOnEnterPairingModeClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl = new OnClickListenerImpl();
                        this.mViewModelOnEnterPairingModeClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                    } else {
                        onClickListenerImpl = this.mViewModelOnEnterPairingModeClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl2 = onClickListenerImpl.setValue(viewModel);
                    viewModelIsClickable = viewModel.isClickable;
                    if (this.mViewModelOnActivateClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl1 = new OnClickListenerImpl1();
                        this.mViewModelOnActivateClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                    } else {
                        onClickListenerImpl1 = this.mViewModelOnActivateClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl12 = onClickListenerImpl1.setValue(viewModel);
                }
                updateRegistration(3, (Observable) viewModelIsClickable);
                if (viewModelIsClickable != null) {
                    viewModelIsClickableGet = viewModelIsClickable.get();
                }
            }
            if ((769 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelConnectedDeviceText = viewModel.connectedDeviceText;
                }
                updateRegistration(0, (Observable) viewModelConnectedDeviceText);
                if (viewModelConnectedDeviceText != null) {
                    viewModelConnectedDeviceTextGet = viewModelConnectedDeviceText.get();
                }
            }
            if ((770 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPairingModeButtonEnabled = viewModel.pairingModeButtonEnabled;
                }
                updateRegistration(1, (Observable) viewModelPairingModeButtonEnabled);
                if (viewModelPairingModeButtonEnabled != null) {
                    viewModelPairingModeButtonEnabledGet = viewModelPairingModeButtonEnabled.get();
                }
                if ((770 & dirtyFlags) != 0) {
                    if (viewModelPairingModeButtonEnabledGet) {
                        dirtyFlags |= 2097152;
                    } else {
                        dirtyFlags |= 1048576;
                    }
                }
                viewModelPairingModeButtonEnabledViewVISIBLEViewGONE = viewModelPairingModeButtonEnabledGet ? 0 : 8;
            }
            if ((772 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsConnectedDeviceAvailable = viewModel.isConnectedDeviceAvailable;
                }
                updateRegistration(2, (Observable) viewModelIsConnectedDeviceAvailable);
                if (viewModelIsConnectedDeviceAvailable != null) {
                    viewModelIsConnectedDeviceAvailableGet = viewModelIsConnectedDeviceAvailable.get();
                }
                if ((772 & dirtyFlags) != 0) {
                    if (viewModelIsConnectedDeviceAvailableGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                    }
                }
                viewModelIsConnectedDeviceAvailableViewVISIBLEViewINVISIBLE = viewModelIsConnectedDeviceAvailableGet ? 0 : 4;
            }
            if ((784 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    ViewModelModeActivatingOrCheckingIfActivated1 = viewModel.modeActivatingOrCheckingIfActivated;
                }
                updateRegistration(4, (Observable) ViewModelModeActivatingOrCheckingIfActivated1);
                if (ViewModelModeActivatingOrCheckingIfActivated1 != null) {
                    viewModelModeActivatingOrCheckingIfActivatedGet = ViewModelModeActivatingOrCheckingIfActivated1.get();
                }
                if ((784 & dirtyFlags) != 0) {
                    if (viewModelModeActivatingOrCheckingIfActivatedGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                    } else {
                        dirtyFlags |= 1024;
                    }
                }
                viewModelModeActivatingOrCheckingIfActivatedViewVISIBLEViewINVISIBLE = viewModelModeActivatingOrCheckingIfActivatedGet ? 0 : 4;
            }
            if ((800 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelConnectionNotificationMsg = viewModel.connectionNotificationMsg;
                }
                updateRegistration(5, (Observable) viewModelConnectionNotificationMsg);
                if (viewModelConnectionNotificationMsg != null) {
                    viewModelConnectionNotificationMsgGet = viewModelConnectionNotificationMsg.get();
                }
            }
            if ((832 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsParingModeEnabled = viewModel.isParingModeEnabled;
                }
                updateRegistration(6, (Observable) viewModelIsParingModeEnabled);
                if (viewModelIsParingModeEnabled != null) {
                    viewModelIsParingModeEnabledGet = viewModelIsParingModeEnabled.get();
                }
                if ((832 & dirtyFlags) != 0) {
                    if (viewModelIsParingModeEnabledGet) {
                        dirtyFlags |= 33554432;
                    } else {
                        dirtyFlags |= 16777216;
                    }
                }
                viewModelIsParingModeEnabledViewVISIBLEViewGONE = viewModelIsParingModeEnabledGet ? 0 : 8;
            }
            if ((916 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    ViewModelModeActivated1 = viewModel.modeActivated;
                }
                updateRegistration(7, (Observable) ViewModelModeActivated1);
                if (ViewModelModeActivated1 != null) {
                    viewModelModeActivatedGet = ViewModelModeActivated1.get();
                }
                if ((896 & dirtyFlags) != 0) {
                    if (viewModelModeActivatedGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
                    }
                }
                if ((900 & dirtyFlags) != 0) {
                    if (viewModelModeActivatedGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
                    }
                }
                if ((912 & dirtyFlags) != 0) {
                    viewModelModeActivated = !viewModelModeActivatedGet;
                    if ((912 & dirtyFlags) != 0) {
                        if (viewModelModeActivated) {
                            dirtyFlags |= 8388608;
                        } else {
                            dirtyFlags |= 4194304;
                        }
                    }
                }
                if ((896 & dirtyFlags) != 0) {
                    viewModelModeActivatedButtonActivateAndroidStringBtnActivatedButtonActivateAndroidStringBtnActivate = viewModelModeActivatedGet ? this.buttonActivate.getResources().getString(R.string.btn_activated) : this.buttonActivate.getResources().getString(R.string.btn_activate);
                }
            }
        }
        if ((PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelIsConnectedDeviceAvailable = viewModel.isConnectedDeviceAvailable;
            }
            updateRegistration(2, (Observable) viewModelIsConnectedDeviceAvailable);
            if (viewModelIsConnectedDeviceAvailable != null) {
                viewModelIsConnectedDeviceAvailableGet = viewModelIsConnectedDeviceAvailable.get();
            }
            if ((772 & dirtyFlags) != 0) {
                if (viewModelIsConnectedDeviceAvailableGet) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
                } else {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                }
            }
            ViewModelIsConnectedDeviceAvailable1 = !viewModelIsConnectedDeviceAvailableGet;
        }
        if ((8388608 & dirtyFlags) != 0) {
            if (viewModel != null) {
                ViewModelModeActivatingOrCheckingIfActivated1 = viewModel.modeActivatingOrCheckingIfActivated;
            }
            updateRegistration(4, (Observable) ViewModelModeActivatingOrCheckingIfActivated1);
            if (ViewModelModeActivatingOrCheckingIfActivated1 != null) {
                viewModelModeActivatingOrCheckingIfActivatedGet = ViewModelModeActivatingOrCheckingIfActivated1.get();
            }
            if ((784 & dirtyFlags) != 0) {
                if (viewModelModeActivatingOrCheckingIfActivatedGet) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                } else {
                    dirtyFlags |= 1024;
                }
            }
            viewModelModeActivatingOrCheckingIfActivated = !viewModelModeActivatingOrCheckingIfActivatedGet;
        }
        if ((900 & dirtyFlags) != 0) {
            boolean viewModelModeActivatedViewModelIsConnectedDeviceAvailableBooleanFalse = viewModelModeActivatedGet ? ViewModelIsConnectedDeviceAvailable1 : false;
            if ((900 & dirtyFlags) != 0) {
                if (viewModelModeActivatedViewModelIsConnectedDeviceAvailableBooleanFalse) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
                } else {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE;
                }
            }
            viewModelModeActivatedViewModelIsConnectedDeviceAvailableBooleanFalseViewVISIBLEViewINVISIBLE = viewModelModeActivatedViewModelIsConnectedDeviceAvailableBooleanFalse ? 0 : 4;
        }
        if ((912 & dirtyFlags) != 0) {
            viewModelModeActivatedViewModelModeActivatingOrCheckingIfActivatedBooleanFalse = viewModelModeActivated ? viewModelModeActivatingOrCheckingIfActivated : false;
        }
        if ((784 & dirtyFlags) != 0) {
            this.activatingProgress.setVisibility(viewModelModeActivatingOrCheckingIfActivatedViewVISIBLEViewINVISIBLE);
        }
        if ((800 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.bluetoothNotificationMsgText, viewModelConnectionNotificationMsgGet);
        }
        if ((900 & dirtyFlags) != 0) {
            this.bluetoothNotificationMsgText.setVisibility(viewModelModeActivatedViewModelIsConnectedDeviceAvailableBooleanFalseViewVISIBLEViewINVISIBLE);
        }
        if ((912 & dirtyFlags) != 0) {
            this.buttonActivate.setEnabled(viewModelModeActivatedViewModelModeActivatingOrCheckingIfActivatedBooleanFalse);
        }
        if ((896 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.buttonActivate, viewModelModeActivatedButtonActivateAndroidStringBtnActivatedButtonActivateAndroidStringBtnActivate);
        }
        if ((776 & dirtyFlags) != 0) {
            ViewBindingAdapter.setOnClick(this.buttonActivate, onClickListenerImpl12, viewModelIsClickableGet);
            ViewBindingAdapter.setOnClick(this.buttonPairingMode, onClickListenerImpl2, viewModelIsClickableGet);
        }
        if ((770 & dirtyFlags) != 0) {
            this.buttonPairingMode.setVisibility(viewModelPairingModeButtonEnabledViewVISIBLEViewGONE);
        }
        if ((832 & dirtyFlags) != 0) {
            this.enterParingModeLayout.setVisibility(viewModelIsParingModeEnabledViewVISIBLEViewGONE);
        }
        if ((772 & dirtyFlags) != 0) {
            this.mboundView3.setVisibility(viewModelIsConnectedDeviceAvailableViewVISIBLEViewINVISIBLE);
        }
        if ((769 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.nameOfConnectedBluetoothDeviceTextView, viewModelConnectedDeviceTextGet);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private BluetoothSourceViewModel value;

        public OnClickListenerImpl setValue(BluetoothSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onEnterPairingModeClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private BluetoothSourceViewModel value;

        public OnClickListenerImpl1 setValue(BluetoothSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onActivateClicked(arg0);
        }
    }

    @NonNull
    public static FragmentSourceBluetoothBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceBluetoothBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentSourceBluetoothBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_bluetooth, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentSourceBluetoothBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceBluetoothBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_source_bluetooth, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentSourceBluetoothBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceBluetoothBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_source_bluetooth_0".equals(view.getTag())) {
            return new FragmentSourceBluetoothBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
