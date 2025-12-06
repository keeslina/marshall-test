package com.apps_lib.multiroom.myHome;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.apps_lib.multiroom.R;
import java.util.ArrayList;

public class NavDrawerListAdapter extends BaseAdapter {
    Context mContext;
    ArrayList<NavDrawerItem> mNavDrawerItems;

    public NavDrawerListAdapter(Context context, ArrayList<NavDrawerItem> navDrawerItems) {
        this.mContext = context;
        this.mNavDrawerItems = navDrawerItems;
    }

    public int getCount() {
        return this.mNavDrawerItems.size();
    }

    public Object getItem(int position) {
        return this.mNavDrawerItems.get(position);
    }

    public long getItemId(int position) {
        return 0;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        View view;
        if (convertView == null) {
            view = ((LayoutInflater) this.mContext.getSystemService("layout_inflater")).inflate(R.layout.navigation_drawer_item, (ViewGroup) null);
        } else {
            view = convertView;
        }
        ((TextView) view.findViewById(R.id.title)).setText(this.mNavDrawerItems.get(position).mTitle);
        ((ImageView) view.findViewById(R.id.icon)).setImageResource(this.mNavDrawerItems.get(position).mIcon);
        return view;
    }
}
