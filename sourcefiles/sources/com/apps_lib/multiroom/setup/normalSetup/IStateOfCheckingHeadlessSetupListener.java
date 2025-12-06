package com.apps_lib.multiroom.setup.normalSetup;

public interface IStateOfCheckingHeadlessSetupListener {
    void onProgress(int i);

    void onStateOfCheckingHeadlessSetupChanged(EStateOfCheckingHeadlessSetup eStateOfCheckingHeadlessSetup);
}
