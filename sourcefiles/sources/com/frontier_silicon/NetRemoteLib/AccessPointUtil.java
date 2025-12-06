package com.frontier_silicon.NetRemoteLib;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AccessPointUtil {
    private static Context mContext;

    public static void init(Context context) {
        mContext = context;
    }

    public static WifiManager getWifiManager() {
        return (WifiManager) mContext.getApplicationContext().getSystemService("wifi");
    }

    public static List<ScanResult> getScanResults() {
        try {
            return getWifiManager().getScanResults();
        } catch (SecurityException e) {
            NetRemote.log(LogLevel.Error, e.getMessage());
            return new ArrayList<>();
        }
    }

    public static boolean startAccesPointsScan() {
        return getWifiManager().startScan();
    }

    public static void connectToAccessPoint(ScanResult accessPoint) {
        WifiManager wifiManager = getWifiManager();
        WifiConfiguration wc = new WifiConfiguration();
        wc.SSID = String.format("\"%s\"", new Object[]{accessPoint.SSID});
        wc.hiddenSSID = true;
        wc.allowedKeyManagement.set(0);
        wc.allowedAuthAlgorithms.set(0);
        wc.allowedProtocols.set(1);
        wc.allowedProtocols.set(0);
        wc.allowedPairwiseCiphers.set(2);
        wc.allowedPairwiseCiphers.set(1);
        wc.allowedGroupCiphers.set(3);
        wc.allowedGroupCiphers.set(2);
        connectToAccessPointImpl(wifiManager, wc);
    }

    public static void connectToAccessPoint(String ssid, String wiFiPassword) {
        WifiManager wifiManager = getWifiManager();
        WifiConfiguration wifiConfig = new WifiConfiguration();
        wifiConfig.SSID = String.format("\"%s\"", new Object[]{ssid});
        if (wiFiPassword.length() == 0) {
            wifiConfig.allowedKeyManagement.set(0);
        } else {
            wifiConfig.preSharedKey = String.format("\"%s\"", new Object[]{wiFiPassword});
        }
        connectToAccessPointImpl(wifiManager, wifiConfig);
    }

    public static void connectToAccessPointImpl(WifiManager wifiManager, WifiConfiguration wc) {
        unbindWiFiNetworkToProcess();
        if (Build.VERSION.SDK_INT >= 22) {
            NetRemote.log(LogLevel.Info, "Phone: captivePortal = " + (Settings.Global.getInt(mContext.getContentResolver(), "captive_portal_detection_enabled", 1) == 1) + " - server: " + Settings.Global.getString(mContext.getContentResolver(), "captive_portal_server"));
        }
        boolean found = false;
        List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
        if (list != null) {
            Iterator<WifiConfiguration> it = list.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                WifiConfiguration wifiConfig = it.next();
                if (wifiConfig.SSID != null && wifiConfig.SSID.equals(wc.SSID)) {
                    found = true;
                    wc = wifiConfig;
                    break;
                }
            }
        }
        if (!found) {
            wc.status = 2;
            wc.priority = getMaxPriority(wifiManager) + 10;
            wifiManager.disconnect();
            wifiManager.enableNetwork(wifiManager.addNetwork(wc), true);
            if (Build.VERSION.SDK_INT >= 22) {
                wifiManager.reconnect();
                return;
            }
            return;
        }
        wifiManager.disconnect();
        wifiManager.enableNetwork(wc.networkId, true);
        if (Build.VERSION.SDK_INT >= 22) {
            wifiManager.reconnect();
        }
    }

    private static int getMaxPriority(WifiManager wifiManager) {
        int maxPriority = 0;
        List<WifiConfiguration> list = wifiManager.getConfiguredNetworks();
        if (list != null) {
            for (WifiConfiguration wifiConfiguration : list) {
                if (wifiConfiguration.priority > maxPriority) {
                    maxPriority = wifiConfiguration.priority;
                }
            }
        }
        return maxPriority;
    }

    public static boolean isConnectedToWiFi() {
        if (Build.VERSION.SDK_INT < 21) {
            return isConnectedToWiFiOrEthernetAndroid4(true);
        }
        return isConnectedToWiFiOrEthernetAndroid5(true);
    }

    public static boolean isConnectedToWiFiOrEthernet() {
        String product = Build.PRODUCT;
        if (!TextUtils.isEmpty(product) && product.contains("sdk_google_phone")) {
            return true;
        }
        if (Build.VERSION.SDK_INT < 21) {
            return isConnectedToWiFiOrEthernetAndroid4(true);
        }
        return isConnectedToWiFiOrEthernetAndroid5(true);
    }

    @TargetApi(21)
    private static boolean isConnectedToWiFiOrEthernetAndroid5(boolean wifiOnly) {
        boolean isConnected = false;
        ConnectivityManager connManager = (ConnectivityManager) mContext.getSystemService("connectivity");
        Network[] networks = connManager.getAllNetworks();
        if (networks == null) {
            return false;
        }
        int length = networks.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            Network network = networks[i];
            NetworkInfo networkInfo = null;
            if (network != null) {
                try {
                    networkInfo = connManager.getNetworkInfo(network);
                } catch (NullPointerException e) {
                    NetRemote.log(LogLevel.Error, "getNetworkInfoForWiFi: " + e.toString());
                }
            }
            if (networkInfo != null && ((networkInfo.getType() == 1 || networkInfo.getType() == 9) && ((!wifiOnly || networkInfo.getType() != 9) && networkInfo.isConnected()))) {
                isConnected = true;
                break;
            }
            i++;
        }
        return isConnected;
    }

    private static boolean isConnectedToWiFiOrEthernetAndroid4(boolean wifiOnly) {
        boolean isConnected;
        boolean isConnected2;
        ConnectivityManager connManager = (ConnectivityManager) mContext.getSystemService("connectivity");
        NetworkInfo networkInfo = connManager.getNetworkInfo(1);
        if (networkInfo == null || !networkInfo.isConnected()) {
            isConnected = false;
        } else {
            isConnected = true;
        }
        NetRemote.log(LogLevel.Info, "AccessPointUtil wifi connected = " + isConnected);
        if (isConnected || wifiOnly) {
            return isConnected;
        }
        NetworkInfo networkInfo2 = connManager.getNetworkInfo(9);
        if (networkInfo2 == null || !networkInfo2.isConnected()) {
            isConnected2 = false;
        } else {
            isConnected2 = true;
        }
        NetRemote.log(LogLevel.Info, "AccessPointUtil ethernet connected = " + isConnected2);
        return isConnected2;
    }

    public static boolean isConnectedToGivenAP(ScanResult scanResult) {
        WifiInfo wifiInfo;
        if (scanResult == null || !isConnectedToWiFi() || (wifiInfo = getWiFiConnectionInfo()) == null) {
            return false;
        }
        String bssidOfCurrentAP = wifiInfo.getBSSID();
        if (bssidOfCurrentAP != null && bssidOfCurrentAP.contentEquals(scanResult.BSSID)) {
            return true;
        }
        String ssidOfCurrentAP = wifiInfo.getSSID();
        if (bssidOfCurrentAP != null || ssidOfCurrentAP == null || !ssidOfCurrentAP.contains(scanResult.SSID)) {
            return false;
        }
        return true;
    }

    public static boolean isConnectedToGivenAP(String ssid) {
        WifiInfo wifiInfo;
        String ssidOfCurrentAP;
        if (isConnectedToWiFi() && (wifiInfo = getWiFiConnectionInfo()) != null && (ssidOfCurrentAP = wifiInfo.getSSID()) != null && ssidOfCurrentAP.contains(ssid)) {
            return true;
        }
        return false;
    }

    public static boolean isConnectedToGivenAP(int networkId) {
        return networkId == getCurrentWiFiNetworkId();
    }

    public static WifiInfo getWiFiConnectionInfo() {
        try {
            return getWifiManager().getConnectionInfo();
        } catch (NullPointerException e) {
            return null;
        }
    }

    public static String getSSIDOfCurrentConnection() {
        WifiInfo wifiInfo = getWiFiConnectionInfo();
        if (wifiInfo == null) {
            return "";
        }
        return sanitizeSSID(wifiInfo.getSSID());
    }

    public static String getBSSIDOfCurrentConnection() {
        WifiInfo wifiInfo = getWiFiConnectionInfo();
        if (wifiInfo == null) {
            return "";
        }
        return wifiInfo.getBSSID();
    }

    public static int getCurrentWiFiNetworkId() {
        WifiInfo wifiInfo = getWiFiConnectionInfo();
        if (wifiInfo == null) {
            return -1;
        }
        return wifiInfo.getNetworkId();
    }

    public static boolean connectToNetworkId(int networkId) {
        unbindWiFiNetworkToProcess();
        return getWifiManager().enableNetwork(networkId, true);
    }

    public static boolean isWifiEnabled() {
        return getWifiManager().isWifiEnabled();
    }

    public static boolean isWiFiEnabledOrEnabling() {
        int wifiState = getWifiManager().getWifiState();
        return wifiState == 3 || wifiState == 2;
    }

    public static boolean checkLocationIfAndroid6OrMore(Context context) {
        int locationMode = 0;
        if (Build.VERSION.SDK_INT < 23) {
            return true;
        }
        try {
            locationMode = Settings.Secure.getInt(context.getContentResolver(), "location_mode");
        } catch (Settings.SettingNotFoundException e) {
            ThrowableExtension.printStackTrace(e);
        }
        if (locationMode != 0) {
            return true;
        }
        return false;
    }

    public static String sanitizeSSID(String ssid) {
        if (TextUtils.isEmpty(ssid)) {
            return "";
        }
        if (ssid.length() < 2 || !ssid.startsWith("\"")) {
            return ssid;
        }
        return ssid.substring(1, ssid.length() - 1);
    }

    public static boolean isOpenAP(ScanResult scanResult) {
        String cap = scanResult.capabilities;
        String[] securityModes = {"WEP", "PSK", "EAP"};
        for (int i = securityModes.length - 1; i >= 0; i--) {
            if (cap.contains(securityModes[i])) {
                return false;
            }
        }
        return true;
    }

    public static boolean isOpenAP(WifiInfo wifiInfo) {
        String ssid = wifiInfo.getSSID();
        if (ssid == null) {
            return false;
        }
        List<ScanResult> networkList = null;
        try {
            networkList = ((WifiManager) mContext.getApplicationContext().getSystemService("wifi")).getScanResults();
        } catch (SecurityException e) {
            NetRemote.log(LogLevel.Error, e.getMessage());
        }
        if (networkList != null) {
            for (ScanResult network : networkList) {
                if (ssid.equals(network.SSID)) {
                    return isOpenAP(network);
                }
            }
        }
        return true;
    }

    public static void disconnectCurrentWifi() {
        unbindWiFiNetworkToProcess();
        getWifiManager().disconnect();
    }

    public static void removeCurrentWiFiConnection() {
        int id = getCurrentWiFiNetworkId();
        unbindWiFiNetworkToProcess();
        WifiManager wifiMgr = getWifiManager();
        wifiMgr.disconnect();
        if (id != -1) {
            wifiMgr.removeNetwork(id);
        }
    }

    /* JADX WARNING: Code restructure failed: missing block: B:2:0x0009, code lost:
        r1 = (android.net.ConnectivityManager) mContext.getSystemService("connectivity");
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public static void bindWifiNetworkToProcess() {
        /*
            r13 = 23
            r12 = 21
            int r7 = android.os.Build.VERSION.SDK_INT
            if (r7 >= r12) goto L_0x0009
        L_0x0008:
            return
        L_0x0009:
            android.content.Context r7 = mContext
            java.lang.String r8 = "connectivity"
            java.lang.Object r1 = r7.getSystemService(r8)
            android.net.ConnectivityManager r1 = (android.net.ConnectivityManager) r1
            android.net.Network[] r5 = r1.getAllNetworks()
            if (r5 == 0) goto L_0x0008
            int r8 = r5.length
            r7 = 0
        L_0x001b:
            if (r7 >= r8) goto L_0x0008
            r3 = r5[r7]
            r4 = 0
            android.net.NetworkInfo r4 = r1.getNetworkInfo(r3)     // Catch:{ NullPointerException -> 0x0029 }
        L_0x0024:
            if (r4 != 0) goto L_0x0047
        L_0x0026:
            int r7 = r7 + 1
            goto L_0x001b
        L_0x0029:
            r2 = move-exception
            com.frontier_silicon.loggerlib.LogLevel r9 = com.frontier_silicon.loggerlib.LogLevel.Error
            java.lang.StringBuilder r10 = new java.lang.StringBuilder
            r10.<init>()
            java.lang.String r11 = "bindWifiNetworkToProcess: "
            java.lang.StringBuilder r10 = r10.append(r11)
            java.lang.String r11 = r2.toString()
            java.lang.StringBuilder r10 = r10.append(r11)
            java.lang.String r10 = r10.toString()
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r9, (java.lang.String) r10)
            goto L_0x0024
        L_0x0047:
            int r9 = r4.getType()
            r10 = 1
            if (r9 != r10) goto L_0x0026
            r0 = 0
            int r7 = android.os.Build.VERSION.SDK_INT
            if (r7 < r13) goto L_0x0067
            android.net.Network r0 = r1.getBoundNetworkForProcess()
        L_0x0057:
            if (r0 == 0) goto L_0x0070
            boolean r7 = r0.equals(r3)
            if (r7 == 0) goto L_0x0070
            com.frontier_silicon.loggerlib.LogLevel r7 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.String r8 = "bindWifiNetworkToProcess: network already bound"
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r7, (java.lang.String) r8)
            goto L_0x0008
        L_0x0067:
            int r7 = android.os.Build.VERSION.SDK_INT
            if (r7 < r12) goto L_0x0057
            android.net.Network r0 = android.net.ConnectivityManager.getProcessDefaultNetwork()
            goto L_0x0057
        L_0x0070:
            r6 = 0
            int r7 = android.os.Build.VERSION.SDK_INT
            if (r7 < r13) goto L_0x0093
            boolean r6 = r1.bindProcessToNetwork(r3)
        L_0x0079:
            com.frontier_silicon.loggerlib.LogLevel r7 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
            java.lang.String r9 = "BindToProcessNetwork "
            java.lang.StringBuilder r8 = r8.append(r9)
            java.lang.StringBuilder r8 = r8.append(r6)
            java.lang.String r8 = r8.toString()
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r7, (java.lang.String) r8)
            goto L_0x0008
        L_0x0093:
            int r7 = android.os.Build.VERSION.SDK_INT
            if (r7 < r12) goto L_0x0079
            boolean r6 = android.net.ConnectivityManager.setProcessDefaultNetwork(r3)
            goto L_0x0079
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.AccessPointUtil.bindWifiNetworkToProcess():void");
    }

    public static void unbindWiFiNetworkToProcess() {
        if (Build.VERSION.SDK_INT >= 23) {
            ((ConnectivityManager) mContext.getSystemService("connectivity")).bindProcessToNetwork((Network) null);
        } else if (Build.VERSION.SDK_INT >= 21) {
            ConnectivityManager.setProcessDefaultNetwork((Network) null);
        }
    }

    public static boolean isConnectedToHeadlessAP(String[] namePartsForSuggestedDevices) {
        if (!isConnectedToWiFi()) {
            return false;
        }
        String currentSSID = getSSIDOfCurrentConnection();
        NetRemote.log(LogLevel.Info, "SETUP isConnectedToHeadlessAP  - " + currentSSID);
        return findStringInArray(currentSSID, namePartsForSuggestedDevices);
    }

    private static boolean findStringInArray(String name, String[] namePartsForSuggestedDevices) {
        if (name == null) {
            return false;
        }
        String name2 = name.toLowerCase();
        for (String huiName : namePartsForSuggestedDevices) {
            if (name2.contains(huiName.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    public static String integerIPv4ToHumanReadableIPv4(int ipv4) {
        return (ipv4 & 255) + "." + ((ipv4 >> 8) & 255) + "." + ((ipv4 >> 16) & 255) + "." + ((ipv4 >> 24) & 255);
    }

    public static long getDecimalFromMACAddress(String macAddress) {
        return Long.valueOf(Long.parseLong(macAddress.replace(":", ""), 16)).longValue();
    }

    public static boolean isWifiConnected(Intent intent) {
        boolean isConnected = ((NetworkInfo) intent.getParcelableExtra("networkInfo")).isConnected();
        String currSSID = "";
        WifiInfo wifiInfo = (WifiInfo) intent.getParcelableExtra("wifiInfo");
        if (wifiInfo != null) {
            currSSID = wifiInfo.getSSID();
            isConnected = isConnected && wifiInfo.getNetworkId() >= 0;
        }
        NetRemote.log(LogLevel.Info, "isWifiConnected: " + currSSID + " " + isConnected);
        return isConnected;
    }

    public static void setTdlsEnabled(String ipAddress, boolean enabled) {
        if (Build.VERSION.SDK_INT >= 19) {
            try {
                getWifiManager().setTdlsEnabled(InetAddress.getByName(ipAddress), enabled);
            } catch (UnknownHostException e) {
                ThrowableExtension.printStackTrace(e);
            }
        }
    }

    public static boolean tryConnectToNetworkId(int netWorkId) {
        if (netWorkId == getCurrentWiFiNetworkId()) {
            return true;
        }
        return connectToNetworkId(netWorkId);
    }
}
