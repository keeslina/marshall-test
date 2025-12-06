package com.frontier_silicon.NetRemoteLib.utils;

import android.text.TextUtils;

public class VendorIDsUtil {
    public static boolean isInVendorIDsList(String vendorID, String[] vendorsIdList) {
        if (TextUtils.isEmpty(vendorID)) {
            return false;
        }
        for (String validVendorID : vendorsIdList) {
            if (validVendorID.contains(vendorID)) {
                return true;
            }
        }
        return false;
    }
}
