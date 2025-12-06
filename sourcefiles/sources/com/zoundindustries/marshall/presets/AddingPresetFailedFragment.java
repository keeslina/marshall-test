package com.zoundindustries.marshall.presets;

import android.content.Context;
import android.databinding.DataBindingUtil;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.content.ContextCompat;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import com.apps_lib.multiroom.AnimatedDialogFragmentBase;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FailedPresetDialogBinding;

public class AddingPresetFailedFragment extends AnimatedDialogFragmentBase {
    private FailedPresetDialogBinding mBinding;

    public static DialogFragment newInstance() {
        return new AddingPresetFailedFragment();
    }

    @Nullable
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.failed_preset_dialog, container, false);
        this.mBinding = (FailedPresetDialogBinding) DataBindingUtil.bind(rootView);
        this.mBinding.setViewModel(new FailedToSavePresetViewModel(this, getActivity()));
        init();
        Window window = getDialog().getWindow();
        if (window != null) {
            window.requestFeature(1);
        }
        return rootView;
    }

    private void init() {
        int sizeInPixel = (int) convertDpToPixel(15.0f, getContext());
        Spannable content2 = new SpannableString(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_2));
        Spannable content3 = new SpannableString(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_3));
        Spannable content4 = new SpannableString(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_4));
        Drawable cloudIcon = ContextCompat.getDrawable(getContext(), R.drawable.ic_cloud_white);
        cloudIcon.setBounds(0, 0, sizeInPixel, sizeInPixel);
        ImageSpan cloudImageSpan = new ImageSpan(cloudIcon, 1) {
            public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
                Drawable b = getDrawable();
                canvas.save();
                canvas.translate(x, (float) ((bottom - b.getBounds().bottom) - (paint.getFontMetricsInt().descent / 2)));
                b.draw(canvas);
                canvas.restore();
            }
        };
        Spannable imagePlaceholder = new SpannableString("             ");
        imagePlaceholder.setSpan(cloudImageSpan, 2, 12, 17);
        Spannable content6 = new SpannableString(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_6));
        Drawable presetAddIcon = ContextCompat.getDrawable(getContext(), R.drawable.add_preset_icon);
        presetAddIcon.setBounds(0, 0, sizeInPixel, sizeInPixel);
        AnonymousClass2 r0 = new ImageSpan(presetAddIcon, 0) {
            public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
                Drawable b = getDrawable();
                canvas.save();
                canvas.translate(x, (float) ((bottom - b.getBounds().bottom) - (paint.getFontMetricsInt().descent / 2)));
                b.draw(canvas);
                canvas.restore();
            }
        };
        Spannable imagePlaceholder2 = new SpannableString(" (   ) ");
        imagePlaceholder2.setSpan(r0, 3, 4, 17);
        this.mBinding.contentTextMsgP1.setText(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_1));
        TextView textView = this.mBinding.contentTextMsgP2;
        textView.setText((Spanned) TextUtils.concat(new CharSequence[]{content2, content3, content4, imagePlaceholder, new SpannableString(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_5))}));
        this.mBinding.contentTextMsgP3.setText((Spanned) TextUtils.concat(new CharSequence[]{content6, imagePlaceholder2, new SpannableString(getResources().getString(R.string.preset_failed_content_how_to_add_a_preset_7))}));
    }

    public static float convertDpToPixel(float dp, Context context) {
        return (((float) context.getResources().getDisplayMetrics().densityDpi) / 160.0f) * dp;
    }
}
