package com.apps_lib.multiroom.util.ui;

import com.apps_lib.multiroom.source.SourceFragment;

public class ButtonParamsHelper {
    public static float generateAlphaValue(float currentOffset, SourceFragment.EFragmentPosition fragmentPosition) {
        if (fragmentPosition == SourceFragment.EFragmentPosition.SECONDARY && currentOffset > 0.9f) {
            return (10.0f * currentOffset) - 9.0f;
        }
        if (fragmentPosition != SourceFragment.EFragmentPosition.PRIMARY || currentOffset >= 0.1f) {
            return 0.0f;
        }
        return (-10.0f * currentOffset) + 1.0f;
    }
}
