package com.zoundindustries.marshall.myHome;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.persistence.PersistenceMgr;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentOldUpdateWarningFragmentBinding;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class OldSWWarningDialogFragment extends AnimatedDialogFragmentBase {
    private FragmentOldUpdateWarningFragmentBinding mBinding;
    /* access modifiers changed from: private */
    public IOldUpdateListener mListener;
    /* access modifiers changed from: private */
    public SpeakerModel mSpeakerModel;

    public static OldSWWarningDialogFragment newInstance(SpeakerModel speakerModel, IOldUpdateListener listener) {
        OldSWWarningDialogFragment fragment = new OldSWWarningDialogFragment();
        fragment.mSpeakerModel = speakerModel;
        fragment.mListener = listener;
        return fragment;
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.mBinding = (FragmentOldUpdateWarningFragmentBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_old_update_warning_fragment, container, false);
        setTextMessage();
        handleButtons();
        Window window = getDialog().getWindow();
        if (window != null) {
            window.requestFeature(1);
        }
        return this.mBinding.getRoot();
    }

    private void handleButtons() {
        if (this.mListener != null) {
            this.mBinding.buttonGotIt.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    OldSWWarningDialogFragment.this.setDateOfCheck(OldSWWarningDialogFragment.this.mSpeakerModel);
                    OldSWWarningDialogFragment.this.mListener.onDialogFinished();
                    OldSWWarningDialogFragment.this.dismiss();
                }
            });
        }
    }

    private void setTextMessage() {
        if (this.mSpeakerModel != null) {
            this.mBinding.textMessage.setText(getString(R.string.update_available_msg2, this.mSpeakerModel.deviceModel.mRadio.getFriendlyName()));
        }
    }

    /* access modifiers changed from: private */
    public void setDateOfCheck(SpeakerModel speakerModel) {
        PersistenceMgr.getInstance().setMomentOfShowingTheUpdateSpeakerMsg(speakerModel.deviceModel.mRadio.getSN(), new SimpleDateFormat("dd-MM-yyyy").format(Calendar.getInstance().getTime()));
    }
}
