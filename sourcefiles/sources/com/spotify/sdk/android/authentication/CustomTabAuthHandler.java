package com.spotify.sdk.android.authentication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.support.customtabs.CustomTabsIntent;
import android.util.Log;
import com.spotify.sdk.android.authentication.AuthenticationHandler;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CustomTabAuthHandler implements AuthenticationHandler {
    private static final String ACTION_CUSTOM_TABS_CONNECTION = "android.support.customtabs.action.CustomTabsService";
    private static final Set<String> CHROME_PACKAGES = new HashSet(Arrays.asList(new String[]{"com.android.chrome", "com.chrome.beta", "com.chrome.dev", "com.google.android.apps.chrome"}));
    private static final int SPOTIFY_GREEN = Color.rgb(30, 215, 96);
    private static final String TAG = CustomTabAuthHandler.class.getSimpleName();

    public boolean start(Activity contextActivity, AuthenticationRequest request) {
        String packageName = getChromePackageName(contextActivity);
        if (packageName == null || !hasCustomTabRedirectActivity(contextActivity, request.getRedirectUri())) {
            return false;
        }
        CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
        builder.setToolbarColor(SPOTIFY_GREEN);
        CustomTabsIntent customTabsIntent = builder.build();
        customTabsIntent.intent.setPackage(packageName);
        customTabsIntent.launchUrl(contextActivity, request.toUri());
        return true;
    }

    public void stop() {
        Log.d(TAG, "stop");
    }

    public void setOnCompleteListener(AuthenticationHandler.OnCompleteListener listener) {
    }

    private String getChromePackageName(Context context) {
        List<ResolveInfo> servicesSupportingCustomTabs = context.getPackageManager().queryIntentServices(new Intent(ACTION_CUSTOM_TABS_CONNECTION), 0);
        if (servicesSupportingCustomTabs != null) {
            for (ResolveInfo resolveInfo : servicesSupportingCustomTabs) {
                if (CHROME_PACKAGES.contains(resolveInfo.serviceInfo.packageName)) {
                    return resolveInfo.serviceInfo.packageName;
                }
            }
        }
        return null;
    }

    private boolean hasCustomTabRedirectActivity(Context context, String redirectUri) {
        PackageManager pm = context.getPackageManager();
        Intent intent = new Intent();
        intent.setAction("android.intent.action.VIEW");
        intent.addCategory("android.intent.category.DEFAULT");
        intent.addCategory("android.intent.category.BROWSABLE");
        intent.setData(Uri.parse(redirectUri));
        List<ResolveInfo> infos = pm.queryIntentActivities(intent, 64);
        if (infos == null || infos.size() != 1) {
            return false;
        }
        return WebAuthResultActivity.class.getName().equals(infos.get(0).activityInfo.name);
    }
}
