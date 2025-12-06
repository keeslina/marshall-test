package com.apps_lib.multiroom.setup.normalSetup;

import android.os.AsyncTask;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import java.util.ArrayList;
import java.util.List;

class GetRadioFriendlyNameTask extends AsyncTask<Void, Integer, String> {
    private List<SetupManager.IGetFriendlyNameAsync> mGetFriendlyNameInterfaces = new ArrayList();

    GetRadioFriendlyNameTask(SetupManager.IGetFriendlyNameAsync getFriendlyNameInterface) {
        setInterfaceListener(getFriendlyNameInterface);
    }

    /* access modifiers changed from: protected */
    public String doInBackground(Void... params) {
        return getRadioFriendlyNameFromDeviceSync();
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(String friendlyName) {
        SetupManager.getInstance().setFriendlyName(friendlyName);
        for (int i = 0; i < this.mGetFriendlyNameInterfaces.size(); i++) {
            this.mGetFriendlyNameInterfaces.get(i).onFriendlyNameRetrieved(friendlyName);
        }
        this.mGetFriendlyNameInterfaces.clear();
        SetupManager.getInstance().removeFriendlyNameTask();
    }

    /* access modifiers changed from: package-private */
    public void setInterfaceListener(SetupManager.IGetFriendlyNameAsync getFriendlyNameInterface) {
        if (getFriendlyNameInterface != null) {
            this.mGetFriendlyNameInterfaces.add(getFriendlyNameInterface);
        }
    }

    /* access modifiers changed from: package-private */
    public String getRadioFriendlyNameFromDeviceSync() {
        NodeSysInfoFriendlyName nameNode;
        Radio radio = SetupManager.getInstance().getCurrentRadio();
        if (radio == null || (nameNode = (NodeSysInfoFriendlyName) radio.getNodeSyncGetter(NodeSysInfoFriendlyName.class, true).get()) == null) {
            return "";
        }
        return nameNode.getValue();
    }
}
