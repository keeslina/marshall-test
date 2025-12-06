package com.frontier_silicon.components.setup.RadioNetworkConfig;

import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetCommitChanges;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetIpConfigDhcp;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetKeepConnected;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWiredInterfaceEnable;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanInterfaceEnable;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanPerformWPS;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysRsaStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetCommitChanges;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetIpConfigAddress;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetIpConfigDhcp;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetIpConfigDnsPrimary;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetIpConfigDnsSecondary;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetIpConfigGateway;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetIpConfigSubnetMask;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetKeepConnected;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWiredInterfaceEnable;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanInterfaceEnable;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanPerformWPS;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanRegion;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanSelectAP;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanSetAuthType;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanSetEncType;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanSetPassphrase;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanSetSSID;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysRsaPublicKey;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysRsaStatus;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.ISetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;

public class RadioWiFiSetup {
    private static final int MAX_WAIT_FOR_RSA_KEY_SEC = 60;
    boolean commitSucces = false;
    private final Radio mRadio;

    public RadioWiFiSetup(Radio radio) {
        this.mRadio = radio;
    }

    public boolean setupNetwork(RadioNetworkConfigParams configParams) {
        boolean isAutoConfig;
        try {
            FsLogger.log("RadioNetworkSetup: START");
            if (configParams.mConnectionType == EConnectionType.Ethernet) {
                this.mRadio.setNode((NodeInfo) new NodeSysNetWiredInterfaceEnable(BaseSysNetWiredInterfaceEnable.Ord.INTERFACE_ENABLE), true);
                RadioNodeUtil.waitDefaultMs();
                this.mRadio.setNode((NodeInfo) new NodeSysNetKeepConnected(BaseSysNetKeepConnected.Ord.YES), true);
                RadioNodeUtil.waitDefaultMs();
                chooseBetweenDhcpAndStatic(configParams);
            } else {
                this.mRadio.setNode((NodeInfo) new NodeSysNetWlanInterfaceEnable(BaseSysNetWlanInterfaceEnable.Ord.INTERFACE_ENABLE), true);
                RadioNodeUtil.waitDefaultMs();
                this.mRadio.setNode((NodeInfo) new NodeSysNetKeepConnected(BaseSysNetKeepConnected.Ord.YES), true);
                RadioNodeUtil.waitDefaultMs();
                this.mRadio.setNode((NodeInfo) new NodeSysNetWlanRegion(Long.valueOf(configParams.mRegionId)), true);
                RadioNodeUtil.waitDefaultMs();
                if (configParams.mConnectionType == EConnectionType.WPS) {
                    return connectWithWPS();
                }
                NodeSysRsaStatus rsaStatusNode = waitForRSAKeyGenerationAndReturnStatus(60);
                if (rsaStatusNode == null || rsaStatusNode.getValueEnum() != BaseSysRsaStatus.Ord.KEY_AVAILABLE) {
                    return false;
                }
                String encyptedPassw = RadioNodeUtil.getBase16(RadioNodeUtil.encryptPassphrase(configParams.mWiFiPasscode, ((NodeSysRsaPublicKey) this.mRadio.getNodeSyncGetter(NodeSysRsaPublicKey.class, true).get()).getValue()));
                chooseBetweenDhcpAndStatic(configParams);
                if (configParams.mSelectedAPKeyId >= 0) {
                    isAutoConfig = true;
                } else {
                    isAutoConfig = false;
                }
                if (isAutoConfig) {
                    configNetworkAuto(configParams, encyptedPassw);
                } else {
                    configNetworkManual(configParams, encyptedPassw);
                }
            }
            RadioNodeUtil.waitMs(1000);
            this.mRadio.close();
        } catch (Exception e) {
            ThrowableExtension.printStackTrace(e);
        }
        return true;
    }

    public boolean closeSetupNetwork() {
        this.mRadio.setNode(new NodeSysNetCommitChanges(BaseSysNetCommitChanges.Ord.YES), true, new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
                RadioWiFiSetup.this.commitSucces = true;
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
                if (error.getErrorCode() == ErrorResponse.ErrorCode.NetworkTimeout || error.getErrorCode() == ErrorResponse.ErrorCode.NetworkProblem) {
                    RadioWiFiSetup.this.commitSucces = true;
                } else {
                    RadioWiFiSetup.this.commitSucces = false;
                }
            }
        });
        if (this.commitSucces) {
            FsLogger.log("RadioNetworkSetup: COMPLETED");
            return true;
        }
        FsLogger.log("RadioNetworkSetup: failed on Commit", LogLevel.Error);
        return false;
    }

    private boolean connectWithWPS() {
        NodeSysNetWlanPerformWPS wpsStateNode = (NodeSysNetWlanPerformWPS) this.mRadio.getNodeSyncGetter(NodeSysNetWlanPerformWPS.class, true).get();
        if (wpsStateNode == null || wpsStateNode.getValueEnum() != BaseSysNetWlanPerformWPS.Ord.WPS_IDLE) {
            return false;
        }
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanPerformWPS(BaseSysNetWlanPerformWPS.Ord.WPS_PBC), false);
        return true;
    }

    private void configNetworkAuto(RadioNetworkConfigParams configParams, String encyptedPassw) {
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanSetPassphrase(encyptedPassw), true);
        RadioNodeUtil.waitDefaultMs();
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanSelectAP(Long.valueOf(configParams.mSelectedAPKeyId)), true);
    }

    private void configNetworkManual(RadioNetworkConfigParams configParams, String encyptedPassw) {
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanSetAuthType(Long.valueOf(configParams.mAuthType)), true);
        RadioNodeUtil.waitDefaultMs();
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanSetEncType(Long.valueOf(configParams.mEncryptionType)), true);
        RadioNodeUtil.waitDefaultMs();
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanSetPassphrase(encyptedPassw), true);
        RadioNodeUtil.waitDefaultMs();
        this.mRadio.setNode((NodeInfo) new NodeSysNetWlanSetSSID(configParams.mSSID), true);
    }

    private void chooseBetweenDhcpAndStatic(RadioNetworkConfigParams configParams) {
        if (configParams.mUseDhcp) {
            this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigDhcp(BaseSysNetIpConfigDhcp.Ord.YES), true);
            RadioNodeUtil.waitDefaultMs();
            return;
        }
        this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigDhcp(BaseSysNetIpConfigDhcp.Ord.NO), true);
        RadioNodeUtil.waitDefaultMs();
        configStaticIPAdresses(configParams.mStaticIPAdresses);
    }

    private void configStaticIPAdresses(StaticIPAddressesParam staticIPAdresses) {
        long ipAddress = RadioNodeUtil.getIPNumericValue(staticIPAdresses.mIPAdress);
        if (ipAddress > 0) {
            this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigAddress(Long.valueOf(ipAddress)), true);
            RadioNodeUtil.waitDefaultMs();
        }
        long gatewayAddress = RadioNodeUtil.getIPNumericValue(staticIPAdresses.mGatewayAdress);
        if (gatewayAddress > 0) {
            this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigGateway(Long.valueOf(gatewayAddress)), true);
            RadioNodeUtil.waitDefaultMs();
        }
        long dns1Address = RadioNodeUtil.getIPNumericValue(staticIPAdresses.mPrimaryDNSAdress);
        if (dns1Address > 0) {
            this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigDnsPrimary(Long.valueOf(dns1Address)), true);
            RadioNodeUtil.waitDefaultMs();
        }
        long dns2Address = RadioNodeUtil.getIPNumericValue(staticIPAdresses.mSecondaryDNSAdress);
        if (dns2Address > 0) {
            this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigDnsSecondary(Long.valueOf(dns2Address)), true);
            RadioNodeUtil.waitDefaultMs();
        }
        long subnetMask = RadioNodeUtil.getIPNumericValue(staticIPAdresses.mSubnetMask);
        if (subnetMask > 0) {
            this.mRadio.setNode((NodeInfo) new NodeSysNetIpConfigSubnetMask(Long.valueOf(subnetMask)), true);
            RadioNodeUtil.waitDefaultMs();
        }
    }

    private NodeSysRsaStatus waitForRSAKeyGenerationAndReturnStatus(int maxWaitSeconds) {
        int count = 0;
        NodeSysRsaStatus rsaStatusNode = (NodeSysRsaStatus) this.mRadio.getNodeSyncGetter(NodeSysRsaStatus.class, true).get();
        while (rsaStatusNode.getValueEnum() == BaseSysRsaStatus.Ord.GENERATION_IN_PROGRESS && count < maxWaitSeconds) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
            }
            rsaStatusNode = (NodeSysRsaStatus) this.mRadio.getNodeSyncGetter(NodeSysRsaStatus.class, true).get();
            count++;
        }
        return rsaStatusNode;
    }
}
