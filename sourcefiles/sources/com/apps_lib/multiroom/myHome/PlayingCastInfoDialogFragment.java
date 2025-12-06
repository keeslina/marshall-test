package com.apps_lib.multiroom.myHome;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.frontier_silicon.components.common.ExternalAppsOpener;

public class PlayingCastInfoDialogFragment extends AnimatedDialogFragmentBase {
    public static DialogFragment newInstance() {
        return new PlayingCastInfoDialogFragment();
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_playing_cast_info, container, false);
        setupControls(view);
        return view;
    }

    private void setupControls(View view) {
        view.findViewById(R.id.buttonClose).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                PlayingCastInfoDialogFragment.this.dismiss();
            }
        });
        view.findViewById(R.id.buttonGetGoogleCastApp).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                PlayingCastInfoDialogFragment.this.dismiss();
                ExternalAppsOpener.openGoogleCast(PlayingCastInfoDialogFragment.this.getActivity());
            }
        });
        view.findViewById(R.id.buttonLearnMore).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                PlayingCastInfoDialogFragment.this.dismiss();
                NavigationHelper.openWebViewActivityForURL(PlayingCastInfoDialogFragment.this.getActivity(), NavigationHelper.AnimationType.Normal, PlayingCastInfoDialogFragment.this.getActivity().getString(R.string.google_cast_learn_cast_multiroom));
            }
        });
    }
}
