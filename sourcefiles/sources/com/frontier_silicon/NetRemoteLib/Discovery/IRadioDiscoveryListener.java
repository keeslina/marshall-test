package com.frontier_silicon.NetRemoteLib.Discovery;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public interface IRadioDiscoveryListener {
    void onRadioFound(Radio radio);

    void onRadioLost(Radio radio);

    void onRadioUpdated(Radio radio);
}
