package com.apps_lib.multiroom.myHome.speakers;

import com.apps_lib.multiroom.speakerImages.ESpeakerModelType;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SpeakerNameManager {
    private static SpeakerNameManager INSTANCE;
    private Map<ESpeakerModelType, Value> mSpeakerNameInventory = new HashMap();

    public static SpeakerNameManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new SpeakerNameManager();
        }
        return INSTANCE;
    }

    private SpeakerNameManager() {
    }

    public void generateNameForModelList(List<SpeakerModel> speakerModels) {
        Collections.sort(speakerModels);
        for (SpeakerModel speakerModel : speakerModels) {
            register(SpeakerManager.getInstance().getSpeakerModelFromModelName(speakerModel.deviceModel.mRadio.getModelName()), speakerModel.deviceModel.mRadio.getUDN(), speakerModel.deviceModel.mRadio.getFriendlyName());
        }
    }

    public String generateNameForDevice(ESpeakerModelType speakerModelType, String key, String friendlyName) {
        register(speakerModelType, key, friendlyName);
        return (String) this.mSpeakerNameInventory.get(speakerModelType).mMapOfInternalFriendlyNames.get(key);
    }

    public String getNameForRadio(Radio radio) {
        Value registry = this.mSpeakerNameInventory.get(SpeakerManager.getInstance().getSpeakerModelFromModelName(radio.getModelName()));
        if (registry != null) {
            return (String) registry.mMapOfInternalFriendlyNames.get(radio.getUDN());
        }
        return null;
    }

    public void updateNameForRadio(Radio radio) {
        register(SpeakerManager.getInstance().getSpeakerModelFromModelName(radio.getModelName()), radio.getUDN(), radio.getFriendlyName());
    }

    private void register(ESpeakerModelType speakerModelType, String key, String friendlyName) {
        Value inventory = this.mSpeakerNameInventory.get(speakerModelType);
        if (inventory == null) {
            inventory = new Value();
        }
        inventory.generateEntry(key, friendlyName);
        this.mSpeakerNameInventory.put(speakerModelType, inventory);
    }

    private class Value {
        private Map<String, Integer> mMapOfFriendlyNameCounters;
        /* access modifiers changed from: private */
        public Map<String, String> mMapOfInternalFriendlyNames;
        private List<String> mlistOfExistingNames;

        private Value() {
            this.mMapOfInternalFriendlyNames = new HashMap();
            this.mMapOfFriendlyNameCounters = new HashMap();
            this.mlistOfExistingNames = new ArrayList();
        }

        /* access modifiers changed from: private */
        public void generateEntry(String key, String radioName) {
            if (this.mMapOfFriendlyNameCounters.containsKey(radioName) && !this.mMapOfInternalFriendlyNames.containsKey(key)) {
                Integer counterObject = this.mMapOfFriendlyNameCounters.get(radioName);
                Integer counterObject2 = Integer.valueOf(counterObject.intValue() + 1);
                String internalName = generateName(radioName, counterObject);
                this.mMapOfInternalFriendlyNames.put(key, internalName);
                this.mMapOfFriendlyNameCounters.put(radioName, counterObject2);
                this.mlistOfExistingNames.add(internalName);
            } else if (!this.mMapOfInternalFriendlyNames.containsKey(key)) {
                this.mMapOfInternalFriendlyNames.put(key, radioName);
                this.mMapOfFriendlyNameCounters.put(radioName, 2);
                this.mlistOfExistingNames.add(radioName);
            } else if (this.mMapOfInternalFriendlyNames.containsKey(key)) {
                this.mlistOfExistingNames.remove(this.mMapOfInternalFriendlyNames.get(key));
                Integer counterObject3 = this.mMapOfFriendlyNameCounters.get(radioName);
                if (counterObject3 == null) {
                    counterObject3 = 2;
                }
                if (!this.mlistOfExistingNames.contains(radioName)) {
                    this.mMapOfInternalFriendlyNames.put(key, radioName);
                    this.mlistOfExistingNames.add(radioName);
                    return;
                }
                int i = 2;
                while (true) {
                    if (i > counterObject3.intValue()) {
                        break;
                    }
                    int i2 = i + 1;
                    String possibleInternalFriendlyName = generateName(radioName, Integer.valueOf(i));
                    if (!this.mlistOfExistingNames.contains(possibleInternalFriendlyName)) {
                        this.mlistOfExistingNames.add(possibleInternalFriendlyName);
                        this.mMapOfInternalFriendlyNames.put(key, possibleInternalFriendlyName);
                        i = i2;
                        break;
                    }
                    i = i2;
                }
                if (i == counterObject3.intValue()) {
                    Integer counterObject4 = Integer.valueOf(counterObject3.intValue() + 1);
                    this.mMapOfFriendlyNameCounters.remove(radioName);
                    this.mMapOfFriendlyNameCounters.put(radioName, counterObject4);
                }
            }
        }

        private String generateName(String radioName, Integer counterObject) {
            return radioName + " (" + counterObject + ")";
        }
    }
}
