package com.zoundindustries.marshall.setup.update;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v4.view.ViewPager;
import android.view.View;
import com.apps_lib.multiroom.UEActivityBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityUpdateBinding;

public class UpdateActivity extends UEActivityBase {
    /* access modifiers changed from: private */
    public ActivityUpdateBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityUpdateBinding) DataBindingUtil.setContentView(this, R.layout.activity_update);
        setupControls();
    }

    private void setupControls() {
        this.mBinding.pager.setAdapter(new UpdateAdapter(getSupportFragmentManager()));
        this.mBinding.pager.setCurrentItem(0);
        this.mBinding.pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            public void onPageSelected(int position) {
                if (position == UpdateAdapter.PAGES_COUNT - 1) {
                    UpdateActivity.this.mBinding.layoutToHide.setVisibility(8);
                } else {
                    UpdateActivity.this.mBinding.layoutToHide.setVisibility(0);
                }
            }

            public void onPageScrollStateChanged(int state) {
            }
        });
        this.mBinding.cubeIndicator.setViewPager(this.mBinding.pager);
        this.mBinding.skipButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                UpdateActivity.this.mBinding.pager.setCurrentItem(UpdateAdapter.PAGES_COUNT - 1);
            }
        });
    }
}
