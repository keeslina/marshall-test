package com.frontier_silicon.components.common;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

public class PinSanitizer extends BaseSanitizer {
    /* access modifiers changed from: private */
    public IPinSanitizerListener mSanitizerListener;

    public interface IPinSanitizerListener {
        void onNewPIN(boolean z);

        void onPinTooBig();
    }

    public void appendSanitizerToEditText(EditText editText, Context context, IPinSanitizerListener sanitizerListener) {
        this.mEditText = editText;
        this.mContext = context;
        this.mSanitizerListener = sanitizerListener;
        this.mEditText.addTextChangedListener(new TextWatcher() {
            int numberOfAddedChars = 0;
            int startIndexOfChange = 0;

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                this.startIndexOfChange = start;
                this.numberOfAddedChars = count;
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                PinSanitizer.this.hideError();
            }

            public void afterTextChanged(Editable editableText) {
                if (PinSanitizer.this.limitLengthOfPin(editableText, this.startIndexOfChange, this.numberOfAddedChars)) {
                    PinSanitizer.this.mSanitizerListener.onPinTooBig();
                }
                if (PinSanitizer.this.mSanitizerListener != null) {
                    PinSanitizer.this.mSanitizerListener.onNewPIN(editableText.length() == FsComponentsConfig.LENGTH_OF_PIN);
                }
            }
        });
    }

    /* access modifiers changed from: private */
    public boolean limitLengthOfPin(Editable editableText, int startIndexOfChange, int numberOfAddedChars) {
        return super.limitLengthOfText(editableText, startIndexOfChange, numberOfAddedChars, FsComponentsConfig.LENGTH_OF_PIN);
    }
}
