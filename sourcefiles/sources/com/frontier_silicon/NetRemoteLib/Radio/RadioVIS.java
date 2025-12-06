package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.EventHelper;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayFrequency;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoName;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsDabEnsembleId;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsDabScids;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsDabServiceId;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsEcc;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsFmRdsPi;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.utils.MutableBoolean;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import org.apache.commons.io.IOUtils;
import org.xbill.DNS.CNAMERecord;
import org.xbill.DNS.Lookup;
import org.xbill.DNS.Record;
import org.xbill.DNS.SRVRecord;
import org.xbill.DNS.TextParseException;

public class RadioVIS implements IConnectionCallback, IGetNodesCallback, INodeNotificationCallback {
    private static List<CountryCode> CountryCodeLookup = new ArrayList();
    /* access modifiers changed from: private */
    public int AutoCountryECC;
    /* access modifiers changed from: private */
    public int AutoCountryPos;
    private EventHelper<Long, Callback> Callbacks = new EventHelper<>();
    /* access modifiers changed from: private */
    public String CountryCode;
    private String CurrentImageURL = "";
    /* access modifiers changed from: private */
    public int DabEnsId;
    /* access modifiers changed from: private */
    public int DabScIds;
    /* access modifiers changed from: private */
    public int DabServId;
    /* access modifiers changed from: private */
    public String DnsFQDN;
    private int ECC;
    /* access modifiers changed from: private */
    public Boolean Enabled = false;
    /* access modifiers changed from: private */
    public String Frequency;
    private int NumberOfGetErrorsInSuccession = 0;
    private Worker OurWorker = null;
    /* access modifiers changed from: private */
    public int PiCode;
    /* access modifiers changed from: private */
    public String PreviousInfoName = null;
    /* access modifiers changed from: private */
    public Timer RefreshDelayer = null;
    /* access modifiers changed from: private */
    public Radio TheRadio;

    public interface Callback {

        public enum ErrorCode {
            OK,
            NodeAccessError,
            NetworkTimeout,
            StompError,
            DnsError,
            Closed,
            ConnectionError,
            ConnectionLost,
            UserRequested
        }

        void radioVisEnablementChanged(boolean z, ErrorCode errorCode);

        void radioVisUrlUpdate(String str);
    }

    public RadioVIS(Radio radio) {
        this.TheRadio = radio;
        setEnabled(true, (Callback.ErrorCode) null);
    }

    public RadioVIS(Radio radio, String pin) {
        this.TheRadio = radio;
        this.TheRadio.setPIN(pin);
        setEnabled(true, (Callback.ErrorCode) null);
    }

    public Radio getRadio() {
        return this.TheRadio;
    }

    public synchronized void close() {
        resume();
        setEnabled(false, Callback.ErrorCode.Closed);
        this.TheRadio = null;
    }

    public void setRadio(Radio radio) {
        this.TheRadio = radio;
    }

    public void registerCallback(boolean callbackOnMainThread, Callback callback) {
        this.Callbacks.registerCallback(0L, callbackOnMainThread, callback);
    }

    public void registerCallback(Callback callback) {
        this.Callbacks.registerCallback(0L, false, callback);
    }

    public void deregisterCallback(Callback callback) {
        this.Callbacks.deregisterCallback(0L, callback);
    }

    public String getCurrentImageURL() {
        return this.CurrentImageURL;
    }

    public void setEnabled(boolean enabled) {
        setEnabled(enabled, Callback.ErrorCode.UserRequested);
    }

    /* access modifiers changed from: private */
    public synchronized void setEnabled(final boolean enabled, final Callback.ErrorCode reason) {
        boolean stateChanged = false;
        synchronized (this) {
            if (this.Enabled.booleanValue() != enabled) {
                stateChanged = true;
            }
            this.Enabled = Boolean.valueOf(enabled);
            if (this.TheRadio != null) {
                if (stateChanged) {
                    if (enabled) {
                        this.TheRadio.connect(this);
                    } else {
                        cancelAll();
                        updateURL("");
                        if (this.TheRadio != null) {
                            this.TheRadio.removeNotificationListener(this);
                            this.TheRadio = null;
                        }
                        this.NumberOfGetErrorsInSuccession = 0;
                    }
                    NetRemote.log(16, "RadioVIS calling callbacks to notify that enabled state has changed to " + enabled + ".");
                    this.Callbacks.callCallbacks(0L, new EventHelper.CallCallbackCodeFragment() {
                        public void run(Object callbackObject, Object tag) {
                            ((Callback) callbackObject).radioVisEnablementChanged(enabled, reason);
                        }
                    });
                } else if (enabled) {
                    refreshInfo();
                }
            }
        }
    }

    public synchronized void onConnectionSuccess(Radio radio) {
        this.TheRadio.addNotificationListener(this);
        refreshInfo();
    }

    /* access modifiers changed from: private */
    public void refreshInfo() {
        if (this.TheRadio != null && this.TheRadio.isConnectionOk()) {
            this.TheRadio.getMode(new Radio.IRadioModeCallback() {
                public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                    if (currentMode != null) {
                        NetRemote.log(16, "RadioVIS refreshing info for mode " + currentMode.toString());
                        switch (AnonymousClass8.$SwitchMap$com$frontier_silicon$NetRemoteLib$Node$NodeSysCapsValidModes$Mode[currentMode.ordinal()]) {
                            case 1:
                                if (RadioVIS.this.TheRadio.isNodeSupported(NodePlayFrequency.class) && RadioVIS.this.TheRadio.isNodeSupported(NodePlayServiceIdsFmRdsPi.class)) {
                                    RadioVIS.this.TheRadio.getNodes(new Class[]{NodePlayFrequency.class, NodePlayServiceIdsFmRdsPi.class, NodePlayServiceIdsEcc.class}, RadioVIS.this);
                                    return;
                                }
                                return;
                            case 2:
                                if (RadioVIS.this.TheRadio.isNodeSupported(NodePlayServiceIdsFmRdsPi.class)) {
                                    RadioVIS.this.TheRadio.getNodes(new Class[]{NodePlayServiceIdsFmRdsPi.class, NodePlayServiceIdsDabServiceId.class, NodePlayServiceIdsDabEnsembleId.class, NodePlayServiceIdsDabScids.class, NodePlayServiceIdsEcc.class}, RadioVIS.this);
                                    return;
                                }
                                return;
                            default:
                                return;
                        }
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void clearCacheForInfo() {
        if (this.TheRadio != null) {
            this.TheRadio.clearNodeCache(new Class[]{NodePlayServiceIdsFmRdsPi.class, NodePlayServiceIdsDabServiceId.class, NodePlayServiceIdsDabEnsembleId.class, NodePlayServiceIdsDabScids.class, NodePlayServiceIdsEcc.class, NodePlayFrequency.class});
        }
    }

    public synchronized void onConnectionError(Radio radio, ConnectionErrorResponse error) {
        NetRemote.log(16, LogLevel.Error, "RadioVIS failed to connect to radio.");
        setEnabled(false, Callback.ErrorCode.ConnectionError);
    }

    public synchronized void onDisconnected(Radio radio, ConnectionErrorResponse error) {
        NetRemote.log(16, LogLevel.Warning, "RadioVIS lost connection to radio.");
        setEnabled(false, Callback.ErrorCode.ConnectionLost);
    }

    public void onResult(Map<Class, NodeResponse> nodeResponses) {
        boolean z;
        if (this.TheRadio != null) {
            this.Frequency = null;
            this.CountryCode = null;
            this.PiCode = -1;
            this.ECC = -1;
            this.DabEnsId = -1;
            this.DabServId = -1;
            this.DabScIds = -1;
            this.AutoCountryPos = -1;
            boolean errorFound = false;
            boolean underlyingErrorFound = false;
            Map<Class, NodeInfo> nodes = new HashMap<>();
            for (Class key : nodeResponses.keySet()) {
                NodeResponse response = nodeResponses.get(key);
                if (response.mType == NodeResponse.NodeResponseType.NODE) {
                    nodes.put(key, response.mNodeInfo);
                } else {
                    errorFound = true;
                    if (response.mError.isUnderlyingConnectionFatallyErrored()) {
                        underlyingErrorFound = true;
                    }
                }
            }
            if (errorFound) {
                this.NumberOfGetErrorsInSuccession++;
                if (underlyingErrorFound || this.NumberOfGetErrorsInSuccession > 10 || this.TheRadio == null) {
                    setEnabled(false, Callback.ErrorCode.NodeAccessError);
                    return;
                }
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        RadioVIS.this.refreshInfo();
                    }
                }, true);
            } else {
                this.NumberOfGetErrorsInSuccession = 0;
            }
            NodeSysCapsValidModes.Mode mode = nodes.containsKey(NodePlayFrequency.class) ? NodeSysCapsValidModes.Mode.FM : NodeSysCapsValidModes.Mode.DAB;
            NetRemote.log(16, "RadioVIS got info with " + nodes.size() + " nodes.");
            if (nodes.containsKey(NodePlayServiceIdsFmRdsPi.class)) {
                int numericCode = 0;
                try {
                    numericCode = ((NodePlayServiceIdsFmRdsPi) nodes.get(NodePlayServiceIdsFmRdsPi.class)).getValue().intValue();
                } catch (NullPointerException e) {
                }
                if (numericCode != 0) {
                    this.PiCode = numericCode;
                    this.ECC = -1;
                }
            }
            switch (mode) {
                case FM:
                    this.Frequency = ((NodePlayFrequency) nodes.get(NodePlayFrequency.class)).getFrequencyForRadioDNS();
                    this.ECC = nodes.containsKey(NodePlayServiceIdsEcc.class) ? ((NodePlayServiceIdsEcc) nodes.get(NodePlayServiceIdsEcc.class)).getValue().intValue() : -1;
                    if (this.PiCode != -1) {
                        this.CountryCode = null;
                        if (this.ECC != 0) {
                            this.AutoCountryPos = -1;
                            this.CountryCode = String.format("%x%02x", new Object[]{Integer.valueOf((this.PiCode >> 12) & 15), Integer.valueOf(this.ECC & 255)});
                            break;
                        } else {
                            int countryId = (this.PiCode >> 12) & 15;
                            this.AutoCountryPos = 0;
                            this.AutoCountryECC = countryId;
                            this.CountryCode = lookUpCountryCode(countryId, this.AutoCountryPos);
                            if (this.CountryCode != null) {
                                z = true;
                            } else {
                                z = false;
                            }
                            NetRemote.assertTrue(Boolean.valueOf(z));
                            break;
                        }
                    }
                    break;
                case DAB:
                    try {
                        this.DabServId = ((NodePlayServiceIdsDabServiceId) nodes.get(NodePlayServiceIdsDabServiceId.class)).getValue().intValue();
                        this.DabEnsId = ((NodePlayServiceIdsDabEnsembleId) nodes.get(NodePlayServiceIdsDabEnsembleId.class)).getValue().intValue();
                        this.DabScIds = ((NodePlayServiceIdsDabScids) nodes.get(NodePlayServiceIdsDabScids.class)).getValue().intValue();
                        int numericCode2 = ((NodePlayServiceIdsEcc) nodes.get(NodePlayServiceIdsEcc.class)).getValue().intValue();
                        this.ECC = numericCode2;
                        this.CountryCode = null;
                        this.AutoCountryPos = -1;
                        this.CountryCode = String.format("%x%02x", new Object[]{Integer.valueOf((this.DabServId >> 12) & 15), Integer.valueOf(numericCode2 & 255)});
                        break;
                    } catch (NullPointerException e2) {
                        ThrowableExtension.printStackTrace(e2);
                        break;
                    }
            }
            new Thread(new Runnable() {
                public void run() {
                    RadioVIS.this.beginRadioVIS();
                }
            }).start();
        }
    }

    public void onNodeUpdated(final NodeInfo node) {
        if ((node instanceof NodeSysMode) || (node instanceof NodePlayInfoName) || (node instanceof NodePlayServiceIdsEcc) || (node instanceof NodePlayServiceIdsFmRdsPi) || (node instanceof NodePlayFrequency)) {
            NetRemote.log(16, LogLevel.Info, "RadioVIS node changed, node: " + node.getName() + ", so seeing if we have changed program.");
            if (this.TheRadio != null) {
                this.TheRadio.getMode(new Radio.IRadioModeCallback() {
                    public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                        if (RadioVIS.this.TheRadio != null) {
                            if (node.getClass().equals(NodePlayInfoName.class)) {
                                if (RadioVIS.this.RefreshDelayer != null) {
                                    RadioVIS.this.RefreshDelayer.cancel();
                                    RadioVIS.this.RefreshDelayer.purge();
                                    Timer unused = RadioVIS.this.RefreshDelayer = null;
                                }
                                if (currentMode == NodeSysCapsValidModes.Mode.FM) {
                                    Timer unused2 = RadioVIS.this.RefreshDelayer = new Timer();
                                    RadioVIS.this.RefreshDelayer.schedule(new TimerTask() {
                                        public void run() {
                                            RadioVIS.this.examinePotentialProgramChange((NodePlayInfoName) node);
                                        }
                                    }, 500);
                                    return;
                                }
                                RadioVIS.this.examinePotentialProgramChange((NodePlayInfoName) node);
                                return;
                            }
                            NetRemote.log(16, LogLevel.Info, "RadioVIS node changed, node: " + node.getName() + ", so refreshing info.");
                            if (RadioVIS.this.TheRadio != null && ((node instanceof NodePlayServiceIdsEcc) || (node instanceof NodePlayServiceIdsFmRdsPi))) {
                                RadioVIS.this.TheRadio.clearNodeCache(new Class[]{NodePlayServiceIdsDabServiceId.class, NodePlayServiceIdsDabEnsembleId.class, NodePlayServiceIdsDabScids.class});
                            }
                            RadioVIS.this.updateURL("");
                            RadioVIS.this.cancelAll();
                            RadioVIS.this.refreshInfo();
                        }
                    }
                });
            }
        }
    }

    /* access modifiers changed from: private */
    public void examinePotentialProgramChange(NodePlayInfoName nameNode) {
        if (this.TheRadio != null && nameNode != null) {
            final String name = nameNode.getValue();
            this.TheRadio.getNode(NodeSysMode.class, false, false, new IGetNodeCallback() {
                public void getNodeResult(NodeInfo node) {
                    if (RadioVIS.this.TheRadio != null && RadioVIS.this.TheRadio.isConnectionOk()) {
                        RadioVIS.this.TheRadio.getMode(new Radio.IRadioModeCallback() {
                            public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                                boolean justChangedProgram = false;
                                if (currentMode == NodeSysCapsValidModes.Mode.FM) {
                                    justChangedProgram = RadioVIS.this.PreviousInfoName == null || (name.endsWith("MHz") && !RadioVIS.this.PreviousInfoName.equals(name));
                                } else if (currentMode == NodeSysCapsValidModes.Mode.DAB) {
                                    justChangedProgram = RadioVIS.this.PreviousInfoName == null || !RadioVIS.this.PreviousInfoName.equals(name);
                                }
                                String unused = RadioVIS.this.PreviousInfoName = null;
                                if (name != null) {
                                    String unused2 = RadioVIS.this.PreviousInfoName = name;
                                }
                                if (justChangedProgram) {
                                    NetRemote.log(16, LogLevel.Info, "RadioVIS Program change detected.");
                                    RadioVIS.this.cancelAll();
                                    RadioVIS.this.clearCacheForInfo();
                                    RadioVIS.this.updateURL("");
                                    RadioVIS.this.refreshInfo();
                                    return;
                                }
                                NetRemote.log(16, LogLevel.Info, "RadioVIS Program change NOT detected.");
                            }
                        });
                    }
                }

                public void getNodeError(Class nodeType, NodeErrorResponse error) {
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void cancelAll() {
        cancelDns();
        updateURL("");
    }

    /* access modifiers changed from: private */
    public String lookUpCountryCode(int numericCode, int index) {
        for (CountryCode entry : CountryCodeLookup) {
            if (entry.Code == 0 || numericCode == entry.Code) {
                int index2 = index - 1;
                if (index == 0) {
                    int i = index2;
                    return entry.Country;
                }
                index = index2;
            }
        }
        return null;
    }

    static {
        CountryCodeLookup.add(new CountryCode(12, "gb"));
        CountryCodeLookup.add(new CountryCode(13, "de"));
        CountryCodeLookup.add(new CountryCode(1, "de"));
        CountryCodeLookup.add(new CountryCode(4, "ch"));
        CountryCodeLookup.add(new CountryCode(15, "fr"));
        CountryCodeLookup.add(new CountryCode(5, "it"));
        CountryCodeLookup.add(new CountryCode(14, "se"));
        CountryCodeLookup.add(new CountryCode(9, "dk"));
        CountryCodeLookup.add(new CountryCode(0, "au"));
        CountryCodeLookup.add(new CountryCode(0, "us"));
    }

    private static class CountryCode {
        public int Code;
        public String Country;

        public CountryCode(int code, String country) {
            this.Code = code;
            this.Country = country;
        }
    }

    private boolean hasAllInfoToDoLookup(NodeSysCapsValidModes.Mode mode) {
        boolean result = false;
        String debugOutput = "RadioVis: Missing info -";
        if (mode == NodeSysCapsValidModes.Mode.FM) {
            if (this.Frequency == null) {
                debugOutput = debugOutput + " Frequency";
            }
            if (this.CountryCode == null) {
                debugOutput = debugOutput + " CountryCode";
            }
            if (this.PiCode == -1) {
                debugOutput = debugOutput + " PiCode";
            }
            if (this.ECC == -1) {
                debugOutput = debugOutput + " ECC";
            }
            result = (this.Frequency == null || this.CountryCode == null || this.PiCode == -1 || this.ECC == -1) ? false : true;
        } else if (mode == NodeSysCapsValidModes.Mode.DAB) {
            if (this.CountryCode == null) {
                debugOutput = debugOutput + " CountryCode";
            }
            if (this.ECC == -1) {
                debugOutput = debugOutput + " ECC";
            }
            if (this.DabEnsId == -1) {
                debugOutput = debugOutput + " dabEnsId";
            }
            if (this.DabScIds == -1) {
                debugOutput = debugOutput + " dabSciIds";
            }
            if (this.DabServId == -1) {
                debugOutput = debugOutput + " dabServId";
            }
            result = (this.CountryCode == null || this.ECC == -1 || this.DabEnsId == -1 || this.DabScIds == -1 || this.DabServId == -1) ? false : true;
        }
        if (!result) {
            NetRemote.log(16, LogLevel.Info, debugOutput);
        }
        return result;
    }

    /* access modifiers changed from: private */
    /* JADX WARNING: Code restructure failed: missing block: B:11:0x0020, code lost:
        if (hasAllInfoToDoLookup(r0) == false) goto L_0x009b;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:13:0x0024, code lost:
        if (r0 != com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes.Mode.FM) goto L_0x0059;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:14:0x0026, code lost:
        com.frontier_silicon.NetRemoteLib.NetRemote.log(16, com.frontier_silicon.loggerlib.LogLevel.Info, "Have the required info to begin RadioDNS.");
        r8.DnsFQDN = java.lang.String.format("%s.%04x.%s.%s.radiodns.org", new java.lang.Object[]{r8.Frequency, java.lang.Integer.valueOf(r8.PiCode), r8.CountryCode, r0.name().toLowerCase()});
        beginDns();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:20:0x005b, code lost:
        if (r0 != com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes.Mode.DAB) goto L_?;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:21:0x005d, code lost:
        com.frontier_silicon.NetRemoteLib.NetRemote.log(16, com.frontier_silicon.loggerlib.LogLevel.Info, "Have the required info to begin RadioDNS.");
        r8.DnsFQDN = java.lang.String.format("%01x.%04x.%04x.%s.%s.radiodns.org", new java.lang.Object[]{java.lang.Integer.valueOf(r8.DabScIds), java.lang.Integer.valueOf(r8.DabServId), java.lang.Integer.valueOf(r8.DabEnsId), r8.CountryCode, r0.name().toLowerCase()});
        beginDns();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:22:0x009b, code lost:
        com.frontier_silicon.NetRemoteLib.NetRemote.log(16, com.frontier_silicon.loggerlib.LogLevel.Info, "Do not have sufficient information to begin RadioDNS.");
     */
    /* JADX WARNING: Code restructure failed: missing block: B:26:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:27:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:28:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:29:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:30:?, code lost:
        return;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void beginRadioVIS() {
        /*
            r8 = this;
            r7 = 3
            r6 = 2
            r5 = 1
            r4 = 0
            r3 = 16
            monitor-enter(r8)
            com.frontier_silicon.NetRemoteLib.Radio.Radio r1 = r8.TheRadio     // Catch:{ all -> 0x0056 }
            if (r1 == 0) goto L_0x0013
            com.frontier_silicon.NetRemoteLib.Radio.Radio r1 = r8.TheRadio     // Catch:{ all -> 0x0056 }
            boolean r1 = r1.isConnectionOk()     // Catch:{ all -> 0x0056 }
            if (r1 != 0) goto L_0x0015
        L_0x0013:
            monitor-exit(r8)     // Catch:{ all -> 0x0056 }
        L_0x0014:
            return
        L_0x0015:
            com.frontier_silicon.NetRemoteLib.Radio.Radio r1 = r8.TheRadio     // Catch:{ all -> 0x0056 }
            com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes$Mode r0 = r1.getModeSync()     // Catch:{ all -> 0x0056 }
            monitor-exit(r8)     // Catch:{ all -> 0x0056 }
            boolean r1 = r8.hasAllInfoToDoLookup(r0)
            if (r1 == 0) goto L_0x009b
            com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes$Mode r1 = com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes.Mode.FM
            if (r0 != r1) goto L_0x0059
            com.frontier_silicon.loggerlib.LogLevel r1 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.String r2 = "Have the required info to begin RadioDNS."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r3, (com.frontier_silicon.loggerlib.LogLevel) r1, (java.lang.String) r2)
            java.lang.String r1 = "%s.%04x.%s.%s.radiodns.org"
            r2 = 4
            java.lang.Object[] r2 = new java.lang.Object[r2]
            java.lang.String r3 = r8.Frequency
            r2[r4] = r3
            int r3 = r8.PiCode
            java.lang.Integer r3 = java.lang.Integer.valueOf(r3)
            r2[r5] = r3
            java.lang.String r3 = r8.CountryCode
            r2[r6] = r3
            java.lang.String r3 = r0.name()
            java.lang.String r3 = r3.toLowerCase()
            r2[r7] = r3
            java.lang.String r1 = java.lang.String.format(r1, r2)
            r8.DnsFQDN = r1
            r8.beginDns()
            goto L_0x0014
        L_0x0056:
            r1 = move-exception
            monitor-exit(r8)     // Catch:{ all -> 0x0056 }
            throw r1
        L_0x0059:
            com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes$Mode r1 = com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes.Mode.DAB
            if (r0 != r1) goto L_0x0014
            com.frontier_silicon.loggerlib.LogLevel r1 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.String r2 = "Have the required info to begin RadioDNS."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r3, (com.frontier_silicon.loggerlib.LogLevel) r1, (java.lang.String) r2)
            java.lang.String r1 = "%01x.%04x.%04x.%s.%s.radiodns.org"
            r2 = 5
            java.lang.Object[] r2 = new java.lang.Object[r2]
            int r3 = r8.DabScIds
            java.lang.Integer r3 = java.lang.Integer.valueOf(r3)
            r2[r4] = r3
            int r3 = r8.DabServId
            java.lang.Integer r3 = java.lang.Integer.valueOf(r3)
            r2[r5] = r3
            int r3 = r8.DabEnsId
            java.lang.Integer r3 = java.lang.Integer.valueOf(r3)
            r2[r6] = r3
            java.lang.String r3 = r8.CountryCode
            r2[r7] = r3
            r3 = 4
            java.lang.String r4 = r0.name()
            java.lang.String r4 = r4.toLowerCase()
            r2[r3] = r4
            java.lang.String r1 = java.lang.String.format(r1, r2)
            r8.DnsFQDN = r1
            r8.beginDns()
            goto L_0x0014
        L_0x009b:
            com.frontier_silicon.loggerlib.LogLevel r1 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.String r2 = "Do not have sufficient information to begin RadioDNS."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r3, (com.frontier_silicon.loggerlib.LogLevel) r1, (java.lang.String) r2)
            goto L_0x0014
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.beginRadioVIS():void");
    }

    public void pause() {
        if (this.OurWorker != null) {
            this.OurWorker.pause();
            NetRemote.log(16, "RadioVIS paused.");
        }
    }

    public void resume() {
        if (this.OurWorker != null) {
            this.OurWorker.resume();
            NetRemote.log(16, "RadioVIS resumed.");
        }
    }

    private void cancelDns() {
        if (this.OurWorker != null) {
            NetRemote.log(16, LogLevel.Info, "Cancelling DNS.");
            this.OurWorker.cancel();
            this.OurWorker = null;
        }
    }

    private class Worker implements Runnable {
        public boolean Aborted = false;
        private NodeSysCapsValidModes.Mode CurrentMode = null;
        private int DnsFailureCount;
        private Thread OurThread = null;
        private MutableBoolean Paused = new MutableBoolean(false);
        private InputStream StompInput = null;
        private String StompSessionID;
        private PrintWriter StompWriter;
        private Radio mRadio;

        public Worker(Radio radio) {
            this.mRadio = radio;
            this.CurrentMode = this.mRadio.getModeSync();
            this.OurThread = new Thread(this, "RadioVIS Worker");
            this.OurThread.start();
        }

        public void pause() {
            synchronized (this.Paused) {
                this.Paused.setTrue();
                this.Paused.notify();
            }
        }

        public void resume() {
            synchronized (this.Paused) {
                this.Paused.setFalse();
                this.Paused.notify();
            }
        }

        private void checkPaused() {
            synchronized (this.Paused) {
                while (this.Paused.getValue().booleanValue()) {
                    try {
                        this.Paused.wait();
                    } catch (InterruptedException e) {
                    }
                }
            }
        }

        public void run() {
            NetRemote.log(16, LogLevel.Info, "RadioVIS Worker beginning.");
            if (!this.Aborted) {
                Callback.ErrorCode reason = doWork();
                if (!this.Aborted) {
                    synchronized (RadioVIS.this) {
                        if (RadioVIS.this.Enabled.booleanValue()) {
                            RadioVIS.this.setEnabled(false, reason);
                        }
                    }
                }
                RadioVIS.this.updateURL("");
            }
            NetRemote.log(16, LogLevel.Info, "RadioVIS Worker reached end of run().");
            synchronized (RadioVIS.this) {
                synchronized (this) {
                    this.OurThread = null;
                }
            }
        }

        public void cancel() {
            synchronized (this) {
                if (this.OurThread != null) {
                    NetRemote.log(16, LogLevel.Info, "Cancelling RadioVIS Worker.");
                    this.Aborted = true;
                    resume();
                    this.OurThread.interrupt();
                    Thread.yield();
                    if (this.StompInput != null) {
                        try {
                            this.StompInput.close();
                        } catch (IOException e) {
                        }
                    }
                    this.OurThread = null;
                }
            }
        }

        private String cleanUpDnsName(String name) {
            String name2 = name.trim();
            if (name2.endsWith(".")) {
                return name2.substring(0, name2.length() - 1);
            }
            return name2;
        }

        private Callback.ErrorCode doWork() {
            this.DnsFailureCount = 0;
            while (!this.Aborted) {
                checkPaused();
                try {
                    NetRemote.log(16, LogLevel.Info, "Looking up CNAME record for " + RadioVIS.this.DnsFQDN);
                    Record[] records = null;
                    try {
                        records = new Lookup(RadioVIS.this.DnsFQDN, 5).run();
                    } catch (NullPointerException e) {
                    }
                    if (this.Aborted) {
                        return Callback.ErrorCode.Closed;
                    }
                    String cname = null;
                    if (records != null) {
                        int length = records.length;
                        int i = 0;
                        while (true) {
                            if (i >= length) {
                                break;
                            }
                            Record record = records[i];
                            if ((record instanceof CNAMERecord) && (cname = ((CNAMERecord) record).getTarget().toString()) != null) {
                                cname = cleanUpDnsName(cname);
                                break;
                            }
                            i++;
                        }
                    }
                    if (cname != null) {
                        NetRemote.log(16, LogLevel.Info, "CNAME record for " + RadioVIS.this.DnsFQDN + " is " + cname);
                        Record[] records2 = new Lookup("_radiovis._tcp." + cname, 33).run();
                        if (this.Aborted) {
                            return Callback.ErrorCode.Closed;
                        }
                        String stompHost = null;
                        int stompPort = 0;
                        if (records2 != null) {
                            for (Record record2 : records2) {
                                if (record2 instanceof SRVRecord) {
                                    SRVRecord srvRecord = (SRVRecord) record2;
                                    stompHost = cleanUpDnsName(srvRecord.getTarget().toString());
                                    stompPort = srvRecord.getPort();
                                    if (stompHost != null) {
                                        break;
                                    }
                                }
                            }
                        }
                        if (stompHost != null) {
                            NetRemote.log(16, LogLevel.Info, "Stomp host is " + stompHost + ":" + Long.valueOf((long) stompPort).toString());
                            return beginStomp(stompHost, stompPort);
                        }
                        NetRemote.log(16, LogLevel.Warning, "Unable to get SRV record for " + cname + " / " + RadioVIS.this.DnsFQDN);
                    } else {
                        NetRemote.log(16, LogLevel.Warning, "Unable to get CNAME record for " + RadioVIS.this.DnsFQDN);
                        this.DnsFailureCount++;
                        if (this.DnsFailureCount > 20) {
                            NetRemote.log(16, LogLevel.Warning, "Too many DNS failures - giving up.");
                            return Callback.ErrorCode.DnsError;
                        } else if (RadioVIS.this.AutoCountryPos != -1) {
                            RadioVIS radioVIS = RadioVIS.this;
                            int unused = radioVIS.AutoCountryPos = radioVIS.AutoCountryPos + 1;
                            String countryString = RadioVIS.this.lookUpCountryCode(RadioVIS.this.AutoCountryECC, RadioVIS.this.AutoCountryPos);
                            if (countryString != null) {
                                String unused2 = RadioVIS.this.CountryCode = countryString;
                            } else {
                                int unused3 = RadioVIS.this.AutoCountryPos = 0;
                                String unused4 = RadioVIS.this.CountryCode = RadioVIS.this.lookUpCountryCode(RadioVIS.this.AutoCountryECC, RadioVIS.this.AutoCountryPos);
                            }
                            if (this.CurrentMode == NodeSysCapsValidModes.Mode.FM) {
                                String unused5 = RadioVIS.this.DnsFQDN = String.format("%s.%04x.%s.%s.radiodns.org", new Object[]{RadioVIS.this.Frequency, Integer.valueOf(RadioVIS.this.PiCode), RadioVIS.this.CountryCode, this.CurrentMode.toString().toLowerCase()});
                            } else if (this.CurrentMode == NodeSysCapsValidModes.Mode.DAB) {
                                String unused6 = RadioVIS.this.DnsFQDN = String.format("%01x.%04x.%04x.%s.%s.radiodns.org", new Object[]{Integer.valueOf(RadioVIS.this.DabScIds), Integer.valueOf(RadioVIS.this.DabServId), Integer.valueOf(RadioVIS.this.DabEnsId), RadioVIS.this.CountryCode, this.CurrentMode.toString().toLowerCase()});
                            }
                        }
                    }
                    if (this.Aborted) {
                        return Callback.ErrorCode.Closed;
                    }
                    try {
                        Thread.sleep(10000);
                    } catch (InterruptedException e2) {
                    }
                } catch (TextParseException e3) {
                    NetRemote.log(16, LogLevel.Warning, "Problem during DNS operations for RadioVIS on " + RadioVIS.this.DnsFQDN);
                    return Callback.ErrorCode.DnsError;
                }
            }
            return Callback.ErrorCode.Closed;
        }

        private void stompWrite(String message) {
            this.StompWriter.write(message);
            this.StompWriter.write(IOUtils.LINE_SEPARATOR_UNIX);
            this.StompWriter.write(0);
            this.StompWriter.flush();
        }

        /* JADX WARNING: Code restructure failed: missing block: B:22:0x0098, code lost:
            com.frontier_silicon.NetRemoteLib.NetRemote.log(32, com.frontier_silicon.loggerlib.LogLevel.Warning, "STOMP problem host '" + r10 + "' is unknown.");
         */
        /* JADX WARNING: Removed duplicated region for block: B:21:0x0097 A[ExcHandler: UnknownHostException (e java.net.UnknownHostException), Splitter:B:18:0x0076] */
        /* Code decompiled incorrectly, please refer to instructions dump. */
        private com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Callback.ErrorCode beginStomp(java.lang.String r10, int r11) {
            /*
                r9 = this;
                r8 = 32
            L_0x0002:
                boolean r4 = r9.Aborted
                if (r4 != 0) goto L_0x00f0
                java.net.Socket r3 = new java.net.Socket     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r3.<init>(r10, r11)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.io.InputStream r4 = r3.getInputStream()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r9.StompInput = r4     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.io.PrintWriter r4 = new java.io.PrintWriter     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.io.OutputStream r5 = r3.getOutputStream()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r4.<init>(r5)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r9.StompWriter = r4     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r4 = 32
                com.frontier_silicon.loggerlib.LogLevel r5 = com.frontier_silicon.loggerlib.LogLevel.Info     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.StringBuilder r6 = new java.lang.StringBuilder     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r6.<init>()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r7 = "Opened STOMP connection to "
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.StringBuilder r6 = r6.append(r10)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r6 = r6.toString()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r4, (com.frontier_silicon.loggerlib.LogLevel) r5, (java.lang.String) r6)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r4 = "CONNECT\n"
                r9.stompWrite(r4)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
            L_0x003b:
                boolean r4 = r9.Aborted     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                if (r4 != 0) goto L_0x00b6
                r9.checkPaused()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r2 = ""
            L_0x0044:
                java.io.InputStream r4 = r9.StompInput     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                int r0 = r4.read()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                if (r0 <= 0) goto L_0x0062
                java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r4.<init>()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.StringBuilder r4 = r4.append(r2)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                char r5 = (char) r0     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.StringBuilder r4 = r4.append(r5)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r2 = r4.toString()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                boolean r4 = r9.Aborted     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                if (r4 == 0) goto L_0x0044
            L_0x0062:
                r9.checkPaused()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                boolean r4 = r9.Aborted     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                if (r4 == 0) goto L_0x0079
                java.io.InputStream r4 = r9.StompInput     // Catch:{ Exception -> 0x00f5, UnknownHostException -> 0x0097 }
                r4.close()     // Catch:{ Exception -> 0x00f5, UnknownHostException -> 0x0097 }
            L_0x006e:
                java.io.PrintWriter r4 = r9.StompWriter     // Catch:{ Exception -> 0x00f3, UnknownHostException -> 0x0097 }
                r4.close()     // Catch:{ Exception -> 0x00f3, UnknownHostException -> 0x0097 }
                r3.close()     // Catch:{ Exception -> 0x00f3, UnknownHostException -> 0x0097 }
            L_0x0076:
                com.frontier_silicon.NetRemoteLib.Radio.RadioVIS$Callback$ErrorCode r4 = com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Callback.ErrorCode.Closed     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
            L_0x0078:
                return r4
            L_0x0079:
                r4 = 32
                com.frontier_silicon.loggerlib.LogLevel r5 = com.frontier_silicon.loggerlib.LogLevel.Info     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.StringBuilder r6 = new java.lang.StringBuilder     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r6.<init>()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r7 = "STOMP RX: "
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.StringBuilder r6 = r6.append(r2)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                java.lang.String r6 = r6.toString()     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r4, (com.frontier_silicon.loggerlib.LogLevel) r5, (java.lang.String) r6)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                r9.processStompMessage(r2)     // Catch:{ UnknownHostException -> 0x0097, Exception -> 0x00bd }
                goto L_0x003b
            L_0x0097:
                r1 = move-exception
                com.frontier_silicon.loggerlib.LogLevel r4 = com.frontier_silicon.loggerlib.LogLevel.Warning
                java.lang.StringBuilder r5 = new java.lang.StringBuilder
                r5.<init>()
                java.lang.String r6 = "STOMP problem host '"
                java.lang.StringBuilder r5 = r5.append(r6)
                java.lang.StringBuilder r5 = r5.append(r10)
                java.lang.String r6 = "' is unknown."
                java.lang.StringBuilder r5 = r5.append(r6)
                java.lang.String r5 = r5.toString()
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r8, (com.frontier_silicon.loggerlib.LogLevel) r4, (java.lang.String) r5)
            L_0x00b6:
                boolean r4 = r9.Aborted
                if (r4 == 0) goto L_0x00e5
                com.frontier_silicon.NetRemoteLib.Radio.RadioVIS$Callback$ErrorCode r4 = com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Callback.ErrorCode.Closed
                goto L_0x0078
            L_0x00bd:
                r1 = move-exception
                com.frontier_silicon.loggerlib.LogLevel r4 = com.frontier_silicon.loggerlib.LogLevel.Warning
                java.lang.StringBuilder r5 = new java.lang.StringBuilder
                r5.<init>()
                java.lang.String r6 = "STOMP IO problem while accessing host '"
                java.lang.StringBuilder r5 = r5.append(r6)
                java.lang.StringBuilder r5 = r5.append(r10)
                java.lang.String r6 = "', exception = "
                java.lang.StringBuilder r5 = r5.append(r6)
                java.lang.String r6 = r1.toString()
                java.lang.StringBuilder r5 = r5.append(r6)
                java.lang.String r5 = r5.toString()
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r8, (com.frontier_silicon.loggerlib.LogLevel) r4, (java.lang.String) r5)
                goto L_0x00b6
            L_0x00e5:
                r4 = 20000(0x4e20, double:9.8813E-320)
                java.lang.Thread.sleep(r4)     // Catch:{ InterruptedException -> 0x00ec }
                goto L_0x0002
            L_0x00ec:
                r1 = move-exception
                com.frontier_silicon.NetRemoteLib.Radio.RadioVIS$Callback$ErrorCode r4 = com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Callback.ErrorCode.Closed
                goto L_0x0078
            L_0x00f0:
                com.frontier_silicon.NetRemoteLib.Radio.RadioVIS$Callback$ErrorCode r4 = com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Callback.ErrorCode.Closed
                goto L_0x0078
            L_0x00f3:
                r4 = move-exception
                goto L_0x0076
            L_0x00f5:
                r4 = move-exception
                goto L_0x006e
            */
            throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Worker.beginStomp(java.lang.String, int):com.frontier_silicon.NetRemoteLib.Radio.RadioVIS$Callback$ErrorCode");
        }

        /* JADX WARNING: Code restructure failed: missing block: B:50:?, code lost:
            return;
         */
        /* Code decompiled incorrectly, please refer to instructions dump. */
        private void processStompMessage(java.lang.String r12) {
            /*
                r11 = this;
                r7 = 0
                monitor-enter(r11)
                com.frontier_silicon.NetRemoteLib.Radio.Radio r8 = r11.mRadio     // Catch:{ all -> 0x0073 }
                if (r8 != 0) goto L_0x0008
                monitor-exit(r11)     // Catch:{ all -> 0x0073 }
            L_0x0007:
                return
            L_0x0008:
                java.lang.String r8 = "\r"
                java.lang.String r9 = "\n"
                java.lang.String r12 = r12.replace(r8, r9)     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = "\n\n"
                java.lang.String r9 = "\n"
                java.lang.String r12 = r12.replace(r8, r9)     // Catch:{ all -> 0x0073 }
                java.lang.String r12 = r12.trim()     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = "\n"
                java.lang.String[] r3 = r12.split(r8)     // Catch:{ all -> 0x0073 }
                int r4 = r3.length     // Catch:{ all -> 0x0073 }
                r8 = 1
                if (r4 < r8) goto L_0x0071
                r8 = 0
                r0 = r3[r8]     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = r0.toLowerCase()     // Catch:{ all -> 0x0073 }
                java.lang.String r9 = "connected"
                boolean r8 = r8.startsWith(r9)     // Catch:{ all -> 0x0073 }
                if (r8 == 0) goto L_0x007f
                java.lang.String r7 = "session:"
                java.lang.String r1 = r11.findLineWithPrefix(r7, r3)     // Catch:{ all -> 0x0073 }
                if (r1 == 0) goto L_0x0051
                java.lang.String r7 = r1.toLowerCase()     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = "session:id:"
                boolean r7 = r7.startsWith(r8)     // Catch:{ all -> 0x0073 }
                if (r7 == 0) goto L_0x0076
                r7 = 11
                java.lang.String r7 = r1.substring(r7)     // Catch:{ all -> 0x0073 }
                r11.StompSessionID = r7     // Catch:{ all -> 0x0073 }
            L_0x0051:
                java.lang.StringBuilder r7 = new java.lang.StringBuilder     // Catch:{ all -> 0x0073 }
                r7.<init>()     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = "SUBSCRIBE\ndestination: "
                java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = r11.getCurrentTopic()     // Catch:{ all -> 0x0073 }
                java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x0073 }
                java.lang.String r8 = "\nack: auto\n"
                java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x0073 }
                java.lang.String r7 = r7.toString()     // Catch:{ all -> 0x0073 }
                r11.stompWrite(r7)     // Catch:{ all -> 0x0073 }
            L_0x0071:
                monitor-exit(r11)     // Catch:{ all -> 0x0073 }
                goto L_0x0007
            L_0x0073:
                r7 = move-exception
                monitor-exit(r11)     // Catch:{ all -> 0x0073 }
                throw r7
            L_0x0076:
                r7 = 8
                java.lang.String r7 = r1.substring(r7)     // Catch:{ all -> 0x0073 }
                r11.StompSessionID = r7     // Catch:{ all -> 0x0073 }
                goto L_0x0051
            L_0x007f:
                java.lang.String r8 = r0.toLowerCase()     // Catch:{ all -> 0x0073 }
                java.lang.String r9 = "message"
                boolean r8 = r8.startsWith(r9)     // Catch:{ all -> 0x0073 }
                if (r8 == 0) goto L_0x0071
                r6 = 0
                r5 = 0
                int r8 = r3.length     // Catch:{ all -> 0x0073 }
            L_0x008e:
                if (r7 >= r8) goto L_0x00c4
                r2 = r3[r7]     // Catch:{ all -> 0x0073 }
                java.lang.String r9 = r2.toLowerCase()     // Catch:{ all -> 0x0073 }
                java.lang.String r10 = "show "
                boolean r9 = r9.startsWith(r10)     // Catch:{ all -> 0x0073 }
                if (r9 == 0) goto L_0x00aa
                r9 = 5
                java.lang.String r9 = r2.substring(r9)     // Catch:{ all -> 0x0073 }
                java.lang.String r6 = r9.trim()     // Catch:{ all -> 0x0073 }
            L_0x00a7:
                int r7 = r7 + 1
                goto L_0x008e
            L_0x00aa:
                java.lang.String r9 = r2.toLowerCase()     // Catch:{ all -> 0x0073 }
                java.lang.String r10 = "trigger-time:"
                boolean r9 = r9.startsWith(r10)     // Catch:{ all -> 0x0073 }
                if (r9 == 0) goto L_0x00a7
                java.lang.String r9 = r2.toLowerCase()     // Catch:{ all -> 0x0073 }
                java.lang.String r10 = "now"
                boolean r9 = r9.endsWith(r10)     // Catch:{ all -> 0x0073 }
                if (r9 == 0) goto L_0x00a7
                r5 = 1
                goto L_0x00a7
            L_0x00c4:
                if (r6 == 0) goto L_0x0071
                if (r5 == 0) goto L_0x00f7
                boolean r7 = r11.Aborted     // Catch:{ all -> 0x0073 }
                if (r7 != 0) goto L_0x00ec
                r7 = 32
                com.frontier_silicon.loggerlib.LogLevel r8 = com.frontier_silicon.loggerlib.LogLevel.Info     // Catch:{ all -> 0x0073 }
                java.lang.StringBuilder r9 = new java.lang.StringBuilder     // Catch:{ all -> 0x0073 }
                r9.<init>()     // Catch:{ all -> 0x0073 }
                java.lang.String r10 = "STOMP - New URL to display: "
                java.lang.StringBuilder r9 = r9.append(r10)     // Catch:{ all -> 0x0073 }
                java.lang.StringBuilder r9 = r9.append(r6)     // Catch:{ all -> 0x0073 }
                java.lang.String r9 = r9.toString()     // Catch:{ all -> 0x0073 }
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r7, (com.frontier_silicon.loggerlib.LogLevel) r8, (java.lang.String) r9)     // Catch:{ all -> 0x0073 }
                com.frontier_silicon.NetRemoteLib.Radio.RadioVIS r7 = com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.this     // Catch:{ all -> 0x0073 }
                r7.updateURL(r6)     // Catch:{ all -> 0x0073 }
                goto L_0x0071
            L_0x00ec:
                r7 = 32
                com.frontier_silicon.loggerlib.LogLevel r8 = com.frontier_silicon.loggerlib.LogLevel.Info     // Catch:{ all -> 0x0073 }
                java.lang.String r9 = "STOMP - Ignoring URL because aborted."
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r7, (com.frontier_silicon.loggerlib.LogLevel) r8, (java.lang.String) r9)     // Catch:{ all -> 0x0073 }
                goto L_0x0071
            L_0x00f7:
                r7 = 32
                com.frontier_silicon.loggerlib.LogLevel r8 = com.frontier_silicon.loggerlib.LogLevel.Warning     // Catch:{ all -> 0x0073 }
                java.lang.StringBuilder r9 = new java.lang.StringBuilder     // Catch:{ all -> 0x0073 }
                r9.<init>()     // Catch:{ all -> 0x0073 }
                java.lang.String r10 = "Stomp - Not showing URL because trigger-time was not NOW, URL was: "
                java.lang.StringBuilder r9 = r9.append(r10)     // Catch:{ all -> 0x0073 }
                java.lang.StringBuilder r9 = r9.append(r6)     // Catch:{ all -> 0x0073 }
                java.lang.String r9 = r9.toString()     // Catch:{ all -> 0x0073 }
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r7, (com.frontier_silicon.loggerlib.LogLevel) r8, (java.lang.String) r9)     // Catch:{ all -> 0x0073 }
                goto L_0x0071
            */
            throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Radio.RadioVIS.Worker.processStompMessage(java.lang.String):void");
        }

        private String findLineWithPrefix(String prefix, String[] lines) {
            for (String line : lines) {
                if (line.toLowerCase().startsWith(prefix)) {
                    return line;
                }
            }
            return null;
        }

        private String getCurrentTopic() {
            NodeSysCapsValidModes.Mode mode = this.CurrentMode;
            if (mode == NodeSysCapsValidModes.Mode.FM) {
                return String.format("/topic/fm/%s/%04x/%s/image", new Object[]{RadioVIS.this.CountryCode, Integer.valueOf(RadioVIS.this.PiCode), RadioVIS.this.Frequency});
            } else if (mode != NodeSysCapsValidModes.Mode.DAB) {
                return "";
            } else {
                return String.format("/topic/dab/%s/%04x/%04x/%01x/image", new Object[]{RadioVIS.this.CountryCode, Integer.valueOf(RadioVIS.this.DabEnsId), Integer.valueOf(RadioVIS.this.DabServId), Integer.valueOf(RadioVIS.this.DabScIds)});
            }
        }
    }

    private void beginDns() {
        cancelDns();
        this.OurWorker = new Worker(this.TheRadio);
    }

    /* access modifiers changed from: private */
    public void updateURL(final String url) {
        String str;
        synchronized (this) {
            synchronized (this.CurrentImageURL) {
                boolean valueHasChanged = !url.equals(this.CurrentImageURL);
                this.CurrentImageURL = url;
                if (valueHasChanged) {
                    NetRemote.log(16, LogLevel.Info, "RadioVIS, new url = " + url);
                    StringBuilder append = new StringBuilder().append("RadioVIS calling callbacks with new URL = ");
                    if (url == null) {
                        str = "null";
                    } else {
                        str = url;
                    }
                    NetRemote.log(16, append.append(str).toString());
                    this.Callbacks.callCallbacks(0L, new EventHelper.CallCallbackCodeFragment() {
                        public void run(Object callbackObject, Object tag) {
                            ((Callback) callbackObject).radioVisUrlUpdate(url);
                        }
                    });
                }
            }
        }
    }

    public static boolean doesRadioSupportRadioVIS(Radio radio) {
        return radio.isNodeSupported(NodePlayServiceIdsFmRdsPi.class);
    }
}
