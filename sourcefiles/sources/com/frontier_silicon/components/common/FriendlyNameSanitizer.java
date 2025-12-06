package com.frontier_silicon.components.common;

import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.TextView;
import com.frontier_silicon.FsComponentsLib.R;

public class FriendlyNameSanitizer extends BaseSanitizer {
    private String mAllowedChars;
    public boolean mIsManualChange = false;
    private int mMaxLengthOfFriendlyName = -1;
    /* access modifiers changed from: private */
    public IFriendlyNameSanitizerListener mSanitizerListener;
    private TextWatcher mTextWatcher;

    public interface IFriendlyNameSanitizerListener {
        void onBadFriendlyName(ErrorSanitizerMessageType errorSanitizerMessageType);

        void onNewFriendlyName(String str);

        void onSubmitFriendlyName(String str);
    }

    public FriendlyNameSanitizer(int maxLengthOfFriendlyName) {
        this.mMaxLengthOfFriendlyName = maxLengthOfFriendlyName;
    }

    public void appendSanitizerToEditText(EditText editText, Context context, IFriendlyNameSanitizerListener sanitizerListener) {
        this.mEditText = editText;
        this.mContext = context;
        this.mSanitizerListener = sanitizerListener;
        this.mAllowedChars = context.getString(R.string.allowed_friendly_name_chars);
        this.mAllowedChars += "<";
        this.mTextWatcher = new TextWatcher() {
            int numberOfAddedChars = 0;
            int startIndexOfChange = 0;

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                this.startIndexOfChange = start;
                this.numberOfAddedChars = count;
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                FriendlyNameSanitizer.this.hideError();
            }

            public void afterTextChanged(Editable editableText) {
                if (FriendlyNameSanitizer.this.mIsManualChange) {
                    FriendlyNameSanitizer.this.mIsManualChange = false;
                } else if (FriendlyNameSanitizer.this.limitLengthOfFriendlyName(editableText, this.startIndexOfChange, this.numberOfAddedChars)) {
                    FriendlyNameSanitizer.this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.BiggerThanSupportedLimit);
                } else if (!FriendlyNameSanitizer.this.removeMultipleWhiteSpacesFromBeginningOfString(editableText) && FriendlyNameSanitizer.this.mSanitizerListener != null) {
                    if (editableText.length() == 0) {
                        FriendlyNameSanitizer.this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.EmptyName);
                        return;
                    }
                    FriendlyNameSanitizer.this.mSanitizerListener.onNewFriendlyName(editableText.toString());
                    FriendlyNameSanitizer.this.sanitizeCharactersOfFriendlyName(editableText);
                }
            }
        };
        this.mEditText.addTextChangedListener(this.mTextWatcher);
        this.mEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == 6) {
                    String friendlyName = FriendlyNameSanitizer.this.mEditText.getText().toString().trim();
                    if (!TextUtils.isEmpty(friendlyName)) {
                        if (FriendlyNameSanitizer.this.mSanitizerListener != null) {
                            FriendlyNameSanitizer.this.hideError();
                            FriendlyNameSanitizer.this.mSanitizerListener.onSubmitFriendlyName(friendlyName);
                        }
                    } else if (FriendlyNameSanitizer.this.mSanitizerListener != null) {
                        FriendlyNameSanitizer.this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.EmptyName);
                    }
                }
                return false;
            }
        });
    }

    /* access modifiers changed from: private */
    public boolean limitLengthOfFriendlyName(Editable editableText, int startIndexOfChange, int numberOfAddedChars) {
        return super.limitLengthOfText(editableText, startIndexOfChange, numberOfAddedChars, this.mMaxLengthOfFriendlyName);
    }

    /* access modifiers changed from: private */
    public boolean removeMultipleWhiteSpacesFromBeginningOfString(Editable editableText) {
        boolean firstWhiteSpaceWasAlreadyFound = false;
        boolean multipleWhiteSpacesWereFound = false;
        int charIndex = 0;
        for (int i = 0; i < editableText.length() && Character.isWhitespace(Character.valueOf(editableText.charAt(charIndex)).charValue()); i++) {
            if (firstWhiteSpaceWasAlreadyFound) {
                editableText.replace(charIndex, charIndex + 1, "");
                multipleWhiteSpacesWereFound = true;
            } else {
                firstWhiteSpaceWasAlreadyFound = true;
                charIndex++;
            }
        }
        if (firstWhiteSpaceWasAlreadyFound && editableText.length() == 1 && this.mSanitizerListener != null) {
            editableText.replace(0, 1, "");
            this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.WhiteSpaceAtBeginning);
            return true;
        } else if (!multipleWhiteSpacesWereFound || this.mSanitizerListener == null) {
            return false;
        } else {
            this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.MultipleWhiteSpaces);
            return true;
        }
    }

    /* access modifiers changed from: private */
    public void sanitizeCharactersOfFriendlyName(Editable editableText) {
        boolean invalidCharWasFound = false;
        int charIndex = 0;
        for (int i = 0; i < editableText.length(); i++) {
            if (!characterIsValidForFriendlyName(Character.valueOf(editableText.charAt(charIndex)))) {
                invalidCharWasFound = true;
                editableText.replace(charIndex, charIndex + 1, "");
            } else {
                charIndex++;
            }
        }
        if (invalidCharWasFound) {
            this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.CharacterNotAllowed);
        } else {
            showWarningInCaseFriendlyNameIsEmpty();
        }
    }

    private void showWarningInCaseFriendlyNameIsEmpty() {
        if (TextUtils.isEmpty(this.mEditText.getText().toString())) {
            this.mSanitizerListener.onBadFriendlyName(ErrorSanitizerMessageType.EmptyName);
        }
    }

    private boolean characterIsValidForFriendlyName(Character c) {
        return Character.isLetterOrDigit(c.charValue()) || this.mAllowedChars.indexOf(c.charValue()) != -1;
    }

    public void dispose() {
        if (this.mEditText != null) {
            this.mEditText.removeTextChangedListener(this.mTextWatcher);
            this.mEditText.setOnEditorActionListener((TextView.OnEditorActionListener) null);
        }
        this.mSanitizerListener = null;
        super.dispose();
    }
}
