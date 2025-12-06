package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import java.util.List;

public interface IScanOnDemandListener {
    void onScanResults(List<Radio> list);
}
