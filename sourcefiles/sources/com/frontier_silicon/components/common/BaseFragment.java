package com.frontier_silicon.components.common;

import android.support.v4.app.Fragment;

public abstract class BaseFragment extends Fragment {
    protected boolean forceResumeOnActivated = true;
    protected boolean mIsFragmentActive = false;
    protected boolean mIsRestoreInstance = false;

    public boolean onFragmentActivatedBase() {
        if (getView() == null) {
            this.mIsRestoreInstance = true;
            return false;
        } else if (this.mIsFragmentActive) {
            return false;
        } else {
            this.mIsFragmentActive = true;
            if (this.forceResumeOnActivated) {
                onResume();
            }
            return true;
        }
    }

    public boolean onFragmentDeactivatedBase() {
        this.mIsFragmentActive = false;
        if (getView() != null) {
            return true;
        }
        return false;
    }
}
