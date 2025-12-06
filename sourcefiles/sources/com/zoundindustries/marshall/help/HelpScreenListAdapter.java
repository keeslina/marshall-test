package com.zoundindustries.marshall.help;

import android.content.Context;
import android.support.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class HelpScreenListAdapter extends ArrayAdapter<String> {
    public HelpScreenListAdapter(Context context, int resource, String[] array) {
        super(context, resource, array);
    }

    @NonNull
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view != null) {
            return view;
        }
        View view2 = LayoutInflater.from(getContext()).inflate(R.layout.list_item_help_screen, (ViewGroup) null);
        ((TextView) view2.findViewById(R.id.titleTextView)).setText((CharSequence) getItem(position));
        return view2;
    }
}
