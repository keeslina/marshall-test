package com.apps_lib.multiroom.setup.normalSetup;

import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivityHiddenSsidAuthChooserBinding;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HiddenSSIDAuthTypeChooserActivity extends UEActivityBase {
    private ActivityHiddenSsidAuthChooserBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_hidden_ssid_auth_chooser, (ViewGroup) null);
        this.mBinding = (ActivityHiddenSsidAuthChooserBinding) DataBindingUtil.bind(rootView);
        setContentView(rootView);
        setupAppBar();
        enableUpNavigation();
        setTitle(R.string.ssid_auth_types_chooser_title);
        initListView();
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

    private void initListView() {
        final List<String> authTypeListArray = new ArrayList<>(Arrays.asList(getResources().getStringArray(R.array.auth_types_array)));
        this.mBinding.authOptionsListView.setAdapter(new HiddenSSIDTextAdapter(this, R.layout.auth_enc_list_item, authTypeListArray));
        this.mBinding.authOptionsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                HiddenSSIDAuthTypeChooserActivity.this.finishWithResult((String) authTypeListArray.get(position));
            }
        });
    }

    /* access modifiers changed from: private */
    public void finishWithResult(String securityType) {
        Intent data = new Intent();
        data.putExtra("AUTH_TYPE_AS_STRING", securityType);
        setResult(-1, data);
        finish();
    }
}
