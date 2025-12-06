package com.zoundindustries.marshall.source;

import android.support.v4.view.ViewPager;
import android.widget.TextView;
import com.apps_lib.multiroom.source.SourcesRegistry;
import com.zoundindustries.marshall.R;

class SourcesPageChangeListener implements ViewPager.OnPageChangeListener {
    private SourcesActivity mActivity;
    private SourcesAdapter mAdapter;
    private TextView mTitleTextView;

    SourcesPageChangeListener(SourcesActivity activity, SourcesAdapter adapter, TextView titleTextView) {
        this.mActivity = activity;
        this.mAdapter = adapter;
        this.mTitleTextView = titleTextView;
    }

    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
    }

    public void onPageScrollStateChanged(int state) {
    }

    public void onPageSelected(int position) {
        if (!this.mActivity.isFinishing()) {
            int strCode = -1;
            switch (SourcesRegistry.getInstance().getSourceTabBasedOnVirtualPosition(SourcesRegistry.getInstance().getVirtualPosition(position))) {
                case PresetTab:
                    strCode = R.string.carousel_preset_title_caps;
                    break;
                case AuxinTab:
                    strCode = R.string.carousel_aux_title_caps;
                    break;
                case RCATab:
                    strCode = R.string.carousel_rca_title_caps;
                    break;
                case BluetoothTab:
                    strCode = R.string.carousel_bluetooth_title_caps;
                    break;
                case CloudTab:
                    strCode = R.string.carousel_cloud_title_caps;
                    break;
            }
            this.mTitleTextView.setText(strCode);
        }
    }
}
