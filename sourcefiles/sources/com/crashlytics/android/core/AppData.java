package com.crashlytics.android.core;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import io.fabric.sdk.android.services.common.IdManager;

class AppData {
    public final String apiKey;
    public final String buildId;
    public final String installerPackageName;
    public final String packageName;
    public final String versionCode;
    public final String versionName;

    public static AppData create(Context context, IdManager idManager, String apiKey2, String buildId2) throws PackageManager.NameNotFoundException {
        String packageName2 = context.getPackageName();
        String installerPackageName2 = idManager.getInstallerPackageName();
        PackageInfo packageInfo = context.getPackageManager().getPackageInfo(packageName2, 0);
        return new AppData(apiKey2, buildId2, installerPackageName2, packageName2, Integer.toString(packageInfo.versionCode), packageInfo.versionName == null ? IdManager.DEFAULT_VERSION_NAME : packageInfo.versionName);
    }

    AppData(String apiKey2, String buildId2, String installerPackageName2, String packageName2, String versionCode2, String versionName2) {
        this.apiKey = apiKey2;
        this.buildId = buildId2;
        this.installerPackageName = installerPackageName2;
        this.packageName = packageName2;
        this.versionCode = versionCode2;
        this.versionName = versionName2;
    }
}
