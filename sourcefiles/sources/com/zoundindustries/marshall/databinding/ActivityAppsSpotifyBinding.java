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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ActivityAppsSpotifyBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonCancel;
    @NonNull
    public final Button buttonGetSpotify;
    @NonNull
    public final Button buttonOpenSpotify;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final ImageView spotifyImageView;
    @NonNull
    public final TextView stepsToPlayFromSpotifyTextView;
    @NonNull
    public final TextView textViewSpotifyPresentation;

    static {
        sViewsWithIds.put(R.id.spotifyImageView, 1);
        sViewsWithIds.put(R.id.textViewSpotifyPresentation, 2);
        sViewsWithIds.put(R.id.stepsToPlayFromSpotifyTextView, 3);
        sViewsWithIds.put(R.id.buttonGetSpotify, 4);
        sViewsWithIds.put(R.id.buttonOpenSpotify, 5);
        sViewsWithIds.put(R.id.buttonCancel, 6);
    }

    public ActivityAppsSpotifyBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 7, sIncludes, sViewsWithIds);
        this.buttonCancel = (Button) bindings[6];
        this.buttonGetSpotify = (Button) bindings[4];
        this.buttonOpenSpotify = (Button) bindings[5];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.spotifyImageView = (ImageView) bindings[1];
        this.stepsToPlayFromSpotifyTextView = (TextView) bindings[3];
        this.textViewSpotifyPresentation = (TextView) bindings[2];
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
    public static ActivityAppsSpotifyBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityAppsSpotifyBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityAppsSpotifyBinding) DataBindingUtil.inflate(inflater, R.layout.activity_apps_spotify, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityAppsSpotifyBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityAppsSpotifyBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_apps_spotify, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityAppsSpotifyBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityAppsSpotifyBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_apps_spotify_0".equals(view.getTag())) {
            return new ActivityAppsSpotifyBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
