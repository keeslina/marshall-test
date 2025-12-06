package com.apps_lib.multiroom.setup.dateTimeConfig;

import android.os.AsyncTask;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsUtcSettingsList;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsClockSourceList;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsUtcSettingsList;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import java.util.ArrayList;
import java.util.List;

public class GetDateTimeIsSupportedTask extends AsyncTask<Void, Integer, Boolean> {
    private List<IDateTimeCapsListener> mListeners = new ArrayList();
    private Radio mRadio;
    /* access modifiers changed from: private */
    public List<BaseSysCapsUtcSettingsList.ListItem> mUTCList;

    public GetDateTimeIsSupportedTask(Radio radio, IDateTimeCapsListener dateTimeCapsListener) {
        setInterfaceListener(dateTimeCapsListener);
        this.mRadio = radio;
    }

    /* access modifiers changed from: protected */
    public Boolean doInBackground(Void... params) {
        boolean isDateTimeSupported = false;
        if (this.mRadio != null) {
            NodeSysCapsClockSourceList clockSourceList = (NodeSysCapsClockSourceList) this.mRadio.getNodeSyncGetter(NodeSysCapsClockSourceList.class, true).get();
            RadioNodeUtil.getListNodeItems(this.mRadio, NodeSysCapsUtcSettingsList.class, true, new IListNodeListener<NodeListItem>() {
                public void onListNodeResult(List resultList, boolean isListComplete) {
                    List unused = GetDateTimeIsSupportedTask.this.mUTCList = resultList;
                }
            });
            if (clockSourceList != null) {
                notifyOnDateTimeCapsUpdated(clockSourceList, this.mUTCList);
                isDateTimeSupported = true;
            }
        }
        return Boolean.valueOf(isDateTimeSupported);
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(Boolean dateTimeIsSupported) {
        notifyOnDateTimeSupported(dateTimeIsSupported);
        this.mListeners.clear();
        this.mRadio = null;
        SetupManager.getInstance().removeDateAndTimeIsSupportedTask();
    }

    private void notifyOnDateTimeSupported(Boolean dateTimeIsSupported) {
        for (int i = 0; i < this.mListeners.size(); i++) {
            this.mListeners.get(i).onDateTimeSupportUpdate(dateTimeIsSupported.booleanValue());
        }
    }

    private void notifyOnDateTimeCapsUpdated(NodeSysCapsClockSourceList clockSourceList, List<BaseSysCapsUtcSettingsList.ListItem> utcTimeZoneList) {
        for (int i = 0; i < this.mListeners.size(); i++) {
            this.mListeners.get(i).onDateTimeCapsUpdate(clockSourceList, utcTimeZoneList);
        }
    }

    public void setInterfaceListener(IDateTimeCapsListener dateTimeCapsListener) {
        if (dateTimeCapsListener != null) {
            this.mListeners.add(dateTimeCapsListener);
        }
    }
}
