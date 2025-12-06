package com.zoundindustries.marshall.help;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.UEActivityBase;
import com.frontier_silicon.loggerlib.FsLogger;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityContactBinding;

public class ContactActivity extends UEActivityBase {
    private ActivityContactBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_contact, (ViewGroup) null);
        this.mBinding = (ActivityContactBinding) DataBindingUtil.bind(rootView);
        setContentView(rootView);
        setupAppBar();
        enableUpNavigation();
        setTitle((CharSequence) getResources().getString(R.string.contact_caps));
        init();
    }

    private void init() {
        this.mBinding.buttonSendEmail.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    ContactActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(ContactActivity.this.getResources().getString(R.string.link_marshall_contact_support))));
                } catch (ActivityNotFoundException e) {
                    FsLogger.log("ActivityNotFoundException - No browser found.");
                }
            }
        });
        this.mBinding.buttonGoToWebSite.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                try {
                    ContactActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(ContactActivity.this.getResources().getString(R.string.link_marshall_shop))));
                } catch (ActivityNotFoundException e) {
                    FsLogger.log("ActivityNotFoundException - No browser found.");
                }
            }
        });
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
