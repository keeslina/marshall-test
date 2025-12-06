package com.frontier_silicon.NetRemoteLib;

import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.frontier_silicon.NetRemoteLib.Discovery.IDiscoveryService;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioListKeeper;
import com.frontier_silicon.NetRemoteLib.Discovery.RadioListKeeper;
import com.frontier_silicon.NetRemoteLib.Discovery.ScannedDevicesHandler;
import com.frontier_silicon.NetRemoteLib.Discovery.UnifiedDiscoveryService;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttp;
import com.frontier_silicon.loggerlib.FileLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import io.fabric.sdk.android.services.common.CommonUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Response;

public class NetRemote {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static final int DEFAULT_NETWORK_TIMEOUT_MS = 10000;
    static final boolean FORCE_USE_OF_STATIC_RADIO = false;
    static final String LIB_NAME = "NetRemote";
    private static int LogTraceFlag = 9;
    private static final int MAX_REQUESTS_PER_HOST = 2;
    private static final int NOTIFICATION_REQUEST_TIMEOUT_MS = 40000;
    public static final int SCANNER_BONJOUR = 2;
    public static final int SCANNER_SSDP = 1;
    static final String[] StaticallyDefinedRadios = new String[0];
    public static final int TRACE_ALL_ERRORS_BIT = 4096;
    public static final int TRACE_DEFAULT = 9;
    public static final int TRACE_DISCOVERY_BIT = 64;
    public static final int TRACE_DISCOVERY_DEBUG_BIT = 128;
    public static final int TRACE_EVENTHELPER_BIT = 256;
    public static final int TRACE_NETWORK_PACKETS_BIT = 1;
    public static final int TRACE_NODE_REQUESTS_BIT = 2;
    public static final int TRACE_NOTIFICATIONS_BIT = 8;
    public static final int TRACE_RADIOVIS_BIT = 16;
    public static final int TRACE_STOMP_BIT = 32;
    private static final long WAIT_BEFORE_NETREMOTE_REINIT_MS = 1000;
    private static FileLogger mFileLogger = null;
    private static MainThreadExecutor mMainThreadExecutor = null;
    private static OkHttpClient mOkHttpClient = null;
    private static OkHttpClient mOkHttpClientForNotifications = null;
    private final Map<String, Radio> mAllStaticRadios = new HashMap();
    private Radio mCurrentRadio = null;
    private IDiscoveryService mDiscoveryService;
    private RadioListKeeper mRadioListKeeper;
    private ScannedDevicesHandler mScannedDevicesHandler;
    private boolean mShowAlsoMissingSpeakers = false;
    private NetworkStateReceiver mWiFiConnectedReceiver = null;
    /* access modifiers changed from: private */
    public List<IWifiConnection> mWifiConnection = new ArrayList();

    static {
        boolean z;
        if (!NetRemote.class.desiredAssertionStatus()) {
            z = true;
        } else {
            z = false;
        }
        $assertionsDisabled = z;
    }

    public NetRemote(Context parent) {
        Init(parent, 3);
    }

    public NetRemote(Context parent, int scannersFlag) {
        Init(parent, scannersFlag);
    }

    private void Init(Context context, int scannersFlag) {
        AccessPointUtil.init(context);
        initStaticRadios();
        initMainThreadExecutor();
        initOkHttpClient();
        initDiscoveryServices(context, scannersFlag);
        registerWifiConnectionListener(context);
    }

    private void initOkHttpClient() {
        mOkHttpClient = new OkHttpClient.Builder().connectTimeout(10000, TimeUnit.MILLISECONDS).readTimeout(10000, TimeUnit.MILLISECONDS).writeTimeout(10000, TimeUnit.MILLISECONDS).retryOnConnectionFailure(false).addInterceptor(new Interceptor() {
            public Response intercept(Interceptor.Chain chain) throws IOException {
                return chain.proceed(chain.request().newBuilder().header("Connection", "close").build());
            }
        }).build();
        mOkHttpClient.dispatcher().setMaxRequestsPerHost(2);
        mOkHttpClientForNotifications = mOkHttpClient.newBuilder().connectTimeout(40000, TimeUnit.MILLISECONDS).readTimeout(40000, TimeUnit.MILLISECONDS).writeTimeout(40000, TimeUnit.MILLISECONDS).build();
    }

    private void initDiscoveryServices(Context parent, int scannersFlag) {
        this.mRadioListKeeper = new RadioListKeeper(parent);
        this.mScannedDevicesHandler = new ScannedDevicesHandler(this.mRadioListKeeper);
        this.mDiscoveryService = new UnifiedDiscoveryService(parent, this.mRadioListKeeper, this.mScannedDevicesHandler, scannersFlag);
        this.mRadioListKeeper.setDiscoveryService(this.mDiscoveryService);
        this.mRadioListKeeper.setScannedDevicesHandler(this.mScannedDevicesHandler);
    }

    public void setVendorIDsList(String[] vendorIDList) {
        this.mDiscoveryService.setVendorIDsList(vendorIDList);
        this.mScannedDevicesHandler.setVendorIDsList(vendorIDList);
    }

    public void setFirmwareBlacklist(String[] firmwareBlacklist) {
        this.mScannedDevicesHandler.setFirmwareBlacklist(firmwareBlacklist);
    }

    public void setBonjourServiceTypeList(String[] bonjourServiceTypeList) {
        this.mDiscoveryService.setBonjourServiceTypeList(bonjourServiceTypeList);
    }

    public static OkHttpClient getOkHttpClient() {
        return mOkHttpClient;
    }

    public static OkHttpClient getOkHttpClientForNotifications() {
        return mOkHttpClientForNotifications;
    }

    private void initMainThreadExecutor() {
        mMainThreadExecutor = new MainThreadExecutor(new Handler(Looper.getMainLooper()));
    }

    public static MainThreadExecutor getMainThreadExecutor() {
        return mMainThreadExecutor;
    }

    private void initStaticRadios() {
        if (isRunningOnEmulator()) {
            synchronized (this.mAllStaticRadios) {
                Long count = 1L;
                for (String address : StaticallyDefinedRadios) {
                    try {
                        Radio radio = new RadioHttp("Static" + count.toString(), "Static radio " + address, "http://" + address + "/fsapi");
                        count = Long.valueOf(count.longValue() + 1);
                        this.mAllStaticRadios.put(radio.getSN(), radio);
                    } catch (Exception e) {
                        log(LogLevel.Error, "Error trying to create static radio at " + address);
                    }
                }
            }
        }
    }

    public Radio createStaticRadioHTTP(String address, String friendlyName, String udn) {
        return createStaticRadioHTTP(address, friendlyName, udn, false);
    }

    public Radio createStaticRadioHTTP(String address, String friendlyName, String udn, boolean hiddenRadio) {
        Radio result = null;
        synchronized (this.mAllStaticRadios) {
            try {
                Radio radio = new RadioHttp("Static radio " + friendlyName, friendlyName, udn, "http://" + address + "/fsapi");
                radio.setIsCheckingAvailability(false);
                radio.setIsAvailable(true);
                if (!hiddenRadio) {
                    this.mAllStaticRadios.put(radio.getSN(), radio);
                }
                result = radio;
            } catch (Exception e) {
                log(LogLevel.Error, "Error trying to create static radio at " + address);
            }
        }
        return result;
    }

    public void networkReInit() {
        if (this.mDiscoveryService != null) {
            this.mDiscoveryService.reInit();
        }
    }

    public static void log(String message) {
        log((Boolean) true, LogLevel.Info, message);
    }

    public static void log(LogLevel level, String message) {
        log((Boolean) true, level, message);
    }

    public static void log(Boolean condition, LogLevel level, String message) {
        if (condition.booleanValue() || (isLogTraceFlagSet(4096) && level == LogLevel.Error)) {
            switch (level) {
                case Warning:
                    Log.w(LIB_NAME, message);
                    break;
                case Error:
                    Log.e(LIB_NAME, message);
                    break;
                default:
                    Log.i(LIB_NAME, message);
                    break;
            }
            if (mFileLogger != null) {
                mFileLogger.logToFile(LIB_NAME, message, level);
            }
        }
    }

    public static void log(int traceFlag, String message) {
        log(traceFlag, LogLevel.Info, message);
    }

    public static void log(int traceFlag, LogLevel level, String message) {
        log(Boolean.valueOf(isLogTraceFlagSet(traceFlag)), level, message);
    }

    public static void setLogTraceFlag(int logTraceFlag) {
        LogTraceFlag = logTraceFlag;
    }

    public static boolean isLogTraceFlagSet(int traceFlag) {
        return (LogTraceFlag & traceFlag) > 0;
    }

    public static void setFileLogging(FileLogger fileLogger) {
        mFileLogger = fileLogger;
    }

    public void closeAllRadios() {
        synchronized (this.mAllStaticRadios) {
            for (Radio radio : getAllStaticRadios()) {
                radio.close();
            }
            this.mAllStaticRadios.clear();
        }
    }

    public void close() {
        closeAllRadios();
        this.mDiscoveryService.close();
    }

    public void pause() {
        log("Pausing all radios");
        synchronized (this.mAllStaticRadios) {
            for (Radio radio : getAllStaticRadios()) {
                radio.pause();
            }
        }
        for (Radio radio2 : this.mRadioListKeeper.getRadios()) {
            radio2.pause();
        }
    }

    public void resume() {
        log("Resuming all radios");
        synchronized (this.mAllStaticRadios) {
            for (Radio radio : getAllStaticRadios()) {
                radio.resume();
            }
        }
        for (Radio radio2 : this.mRadioListKeeper.getRadios()) {
            radio2.resume();
        }
    }

    public void setShowAlsoMissingSpeakers(boolean showAlsoMissingSpeakers) {
        this.mShowAlsoMissingSpeakers = showAlsoMissingSpeakers;
        this.mRadioListKeeper.setShowAlsoMissingSpeakers(showAlsoMissingSpeakers);
    }

    public void setPingDeviceOnByeByeNotification(boolean pingOnByeBye) {
        this.mScannedDevicesHandler.setPingDeviceOnByeByeNotification(pingOnByeBye);
    }

    public List<Radio> getRadios() {
        if (this.mShowAlsoMissingSpeakers) {
            return getAllRadios();
        }
        return getNotMissingRadios();
    }

    public List<Radio> getAllRadios() {
        ArrayList<Radio> allRadiosList = new ArrayList<>();
        synchronized (this.mAllStaticRadios) {
            allRadiosList.addAll(this.mAllStaticRadios.values());
        }
        allRadiosList.addAll(this.mRadioListKeeper.getRadios());
        return allRadiosList;
    }

    public List<Radio> getNotMissingRadios() {
        ArrayList<Radio> radios = new ArrayList<>();
        synchronized (this.mAllStaticRadios) {
            radios.addAll(this.mAllStaticRadios.values());
        }
        for (Radio radio : this.mRadioListKeeper.getRadios()) {
            if (!radio.isMissing()) {
                radios.add(radio);
            }
        }
        return radios;
    }

    private List<Radio> getAllStaticRadios() {
        ArrayList arrayList;
        synchronized (this.mAllStaticRadios) {
            arrayList = new ArrayList(this.mAllStaticRadios.values());
        }
        return arrayList;
    }

    public static void reportProblem(Exception e) {
        if (e != null) {
            log(LogLevel.Error, "Fatal problem: " + e.toString());
        } else {
            log(LogLevel.Error, "Fatal problem - no specific exception to report.");
        }
        ThrowableExtension.printStackTrace(e);
        if (!$assertionsDisabled) {
            throw new AssertionError();
        }
    }

    public IDiscoveryService getDiscoveryService() {
        return this.mDiscoveryService;
    }

    public IRadioListKeeper getRadioListKeeper() {
        return this.mRadioListKeeper;
    }

    public boolean addRadioDiscoveryListener(IRadioDiscoveryListener listener) {
        return this.mRadioListKeeper.addListener(listener);
    }

    public boolean removeRadioDiscoveryListener(IRadioDiscoveryListener listener) {
        return this.mRadioListKeeper.removeListener(listener);
    }

    public void addWifiConnectionListener(IWifiConnection callback) {
        this.mWifiConnection.add(callback);
    }

    private void registerWifiConnectionListener(Context context) {
        unregisterWifiConnectionListener(context);
        this.mWiFiConnectedReceiver = new NetworkStateReceiver();
        this.mWiFiConnectedReceiver.setConnectionListener(new IWifiConnection() {
            private boolean firstFire = true;

            public void onConnected() {
                AccessPointUtil.bindWifiNetworkToProcess();
                if (this.firstFire) {
                    this.firstFire = false;
                    return;
                }
                NetRemote.this.closeCurrentRadio();
                NetRemote.this.closeAllRadios();
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        NetRemote.log(LogLevel.Info, "NetworkStateReceiver: starting netRemote reinit");
                        NetRemote.this.networkReInit();
                    }
                }, NetRemote.WAIT_BEFORE_NETREMOTE_REINIT_MS);
                for (IWifiConnection listener : NetRemote.this.mWifiConnection) {
                    listener.onConnected();
                }
            }

            public void onDisconnected() {
                AccessPointUtil.unbindWiFiNetworkToProcess();
                NetRemote.this.closeCurrentRadio();
                NetRemote.this.closeAllRadios();
                NetRemote.this.getDiscoveryService().cleanup();
                for (IWifiConnection listener : NetRemote.this.mWifiConnection) {
                    listener.onDisconnected();
                }
            }
        });
        context.registerReceiver(this.mWiFiConnectedReceiver, new IntentFilter("android.net.wifi.STATE_CHANGE"));
    }

    private void unregisterWifiConnectionListener(Context context) {
        if (this.mWiFiConnectedReceiver != null) {
            context.unregisterReceiver(this.mWiFiConnectedReceiver);
            this.mWiFiConnectedReceiver = null;
        }
    }

    public static boolean isRunningOnEmulator() {
        return Build.PRODUCT.equals(CommonUtils.GOOGLE_SDK) || Build.PRODUCT.equals(CommonUtils.SDK) || Build.PRODUCT.equals("sdk_x86");
    }

    public static String getClassName(Class type) {
        String name = type.toString();
        int endPos = name.indexOf("$");
        if (endPos == -1) {
            endPos = name.length();
        }
        return name.substring(0, endPos);
    }

    public static void assertTrue(Boolean condition) {
        if (!condition.booleanValue()) {
            reportProblem(new Exception());
            if (!$assertionsDisabled) {
                throw new AssertionError();
            }
        }
    }

    public static String getVersion() {
        return "2.0-0";
    }

    public Radio getCurrentRadio() {
        return this.mCurrentRadio;
    }

    public void setCurrentRadio(Radio radio) {
        this.mCurrentRadio = radio;
    }

    public void closeCurrentRadio() {
        if (this.mCurrentRadio != null) {
            this.mCurrentRadio.close();
            this.mCurrentRadio = null;
        }
    }
}
