package com.frontier_silicon.NetRemoteLib.Discovery.ping;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public class PingRadioRunnable implements Runnable {
    private IPingRadioListener mListener;
    private Radio mRadio;

    public PingRadioRunnable(Radio radio, IPingRadioListener listener) {
        this.mRadio = radio;
        this.mListener = listener;
    }

    public void run() {
        this.mListener.onPingResult(this.mRadio, new PingUtil().isRadioAvailable(this.mRadio));
        dispose();
    }

    private void dispose() {
        this.mRadio = null;
        this.mListener = null;
    }
}
