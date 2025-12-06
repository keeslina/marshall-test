package com.frontier_silicon.components.common;

import android.app.Activity;
import android.app.Dialog;
import java.util.HashMap;

public class DialogsHolder {
    private static HashMap<String, Dialog> mHashDialogs = new HashMap<>();

    public static void addDialogToCollection(String dialogName, Dialog dialog) {
        mHashDialogs.put(dialogName, dialog);
    }

    public static void dismissAllRegisteredDialogs() {
        for (String dialogName : mHashDialogs.keySet()) {
            dismissDialog(mHashDialogs.get(dialogName));
        }
        mHashDialogs.clear();
    }

    public static void dismissDialog(String dialogKey) {
        dismissDialog(mHashDialogs.get(dialogKey));
    }

    public static void dismissDialog(Dialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (IllegalArgumentException e) {
            }
        }
    }

    public static void dismissDialog(Dialog dialog, Activity activity) {
        if (dialog != null && dialog.isShowing() && activity != null) {
            try {
                if (!activity.isFinishing()) {
                    dialog.dismiss();
                }
            } catch (Exception e) {
            }
        }
    }

    public static Dialog getDialog(String dialogKey) {
        return mHashDialogs.get(dialogKey);
    }

    public static boolean isShowing(String dialogKey) {
        return isShowing(getDialog(dialogKey));
    }

    public static boolean isShowing(Dialog dialog) {
        return dialog != null && dialog.isShowing();
    }

    public static boolean isShowingOrActivityIsFinishing(String dialogKey, Activity activity) {
        if (isShowing(dialogKey)) {
            return true;
        }
        return activityIsFinishing(activity);
    }

    public static boolean activityIsFinishing(Activity activity) {
        if (activity == null || !activity.isFinishing()) {
            return false;
        }
        return true;
    }
}
