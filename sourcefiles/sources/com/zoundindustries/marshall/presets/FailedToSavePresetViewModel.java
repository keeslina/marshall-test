package com.zoundindustries.marshall.presets;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.help.PresentationActivity;

public class FailedToSavePresetViewModel {
    private Activity mActivity;
    private AddingPresetFailedFragment mDialog;

    FailedToSavePresetViewModel(AddingPresetFailedFragment dialog, Activity activity) {
        this.mDialog = dialog;
        this.mActivity = activity;
    }

    public void onBackClicked(View view) {
        this.mDialog.dismiss();
    }

    public void onReadMoreClicked(View view) {
        Bundle bundle = new Bundle();
        bundle.putString("PAGE_TO_LOAD", this.mActivity.getResources().getString(R.string.help_presets));
        NavigationHelper.goToActivity(this.mActivity, PresentationActivity.class, NavigationHelper.AnimationType.SlideToLeft, false, bundle);
    }
}
