package com.apps_lib.multiroom.setup.normalSetup;

import android.content.Context;
import android.support.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.apps_lib.multiroom.R;
import java.util.List;

public class HiddenSSIDTextAdapter extends ArrayAdapter<String> {
    public HiddenSSIDTextAdapter(Context context, int resource, List<String> objects) {
        super(context, resource, objects);
    }

    @NonNull
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView != null) {
            return convertView;
        }
        View rowView = LayoutInflater.from(getContext()).inflate(R.layout.auth_enc_list_item, (ViewGroup) null);
        ((TextView) rowView.findViewById(R.id.securityName)).setText((CharSequence) getItem(position));
        return rowView;
    }
}
