package com.zoundindustries.marshall.settings.solo.speaker;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.setup.update.UpdateManager;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentSpeakerUpdateNoteBinding;
import com.zoundindustries.marshall.settings.solo.SettingsViewModel;

public class SpeakerUpdateNoteFragment extends AnimatedDialogFragmentBase {
    private FragmentSpeakerUpdateNoteBinding mBinding;
    /* access modifiers changed from: private */
    public SettingsViewModel mSpeakerModel;

    public static SpeakerUpdateNoteFragment newInstance(SettingsViewModel speakerModel) {
        SpeakerUpdateNoteFragment fragment = new SpeakerUpdateNoteFragment();
        fragment.mSpeakerModel = speakerModel;
        return fragment;
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.mBinding = (FragmentSpeakerUpdateNoteBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_speaker_update_note, container, false);
        setTextMessage();
        handleButtons();
        Window window = getDialog().getWindow();
        if (window != null) {
            window.requestFeature(1);
        }
        return this.mBinding.getRoot();
    }

    private void handleButtons() {
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                SpeakerUpdateNoteFragment.this.dismiss();
            }
        });
        this.mBinding.buttonContinue.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                UpdateManager.getInstance().updateRadio(SpeakerUpdateNoteFragment.this.mSpeakerModel.mRadio);
                NavigationHelper.goToHomeAndClearActivityStack(SpeakerUpdateNoteFragment.this.getActivity());
            }
        });
    }

    private void setTextMessage() {
        if (this.mSpeakerModel != null) {
            this.mBinding.textMessage.setText(getString(R.string.speaker_update_note, this.mSpeakerModel.mRadio.getFriendlyName()));
        }
    }
}
