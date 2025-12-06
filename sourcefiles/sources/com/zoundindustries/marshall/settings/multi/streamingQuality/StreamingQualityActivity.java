package com.zoundindustries.marshall.settings.multi.streamingQuality;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityStreamingQualityBinding;

public class StreamingQualityActivity extends UEActivityBase {
    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityStreamingQualityBinding mBinding = (ActivityStreamingQualityBinding) DataBindingUtil.setContentView(this, R.layout.activity_streaming_quality);
        mBinding.setViewModel(new StreamingQualityViewModel(this, mBinding));
        setupAppBar();
        enableUpNavigation();
        setTitle((int) R.string.streaming_quality);
        setupControls();
    }

    private void setupControls() {
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                super.onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}
