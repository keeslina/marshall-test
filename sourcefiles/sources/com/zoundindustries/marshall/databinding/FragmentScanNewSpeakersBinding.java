package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class FragmentScanNewSpeakersBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final LinearLayout layoutSpeakersFoundText;
    @NonNull
    public final ListView listNewSpeakers;
    private long mDirtyFlags = -1;
    @NonNull
    private final RelativeLayout mboundView0;
    @NonNull
    public final ProgressBar progressSearchingNewSpeakers;
    @NonNull
    public final LinearLayout searchingForSpeakersLayout;
    @NonNull
    public final Button skipButton;
    @NonNull
    public final TextView textFoundNumberOfSpeakers;
    @NonNull
    public final TextView textSearchingNewSpeakers;

    static {
        sViewsWithIds.put(R.id.layoutSpeakersFoundText, 1);
        sViewsWithIds.put(R.id.textFoundNumberOfSpeakers, 2);
        sViewsWithIds.put(R.id.listNewSpeakers, 3);
        sViewsWithIds.put(R.id.searchingForSpeakersLayout, 4);
        sViewsWithIds.put(R.id.progressSearchingNewSpeakers, 5);
        sViewsWithIds.put(R.id.textSearchingNewSpeakers, 6);
        sViewsWithIds.put(R.id.skipButton, 7);
    }

    public FragmentScanNewSpeakersBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 8, sIncludes, sViewsWithIds);
        this.layoutSpeakersFoundText = (LinearLayout) bindings[1];
        this.listNewSpeakers = (ListView) bindings[3];
        this.mboundView0 = (RelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.progressSearchingNewSpeakers = (ProgressBar) bindings[5];
        this.searchingForSpeakersLayout = (LinearLayout) bindings[4];
        this.skipButton = (Button) bindings[7];
        this.textFoundNumberOfSpeakers = (TextView) bindings[2];
        this.textSearchingNewSpeakers = (TextView) bindings[6];
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 1;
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
        return true;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        return false;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        synchronized (this) {
            long dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
    }

    @NonNull
    public static FragmentScanNewSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentScanNewSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentScanNewSpeakersBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_scan_new_speakers, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentScanNewSpeakersBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentScanNewSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_scan_new_speakers, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentScanNewSpeakersBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentScanNewSpeakersBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_scan_new_speakers_0".equals(view.getTag())) {
            return new FragmentScanNewSpeakersBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
