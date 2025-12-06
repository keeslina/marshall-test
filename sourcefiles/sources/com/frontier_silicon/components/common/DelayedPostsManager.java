package com.frontier_silicon.components.common;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DelayedPostsManager {
    private static long CURRENT_UNASSIGNED_ID = 0;
    private static DelayedPostsManager mInstance;
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private final List<Long> mRegisteredTimerIDs = new ArrayList();
    /* access modifiers changed from: private */
    @SuppressLint({"UseSparseArrays"})
    public final Map<Long, DelayedPostRunnable> mTimerCallbacks = new HashMap();

    public interface IPostCallback {
        void onPost(long j);
    }

    private DelayedPostsManager() {
    }

    public static DelayedPostsManager getInstance() {
        if (mInstance == null) {
            mInstance = new DelayedPostsManager();
        }
        return mInstance;
    }

    public final synchronized long registerNewCallbackID() {
        long callbackID;
        callbackID = CURRENT_UNASSIGNED_ID;
        CURRENT_UNASSIGNED_ID = 1 + callbackID;
        this.mRegisteredTimerIDs.add(Long.valueOf(callbackID));
        return callbackID;
    }

    public final synchronized void postDelayed(IPostCallback listener, long callbackID, long delayMillis) {
        if (listener != null) {
            if (this.mRegisteredTimerIDs.contains(Long.valueOf(callbackID))) {
                cancelCallback(callbackID);
                DelayedPostRunnable delayedPostRunnable = new DelayedPostRunnable(listener, callbackID);
                this.mTimerCallbacks.put(Long.valueOf(callbackID), delayedPostRunnable);
                this.mHandler.postDelayed(delayedPostRunnable, delayMillis);
            }
        }
    }

    public final synchronized void postDelayed(Runnable runnable, long callbackID, long delayMillis) {
        if (runnable != null) {
            if (this.mRegisteredTimerIDs.contains(Long.valueOf(callbackID))) {
                cancelCallback(callbackID);
                DelayedPostRunnable delayedPostRunnable = new DelayedPostRunnable(runnable, callbackID);
                this.mTimerCallbacks.put(Long.valueOf(callbackID), delayedPostRunnable);
                this.mHandler.postDelayed(delayedPostRunnable, delayMillis);
            }
        }
    }

    public final synchronized void postDelayed(Runnable runnable, long delayMillis) {
        postDelayed(runnable, registerNewCallbackID(), delayMillis);
    }

    public final synchronized void removeCallbackId(long callbackID) {
        int index = this.mRegisteredTimerIDs.indexOf(Long.valueOf(callbackID));
        if (index >= 0) {
            cancelCallback(callbackID);
            this.mRegisteredTimerIDs.remove(index);
        }
    }

    public synchronized void cancelCallback(long callbackID) {
        if (this.mTimerCallbacks.containsKey(Long.valueOf(callbackID))) {
            this.mHandler.removeCallbacks(this.mTimerCallbacks.remove(Long.valueOf(callbackID)));
        }
    }

    private class DelayedPostRunnable implements Runnable {
        private long mCallbackID;
        private IPostCallback mListener;
        private Runnable mRunnable;

        DelayedPostRunnable(IPostCallback listener, long callbackID) {
            this.mListener = listener;
            this.mCallbackID = callbackID;
        }

        DelayedPostRunnable(Runnable runnable, long callbackID) {
            this.mRunnable = runnable;
            this.mCallbackID = callbackID;
        }

        public void run() {
            DelayedPostsManager.this.mTimerCallbacks.remove(Long.valueOf(this.mCallbackID));
            if (this.mListener != null) {
                this.mListener.onPost(this.mCallbackID);
            }
            if (this.mRunnable != null) {
                this.mRunnable.run();
            }
            this.mListener = null;
            this.mRunnable = null;
        }
    }
}
