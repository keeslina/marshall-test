package com.frontier_silicon.components.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.graphics.drawable.DrawableCompat;
import android.support.v7.app.ActionBar;
import android.support.v7.app.AppCompatActivity;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;
import com.frontier_silicon.FsComponentsLib.R;
import java.util.List;

public class GuiUtils {
    public static void ignoreTouchEvents(View view) {
        view.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent event) {
                return true;
            }
        });
    }

    public static void replaceContentsOfList(List destinationList, List newList) {
        if (newList != null) {
            destinationList.clear();
            destinationList.addAll(newList);
        }
    }

    public static void showKeyboardForGivenEditText(final EditText editText, final FragmentActivity activity) {
        if (editText != null && activity != null) {
            editText.postDelayed(new Runnable() {
                public void run() {
                    ((InputMethodManager) activity.getSystemService("input_method")).showSoftInput(editText, 0);
                }
            }, 100);
        }
    }

    public static void showKeyboardForGivenEditText(FragmentActivity activity) {
        ((InputMethodManager) activity.getSystemService("input_method")).toggleSoftInput(1, 1);
    }

    public static void hideKeyboard(View view, Activity activity) {
        IBinder windowToken;
        InputMethodManager inputManager = (InputMethodManager) activity.getSystemService("input_method");
        if (inputManager != null && (windowToken = view.getWindowToken()) != null) {
            inputManager.hideSoftInputFromWindow(windowToken, 0);
        }
    }

    public static void hideKeyboard(Activity activity) {
        View focusedView;
        if (activity != null && (focusedView = activity.getCurrentFocus()) != null) {
            hideKeyboard(focusedView, activity);
        }
    }

    public static Point getSizeOfUsableScreen(Context context) {
        Point size = new Point();
        ((WindowManager) context.getSystemService("window")).getDefaultDisplay().getSize(size);
        return size;
    }

    public static void hideBackButtonFromActionBar(AppCompatActivity activity) {
        activity.getSupportActionBar().setDisplayHomeAsUpEnabled(false);
    }

    public static void updateActionBarTitle(Activity mActivity, String title) {
        ActionBar actionBar;
        AppCompatActivity activity = (AppCompatActivity) mActivity;
        if (activity != null && (actionBar = activity.getSupportActionBar()) != null) {
            actionBar.setTitle((CharSequence) title);
            TextView titleView = (TextView) actionBar.getCustomView().findViewById(R.id.text);
            if (titleView != null) {
                titleView.setText(title);
            }
        }
    }

    public static int getColorFromAttribute(Context context, int attribute) {
        if (context == null) {
            return 0;
        }
        TypedValue typedValue = new TypedValue();
        boolean resolveAttribute = context.getTheme().resolveAttribute(attribute, typedValue, true);
        return typedValue.data;
    }

    public static ColorStateList getColorStateListFromAttribute(Context context, int attribute) {
        return context.getTheme().obtainStyledAttributes(new int[]{attribute}).getColorStateList(0);
    }

    public static void setTintToDrawable(Drawable drawable, Context context, int attribute) {
        if (drawable != null) {
            drawable.setColorFilter(getColorFromAttribute(context, attribute), PorterDuff.Mode.MULTIPLY);
        }
    }

    public static void setTintToToggleButton(ToggleButton toggleButton, int color) {
        if (Build.VERSION.SDK_INT >= 21) {
            toggleButton.setBackgroundTintList(ColorStateList.valueOf(color));
        } else {
            toggleButton.getBackground().setColorFilter(color, PorterDuff.Mode.SRC_IN);
        }
    }

    public static void setTintToToggleButton(ToggleButton toggleButton, Context context, int attribute) {
        setTintToToggleButton(toggleButton, getColorFromAttribute(context, attribute));
    }

    public static void setTintListToDrawable(Drawable drawable, Context context, int attr) {
        ColorStateList colorStateList = getColorStateListFromAttribute(context, attr);
        if (colorStateList != null) {
            DrawableCompat.setTintList(drawable, colorStateList);
        }
    }

    public static String getMilisecAsTimeString(long ms) {
        float totalSeconds = ((float) ms) / 1000.0f;
        long hours = (long) (totalSeconds / 3600.0f);
        float totalSeconds2 = totalSeconds - ((float) (3600 * hours));
        long minutes = (long) (totalSeconds2 / 60.0f);
        int seconds = Math.round(totalSeconds2 - ((float) (60 * minutes)));
        if (hours > 0) {
            return String.format("%d:%02d:%02d", new Object[]{Long.valueOf(hours), Long.valueOf(minutes), Integer.valueOf(seconds)});
        }
        return String.format("%d:%02d", new Object[]{Long.valueOf(minutes), Integer.valueOf(seconds)});
    }

    public static void showToast(CharSequence message, Context context) {
        Toast.makeText(context, message, 0).show();
    }

    public static void removeViewTreeObserverListener(View view, ViewTreeObserver.OnGlobalLayoutListener listener) {
        ViewTreeObserver treeObserver = view.getViewTreeObserver();
        if (!treeObserver.isAlive()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 16) {
            treeObserver.removeOnGlobalLayoutListener(listener);
        } else {
            treeObserver.removeGlobalOnLayoutListener(listener);
        }
    }

    public static void openLink(String url, Activity activity) {
        activity.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));
    }

    public static Bitmap decodeSampledBitmapFromResource(Resources res, int resId, int reqWidth, int reqHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(res, resId, options);
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeResource(res, resId, options);
    }

    public static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while (halfHeight / inSampleSize > reqHeight && halfWidth / inSampleSize > reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    public static boolean isClosed(Fragment fragment) {
        return fragment == null || fragment.isDetached() || fragment.getActivity() == null;
    }
}
