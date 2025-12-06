package com.apps_lib.multiroom.volume;

import android.databinding.ObservableBoolean;
import android.databinding.ObservableInt;

public class VolumeModel {
    public ObservableBoolean muted = new ObservableBoolean(false);
    public ObservableInt steps = new ObservableInt(33);
    public boolean stepsRetrieved = false;
    public ObservableInt value = new ObservableInt(0);
}
