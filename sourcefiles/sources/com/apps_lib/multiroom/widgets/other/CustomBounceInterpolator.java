package com.apps_lib.multiroom.widgets.other;

import android.view.animation.Interpolator;

public class CustomBounceInterpolator implements Interpolator {
    public float getInterpolation(float input) {
        if (input < 0.25f) {
            return 3.0f * input;
        }
        if (input < 0.5f) {
            return 1.0f - input;
        }
        if (input < 0.75f) {
            return (2.0f * input) - 0.5f;
        }
        if (input < 1.0f) {
            return 3.25f - (3.0f * input);
        }
        return 0.25f;
    }
}
