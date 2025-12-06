package com.apps_lib.multiroom;

import android.content.Context;
import android.graphics.Point;
import android.os.Build;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.widget.TextView;
import com.apps_lib.multiroom.volume.VolumePopupManager;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

public class UEActivityBase extends AppCompatActivity {
    private boolean mAttachedToVolumePopup = false;
    private boolean mShowVolumePopup;
    private VolumePopupManager volumePopupManager = new VolumePopupManager();

    /* access modifiers changed from: protected */
    public void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        if (isTablet()) {
            setRequestedOrientation(-1);
        }
        super.onCreate(savedInstanceState);
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        super.onStart();
        updateConnectionStateIfNeeded();
    }

    private void updateConnectionStateIfNeeded() {
        MainApplication application = (MainApplication) getApplication();
        if (application.getAppWasInBackground()) {
            application.setAppWasInBackground(false);
            ConnectionStateUtil.getInstance().updateState();
        }
    }

    public boolean isTablet() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        Display display = getWindowManager().getDefaultDisplay();
        display.getMetrics(displayMetrics);
        int heightPixels = displayMetrics.heightPixels;
        int widthPixels = displayMetrics.widthPixels;
        if (Build.VERSION.SDK_INT >= 15 && Build.VERSION.SDK_INT < 17) {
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

    /* access modifiers changed from: protected */
    public void setupAppBar() {
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle((CharSequence) "");
        }
    }

    /* access modifiers changed from: protected */
    public void enableUpNavigation() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    public void setTitle(int resId) {
        ((TextView) findViewById(R.id.titleTextView)).setText(resId);
    }

    public void setTitle(CharSequence title) {
        ((TextView) findViewById(R.id.titleTextView)).setText(title);
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHome(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        if (this.mAttachedToVolumePopup) {
            this.volumePopupManager.disposeDialog();
        }
        super.onPause();
    }

    public void attachActivityToVolumePopup() {
        attachActivityToVolumePopup(true);
    }

    public void attachActivityToVolumePopup(boolean showVolumePopup) {
        this.mAttachedToVolumePopup = true;
        this.volumePopupManager.attachActivity(this);
        this.mShowVolumePopup = showVolumePopup;
    }

    public boolean dispatchKeyEvent(KeyEvent event) {
        if (this.mAttachedToVolumePopup) {
            return this.volumePopupManager.dispatchKeyEvent(event, this.mShowVolumePopup) || super.dispatchKeyEvent(event);
        }
        return super.dispatchKeyEvent(event);
    }
}
