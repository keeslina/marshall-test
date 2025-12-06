package com.apps_lib.multiroom.nowPlaying;

import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;

public class ModeChangedEvent {
    public NodeSysMode modeNode;

    public ModeChangedEvent(NodeSysMode modeNode2) {
        this.modeNode = modeNode2;
    }
}
