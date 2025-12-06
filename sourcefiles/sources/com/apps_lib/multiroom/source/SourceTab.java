package com.apps_lib.multiroom.source;

import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;

public enum SourceTab {
    PresetTab,
    AuxinTab,
    RCATab,
    BluetoothTab,
    CloudTab;

    public static int getValue(SourceTab tab) {
        switch (tab) {
            case PresetTab:
                return 0;
            case CloudTab:
                return -1;
            case BluetoothTab:
                return -2;
            case RCATab:
                return isRCAPresent() ? -3 : 0;
            case AuxinTab:
                if (isRCAPresent()) {
                    return -4;
                }
                return -3;
            default:
                return -1;
        }
    }

    private static boolean isRCAPresent() {
        NodeSysCapsValidModes modes = SourcesManager.getInstance().getSpeakerModes();
        if (modes == null) {
            return false;
        }
        return modes.containsMode(NodeSysCapsValidModes.Mode.RCA).booleanValue();
    }
}
