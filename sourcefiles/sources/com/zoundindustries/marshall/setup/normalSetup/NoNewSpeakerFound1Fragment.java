package com.zoundindustries.marshall.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound1Binding;

public class NoNewSpeakerFound1Fragment extends NoNewSpeakerFoundFragmentBase {
    public static final String FRAGMENT_TAG = "TAG_NO_NEW_SPEAKER_FOUND_1_FRAGMENT";
    private FragmentNoNewSpeakerFound1Binding mBinding;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentNoNewSpeakerFound1Binding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_new_speaker_found_1, container, false);
        return this.mBinding.getRoot();
    }

    /* access modifiers changed from: protected */
    public void setupControls() {
        this.mBinding.buttonNext.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NoNewSpeakerFound1Fragment.this.goToNextPage();
            }
        });
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NoNewSpeakerFound1Fragment.this.cancelSetup();
            }
        });
    }
}
