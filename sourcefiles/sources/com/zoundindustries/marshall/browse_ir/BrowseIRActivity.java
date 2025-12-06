package com.zoundindustries.marshall.browse_ir;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.browse_ir.BrowseIRAdapter;
import com.apps_lib.multiroom.browse_ir.events.PlayStationEvent;
import com.apps_lib.multiroom.browse_ir.events.ShowLoadingProgressEvent;
import com.apps_lib.multiroom.browse_ir.model.BrowseIRManager;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.frontier_silicon.components.common.GuiUtils;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityBrowseIrBinding;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class BrowseIRActivity extends UEActivityBase implements IConnectionStateListener {
    private BrowseIRAdapter mAdapter;
    /* access modifiers changed from: private */
    public ActivityBrowseIrBinding mBinding;
    /* access modifiers changed from: private */
    public boolean mSearchButtonPressed = false;
    /* access modifiers changed from: private */
    public BrowseIRViewModel mViewModel;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityBrowseIrBinding) DataBindingUtil.setContentView(this, R.layout.activity_browse_ir);
        this.mViewModel = new BrowseIRViewModel(this);
        this.mBinding.setViewModel(this.mViewModel);
        Window window = getWindow();
        if (window != null) {
            window.setSoftInputMode(1);
        }
        setupControls();
    }

    private void setupControls() {
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getApplicationContext());
        this.mBinding.browseRecyclerView.setHasFixedSize(true);
        this.mBinding.browseRecyclerView.setLayoutManager(layoutManager);
        this.mAdapter = new BrowseIRAdapter(getApplicationContext());
        this.mBinding.browseRecyclerView.setAdapter(this.mAdapter);
        this.mBinding.searchEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
                GuiUtils.hideKeyboard(BrowseIRActivity.this.mBinding.searchEditText, BrowseIRActivity.this);
                if (actionId != 6 && (actionId != 5 || keyEvent != null)) {
                    return false;
                }
                String searchText = BrowseIRActivity.this.mBinding.searchEditText.getText().toString().trim();
                if (TextUtils.isEmpty(searchText)) {
                    return false;
                }
                BrowseIRActivity.this.mViewModel.search(searchText);
                boolean unused = BrowseIRActivity.this.mSearchButtonPressed = true;
                return true;
            }
        });
        this.mBinding.searchEditText.setOnEditTextImeBackListener(new EditTextWithBackEvent.EditTextImeBackListener() {
            public void onImeBack(EditTextWithBackEvent ctrl, String text) {
                BrowseIRActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        BrowseIRActivity.this.mBinding.searchEditText.setText("");
                    }
                });
                BrowseIRActivity.this.mBinding.searchEditText.clearFocus();
                BrowseIRActivity.this.mBinding.cancelButtonFrameLayout.setVisibility(8);
            }
        });
        this.mBinding.searchEditText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View view, boolean hasFocus) {
                if (view.getId() == BrowseIRActivity.this.mBinding.searchEditText.getId() && hasFocus) {
                    BrowseIRActivity.this.mBinding.cancelButtonFrameLayout.setVisibility(0);
                }
            }
        });
        this.mBinding.buttonBack.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                BrowseIRActivity.this.onBackPressed();
            }
        });
        this.mBinding.buttonDown.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                BrowseIRActivity.this.closeBrowseActivity();
            }
        });
        this.mBinding.cancelButtonFrameLayout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                BrowseIRActivity.this.cancel();
            }
        });
    }

    /* access modifiers changed from: private */
    public void cancel() {
        this.mBinding.searchEditText.clearFocus();
        this.mBinding.cancelButtonFrameLayout.setVisibility(8);
        GuiUtils.hideKeyboard(this.mBinding.searchEditText, this);
        if (!TextUtils.isEmpty(this.mBinding.searchEditText.getText()) && this.mSearchButtonPressed) {
            this.mViewModel.tryNavigateUp();
            this.mSearchButtonPressed = false;
        }
        this.mBinding.searchEditText.setText("");
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        super.onStart();
        this.mViewModel.onStart(this.mAdapter);
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        attachActivityToVolumePopup();
        ConnectionStateUtil.getInstance().addListener(this, true);
        EventBus.getDefault().register(this);
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        ConnectionStateUtil.getInstance().removeListener(this);
        EventBus.getDefault().unregister(this);
    }

    /* access modifiers changed from: protected */
    public void onStop() {
        this.mViewModel.onStop();
        super.onStop();
    }

    public void onBackPressed() {
        if (!this.mViewModel.tryNavigateUp()) {
            closeBrowseActivity();
        }
    }

    /* access modifiers changed from: private */
    public void closeBrowseActivity() {
        GuiUtils.hideKeyboard(this.mBinding.searchEditText, this);
        if (this.mViewModel.isSearchRunning()) {
            BrowseIRManager.reset();
        }
        super.onBackPressed();
        overridePendingTransition(0, R.anim.slide_out_down);
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        this.mBinding.setViewModel((BrowseIRViewModel) null);
        this.mViewModel.dispose();
        this.mViewModel = null;
        super.onDestroy();
    }

    public void onStateUpdate(ConnectionState newState) {
        switch (newState) {
            case DISCONNECTED:
            case INVALID_SESSION:
            case NOT_CONNECTED_TO_RADIO:
            case NO_WIFI_OR_ETHERNET:
                NavigationHelper.goToHome(this);
                return;
            default:
                return;
        }
    }

    @Subscribe
    public void onShowLoadingScreen(ShowLoadingProgressEvent event) {
        this.mBinding.browseRecyclerView.scrollToPosition(0);
    }

    @Subscribe
    public void onPlayStationInitiated(PlayStationEvent event) {
        if (!isFinishing()) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (!BrowseIRActivity.this.isFinishing()) {
                        BrowseIRActivity.this.closeBrowseActivity();
                    }
                }
            });
        }
    }
}
