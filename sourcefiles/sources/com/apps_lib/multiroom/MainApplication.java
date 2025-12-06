package com.apps_lib.multiroom;

import android.app.Application;
import android.os.StrictMode;
import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.load.DecodeFormat;
import com.crashlytics.android.Crashlytics;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.CommonPreferences;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.TaskHelper;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.frontier_silicon.loggerlib.FsLogger;
import io.fabric.sdk.android.Fabric;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import uk.co.chrisjenx.calligraphy.CalligraphyConfig;

public abstract class MainApplication extends Application {
    private static final boolean ENABLE_LOGGING = true;
    private ActivityLifecycleHandler activityLifecycleHandler;
    private boolean mAppWasInBackground = false;

    public enum ECurrentApplication {
        URBEANEARS_APP,
        MARSHALL_APP
    }

    public abstract ECurrentApplication getCurrentApplication();

    public void onCreate() {
        super.onCreate();
        this.activityLifecycleHandler = new ActivityLifecycleHandler();
        registerActivityLifecycleCallbacks(this.activityLifecycleHandler);
        Fabric.with(this, new Crashlytics());
        enableLogging(true);
        TaskHelper.initRejectedExecutionHandler();
        initFonts();
        AccessPointUtil.init(getApplicationContext());
        bindWiFiToApplication();
        initGlide();
        initNetRemoteLib();
        initPrefs();
        EventBus.getDefault().register(this);
        PowerManager.getINSTANCE().init(this);
    }

    private void setStrictMode(boolean enabled) {
        if (enabled) {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build());
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build());
        }
    }

    private void initGlide() {
        Glide.setup(new GlideBuilder(this).setDecodeFormat(DecodeFormat.PREFER_ARGB_8888));
    }

    private void initFonts() {
        CalligraphyConfig.initDefault(new CalligraphyConfig.Builder().setDefaultFontPath("fonts/AGNextRegular.otf").setFontAttrId(R.attr.fontPath).build());
    }

    private void initPrefs() {
        CommonPreferences.getInstance().init(getApplicationContext());
        Preferences.getInstance().init(getApplicationContext());
        FsComponentsConfig.MAX_NAV_LIST_ITEMS = 20;
        FsComponentsConfig.MILLISECONDS_TO_WAIT_BEFORE_NAV_STATUS_CHECK = 250;
    }

    private void bindWiFiToApplication() {
        if (AccessPointUtil.isConnectedToWiFi()) {
            AccessPointUtil.bindWifiNetworkToProcess();
        }
    }

    private void initNetRemoteLib() {
        NetRemoteManager.getInstance().initNetRemote(getApplicationContext(), getResources().getStringArray(R.array.vendor_id_array), getResources().getStringArray(R.array.firmware_blacklist), getResources().getStringArray(R.array.bonjour_service_type_array), 2, true, true, false);
        MultiroomGroupManager.getInstance().init(NetRemoteManager.getInstance());
        ConnectionStateUtil.getInstance().init();
    }

    public void enableLogging(boolean enable) {
        if (enable) {
            FsLogger.initNewLogFile(getApplicationContext());
            NetRemote.setFileLogging(FsLogger.getFileLogger());
        }
    }

    @Subscribe
    public void onAppInBackground(AppInBackgroundEvent event) {
        setAppWasInBackground(true);
    }

    public boolean getAppWasInBackground() {
        return this.mAppWasInBackground;
    }

    public void setAppWasInBackground(boolean wasInBackground) {
        this.mAppWasInBackground = wasInBackground;
    }
}
