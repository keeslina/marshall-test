package com.frontier_silicon.NetRemoteLib.Discovery.ping;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public interface IPingRadioListener {
    void onPingResult(Radio radio, boolean z);
}
