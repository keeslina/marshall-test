package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;

interface IFsapiLocationRetrieverListener {
    void onFsapiLocationRetrieved(DeviceRecord deviceRecord);
}
