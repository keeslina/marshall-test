package com.apps_lib.multiroom.myHome;

import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;

public class SpeakerSelectedEvent {
    public final EventType eventType;
    public final MultiroomDeviceModel multiroomDeviceModel;

    public enum EventType {
        SPEAKER_CONNECT_TO_CONTROL,
        SPEAKER_CONNECT_TO_SHOW_SETTINGS
    }

    public SpeakerSelectedEvent(MultiroomDeviceModel multiroomDeviceModel2) {
        this.multiroomDeviceModel = multiroomDeviceModel2;
        this.eventType = EventType.SPEAKER_CONNECT_TO_CONTROL;
    }

    public SpeakerSelectedEvent(MultiroomDeviceModel multiroomDeviceModel2, EventType type) {
        this.multiroomDeviceModel = multiroomDeviceModel2;
        this.eventType = type;
    }
}
