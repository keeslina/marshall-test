package com.zoundindustries.marshall.setup.normalSetup;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import com.apps_lib.multiroom.setup.normalSetup.INoNewSpeakerFoundListener;

public abstract class NoNewSpeakerFoundFragmentBase extends Fragment {
    /* access modifiers changed from: protected */
    public abstract void setupControls();

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setupControls();
    }

    /* access modifiers changed from: protected */
    public void cancelSetup() {
        ((INoNewSpeakerFoundListener) getActivity()).cancelSetup();
    }

    /* access modifiers changed from: protected */
    public void goToNextPage() {
        ((INoNewSpeakerFoundListener) getActivity()).goToNextPage();
    }

    /* access modifiers changed from: protected */
    public void scanNewSpeaker() {
        ((INoNewSpeakerFoundListener) getActivity()).scanNewSpeakers();
    }
}
