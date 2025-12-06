package com.zoundindustries.marshall.myHome;

import android.content.DialogInterface;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.myHome.ISwitchCastToMultiroomListener;
import com.zoundindustries.marshall.R;

public class SwitchingToMultiRoomPlayingCastDialogFragment extends AnimatedDialogFragmentBase {
    /* access modifiers changed from: private */
    public ISwitchCastToMultiroomListener mListener;
    private boolean mShouldDismiss = false;

    public static DialogFragment newInstance(ISwitchCastToMultiroomListener listener) {
        SwitchingToMultiRoomPlayingCastDialogFragment dialogFragment = new SwitchingToMultiRoomPlayingCastDialogFragment();
        dialogFragment.mListener = listener;
        return dialogFragment;
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_switching_to_multi_during_cast, container, false);
        if (getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(1);
        }
        setupControls(view);
        return view;
    }

    private void setupControls(View view) {
        view.findViewById(R.id.buttonContinue).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SwitchingToMultiRoomPlayingCastDialogFragment.this.mListener.onResult(true);
                SwitchingToMultiRoomPlayingCastDialogFragment.this.dismiss();
            }
        });
        view.findViewById(R.id.buttonLearnMore).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SwitchingToMultiRoomPlayingCastDialogFragment.this.mListener.onResult(false);
                SwitchingToMultiRoomPlayingCastDialogFragment.this.dismiss();
            }
        });
    }

    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        this.mListener = null;
    }

    public void onStart() {
        super.onStart();
        if (this.mShouldDismiss) {
            dismiss();
        }
    }

    public void onStop() {
        super.onStop();
        this.mShouldDismiss = true;
    }
}
