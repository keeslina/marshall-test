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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.myHome.ScanExistingSpeakersViewModel;

public class FragmentScanExistingSpeakersBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonRefresh;
    @NonNull
    public final Button buttonSetupNewSpeaker;
    private long mDirtyFlags = -1;
    @Nullable
    private ScanExistingSpeakersViewModel mScanExistingSpeakersVM;
    private OnClickListenerImpl mScanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl1 mScanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener;
    @NonNull
    private final RelativeLayout mboundView0;
    @NonNull
    private final LinearLayout mboundView1;
    @NonNull
    private final LinearLayout mboundView2;
    @NonNull
    public final ProgressBar progressSearchingConfiguredSpeakers;
    @NonNull
    public final TextView textNoConfiguredSpeakersFound;
    @NonNull
    public final TextView textSearchingConfiguredSpeakers;

    static {
        sViewsWithIds.put(R.id.progressSearchingConfiguredSpeakers, 5);
        sViewsWithIds.put(R.id.textSearchingConfiguredSpeakers, 6);
        sViewsWithIds.put(R.id.textNoConfiguredSpeakersFound, 7);
    }

    public FragmentScanExistingSpeakersBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 1);
        Object[] bindings = mapBindings(bindingComponent, root, 8, sIncludes, sViewsWithIds);
        this.buttonRefresh = (Button) bindings[4];
        this.buttonRefresh.setTag((Object) null);
        this.buttonSetupNewSpeaker = (Button) bindings[3];
        this.buttonSetupNewSpeaker.setTag((Object) null);
        this.mboundView0 = (RelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView1 = (LinearLayout) bindings[1];
        this.mboundView1.setTag((Object) null);
        this.mboundView2 = (LinearLayout) bindings[2];
        this.mboundView2.setTag((Object) null);
        this.progressSearchingConfiguredSpeakers = (ProgressBar) bindings[5];
        this.textNoConfiguredSpeakersFound = (TextView) bindings[7];
        this.textSearchingConfiguredSpeakers = (TextView) bindings[6];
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
        if (2 != variableId) {
            return false;
        }
        setScanExistingSpeakersVM((ScanExistingSpeakersViewModel) variable);
        return true;
    }

    public void setScanExistingSpeakersVM(@Nullable ScanExistingSpeakersViewModel ScanExistingSpeakersVM) {
        this.mScanExistingSpeakersVM = ScanExistingSpeakersVM;
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        notifyPropertyChanged(2);
        super.requestRebind();
    }

    @Nullable
    public ScanExistingSpeakersViewModel getScanExistingSpeakersVM() {
        return this.mScanExistingSpeakersVM;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeScanExistingSpeakersVMIsScanning((ObservableBoolean) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeScanExistingSpeakersVMIsScanning(ObservableBoolean ScanExistingSpeakersVMIsScanning, int fieldId) {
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
        ObservableBoolean scanExistingSpeakersVMIsScanning = null;
        int scanExistingSpeakersVMIsScanningViewVISIBLEViewGONE = 0;
        View.OnClickListener scanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener = null;
        View.OnClickListener scanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener = null;
        boolean scanExistingSpeakersVMIsScanningGet = false;
        int ScanExistingSpeakersVMIsScanningViewVISIBLEViewGONE1 = 0;
        ScanExistingSpeakersViewModel scanExistingSpeakersVM = this.mScanExistingSpeakersVM;
        if ((7 & dirtyFlags) != 0) {
            if (scanExistingSpeakersVM != null) {
                scanExistingSpeakersVMIsScanning = scanExistingSpeakersVM.isScanning;
            }
            updateRegistration(0, (Observable) scanExistingSpeakersVMIsScanning);
            if (scanExistingSpeakersVMIsScanning != null) {
                scanExistingSpeakersVMIsScanningGet = scanExistingSpeakersVMIsScanning.get();
            }
            if ((7 & dirtyFlags) != 0) {
                if (scanExistingSpeakersVMIsScanningGet) {
                    dirtyFlags |= 16;
                } else {
                    dirtyFlags |= 8;
                }
            }
            scanExistingSpeakersVMIsScanningViewVISIBLEViewGONE = scanExistingSpeakersVMIsScanningGet ? 0 : 8;
            boolean ScanExistingSpeakersVMIsScanning1 = !scanExistingSpeakersVMIsScanningGet;
            if ((7 & dirtyFlags) != 0) {
                if (ScanExistingSpeakersVMIsScanning1) {
                    dirtyFlags |= 64;
                } else {
                    dirtyFlags |= 32;
                }
            }
            ScanExistingSpeakersVMIsScanningViewVISIBLEViewGONE1 = ScanExistingSpeakersVMIsScanning1 ? 0 : 8;
            if (!((6 & dirtyFlags) == 0 || scanExistingSpeakersVM == null)) {
                if (this.mScanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mScanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mScanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener;
                }
                scanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(scanExistingSpeakersVM);
                if (this.mScanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl1 = new OnClickListenerImpl1();
                    this.mScanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                } else {
                    onClickListenerImpl1 = this.mScanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener;
                }
                scanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener = onClickListenerImpl1.setValue(scanExistingSpeakersVM);
            }
        }
        if ((7 & dirtyFlags) != 0) {
            this.buttonRefresh.setVisibility(ScanExistingSpeakersVMIsScanningViewVISIBLEViewGONE1);
            this.buttonSetupNewSpeaker.setVisibility(ScanExistingSpeakersVMIsScanningViewVISIBLEViewGONE1);
            this.mboundView1.setVisibility(scanExistingSpeakersVMIsScanningViewVISIBLEViewGONE);
            this.mboundView2.setVisibility(ScanExistingSpeakersVMIsScanningViewVISIBLEViewGONE1);
        }
        if ((6 & dirtyFlags) != 0) {
            this.buttonRefresh.setOnClickListener(scanExistingSpeakersVMOnRefreshClickedAndroidViewViewOnClickListener);
            this.buttonSetupNewSpeaker.setOnClickListener(scanExistingSpeakersVMOnSetupNewSpeakerClickedAndroidViewViewOnClickListener);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private ScanExistingSpeakersViewModel value;

        public OnClickListenerImpl setValue(ScanExistingSpeakersViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onRefreshClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private ScanExistingSpeakersViewModel value;

        public OnClickListenerImpl1 setValue(ScanExistingSpeakersViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onSetupNewSpeakerClicked(arg0);
        }
    }

    @NonNull
    public static FragmentScanExistingSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentScanExistingSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentScanExistingSpeakersBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_scan_existing_speakers, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentScanExistingSpeakersBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentScanExistingSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_scan_existing_speakers, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentScanExistingSpeakersBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentScanExistingSpeakersBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_scan_existing_speakers_0".equals(view.getTag())) {
            return new FragmentScanExistingSpeakersBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
