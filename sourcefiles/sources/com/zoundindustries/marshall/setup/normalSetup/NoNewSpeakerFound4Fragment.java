package com.zoundindustries.marshall.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNoNewSpeakerFound4Binding;

public class NoNewSpeakerFound4Fragment extends NoNewSpeakerFoundFragmentBase {
    private FragmentNoNewSpeakerFound4Binding mBinding;

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        this.mBinding = (FragmentNoNewSpeakerFound4Binding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_new_speaker_found_4, container, false);
        return this.mBinding.getRoot();
    }

    /* access modifiers changed from: protected */
    public void setupControls() {
        this.mBinding.buttonDone.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                NoNewSpeakerFound4Fragment.this.cancelSetup();
            }
        });
    }
}
