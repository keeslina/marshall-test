package com.frontier_silicon.components.setup.RadioNetworkConfig;

public class RadioNetworkConfigParams {
    public long mAuthType = 0;
    public EConnectionType mConnectionType = EConnectionType.Ethernet;
    public long mEncryptionType = 0;
    public long mRegionId;
    public String mSSID = "";
    public long mSelectedAPKeyId = -1;
    public StaticIPAddressesParam mStaticIPAdresses = null;
    public boolean mUseDhcp = true;
    public String mWiFiPasscode = "";
}
