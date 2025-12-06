package com.zoundindustries.marshall;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.widget.ImageView;

public class GuiUtilsMarshall {
    public static void rescaleImagesBasedOnScreenDensity(Activity activity, ImageView knobLabel, ImageView blinkingLedAnimated) {
        DisplayMetrics metrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
        float widthPixels = (float) metrics.widthPixels;
        float scaleFactor = metrics.density;
        float widthDp = widthPixels / scaleFactor;
        float heightDp = ((float) metrics.heightPixels) / scaleFactor;
        if (widthDp > 400.0f && heightDp > 700.0f) {
            blinkingLedAnimated.getLayoutParams().height = Math.round(280.0f * scaleFactor);
            blinkingLedAnimated.getLayoutParams().width = Math.round(280.0f * scaleFactor);
            knobLabel.getLayoutParams().height = Math.round(330.0f * scaleFactor);
            knobLabel.getLayoutParams().width = Math.round(330.0f * scaleFactor);
        } else if (widthDp < 400.0f && heightDp < 600.0f && scaleFactor <= 2.0f) {
            blinkingLedAnimated.getLayoutParams().height = Math.round(200.0f * scaleFactor);
            blinkingLedAnimated.getLayoutParams().width = Math.round(200.0f * scaleFactor);
            knobLabel.getLayoutParams().height = Math.round(240.0f * scaleFactor);
            knobLabel.getLayoutParams().width = Math.round(240.0f * scaleFactor);
        }
    }

    public static int dpToPx(int dp, Activity activity) {
        float value = 0.0f;
        if (activity != null) {
            value = ((float) dp) * activity.getResources().getDisplayMetrics().density;
        }
        return Math.round(value);
    }
}
