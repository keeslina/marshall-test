package com.apps_lib.multiroom;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.factory.EHomeFragmentTag;
import com.apps_lib.multiroom.myHome.IFragmentSwitcher;
import com.apps_lib.multiroom.myHome.SpeakersDiscoveryManager;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.apps_lib.multiroom.util.ScreenshootManager;
import com.apps_lib.multiroom.webview.EmbeddedWebViewActivity;

public class NavigationHelper {
    public static final String CONNECTION_LOST_ARG = "ConnectionLost";
    public static final String EXTERNAL_SPOTIFY_LINKING = "EXTERNAL_SPOTIFY_LINKING";
    public static final String RADIO_UDN_ARG = "radioUDN";

    public enum AnimationType {
        Normal,
        SlideToLeft,
        SlideToRight,
        SlideUp,
        SlideDown
    }

    public static void goToHome(Activity activity) {
        if (activity != null && activity.getClass() != ActivityFactory.getActivityFactory().getHomeActivity()) {
            activity.startActivity(new Intent(activity, ActivityFactory.getActivityFactory().getHomeActivity()));
            activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        }
    }

    public static void goToHomeAndClearActivityStack(Activity activity) {
        if (activity != null && activity.getClass() != ActivityFactory.getActivityFactory().getHomeActivity()) {
            Intent mainActivityIntent = new Intent(activity, ActivityFactory.getActivityFactory().getHomeActivity());
            mainActivityIntent.setFlags(268468224);
            activity.startActivity(mainActivityIntent);
            activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        }
    }

    public static void goToActivity(Activity currentActivity, Class<?> cls, AnimationType animationType) {
        goToActivity(currentActivity, cls, animationType, false, (Bundle) null);
    }

    public static void goToActivity(Activity currentActivity, Class<?> cls, AnimationType animationType, boolean forgetCurrentActivity) {
        goToActivity(currentActivity, cls, animationType, forgetCurrentActivity, (Bundle) null);
    }

    public static void goToActivity(Activity currentActivity, Class<?> cls, AnimationType animationType, boolean forgetCurrentActivity, Bundle bundle) {
        if (currentActivity != null && currentActivity.getClass() != cls) {
            Intent mainActivityIntent = new Intent(currentActivity, cls);
            if (bundle != null) {
                mainActivityIntent.putExtras(bundle);
            }
            currentActivity.startActivity(mainActivityIntent);
            setTransition(currentActivity, animationType);
            if (forgetCurrentActivity) {
                currentActivity.finish();
            }
        }
    }

    public static void goToActivityForResult(Activity currentActivity, Class<?> cls, AnimationType animationType, Bundle bundle, int requestCode) {
        if (currentActivity != null && currentActivity.getClass() != cls) {
            Intent mainActivityIntent = new Intent(currentActivity, cls);
            if (bundle != null) {
                mainActivityIntent.putExtras(bundle);
            }
            setTransition(currentActivity, animationType);
            currentActivity.startActivityForResult(mainActivityIntent, requestCode);
        }
    }

    public static void goToActivityClearingCurrentStack(Activity currentActivity, Class<?> cls, AnimationType animationType) {
        Intent intent = new Intent(currentActivity, cls);
        intent.setFlags(268468224);
        setTransition(currentActivity, animationType);
        currentActivity.startActivity(intent);
    }

    public static void goToFragment(Activity currentActivity, EHomeFragmentTag fragmentTag) {
        if (currentActivity != null) {
            ((IFragmentSwitcher) currentActivity).switchFragment(fragmentTag);
        }
    }

    public static void startSetupActivity(Activity activity) {
        SetupManager.getInstance().saveCurrentWiFiNetworkId();
        goToActivity(activity, ActivityFactory.getActivityFactory().getSetupActivity(), AnimationType.SlideToLeft);
    }

    public static void goToHomeAndReconnectToInitialWiFi(Activity activity) {
        SpeakersDiscoveryManager.getInstance().tryStartDiscovery();
        SetupManager.getInstance().cleanNetRemote();
        SetupManager.getInstance().tryReconnectToInitialWiFiNetwork();
        goToHomeAndClearActivityStack(activity);
    }

    public static void goToVolumeActivity(Activity activity) {
        ScreenshootManager.prepareScreenshootBackground(activity);
        goToActivity(activity, ActivityFactory.getActivityFactory().getVolumeActivity(), AnimationType.SlideDown);
    }

    public static void openLink(Activity currentActivity, String url, AnimationType animationType) {
        currentActivity.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));
        setTransition(currentActivity, animationType);
    }

    public static void openWebViewActivityForURL(Activity currentActivity, AnimationType animationType, String url) {
        Intent intent = new Intent(currentActivity, EmbeddedWebViewActivity.class);
        intent.putExtra(EmbeddedWebViewActivity.EMBEDDED_URL, url);
        setTransition(currentActivity, animationType);
        currentActivity.startActivity(intent);
    }

    private static void setTransition(Activity currentActivity, AnimationType animationType) {
        switch (animationType) {
            case SlideToLeft:
                currentActivity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                return;
            case SlideToRight:
                currentActivity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
                return;
            case SlideUp:
                currentActivity.overridePendingTransition(R.anim.slide_in_up, R.anim.stay_animation);
                return;
            case SlideDown:
                currentActivity.overridePendingTransition(R.anim.slide_in_down, R.anim.stay_animation);
                return;
            default:
                return;
        }
    }
}
