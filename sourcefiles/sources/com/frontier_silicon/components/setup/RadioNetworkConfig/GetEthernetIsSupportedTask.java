package com.frontier_silicon.components.setup.RadioNetworkConfig;

import android.os.AsyncTask;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWiredInterfaceEnable;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import java.util.ArrayList;
import java.util.List;

public class GetEthernetIsSupportedTask extends AsyncTask<Void, Integer, Boolean> {
    private List<IGetEthernetIsSupportedListener> mListeners = new ArrayList();
    private Radio mRadio;

    public GetEthernetIsSupportedTask(Radio radio, IGetEthernetIsSupportedListener listener) {
        setInterfaceListener(listener);
        this.mRadio = radio;
    }

    /* access modifiers changed from: protected */
    public Boolean doInBackground(Void... params) {
        boolean z = true;
        if (this.mRadio == null) {
            return true;
        }
        if (((NodeSysNetWiredInterfaceEnable) this.mRadio.getNodeSyncGetter(NodeSysNetWiredInterfaceEnable.class).get()) == null) {
            z = false;
        }
        return Boolean.valueOf(z);
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(Boolean isEthernetSupported) {
        notifyListeners(isEthernetSupported);
        this.mListeners.clear();
        this.mRadio = null;
    }

    private void notifyListeners(Boolean isEthernetSupported) {
        for (IGetEthernetIsSupportedListener listener : this.mListeners) {
            listener.onEthernetSupported(isEthernetSupported.booleanValue());
        }
    }

    public void setInterfaceListener(IGetEthernetIsSupportedListener interfaceListener) {
        if (interfaceListener != null) {
            this.mListeners.add(interfaceListener);
        }
    }
}
