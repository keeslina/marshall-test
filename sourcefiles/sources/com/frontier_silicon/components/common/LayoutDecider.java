package com.frontier_silicon.components.common;

import android.app.Activity;
import android.graphics.Point;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;

public class LayoutDecider {
    public static boolean isTablet(Activity activity) {
        if (activity == null) {
            return false;
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        Display display = activity.getWindowManager().getDefaultDisplay();
        display.getMetrics(displayMetrics);
        int heightPixels = displayMetrics.heightPixels;
        int widthPixels = displayMetrics.widthPixels;
        if (Build.VERSION.SDK_INT >= 14 && Build.VERSION.SDK_INT < 17) {
            try {
                widthPixels = ((Integer) Display.class.getMethod("getRawWidth", new Class[0]).invoke(display, new Object[0])).intValue();
                heightPixels = ((Integer) Display.class.getMethod("getRawHeight", new Class[0]).invoke(display, new Object[0])).intValue();
            } catch (Exception e) {
                ThrowableExtension.printStackTrace(e);
            }
        } else if (Build.VERSION.SDK_INT >= 17) {
            try {
                Point realSize = new Point();
                Display.class.getMethod("getRealSize", new Class[]{Point.class}).invoke(display, new Object[]{realSize});
                widthPixels = realSize.x;
                heightPixels = realSize.y;
            } catch (Exception e2) {
                ThrowableExtension.printStackTrace(e2);
            }
        }
        float dpHeight = ((float) heightPixels) / displayMetrics.density;
        float dpWidth = ((float) widthPixels) / displayMetrics.density;
        float smallestWidth = dpHeight;
        if (dpWidth < dpHeight) {
            smallestWidth = dpWidth;
        }
        if (smallestWidth >= 600.0f) {
            return true;
        }
        return false;
    }

    public static boolean isTabletAndLandscape(Activity activity) {
        return isTablet(activity) && isLandscape(activity);
    }

    public static boolean isLanscapeButNotTablet(Activity activity) {
        return !isTablet(activity) && isLandscape(activity);
    }

    public static boolean isLandscape(Activity activity) {
        return getOrientation(activity) == 2;
    }

    public static int getOrientation(Activity activity) {
        if (activity == null) {
            return 0;
        }
        return activity.getResources().getConfiguration().orientation;
    }
}
