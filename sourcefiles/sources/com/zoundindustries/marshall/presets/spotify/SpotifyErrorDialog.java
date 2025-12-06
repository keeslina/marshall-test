package com.zoundindustries.marshall.presets.spotify;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.presets.spotify.AuthenticationScope;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.setup.presets.ChoosePresetsTypeActivityMarshall;

public class SpotifyErrorDialog extends AnimatedDialogFragmentBase {
    private AuthenticationScope mAuthenticationScope;

    public static DialogFragment newInstance(AuthenticationScope scope) {
        SpotifyErrorDialog spotifyErrorDialog = new SpotifyErrorDialog();
        spotifyErrorDialog.mAuthenticationScope = scope;
        return spotifyErrorDialog;
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_spotify_error, container, false);
        setupView(view);
        if (getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(1);
        }
        return view;
    }

    private void setupView(View view) {
        Radio radio;
        if (this.mAuthenticationScope == AuthenticationScope.AUTHENTICATION_AT_THE_END) {
            radio = ConnectionManager.getInstance().getLastSelectedDevice();
        } else {
            radio = SetupManager.getInstance().getRadioForPresets();
        }
        TextView textView = (TextView) view.findViewById(R.id.alertContent1);
        Context context = getContext();
        Object[] objArr = new Object[1];
        objArr[0] = radio != null ? radio.getFriendlyName() : "";
        textView.setText(context.getString(R.string.spotify_login_error_content, objArr));
        view.findViewById(R.id.buttonTryAgain).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SpotifyErrorDialog.this.tryAgain();
            }
        });
        view.findViewById(R.id.buttonTryLater).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SpotifyErrorDialog.this.tryLater();
            }
        });
    }

    /* access modifiers changed from: private */
    public void tryAgain() {
        dismiss();
    }

    /* access modifiers changed from: private */
    public void tryLater() {
        if (this.mAuthenticationScope == AuthenticationScope.AUTHENTICATION_AT_THE_BEGINNING) {
            dismiss();
            NavigationHelper.goToActivityClearingCurrentStack(getActivity(), ChoosePresetsTypeActivityMarshall.class, NavigationHelper.AnimationType.SlideToLeft);
        }
        dismiss();
    }
}
