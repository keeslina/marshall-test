package com.apps_lib.multiroom;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import com.frontier_silicon.loggerlib.FsLogger;
import org.greenrobot.eventbus.EventBus;

public class ActivityLifecycleHandler implements Application.ActivityLifecycleCallbacks {
    private int paused;
    private int resumed;
    private int started;
    private int stopped;

    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    public void onActivityDestroyed(Activity activity) {
    }

    public void onActivityResumed(Activity activity) {
        this.resumed++;
    }

    public void onActivityPaused(Activity activity) {
        this.paused++;
    }

    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    public void onActivityStarted(Activity activity) {
        this.started++;
    }

    public void onActivityStopped(Activity activity) {
        this.stopped++;
        new Handler().postDelayed(new Runnable() {
            public void run() {
                ActivityLifecycleHandler.this.checkAndSignalIfAppIsNotVisible();
            }
        }, 1000);
        FsLogger.log("application is visible: " + (this.started > this.stopped));
    }

    /* access modifiers changed from: private */
    public void checkAndSignalIfAppIsNotVisible() {
        if (!isApplicationVisible()) {
            EventBus.getDefault().post(new AppInBackgroundEvent());
        }
    }

    public boolean isApplicationVisible() {
        return this.started > this.stopped;
    }

    public boolean isApplicationInForeground() {
        return this.resumed > this.paused;
    }
}
