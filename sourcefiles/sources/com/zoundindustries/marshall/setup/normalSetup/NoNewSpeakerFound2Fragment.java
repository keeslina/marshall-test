package com.zoundindustries.marshall.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.github.sahasbhop.apngview.ApngImageLoader;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound2Binding;

public class NoNewSpeakerFound2Fragment extends NoNewSpeakerFoundFragmentBase {
    public static final String FRAGMENT_TAG = "TAG_NO_NEW_SPEAKER_FOUND_2_FRAGMENT";
    private FragmentNoNewSpeakerFound2Binding mBinding;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentNoNewSpeakerFound2Binding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_new_speaker_found_2, container, false);
        addAnimation();
        return this.mBinding.getRoot();
    }

    private void addAnimation() {
        ApngImageLoader.getInstance().init(getContext());
        ApngImageLoader.getInstance().displayApng("assets://apng/failed_boot.png", this.mBinding.multiSingleAnimated, new ApngImageLoader.ApngConfig(0, true));
    }

    /* access modifiers changed from: protected */
    public void setupControls() {
        this.mBinding.buttonNext.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NoNewSpeakerFound2Fragment.this.goToNextPage();
            }
        });
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NoNewSpeakerFound2Fragment.this.cancelSetup();
            }
        });
    }
}
