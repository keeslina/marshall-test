package com.apps_lib.multiroom.volume;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.databinding.DataBindingUtil;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Build;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import com.apps_lib.multiroom.MainApplication;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.databinding.SideKeyVolumeDialogBinding;
import com.apps_lib.multiroom.util.DisposableTimerTask;
import com.apps_lib.multiroom.widgets.NoJumpSeekBar;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.TaskHelper;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import java.util.Timer;

public class VolumePopupManager {
    /* access modifiers changed from: private */
    public boolean increaseVolume;
    /* access modifiers changed from: private */
    public Activity mActivity;
    /* access modifiers changed from: private */
    public SideKeyVolumeDialogBinding mBinding;
    /* access modifiers changed from: private */
    public Dialog mDialog;
    private Timer mTimer;
    private DisposableTimerTask mTimerTask;
    /* access modifiers changed from: private */
    public MultiroomDeviceModel multiroomDeviceModel;
    /* access modifiers changed from: private */
    public VolumePopupViewModel volumeSpeakerViewModel;

    public void attachActivity(Activity activity) {
        this.mActivity = activity;
    }

    public boolean dispatchKeyEvent(KeyEvent event, boolean showPopup) {
        int action = event.getAction();
        int keyCode = event.getKeyCode();
        this.multiroomDeviceModel = MultiroomGroupManager.getInstance().getCurrentSelectedDevice();
        if (this.multiroomDeviceModel == null) {
            return false;
        }
        Radio radio = this.multiroomDeviceModel.mRadio;
        if (ignoreVolumeButtons(keyCode)) {
            return true;
        }
        switch (keyCode) {
            case 24:
                if (action != 0 || radio == null || !NetRemoteManager.getInstance().checkConnection()) {
                    return false;
                }
                if (this.mDialog == null) {
                    startActualVolumeTask(showPopup);
                    this.increaseVolume = true;
                } else if (!this.mDialog.isShowing()) {
                    startActualVolumeTask(showPopup);
                    this.increaseVolume = true;
                    stopTimerTask();
                    startTimer();
                } else {
                    showDialogIfNeeded(showPopup);
                    this.mBinding.volumeSeekBar.increase(true);
                    stopTimerTask();
                    startTimer();
                }
                return true;
            case 25:
                if (action != 0 || radio == null || !NetRemoteManager.getInstance().checkConnection()) {
                    return false;
                }
                if (this.mDialog == null) {
                    startActualVolumeTask(showPopup);
                    this.increaseVolume = false;
                } else if (!this.mDialog.isShowing()) {
                    startActualVolumeTask(showPopup);
                    this.increaseVolume = false;
                    stopTimerTask();
                    startTimer();
                } else {
                    showDialogIfNeeded(showPopup);
                    this.mBinding.volumeSeekBar.increase(false);
                    stopTimerTask();
                    startTimer();
                }
                return true;
            default:
                return false;
        }
    }

    private boolean ignoreVolumeButtons(int keyCode) {
        MainApplication application = (MainApplication) this.mActivity.getApplication();
        if (application == null || this.multiroomDeviceModel.mRadio == null || application.getCurrentApplication() != MainApplication.ECurrentApplication.MARSHALL_APP || ((keyCode != 24 && keyCode != 25) || this.multiroomDeviceModel.mRadio.getModeSync() != NodeSysCapsValidModes.Mode.Cast)) {
            return false;
        }
        return true;
    }

    private void startActualVolumeTask(boolean showPopup) {
        TaskHelper.execute(new ActualVolumeTask(showPopup));
    }

    /* access modifiers changed from: private */
    public void dismissVolumeDialog() {
        startTimer();
    }

    /* access modifiers changed from: private */
    public void startTimer() {
        this.mTimer = new Timer();
        this.mTimerTask = new HideVolumeDialogTimerTask();
        this.mTimer.schedule(this.mTimerTask, 2000, 2000);
    }

    private class HideVolumeDialogTimerTask extends DisposableTimerTask {
        private HideVolumeDialogTimerTask() {
        }

        public void run() {
            if (VolumePopupManager.this.mDialog != null && VolumePopupManager.this.mDialog.isShowing()) {
                VolumePopupManager.this.mDialog.dismiss();
                VolumePopupManager.this.mDialog.setOnKeyListener((DialogInterface.OnKeyListener) null);
                VolumePopupManager.this.stopTimerTask();
            }
        }
    }

    /* access modifiers changed from: private */
    public void stopTimerTask() {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer.purge();
            this.mTimer = null;
        }
        if (this.mTimerTask != null) {
            this.mTimerTask.cancel();
            this.mTimerTask.dispose();
            this.mTimerTask = null;
        }
    }

    public void disposeDialog() {
        stopTimerTask();
        if (this.mDialog != null && this.mDialog.isShowing()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
    }

    /* access modifiers changed from: private */
    public void showDialogIfNeeded(boolean showPopup) {
        if (showPopup) {
            this.mDialog.show();
        }
    }

    private class ActualVolumeTask extends AsyncTask<Void, Void, Integer> {
        private boolean mShowPopup;

        ActualVolumeTask(boolean showPopup) {
            this.mShowPopup = showPopup;
        }

        /* access modifiers changed from: protected */
        public void onPreExecute() {
            if (VolumePopupManager.this.mDialog == null) {
                initVolumeDialog(VolumePopupManager.this.multiroomDeviceModel.mRadio);
                VolumePopupManager.this.volumeSpeakerViewModel.isVisible.set(false);
                VolumePopupManager.this.setKeyListener();
                return;
            }
            VolumePopupManager.this.setKeyListener();
            VolumePopupManager.this.showDialogIfNeeded(this.mShowPopup);
            VolumePopupManager.this.volumeSpeakerViewModel.isVisible.set(false);
        }

        /* access modifiers changed from: protected */
        public Integer doInBackground(Void... params) {
            return Integer.valueOf(MultiroomGroupManager.getInstance().getMainVolumeInSteps());
        }

        /* access modifiers changed from: protected */
        public void onPostExecute(Integer volume) {
            VolumePopupManager.this.mBinding.volumeSeekBar.setProgress(volume.intValue());
            VolumePopupManager.this.mBinding.volumeSeekBar.increase(VolumePopupManager.this.increaseVolume);
            VolumePopupManager.this.volumeSpeakerViewModel.isVisible.set(true);
        }

        private void initVolumeDialog(Radio radio) {
            Dialog unused = VolumePopupManager.this.mDialog = new Dialog(VolumePopupManager.this.mActivity, R.style.VolumeDialog);
            Window window = VolumePopupManager.this.mDialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(0));
                window.setGravity(55);
                window.setFlags(32, 32);
                window.clearFlags(131082);
                window.setSoftInputMode(1);
            }
            if (radio != null && NetRemoteManager.getInstance().checkConnection()) {
                VolumePopupViewModel unused2 = VolumePopupManager.this.volumeSpeakerViewModel = new VolumePopupViewModel(VolumePopupManager.this.mActivity, VolumePopupManager.this.multiroomDeviceModel);
                SideKeyVolumeDialogBinding unused3 = VolumePopupManager.this.mBinding = (SideKeyVolumeDialogBinding) DataBindingUtil.inflate(LayoutInflater.from(VolumePopupManager.this.mActivity), R.layout.side_key_volume_dialog, (ViewGroup) null, false);
                VolumePopupManager.this.mDialog.setContentView(VolumePopupManager.this.mBinding.getRoot());
                VolumePopupManager.this.mBinding.setViewModel(VolumePopupManager.this.volumeSpeakerViewModel);
                VolumePopupManager.this.mBinding.volumeSeekBar.setOnSeekBarChangeListener(VolumePopupManager.this.volumeSpeakerViewModel);
                VolumePopupManager.this.mBinding.volumeSeekBar.setOnValueChangeListener(new NoJumpSeekBar.IOnValueChangeListener() {
                    public void onValueChanged(final int newValue) {
                        VolumePopupManager.this.mActivity.runOnUiThread(new Runnable() {
                            public void run() {
                                if (Build.VERSION.SDK_INT >= 24) {
                                    VolumePopupManager.this.mBinding.volumeProgress.setProgress(newValue, true);
                                } else {
                                    VolumePopupManager.this.mBinding.volumeProgress.setProgress(newValue);
                                }
                            }
                        });
                    }
                });
                VolumePopupManager.this.mBinding.volumeSeekBar.setOnTouchListener(new View.OnTouchListener() {
                    public boolean onTouch(View v, MotionEvent event) {
                        VolumePopupManager.this.stopTimerTask();
                        VolumePopupManager.this.startTimer();
                        return false;
                    }
                });
            }
            VolumePopupManager.this.showDialogIfNeeded(this.mShowPopup);
            VolumePopupManager.this.dismissVolumeDialog();
        }
    }

    /* access modifiers changed from: private */
    public void setKeyListener() {
        this.mDialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            public boolean onKey(DialogInterface dlg, int keyCode, KeyEvent event) {
                VolumePopupManager.this.mActivity.dispatchKeyEvent(event);
                return true;
            }
        });
    }
}
