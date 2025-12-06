package com.zoundindustries.marshall.setup.normalSetup;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.apps_lib.multiroom.myHome.speakers.SpeakerNameManager;
import com.apps_lib.multiroom.setup.normalSetup.AccessPointModel;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.ESpeakerModelType;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.myHome.HomeSpeakersMediator;
import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.util.ArrayList;
import java.util.List;

public class AccessPointsArrayAdapter extends ArrayAdapter<AccessPointModel> {
    private Context mContext = null;
    private int mLayoutId;
    private List<Radio> mRadioList = new ArrayList();

    public AccessPointsArrayAdapter(Context context, int resource, List<AccessPointModel> objects) {
        super(context, resource, objects);
        this.mContext = context;
        this.mLayoutId = resource;
        this.mRadioList.addAll(HomeSpeakersMediator.mNotConfiguredRadios);
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null || view.getTag() == null) {
            view = ((LayoutInflater) this.mContext.getSystemService("layout_inflater")).inflate(this.mLayoutId, (ViewGroup) null);
        }
        if (position < super.getCount()) {
            return handleAccessPointModel(position, view);
        }
        if (this.mRadioList.size() > 0) {
            return handleRadio(position - super.getCount(), view);
        }
        return view;
    }

    private View handleRadio(int position, View view) {
        ESpeakerModelType speakerModelType;
        Radio radio = this.mRadioList.get(position);
        TextView tv1 = (TextView) view.findViewById(R.id.text1);
        TextView tv3 = (TextView) view.findViewById(R.id.text3);
        ((ImageView) view.findViewById(R.id.imageSpeaker)).setImageResource(SpeakerManager.getInstance().getImageIdForSSID(radio.getModelName(), ESpeakerImageSizeType.Home));
        SpeakerNameManager speakerNameManager = SpeakerNameManager.getInstance();
        if (SpeakerManager.getInstance().getSpeakerModelFromSSID(radio.getModelName()) != ESpeakerModelType.Unknown) {
            speakerModelType = SpeakerManager.getInstance().getSpeakerModelFromSSID(radio.getModelName());
        } else {
            speakerModelType = SpeakerManager.getInstance().getSpeakerModelFromSSID(radio.getModelName());
        }
        tv1.setText(speakerNameManager.generateNameForDevice(speakerModelType, radio.getUDN(), radio.getFriendlyName() != null ? radio.getFriendlyName() : getRadioNameAndMac(radio.getSessionId())));
        tv3.setText(this.mContext.getResources().getString(R.string.setup_connected));
        ((ProgressBar) view.findViewById(R.id.progressBarConnecting)).setVisibility(8);
        ((ImageView) view.findViewById(R.id.radioSelectedImageView)).setVisibility(8);
        view.setTag(radio);
        return view;
    }

    private View handleAccessPointModel(int position, View view) {
        AccessPointModel device = (AccessPointModel) getItem(position);
        ScanResult scanResult = device.getScanResult();
        TextView tv1 = (TextView) view.findViewById(R.id.text1);
        TextView tv3 = (TextView) view.findViewById(R.id.text3);
        ((ImageView) view.findViewById(R.id.imageSpeaker)).setImageResource(SpeakerManager.getInstance().getImageIdForSSID(scanResult.SSID, ESpeakerImageSizeType.Home));
        SpeakerNameManager speakerNameManager = SpeakerNameManager.getInstance();
        if (SpeakerManager.getInstance().getSpeakerModelFromSSID(scanResult.SSID) != ESpeakerModelType.Unknown) {
            tv1.setText(speakerNameManager.generateNameForDevice(SpeakerManager.getInstance().getSpeakerModelFromSSID(scanResult.SSID), scanResult.SSID, device.getSpeakerName() != null ? device.getSpeakerName() : getRadioNameAndMac(scanResult.SSID)));
        } else {
            tv1.setText(speakerNameManager.generateNameForDevice(SpeakerManager.getInstance().getSpeakerModelFromSSID(scanResult.SSID), scanResult.SSID, device.getSpeakerName() != null ? device.getSpeakerName() : scanResult.SSID));
        }
        tv3.setText(this.mContext.getResources().getString(R.string.setup_connect_to_wi_fi));
        ((ProgressBar) view.findViewById(R.id.progressBarConnecting)).setVisibility(SetupManager.getInstance().isConnecting(scanResult) ? 0 : 8);
        ((ImageView) view.findViewById(R.id.radioSelectedImageView)).setVisibility(SetupManager.getInstance().isConnectedToRadio() && SetupManager.getInstance().isConnectedToGivenAP(scanResult) ? 0 : 8);
        view.setTag(device);
        return view;
    }

    public int getCount() {
        return super.getCount() + this.mRadioList.size();
    }

    private String getRadioNameAndMac(String radioFullName) {
        String[] radioName = radioFullName.split(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR);
        return radioName[0] + " " + radioName[radioName.length - 1];
    }

    public final int getAccessPointCount() {
        return super.getCount();
    }

    public final int getRadioCount() {
        return this.mRadioList.size();
    }

    public final Radio getRadioForIndex(int index) {
        return this.mRadioList.get(index - super.getCount());
    }
}
