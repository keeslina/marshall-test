package com.zoundindustries.marshall.setup.update;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import com.apps_lib.multiroom.NavigationHelper;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.setup.presets.AllFinishedActivity;
import com.zoundindustries.marshall.setup.presets.ChoosePresetsTypeActivityMarshall;

public class UpdateFragment5 extends Fragment {
    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.update_screen_content_5, container, false);
        ((Button) view.findViewById(R.id.buttonAddPresets)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(UpdateFragment5.this.getActivity(), ChoosePresetsTypeActivityMarshall.class, NavigationHelper.AnimationType.SlideToLeft, true);
            }
        });
        ((Button) view.findViewById(R.id.buttonSkip)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(UpdateFragment5.this.getActivity(), AllFinishedActivity.class, NavigationHelper.AnimationType.SlideToLeft, true);
            }
        });
        return view;
    }
}
