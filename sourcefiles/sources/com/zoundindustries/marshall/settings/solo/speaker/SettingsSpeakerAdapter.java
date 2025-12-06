package com.zoundindustries.marshall.settings.solo.speaker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.apps_lib.multiroom.settings.solo.speaker.SpeakerSettingModel;
import com.zoundindustries.marshall.R;
import java.util.List;

public class SettingsSpeakerAdapter extends ArrayAdapter<SpeakerSettingModel> {
    private int mLayoutId;

    public SettingsSpeakerAdapter(Context context, int resource, List<SpeakerSettingModel> objects) {
        super(context, resource, objects);
        this.mLayoutId = resource;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        Context context = getContext();
        SpeakerSettingModel settingModel = (SpeakerSettingModel) getItem(position);
        if (v == null) {
            v = ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(this.mLayoutId, (ViewGroup) null);
        }
        ((TextView) v.findViewById(R.id.settingTextView)).setText(settingModel.name);
        return v;
    }
}
