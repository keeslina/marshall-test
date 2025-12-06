package com.apps_lib.multiroom.presets.spotify;

import android.text.TextUtils;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import org.json.JSONException;
import org.json.JSONObject;

public class SpotifyUserModel {
    public String displayName;
    public ProductType productType;
    public String userId;

    public enum ProductType {
        Premium,
        Free,
        Open
    }

    public String getAccountName() {
        if (!TextUtils.isEmpty(this.displayName)) {
            return this.displayName;
        }
        return this.userId;
    }

    public boolean hasUserPremiumAccount() {
        if (this.productType == null || !this.productType.equals(ProductType.Premium)) {
            return false;
        }
        return true;
    }

    public boolean parseUserResponse(String response) {
        try {
            JSONObject jsonResp = new JSONObject(response);
            this.userId = jsonResp.getString("id");
            this.displayName = jsonResp.getString("display_name");
            this.displayName = this.displayName.contentEquals("null") ? null : this.displayName;
            String productTypeString = jsonResp.getString("product");
            if (!TextUtils.isEmpty(productTypeString)) {
                if (productTypeString.contentEquals("premium")) {
                    this.productType = ProductType.Premium;
                } else if (productTypeString.contentEquals("free")) {
                    this.productType = ProductType.Free;
                } else if (productTypeString.contentEquals("open")) {
                    this.productType = ProductType.Open;
                }
            }
            return true;
        } catch (JSONException e) {
            FsLogger.log(e.getMessage(), LogLevel.Error);
            ThrowableExtension.printStackTrace(e);
            return false;
        }
    }
}
