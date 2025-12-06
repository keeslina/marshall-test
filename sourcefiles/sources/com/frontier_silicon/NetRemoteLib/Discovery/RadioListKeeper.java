package com.frontier_silicon.NetRemoteLib.Discovery;

import android.content.Context;
import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.IDeviceDetailsListener;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer.DeviceDetailsSerializerManager;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer.IDeviceDetailsDeserializerListener;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer.IDeviceDetailsSerializerListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttp;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class RadioListKeeper implements IRadioListKeeper, IDeviceDetailsListener {
    final Map<String, Radio> mAllRadiosMap = new HashMap();
    private boolean mCacheRadios = false;
    private Context mContext;
    private IDiscoveryService mDiscoveryService;
    private final List<IRadioDiscoveryListener> mListeners = new CopyOnWriteArrayList();
    private ScannedDevicesHandler mScannedDevicesHandler;
    private boolean mShowAlsoMissingSpeakers = false;

    public RadioListKeeper(Context context) {
        this.mContext = context;
    }

    public void setDiscoveryService(IDiscoveryService discoveryService) {
        this.mDiscoveryService = discoveryService;
    }

    public void setScannedDevicesHandler(ScannedDevicesHandler scannedDevicesHandler) {
        this.mScannedDevicesHandler = scannedDevicesHandler;
    }

    private boolean isDeviceInfoChanged(DeviceRecord newDeviceRecord, Radio oldRadio) {
        boolean isSame;
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        boolean z5;
        boolean z6;
        boolean z7 = true;
        if (newDeviceRecord == null) {
            return false;
        }
        if (!newDeviceRecord.friendlyName.equals(oldRadio.getFriendlyName()) || isIpAddressChanged(newDeviceRecord, oldRadio) || newDeviceRecord.isMultiroomCapable != oldRadio.isMultiroomCapable()) {
            isSame = false;
        } else {
            isSame = true;
        }
        if (!TextUtils.isEmpty(newDeviceRecord.multiroomVersion)) {
            isSame &= newDeviceRecord.multiroomVersion.equals(oldRadio.getMultiroomVersion());
        }
        if (newDeviceRecord.isVenice == oldRadio.getIsVenice()) {
            z = true;
        } else {
            z = false;
        }
        boolean isSame2 = isSame & z;
        if (newDeviceRecord.isMinuet == oldRadio.getIsMinuet()) {
            z2 = true;
        } else {
            z2 = false;
        }
        boolean isSame3 = isSame2 & z2;
        if (newDeviceRecord.isStereoCapable == oldRadio.isStereoCapable()) {
            z3 = true;
        } else {
            z3 = false;
        }
        boolean isSame4 = isSame3 & z3;
        if (newDeviceRecord.isSG == oldRadio.isSG()) {
            z4 = true;
        } else {
            z4 = false;
        }
        boolean isSame5 = isSame4 & z4;
        if (newDeviceRecord.hasGoogleCast == oldRadio.hasGoogleCast()) {
            z5 = true;
        } else {
            z5 = false;
        }
        boolean isSame6 = isSame5 & z5;
        if (newDeviceRecord.hasAVS == oldRadio.hasAVS()) {
            z6 = true;
        } else {
            z6 = false;
        }
        boolean isSame7 = isSame6 & z6;
        if (!TextUtils.isEmpty(newDeviceRecord.firmwareVersion)) {
            isSame7 &= newDeviceRecord.firmwareVersion.equals(oldRadio.getFirmwareVersion());
        }
        if (isSame7) {
            z7 = false;
        }
        return z7;
    }

    private boolean isIpAddressChanged(DeviceRecord newDeviceRecord, Radio oldRadio) {
        boolean isSame = true;
        try {
            if (!new URI(newDeviceRecord.fsApiLocation).getHost().equals(oldRadio.getIpAddress()) || !newDeviceRecord.deviceInfoLocation.equals(oldRadio.getDDXMLLocation())) {
                isSame = false;
            } else {
                isSame = true;
            }
        } catch (URISyntaxException e) {
            ThrowableExtension.printStackTrace(e);
        }
        if (!isSame) {
            return true;
        }
        return false;
    }

    private Radio createRadioObject(DeviceRecord record) {
        Radio radio = new RadioHttp(record);
        radio.setIsCheckingAvailability(false);
        radio.setIsAvailable(true);
        return radio;
    }

    public void cleanup() {
        for (Radio radio : getRadios()) {
            NetRemote.log(LogLevel.Info, "RadioListKeeper cleanup: onRadioLost for radio " + radio.getFriendlyName());
            synchronized (this.mAllRadiosMap) {
                this.mAllRadiosMap.remove(radio.getSN());
            }
            notifyListenersOnRadioLost(radio);
        }
    }

    public List<Radio> getRadios() {
        ArrayList arrayList;
        synchronized (this.mAllRadiosMap) {
            arrayList = new ArrayList(this.mAllRadiosMap.values());
        }
        return arrayList;
    }

    public void cacheRadiosForFutureUse(boolean cacheRadios) {
        this.mCacheRadios = cacheRadios;
    }

    public void setShowAlsoMissingSpeakers(boolean showAlsoMissingSpeakers) {
        this.mShowAlsoMissingSpeakers = showAlsoMissingSpeakers;
    }

    public void addDeviceManually(DeviceRecord record) {
        Radio foundRadio;
        synchronized (this.mAllRadiosMap) {
            foundRadio = this.mAllRadiosMap.get(record.serialNumber);
        }
        if (foundRadio == null) {
            Radio radio = new RadioHttp(record);
            radio.setIsCheckingAvailability(true);
            radio.setIsAvailable(false);
            synchronized (this.mAllRadiosMap) {
                this.mAllRadiosMap.put(record.serialNumber, radio);
            }
            notifyListenersOnRadioFound(radio);
            this.mScannedDevicesHandler.onScanDeviceAvailable(record);
        }
    }

    public boolean removeDeviceManually(Radio radio) {
        Radio foundRadio;
        synchronized (this.mAllRadiosMap) {
            foundRadio = this.mAllRadiosMap.get(radio.getSN());
        }
        if (foundRadio != null) {
            synchronized (this.mAllRadiosMap) {
                this.mAllRadiosMap.remove(radio.getSN());
            }
            saveAllRadios();
            if (this.mDiscoveryService.isRunning()) {
                notifyListenersOnRadioLost(radio);
            }
            return true;
        }
        NetRemote.log(64, LogLevel.Error, "RadioListKeeper: removeDeviceManually no radio record for " + radio);
        return false;
    }

    public boolean addListener(IRadioDiscoveryListener listener) {
        return !this.mListeners.contains(listener) && this.mListeners.add(listener);
    }

    public boolean removeListener(IRadioDiscoveryListener listener) {
        return this.mListeners.remove(listener);
    }

    public void saveAllRadios() {
        if (this.mCacheRadios) {
            DeviceDetailsSerializerManager.getInstance().saveAllRadios(this.mContext, AccessPointUtil.getSSIDOfCurrentConnection(), getRadios(), (IDeviceDetailsSerializerListener) null);
        }
    }

    public void restoreAllRadios(Context context, String wifiSSID) {
        if (this.mCacheRadios) {
            DeviceDetailsSerializerManager.getInstance().loadDeviceRecords(context, wifiSSID, new IDeviceDetailsDeserializerListener() {
                public void onDeviceDetailsDeserialized(List<DeviceRecord> deviceRecordList) {
                    for (DeviceRecord record : deviceRecordList) {
                        if (!(record.serialNumber == null || record.fsApiLocation == null)) {
                            RadioListKeeper.this.addDeviceManually(record);
                        }
                    }
                }
            });
        }
    }

    public List<Radio> getAvailableRadios() {
        List<Radio> availableRadios = new ArrayList<>();
        for (Radio radio : getRadios()) {
            if (radio.isAvailable()) {
                availableRadios.add(radio);
            }
        }
        return availableRadios;
    }

    public void notifyListenersAboutExistingRadios() {
        for (Radio radio : getRadios()) {
            notifyListenersOnRadioFound(radio);
        }
    }

    /* access modifiers changed from: package-private */
    public void notifyListenersOnRadioLost(Radio radio) {
        for (IRadioDiscoveryListener listener : this.mListeners) {
            listener.onRadioLost(radio);
        }
    }

    /* access modifiers changed from: package-private */
    public void notifyListenersOnRadioFound(Radio radio) {
        for (IRadioDiscoveryListener listener : this.mListeners) {
            listener.onRadioFound(radio);
        }
    }

    /* access modifiers changed from: package-private */
    public void notifyListenersOnRadioUpdated(Radio radio) {
        for (IRadioDiscoveryListener listener : this.mListeners) {
            listener.onRadioUpdated(radio);
        }
    }

    public void onDeviceDetailsRetrieved(DeviceRecord record) {
        Radio radio;
        boolean shouldUpdate;
        synchronized (this.mAllRadiosMap) {
            radio = this.mAllRadiosMap.get(record.serialNumber);
        }
        if (radio == null) {
            Radio radio2 = createRadioObject(record);
            if (radio2 != null) {
                synchronized (this.mAllRadiosMap) {
                    this.mAllRadiosMap.put(radio2.getSN(), radio2);
                }
                AccessPointUtil.setTdlsEnabled(radio2.getIpAddress(), false);
            }
            if (this.mDiscoveryService.isRunning()) {
                notifyListenersOnRadioFound(radio2);
            }
            saveAllRadios();
            return;
        }
        boolean isDeviceChanged = isDeviceInfoChanged(record, radio);
        if (!radio.isAvailable() || radio.isCheckingAvailability() || isDeviceChanged) {
            shouldUpdate = true;
        } else {
            shouldUpdate = false;
        }
        radio.storeDeviceRecord(record);
        radio.setIsAvailable(true);
        radio.setIsCheckingAvailability(false);
        if (shouldUpdate) {
            NetRemote.log(LogLevel.Warning, "RadioListKeeper: onScanDeviceAvailable UPDATE " + radio);
            if (this.mDiscoveryService.isRunning()) {
                radio.applyDataFromDeviceRecord(record);
                AccessPointUtil.setTdlsEnabled(radio.getIpAddress(), false);
                notifyListenersOnRadioUpdated(radio);
                if (isDeviceChanged) {
                    saveAllRadios();
                    return;
                }
                return;
            }
            NetRemote.log(LogLevel.Error, "RadioListKeeper: radio is changed but we are not saving it because scan is not running. " + radio);
        }
    }

    public void onDeviceDetailsError(DeviceRecord record, IDeviceDetailsListener.EDeviceDetailsResult error) {
        Radio radio;
        synchronized (this.mAllRadiosMap) {
            radio = this.mAllRadiosMap.get(record.serialNumber);
        }
        if (radio != null) {
            if (!this.mShowAlsoMissingSpeakers) {
                synchronized (this.mAllRadiosMap) {
                    this.mAllRadiosMap.remove(record.serialNumber);
                }
                saveAllRadios();
            }
            radio.setIsAvailable(false);
            radio.setIsCheckingAvailability(false);
            if (this.mDiscoveryService.isRunning()) {
                notifyListenersOnRadioLost(radio);
                return;
            }
            return;
        }
        NetRemote.log(64, LogLevel.Error, "Got onScanDeviceDisappeared event, but no radio record for " + record.friendlyName);
    }
}
