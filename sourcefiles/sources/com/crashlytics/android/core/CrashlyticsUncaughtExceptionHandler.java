package com.crashlytics.android.core;

import io.fabric.sdk.android.Fabric;
import java.lang.Thread;
import java.util.concurrent.atomic.AtomicBoolean;

class CrashlyticsUncaughtExceptionHandler implements Thread.UncaughtExceptionHandler {
    private final CrashListener crashListener;
    private final Thread.UncaughtExceptionHandler defaultHandler;
    private final AtomicBoolean isHandlingException = new AtomicBoolean(false);

    interface CrashListener {
        void onUncaughtException(Thread thread, Throwable th);
    }

    public CrashlyticsUncaughtExceptionHandler(CrashListener crashListener2, Thread.UncaughtExceptionHandler defaultHandler2) {
        this.crashListener = crashListener2;
        this.defaultHandler = defaultHandler2;
    }

    public void uncaughtException(Thread thread, Throwable ex) {
        String str;
        this.isHandlingException.set(true);
        try {
            this.crashListener.onUncaughtException(thread, ex);
        } catch (Exception e) {
            Fabric.getLogger().e(CrashlyticsCore.TAG, "An error occurred in the uncaught exception handler", e);
        } finally {
            str = "Crashlytics completed exception processing. Invoking default exception handler.";
            Fabric.getLogger().d(CrashlyticsCore.TAG, str);
            this.defaultHandler.uncaughtException(thread, ex);
            this.isHandlingException.set(false);
        }
    }

    /* access modifiers changed from: package-private */
    public boolean isHandlingException() {
        return this.isHandlingException.get();
    }
}
