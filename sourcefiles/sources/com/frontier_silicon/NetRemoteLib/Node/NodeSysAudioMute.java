package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.BaseSysAudioMute;

public class NodeSysAudioMute extends BaseSysAudioMute {
    public NodeSysAudioMute(Long value) {
        super(value);
    }

    public NodeSysAudioMute(BaseSysAudioMute.Ord value) {
        super(value);
    }

    public NodeSysAudioMute ToggleValue() {
        if (getValueEnum() == BaseSysAudioMute.Ord.MUTE) {
            return new NodeSysAudioMute(BaseSysAudioMute.Ord.NOT_MUTE);
        }
        return new NodeSysAudioMute(BaseSysAudioMute.Ord.MUTE);
    }
}
