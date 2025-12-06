package com.zoundindustries.marshall.myHome;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.myHome.IToManyMultiSpeakersDialogListener;
import com.zoundindustries.marshall.R;

public class ToManyMultiSpeakersDialogFragment extends AnimatedDialogFragmentBase {
    /* access modifiers changed from: private */
    public IToManyMultiSpeakersDialogListener mListener;

    public static DialogFragment newInstance(IToManyMultiSpeakersDialogListener dialogListener) {
        ToManyMultiSpeakersDialogFragment dialogFragment = new ToManyMultiSpeakersDialogFragment();
        dialogFragment.mListener = dialogListener;
        return dialogFragment;
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_to_many_multi_speakers, container, false);
        view.findViewById(R.id.buttonGotIt).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ToManyMultiSpeakersDialogFragment.this.mListener.onDialogFinished();
                ToManyMultiSpeakersDialogFragment.this.dismiss();
            }
        });
        if (getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(1);
        }
        return view;
    }
}
