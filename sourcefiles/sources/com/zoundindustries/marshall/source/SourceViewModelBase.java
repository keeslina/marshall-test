package com.zoundindustries.marshall.source;

import android.databinding.BaseObservable;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.view.View;
import com.apps_lib.multiroom.connection.NewConnectionWasMadeEvent;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public abstract class SourceViewModelBase extends BaseObservable implements INodeNotificationCallback {
    public ObservableBoolean isClickable = new ObservableBoolean(false);
    NodeSysCapsValidModes.Mode mMode;
    public ObservableBoolean modeActivated = new ObservableBoolean(false);
    public ObservableBoolean modeActivatingOrCheckingIfActivated = new ObservableBoolean(false);

    public abstract Radio getActionableRadio();

    SourceViewModelBase(NodeSysCapsValidModes.Mode mode) {
        this.mMode = mode;
    }

    public void init() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        checkIfModeIsActive();
        reattachNodeListeners();
        this.modeActivatingOrCheckingIfActivated.addOnPropertyChangedCallback(new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                SourceViewModelBase.this.isClickable.set(!SourceViewModelBase.this.modeActivatingOrCheckingIfActivated.get());
            }
        });
    }

    private void checkIfModeIsActive() {
        Radio radio = getActionableRadio();
        if (radio != null && !radio.isMissing()) {
            this.modeActivatingOrCheckingIfActivated.set(true);
            radio.getMode(new Radio.IRadioModeCallback() {
                public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                    boolean z = false;
                    SourceViewModelBase.this.modeActivatingOrCheckingIfActivated.set(false);
                    ObservableBoolean observableBoolean = SourceViewModelBase.this.modeActivated;
                    if (currentMode != null && currentMode == SourceViewModelBase.this.mMode) {
                        z = true;
                    }
                    observableBoolean.set(z);
                }
            });
        }
    }

    public void onActivateClicked(View view) {
        Radio radio = getActionableRadio();
        if (radio != null && !radio.isMissing()) {
            this.modeActivatingOrCheckingIfActivated.set(true);
            radio.setMode(this.mMode, false);
        }
    }

    public void onNodeUpdated(NodeInfo node) {
        Radio radio;
        if ((node instanceof NodeSysMode) && (radio = getActionableRadio()) != null && !radio.isMissing()) {
            radio.getMode(new Radio.IRadioModeCallback() {
                public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                    boolean z = false;
                    SourceViewModelBase.this.modeActivatingOrCheckingIfActivated.set(false);
                    if (currentMode != null) {
                        ObservableBoolean observableBoolean = SourceViewModelBase.this.modeActivated;
                        if (currentMode == SourceViewModelBase.this.mMode) {
                            z = true;
                        }
                        observableBoolean.set(z);
                    }
                }
            });
        }
    }

    @Subscribe
    public void onNewConnection(NewConnectionWasMadeEvent event) {
        checkIfModeIsActive();
        reattachNodeListeners();
    }

    public void reattachNodeListeners() {
        Radio radio = getActionableRadio();
        if (radio != null) {
            radio.removeNotificationListener(this);
            radio.addNotificationListener(this);
        }
    }

    public void dispose() {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null) {
            radio.removeNotificationListener(this);
        }
        EventBus.getDefault().unregister(this);
    }

    /* access modifiers changed from: package-private */
    public void setViewClickable(boolean clickable) {
        this.isClickable.set(clickable);
    }
}
