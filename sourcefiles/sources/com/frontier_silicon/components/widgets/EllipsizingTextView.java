package com.frontier_silicon.components.widgets;

import android.content.Context;
import android.graphics.Canvas;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;
import com.frontier_silicon.FsComponentsLib.R;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class EllipsizingTextView extends TextView {
    private static String ELLIPSIS = "...";
    private final List<EllipsizeListener> ellipsizeListeners = new ArrayList();
    private String fullText;
    private boolean isEllipsized;
    private boolean isStale = true;
    private float lineAdditionalVerticalPadding = 0.0f;
    private float lineSpacingMultiplier = 1.0f;
    private boolean programmaticChange;

    public interface EllipsizeListener {
        void ellipsizeStateChanged(boolean z);
    }

    public EllipsizingTextView(Context context) {
        super(context);
        ELLIPSIS = context.getString(R.string.ellipsis);
    }

    public EllipsizingTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        ELLIPSIS = context.getString(R.string.ellipsis);
    }

    public EllipsizingTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        ELLIPSIS = context.getString(R.string.ellipsis);
    }

    public void addEllipsizeListener(EllipsizeListener listener) {
        if (listener == null) {
            throw new NullPointerException();
        }
        this.ellipsizeListeners.add(listener);
    }

    public void removeEllipsizeListener(EllipsizeListener listener) {
        this.ellipsizeListeners.remove(listener);
    }

    public boolean isEllipsized() {
        return this.isEllipsized;
    }

    public void setLineSpacing(float add, float mult) {
        this.lineAdditionalVerticalPadding = add;
        this.lineSpacingMultiplier = mult;
        super.setLineSpacing(add, mult);
    }

    /* access modifiers changed from: protected */
    public void onTextChanged(CharSequence text, int start, int before, int after) {
        super.onTextChanged(text, start, before, after);
        if (!this.programmaticChange) {
            this.fullText = text.toString();
            this.isStale = true;
        }
    }

    /* access modifiers changed from: protected */
    public void onDraw(Canvas canvas) {
        if (this.isStale) {
            resetText();
        }
        super.onDraw(canvas);
    }

    public int getMaxLines() {
        Class<TextView> textViewClassInstance = TextView.class;
        try {
            Field MaxMode = textViewClassInstance.getDeclaredField("mMaxMode");
            MaxMode.setAccessible(true);
            int mMaxMode = MaxMode.getInt(this);
            Field Maximum = textViewClassInstance.getDeclaredField("mMaximum");
            Maximum.setAccessible(true);
            int mMaximum = Maximum.getInt(this);
            Field LINES = textViewClassInstance.getDeclaredField("LINES");
            LINES.setAccessible(true);
            if (mMaxMode == LINES.getInt(this)) {
                return mMaximum;
            }
            return -1;
        } catch (NoSuchFieldException e) {
            ThrowableExtension.printStackTrace(e);
        } catch (IllegalAccessException e2) {
            ThrowableExtension.printStackTrace(e2);
        } catch (IllegalArgumentException e3) {
            ThrowableExtension.printStackTrace(e3);
        }
        return -1;
    }

    private void resetText() {
        Layout layout;
        int originalLineCount;
        int maxLines = getMaxLines();
        String workingText = this.fullText;
        boolean ellipsized = false;
        if (maxLines != -1 && (originalLineCount = layout.getLineCount()) > maxLines) {
            if (getEllipsize() == TextUtils.TruncateAt.START) {
                String workingText2 = this.fullText.substring(layout.getLineStart((originalLineCount - maxLines) - 1)).trim();
                while (true) {
                    if (createWorkingLayout(ELLIPSIS + workingText2).getLineCount() <= maxLines) {
                        break;
                    }
                    int firstSpace = workingText2.indexOf(32);
                    if (firstSpace == -1) {
                        workingText2 = workingText2.substring(1);
                    } else {
                        workingText2 = workingText2.substring(firstSpace + 1);
                    }
                }
                workingText = ELLIPSIS + workingText2;
            } else if (getEllipsize() == TextUtils.TruncateAt.END) {
                String workingText3 = this.fullText.substring(0, layout.getLineEnd(maxLines - 1)).trim();
                while (true) {
                    if (createWorkingLayout(workingText3 + ELLIPSIS).getLineCount() <= maxLines) {
                        break;
                    }
                    int lastSpace = workingText3.lastIndexOf(32);
                    if (lastSpace == -1) {
                        workingText3 = workingText3.substring(0, workingText3.length() - 1);
                    } else {
                        workingText3 = workingText3.substring(0, lastSpace);
                    }
                }
                workingText = workingText3 + ELLIPSIS;
            } else if (getEllipsize() == TextUtils.TruncateAt.MIDDLE) {
                boolean shrinkLeft = false;
                int firstOffset = (layout = createWorkingLayout(workingText)).getLineEnd(maxLines / 2);
                int secondOffset = (layout.getLineEnd(originalLineCount - 1) - firstOffset) + 1;
                String firstWorkingText = this.fullText.substring(0, firstOffset).trim();
                String secondWorkingText = this.fullText.substring(secondOffset).trim();
                while (true) {
                    if (createWorkingLayout(firstWorkingText + ELLIPSIS + secondWorkingText).getLineCount() <= maxLines) {
                        break;
                    } else if (shrinkLeft) {
                        shrinkLeft = false;
                        int lastSpace2 = firstWorkingText.lastIndexOf(32);
                        if (lastSpace2 == -1) {
                            firstWorkingText = firstWorkingText.substring(0, firstWorkingText.length() - 1);
                        } else {
                            firstWorkingText = firstWorkingText.substring(0, lastSpace2);
                        }
                    } else {
                        shrinkLeft = true;
                        int firstSpace2 = secondWorkingText.indexOf(32);
                        if (firstSpace2 == -1) {
                            secondWorkingText = secondWorkingText.substring(1);
                        } else {
                            secondWorkingText = secondWorkingText.substring(firstSpace2 + 1);
                        }
                    }
                }
                workingText = firstWorkingText + ELLIPSIS + secondWorkingText;
            }
            ellipsized = true;
        }
        if (!workingText.equals(getText())) {
            this.programmaticChange = true;
            try {
                setText(workingText);
            } finally {
                this.programmaticChange = false;
            }
        }
        this.isStale = false;
        if (ellipsized != this.isEllipsized) {
            this.isEllipsized = ellipsized;
            for (EllipsizeListener listener : this.ellipsizeListeners) {
                listener.ellipsizeStateChanged(ellipsized);
            }
        }
    }

    private Layout createWorkingLayout(String workingText) {
        return new StaticLayout(workingText, getPaint(), (getWidth() - getPaddingLeft()) - getPaddingRight(), Layout.Alignment.ALIGN_NORMAL, this.lineSpacingMultiplier, this.lineAdditionalVerticalPadding, false);
    }
}
