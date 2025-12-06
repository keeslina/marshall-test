package com.r0adkll.slidr;

import android.animation.ArgbEvaluator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrInterface;
import com.r0adkll.slidr.widget.SliderPanel;

public class Slidr {
    public static SlidrInterface attach(Activity activity) {
        return attach(activity, -1, -1);
    }

    public static SlidrInterface attach(final Activity activity, final int statusBarColor1, final int statusBarColor2) {
        SliderPanel panel = initSliderPanel(activity, (SlidrConfig) null);
        panel.setOnPanelSlideListener(new SliderPanel.OnPanelSlideListener() {
            private final ArgbEvaluator mEvaluator = new ArgbEvaluator();

            public void onStateChanged(int state) {
            }

            public void onClosed() {
                activity.finish();
                activity.overridePendingTransition(0, 0);
            }

            public void onOpened() {
            }

            @TargetApi(21)
            public void onSlideChange(float percent) {
                if (Build.VERSION.SDK_INT >= 21 && statusBarColor1 != -1 && statusBarColor2 != -1) {
                    activity.getWindow().setStatusBarColor(((Integer) this.mEvaluator.evaluate(percent, Integer.valueOf(statusBarColor1), Integer.valueOf(statusBarColor2))).intValue());
                }
            }
        });
        return initInterface(panel);
    }

    public static SlidrInterface attach(final Activity activity, final SlidrConfig config) {
        SliderPanel panel = initSliderPanel(activity, config);
        panel.setOnPanelSlideListener(new SliderPanel.OnPanelSlideListener() {
            private final ArgbEvaluator mEvaluator = new ArgbEvaluator();

            public void onStateChanged(int state) {
                if (config.getListener() != null) {
                    config.getListener().onSlideStateChanged(state);
                }
            }

            public void onClosed() {
                if (config.getListener() != null) {
                    config.getListener().onSlideClosed();
                }
                activity.finish();
                activity.overridePendingTransition(0, 0);
            }

            public void onOpened() {
                if (config.getListener() != null) {
                    config.getListener().onSlideOpened();
                }
            }

            @TargetApi(21)
            public void onSlideChange(float percent) {
                if (Build.VERSION.SDK_INT >= 21 && config.areStatusBarColorsValid()) {
                    activity.getWindow().setStatusBarColor(((Integer) this.mEvaluator.evaluate(percent, Integer.valueOf(config.getPrimaryColor()), Integer.valueOf(config.getSecondaryColor()))).intValue());
                }
                if (config.getListener() != null) {
                    config.getListener().onSlideChange(percent);
                }
            }
        });
        return initInterface(panel);
    }

    private static SliderPanel initSliderPanel(Activity activity, SlidrConfig config) {
        ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();
        View oldScreen = decorView.getChildAt(0);
        decorView.removeViewAt(0);
        SliderPanel panel = new SliderPanel(activity, oldScreen, config);
        panel.setId(R.id.slidable_panel);
        oldScreen.setId(R.id.slidable_content);
        panel.addView(oldScreen);
        decorView.addView(panel, 0);
        return panel;
    }

    private static SlidrInterface initInterface(final SliderPanel panel) {
        return new SlidrInterface() {
            public void lock() {
                panel.lock();
            }

            public void unlock() {
                panel.unlock();
            }
        };
    }
}
