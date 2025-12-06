package com.apps_lib.multiroom.myHome.speakers;

import android.content.Context;
import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.frontier_silicon.components.multiroom.MultiroomItemModel;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class SpeakersBuilder {
    protected Context mContext;
    private boolean mDividerEnabled = false;
    protected List<SpeakerModel> mFinalListOfHomeSpeakerModels = new ArrayList();
    protected List<SpeakerModel> mMultiHomeSpeakers = new ArrayList();
    protected List<MultiroomItemModel> mMultiroomItemModels;
    protected List<SpeakerModel> mSoloHomeSpeakers = new ArrayList();

    public abstract void addOtherMultiModelsAfterHeader();

    public SpeakersBuilder(boolean dividerEnabled) {
        this.mDividerEnabled = dividerEnabled;
    }

    public List<SpeakerModel> buildHomeSpeakersFromMultiroomModels(List<MultiroomItemModel> multiroomItemModels, Context context) {
        this.mMultiroomItemModels = multiroomItemModels;
        this.mContext = context;
        putSpeakersInSoloAndMultiLists();
        generateFinalListOfHomeSpeakerModels();
        generateNameForSpeakers();
        return this.mFinalListOfHomeSpeakerModels;
    }

    private void putSpeakersInSoloAndMultiLists() {
        this.mFinalListOfHomeSpeakerModels.clear();
        this.mMultiHomeSpeakers.clear();
        this.mSoloHomeSpeakers.clear();
        for (MultiroomItemModel multiroomItemModel : this.mMultiroomItemModels) {
            if (multiroomItemModel.getIsGroupHeader()) {
                for (MultiroomDeviceModel multiroomDeviceModel : MultiroomGroupManager.getInstance().getAllDevicesForGroupId(multiroomItemModel.getGroupId())) {
                    Radio radio = multiroomDeviceModel.mRadio;
                    if (radio == null || !radio.isMissing()) {
                        SpeakerModel homeSpeakerModel = new SpeakerModel();
                        homeSpeakerModel.deviceModel = multiroomDeviceModel;
                        homeSpeakerModel.isInMultiMode = true;
                        homeSpeakerModel.type = SpeakerType.Speaker;
                        homeSpeakerModel.name = radio != null ? radio.getFriendlyName() : "";
                        this.mMultiHomeSpeakers.add(homeSpeakerModel);
                    }
                }
            } else {
                String udn = null;
                Radio radio2 = multiroomItemModel.getRadio();
                if (radio2 != null && !radio2.isMissing()) {
                    udn = radio2.getUDN();
                }
                if (!TextUtils.isEmpty(udn)) {
                    MultiroomDeviceModel multiroomDeviceModel2 = MultiroomGroupManager.getInstance().getDeviceByUdn(udn);
                    if (multiroomDeviceModel2 == null) {
                        FsLogger.log("SpeakersBuilder: MultiroomDeviceModel was not found", LogLevel.Warning);
                    } else {
                        SpeakerModel homeSpeakerModel2 = new SpeakerModel();
                        homeSpeakerModel2.deviceModel = multiroomDeviceModel2;
                        homeSpeakerModel2.isInMultiMode = false;
                        homeSpeakerModel2.type = SpeakerType.Speaker;
                        this.mSoloHomeSpeakers.add(homeSpeakerModel2);
                    }
                }
            }
        }
        sortList(this.mMultiHomeSpeakers);
        sortList(this.mSoloHomeSpeakers);
    }

    private void generateFinalListOfHomeSpeakerModels() {
        if (this.mMultiHomeSpeakers.size() > 0) {
            addOtherMultiModelsAfterHeader();
            this.mFinalListOfHomeSpeakerModels.addAll(this.mMultiHomeSpeakers);
            if (this.mDividerEnabled && this.mSoloHomeSpeakers.size() > 0) {
                addDividerModel();
            }
        }
        if (this.mSoloHomeSpeakers.size() > 0) {
            this.mFinalListOfHomeSpeakerModels.addAll(this.mSoloHomeSpeakers);
        }
    }

    private void addDividerModel() {
        SpeakerModel dividerModel = new SpeakerModel();
        dividerModel.type = SpeakerType.Divider;
        this.mFinalListOfHomeSpeakerModels.add(dividerModel);
    }

    private void sortList(List<SpeakerModel> list) {
        Collections.sort(list);
    }

    public List<SpeakerModel> switchSpeakerBetweenSoloMultiAndReturnFakeList(SpeakerModel speakerModel, boolean isChecked) {
        if (this.mFinalListOfHomeSpeakerModels.size() != 0) {
            this.mFinalListOfHomeSpeakerModels.clear();
        }
        SpeakerModel speakerModel1 = null;
        if (isChecked) {
            for (SpeakerModel s : this.mSoloHomeSpeakers) {
                if (s.deviceModel.equals(speakerModel.deviceModel)) {
                    speakerModel1 = s;
                }
            }
            this.mSoloHomeSpeakers.remove(speakerModel1);
            if (!this.mMultiHomeSpeakers.contains(speakerModel)) {
                this.mMultiHomeSpeakers.add(speakerModel);
            }
        } else {
            for (SpeakerModel s2 : this.mMultiHomeSpeakers) {
                if (s2.deviceModel.equals(speakerModel.deviceModel)) {
                    speakerModel1 = s2;
                }
            }
            this.mMultiHomeSpeakers.remove(speakerModel1);
            if (!this.mSoloHomeSpeakers.contains(speakerModel)) {
                this.mSoloHomeSpeakers.add(speakerModel);
            }
        }
        sortList(this.mSoloHomeSpeakers);
        sortList(this.mMultiHomeSpeakers);
        generateFinalListOfHomeSpeakerModels();
        return this.mFinalListOfHomeSpeakerModels;
    }

    private void generateNameForSpeakers() {
        List<SpeakerModel> allTheSpeakers = new ArrayList<>();
        allTheSpeakers.addAll(this.mMultiHomeSpeakers);
        allTheSpeakers.addAll(this.mSoloHomeSpeakers);
        SpeakerNameManager.getInstance().generateNameForModelList(allTheSpeakers);
    }
}
