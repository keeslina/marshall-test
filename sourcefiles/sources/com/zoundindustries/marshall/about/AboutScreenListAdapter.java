package com.zoundindustries.marshall.about;

import android.content.Context;
import android.support.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import java.util.List;

public class AboutScreenListAdapter extends ArrayAdapter<String> {
    public AboutScreenListAdapter(Context context, int resource, List<String> objects) {
        super(context, resource, objects);
    }

    @NonNull
    public View getView(int position, View convertView, ViewGroup parent) {
        View rowView;
        if (convertView == null) {
            rowView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_about_screen, (ViewGroup) null);
        } else {
            rowView = convertView;
        }
        ((TextView) rowView.findViewById(R.id.titleTextView)).setText((CharSequence) getItem(position));
        return rowView;
    }
}
