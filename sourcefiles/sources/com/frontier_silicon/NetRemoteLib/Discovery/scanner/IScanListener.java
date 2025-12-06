package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner;

public interface IScanListener {
    void onScanError(IDiscoveryScanner.ScanError scanError);

    void onScanStart();
}
