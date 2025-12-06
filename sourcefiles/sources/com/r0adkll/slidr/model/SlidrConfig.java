package com.r0adkll.slidr.model;

import android.support.annotation.ColorInt;
import android.support.annotation.FloatRange;
import android.support.v4.view.ViewCompat;

public class SlidrConfig {
    /* access modifiers changed from: private */
    public int colorPrimary;
    /* access modifiers changed from: private */
    public int colorSecondary;
    /* access modifiers changed from: private */
    public float distanceThreshold;
    /* access modifiers changed from: private */
    public boolean edgeOnly;
    /* access modifiers changed from: private */
    public float edgeSize;
    /* access modifiers changed from: private */
    public SlidrListener listener;
    /* access modifiers changed from: private */
    public SlidrPosition position;
    /* access modifiers changed from: private */
    public int scrimColor;
    /* access modifiers changed from: private */
    public float scrimEndAlpha;
    /* access modifiers changed from: private */
    public float scrimStartAlpha;
    /* access modifiers changed from: private */
    public float sensitivity;
    /* access modifiers changed from: private */
    public float touchSize;
    /* access modifiers changed from: private */
    public float velocityThreshold;

    private SlidrConfig() {
        this.colorPrimary = -1;
        this.colorSecondary = -1;
        this.touchSize = -1.0f;
        this.sensitivity = 1.0f;
        this.scrimColor = ViewCompat.MEASURED_STATE_MASK;
        this.scrimStartAlpha = 0.8f;
        this.scrimEndAlpha = 0.0f;
        this.velocityThreshold = 5.0f;
        this.distanceThreshold = 0.25f;
        this.edgeOnly = false;
        this.edgeSize = 0.18f;
        this.position = SlidrPosition.LEFT;
    }

    public int getPrimaryColor() {
        return this.colorPrimary;
    }

    public int getSecondaryColor() {
        return this.colorSecondary;
    }

    public int getScrimColor() {
        return this.scrimColor;
    }

    public float getScrimStartAlpha() {
        return this.scrimStartAlpha;
    }

    public float getScrimEndAlpha() {
        return this.scrimEndAlpha;
    }

    public SlidrPosition getPosition() {
        return this.position;
    }

    public float getTouchSize() {
        return this.touchSize;
    }

    public float getVelocityThreshold() {
        return this.velocityThreshold;
    }

    public float getDistanceThreshold() {
        return this.distanceThreshold;
    }

    public float getSensitivity() {
        return this.sensitivity;
    }

    public SlidrListener getListener() {
        return this.listener;
    }

    public boolean areStatusBarColorsValid() {
        return (this.colorPrimary == -1 || this.colorSecondary == -1) ? false : true;
    }

    public boolean isEdgeOnly() {
        return this.edgeOnly;
    }

    public float getEdgeSize(float size) {
        return this.edgeSize * size;
    }

    public void setColorPrimary(int colorPrimary2) {
        this.colorPrimary = colorPrimary2;
    }

    public void setColorSecondary(int colorSecondary2) {
        this.colorSecondary = colorSecondary2;
    }

    public void setTouchSize(float touchSize2) {
        this.touchSize = touchSize2;
    }

    public void setSensitivity(float sensitivity2) {
        this.sensitivity = sensitivity2;
    }

    public void setScrimColor(int scrimColor2) {
        this.scrimColor = scrimColor2;
    }

    public void setScrimStartAlpha(float scrimStartAlpha2) {
        this.scrimStartAlpha = scrimStartAlpha2;
    }

    public void setScrimEndAlpha(float scrimEndAlpha2) {
        this.scrimEndAlpha = scrimEndAlpha2;
    }

    public void setVelocityThreshold(float velocityThreshold2) {
        this.velocityThreshold = velocityThreshold2;
    }

    public void setDistanceThreshold(float distanceThreshold2) {
        this.distanceThreshold = distanceThreshold2;
    }

    public static class Builder {
        private SlidrConfig config = new SlidrConfig();

        public Builder primaryColor(@ColorInt int color) {
            int unused = this.config.colorPrimary = color;
            return this;
        }

        public Builder secondaryColor(@ColorInt int color) {
            int unused = this.config.colorSecondary = color;
            return this;
        }

        public Builder position(SlidrPosition position) {
            SlidrPosition unused = this.config.position = position;
            return this;
        }

        public Builder touchSize(float size) {
            float unused = this.config.touchSize = size;
            return this;
        }

        public Builder sensitivity(float sensitivity) {
            float unused = this.config.sensitivity = sensitivity;
            return this;
        }

        public Builder scrimColor(@ColorInt int color) {
            int unused = this.config.scrimColor = color;
            return this;
        }

        public Builder scrimStartAlpha(@FloatRange(from = 0.0d, to = 1.0d) float alpha) {
            float unused = this.config.scrimStartAlpha = alpha;
            return this;
        }

        public Builder scrimEndAlpha(@FloatRange(from = 0.0d, to = 1.0d) float alpha) {
            float unused = this.config.scrimEndAlpha = alpha;
            return this;
        }

        public Builder velocityThreshold(float threshold) {
            float unused = this.config.velocityThreshold = threshold;
            return this;
        }

        public Builder distanceThreshold(@FloatRange(from = 0.10000000149011612d, to = 0.8999999761581421d) float threshold) {
            float unused = this.config.distanceThreshold = threshold;
            return this;
        }

        public Builder edge(boolean flag) {
            boolean unused = this.config.edgeOnly = flag;
            return this;
        }

        public Builder edgeSize(@FloatRange(from = 0.0d, to = 1.0d) float edgeSize) {
            float unused = this.config.edgeSize = edgeSize;
            return this;
        }

        public Builder listener(SlidrListener listener) {
            SlidrListener unused = this.config.listener = listener;
            return this;
        }

        public SlidrConfig build() {
            return this.config;
        }
    }
}
