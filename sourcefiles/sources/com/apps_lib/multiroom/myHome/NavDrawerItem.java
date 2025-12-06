package com.apps_lib.multiroom.myHome;

import java.util.Locale;

public class NavDrawerItem {
    public int mIcon;
    public String mTitle;

    public NavDrawerItem(String title, int icon) {
        capitalizeFirstLetterOfEachWord(title);
        this.mIcon = icon;
    }

    private void capitalizeFirstLetterOfEachWord(String title) {
        String[] stringArray = title.toLowerCase(Locale.getDefault()).split(" ");
        StringBuilder builder = new StringBuilder();
        for (String s : stringArray) {
            builder.append((s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1)) + " ");
        }
        this.mTitle = builder.toString();
    }
}
