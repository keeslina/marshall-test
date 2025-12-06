package com.frontier_silicon.components.common;

import android.content.Context;
import android.text.Editable;
import android.widget.EditText;

public class BaseSanitizer {
    protected Context mContext;
    protected EditText mEditText;

    /* access modifiers changed from: protected */
    public boolean limitLengthOfText(Editable editableText, int startIndexOfChange, int numberOfAddedChars, int maxLength) {
        if (editableText.length() <= maxLength || editableText.length() - maxLength <= 0) {
            return false;
        }
        replaceLastCharacters(editableText, maxLength);
        return true;
    }

    private void replaceLastCharacters(Editable editable, int maxSize) {
        for (int i = maxSize; i < editable.length(); i++) {
            editable.replace(i, i + 1, "");
        }
    }

    public void hideError() {
        this.mEditText.setError((CharSequence) null);
    }

    public void dispose() {
        this.mContext = null;
        this.mEditText = null;
    }
}
