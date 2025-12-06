package com.apps_lib.multiroom.presets.ir;

import android.app.Activity;
import com.apps_lib.multiroom.presets.IPresetsRetrieverListener;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.setup.presets.DefaultIRPresetListCreatorTask;
import com.frontier_silicon.components.common.TaskHelper;
import java.util.List;

public class IRPresetsProvider {
    private static IRPresetsProvider mInstance;

    public static IRPresetsProvider getInstance() {
        if (mInstance == null) {
            mInstance = new IRPresetsProvider();
        }
        return mInstance;
    }

    private IRPresetsProvider() {
    }

    public void retrieveIRPresetListForUpload(final IPresetsRetrieverListener listener, Activity activity) {
        TaskHelper.execute(new DefaultIRPresetListCreatorTask(activity, new DefaultIRPresetListCreatorTask.IPresetListReadyCallback() {
            public void onIRPresetListReady(List<PresetItemModel> presetItemModelList) {
                listener.onPresetsRetrieved(presetItemModelList);
            }

            public void onIRPresetReady(PresetItemModel presetItemModel) {
            }
        }, true));
    }
}
