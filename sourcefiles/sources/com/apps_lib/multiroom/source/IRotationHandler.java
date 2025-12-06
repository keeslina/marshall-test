package com.apps_lib.multiroom.source;

import android.graphics.drawable.Drawable;

public interface IRotationHandler {
    void startLeftToRightRotation(Drawable drawable);

    void startRightToLeftRotation(Drawable drawable);
}
