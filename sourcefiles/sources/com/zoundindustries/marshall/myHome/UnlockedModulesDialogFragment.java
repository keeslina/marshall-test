package com.zoundindustries.marshall.myHome;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.myHome.IUnlockedSpeakersDialogListener;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.persistence.PersistenceMgr;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentUnlockedSpeakersBinding;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class UnlockedModulesDialogFragment extends AnimatedDialogFragmentBase {
    private FragmentUnlockedSpeakersBinding mBinding;
    /* access modifiers changed from: private */
    public IUnlockedSpeakersDialogListener mListener;
    private SpeakerModel mSpeakerModel;

    public static UnlockedModulesDialogFragment newInstance(SpeakerModel speakerModel, IUnlockedSpeakersDialogListener listener) {
        UnlockedModulesDialogFragment fragment = new UnlockedModulesDialogFragment();
        fragment.mSpeakerModel = speakerModel;
        fragment.mListener = listener;
        return fragment;
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.mBinding = (FragmentUnlockedSpeakersBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_unlocked_speakers, container, false);
        setTextMessage();
        handleButtons();
        Window window = getDialog().getWindow();
        if (window != null) {
            window.requestFeature(1);
        }
        return this.mBinding.getRoot();
    }

    private void setTextMessage() {
        if (this.mSpeakerModel != null) {
            this.mBinding.textMessage.setText(getString(R.string.unlocked_speakers_message, this.mSpeakerModel.deviceModel.mRadio.getFriendlyName(), getString(R.string.unlocked_ultimate_date)));
        }
    }

    private void handleButtons() {
        if (this.mListener != null) {
            this.mBinding.buttonGotIt.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    UnlockedModulesDialogFragment.this.mListener.onDialogFinished();
                    UnlockedModulesDialogFragment.this.setCurrentDateToPreferences();
                    UnlockedModulesDialogFragment.this.dismiss();
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void setCurrentDateToPreferences() {
        PersistenceMgr.getInstance().setCheckingDateForUnlockedSpeakers(this.mSpeakerModel.deviceModel.mRadio.getSN(), new SimpleDateFormat("dd-MM-yyyy").format(Calendar.getInstance().getTime()));
    }
}
