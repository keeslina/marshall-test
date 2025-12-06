package com.apps_lib.multiroom.widgets;

import android.content.Context;
import android.support.v7.widget.AppCompatEditText;
import android.util.AttributeSet;
import android.view.KeyEvent;

public class EditTextWithBackEvent extends AppCompatEditText {
    private EditTextImeBackListener mOnImeBack;

    public interface EditTextImeBackListener {
        void onImeBack(EditTextWithBackEvent editTextWithBackEvent, String str);
    }

    public EditTextWithBackEvent(Context context) {
        super(context);
    }

    public EditTextWithBackEvent(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public EditTextWithBackEvent(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public boolean onKeyPreIme(int keyCode, KeyEvent event) {
        if (event.getKeyCode() == 4 && event.getAction() == 1 && this.mOnImeBack != null) {
            this.mOnImeBack.onImeBack(this, getText().toString());
        }
        return super.dispatchKeyEvent(event);
    }

    public void setOnEditTextImeBackListener(EditTextImeBackListener listener) {
        this.mOnImeBack = listener;
    }
}
