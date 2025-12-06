package com.apps_lib.multiroom.myHome;

public class HomeRefreshManager {
    private static boolean mIsManuallyRefresh = false;

    public static boolean isIsManuallyRefresh() {
        return mIsManuallyRefresh;
    }

    public static void setIsManuallyRefresh(boolean isManuallyRefresh) {
        mIsManuallyRefresh = isManuallyRefresh;
    }
}
