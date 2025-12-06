package com.r0adkll.slidr.widget;

import android.content.Context;
import android.support.v4.view.ViewCompat;
import android.support.v4.view.ViewGroupCompat;
import android.support.v4.widget.ViewDragHelper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import com.r0adkll.slidr.model.SlidrConfig;

public class SliderPanel extends FrameLayout {
    private static final int MIN_FLING_VELOCITY = 400;
    private ViewDragHelper.Callback mBottomCallback;
    /* access modifiers changed from: private */
    public SlidrConfig mConfig;
    /* access modifiers changed from: private */
    public View mDecorView;
    private View mDimView;
    /* access modifiers changed from: private */
    public ViewDragHelper mDragHelper;
    /* access modifiers changed from: private */
    public int mEdgePosition;
    private ViewDragHelper.Callback mHorizontalCallback;
    /* access modifiers changed from: private */
    public boolean mIsEdgeTouched;
    private boolean mIsLocked;
    private ViewDragHelper.Callback mLeftCallback;
    /* access modifiers changed from: private */
    public OnPanelSlideListener mListener;
    private ViewDragHelper.Callback mRightCallback;
    /* access modifiers changed from: private */
    public int mScreenHeight;
    /* access modifiers changed from: private */
    public int mScreenWidth;
    private ViewDragHelper.Callback mTopCallback;
    private ViewDragHelper.Callback mVerticalCallback;

    public interface OnPanelSlideListener {
        void onClosed();

        void onOpened();

        void onSlideChange(float f);

        void onStateChanged(int i);
    }

    public SliderPanel(Context context) {
        super(context);
        this.mIsLocked = false;
        this.mIsEdgeTouched = false;
        this.mLeftCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                boolean edgeCase;
                if (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mDragHelper.isEdgeTouched(SliderPanel.this.mEdgePosition, pointerId)) {
                    edgeCase = true;
                } else {
                    edgeCase = false;
                }
                return child.getId() == SliderPanel.this.mDecorView.getId() && edgeCase;
            }

            public int clampViewPositionHorizontal(View child, int left, int dx) {
                return SliderPanel.clamp(left, 0, SliderPanel.this.mScreenWidth);
            }

            public int getViewHorizontalDragRange(View child) {
                return SliderPanel.this.mScreenWidth;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int left = releasedChild.getLeft();
                int settleLeft = 0;
                int leftThreshold = (int) (((float) SliderPanel.this.getWidth()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isVerticalSwiping = Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (xvel > 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    } else if (left > leftThreshold) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    }
                } else if (xvel == 0.0f && left > leftThreshold) {
                    settleLeft = SliderPanel.this.mScreenWidth;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(settleLeft, releasedChild.getTop());
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) left) / ((float) SliderPanel.this.mScreenWidth));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getLeft() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mRightCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                boolean edgeCase;
                if (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mDragHelper.isEdgeTouched(SliderPanel.this.mEdgePosition, pointerId)) {
                    edgeCase = true;
                } else {
                    edgeCase = false;
                }
                return child.getId() == SliderPanel.this.mDecorView.getId() && edgeCase;
            }

            public int clampViewPositionHorizontal(View child, int left, int dx) {
                return SliderPanel.clamp(left, -SliderPanel.this.mScreenWidth, 0);
            }

            public int getViewHorizontalDragRange(View child) {
                return SliderPanel.this.mScreenWidth;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int left = releasedChild.getLeft();
                int settleLeft = 0;
                int leftThreshold = (int) (((float) SliderPanel.this.getWidth()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isVerticalSwiping = Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (xvel < 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    } else if (left < (-leftThreshold)) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    }
                } else if (xvel == 0.0f && left < (-leftThreshold)) {
                    settleLeft = -SliderPanel.this.mScreenWidth;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(settleLeft, releasedChild.getTop());
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(left)) / ((float) SliderPanel.this.mScreenWidth));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getLeft() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mTopCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                return child.getId() == SliderPanel.this.mDecorView.getId() && (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mIsEdgeTouched);
            }

            public int clampViewPositionVertical(View child, int top, int dy) {
                return SliderPanel.clamp(top, 0, SliderPanel.this.mScreenHeight);
            }

            public int getViewVerticalDragRange(View child) {
                return SliderPanel.this.mScreenHeight;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int top = releasedChild.getTop();
                int settleTop = 0;
                int topThreshold = (int) (((float) SliderPanel.this.getHeight()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isSideSwiping = Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (yvel > 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    } else if (top > topThreshold) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    }
                } else if (yvel == 0.0f && top > topThreshold) {
                    settleTop = SliderPanel.this.mScreenHeight;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), settleTop);
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(top)) / ((float) SliderPanel.this.mScreenHeight));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getTop() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mBottomCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                return child.getId() == SliderPanel.this.mDecorView.getId() && (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mIsEdgeTouched);
            }

            public int clampViewPositionVertical(View child, int top, int dy) {
                return SliderPanel.clamp(top, -SliderPanel.this.mScreenHeight, 0);
            }

            public int getViewVerticalDragRange(View child) {
                return SliderPanel.this.mScreenHeight;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int top = releasedChild.getTop();
                int settleTop = 0;
                int topThreshold = (int) (((float) SliderPanel.this.getHeight()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isSideSwiping = Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (yvel < 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    } else if (top < (-topThreshold)) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    }
                } else if (yvel == 0.0f && top < (-topThreshold)) {
                    settleTop = -SliderPanel.this.mScreenHeight;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), settleTop);
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(top)) / ((float) SliderPanel.this.mScreenHeight));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getTop() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mVerticalCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                return child.getId() == SliderPanel.this.mDecorView.getId() && (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mIsEdgeTouched);
            }

            public int clampViewPositionVertical(View child, int top, int dy) {
                return SliderPanel.clamp(top, -SliderPanel.this.mScreenHeight, SliderPanel.this.mScreenHeight);
            }

            public int getViewVerticalDragRange(View child) {
                return SliderPanel.this.mScreenHeight;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int top = releasedChild.getTop();
                int settleTop = 0;
                int topThreshold = (int) (((float) SliderPanel.this.getHeight()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isSideSwiping = Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (yvel > 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    } else if (top > topThreshold) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    }
                } else if (yvel < 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    } else if (top < (-topThreshold)) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    }
                } else if (top > topThreshold) {
                    settleTop = SliderPanel.this.mScreenHeight;
                } else if (top < (-topThreshold)) {
                    settleTop = -SliderPanel.this.mScreenHeight;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), settleTop);
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(top)) / ((float) SliderPanel.this.mScreenHeight));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getTop() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mHorizontalCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                boolean edgeCase;
                if (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mDragHelper.isEdgeTouched(SliderPanel.this.mEdgePosition, pointerId)) {
                    edgeCase = true;
                } else {
                    edgeCase = false;
                }
                return child.getId() == SliderPanel.this.mDecorView.getId() && edgeCase;
            }

            public int clampViewPositionHorizontal(View child, int left, int dx) {
                return SliderPanel.clamp(left, -SliderPanel.this.mScreenWidth, SliderPanel.this.mScreenWidth);
            }

            public int getViewHorizontalDragRange(View child) {
                return SliderPanel.this.mScreenWidth;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int left = releasedChild.getLeft();
                int settleLeft = 0;
                int leftThreshold = (int) (((float) SliderPanel.this.getWidth()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isVerticalSwiping = Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (xvel > 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    } else if (left > leftThreshold) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    }
                } else if (xvel < 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    } else if (left < (-leftThreshold)) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    }
                } else if (left > leftThreshold) {
                    settleLeft = SliderPanel.this.mScreenWidth;
                } else if (left < (-leftThreshold)) {
                    settleLeft = -SliderPanel.this.mScreenWidth;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(settleLeft, releasedChild.getTop());
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(left)) / ((float) SliderPanel.this.mScreenWidth));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getLeft() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
    }

    public SliderPanel(Context context, View decorView) {
        this(context, decorView, (SlidrConfig) null);
    }

    public SliderPanel(Context context, View decorView, SlidrConfig config) {
        super(context);
        this.mIsLocked = false;
        this.mIsEdgeTouched = false;
        this.mLeftCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                boolean edgeCase;
                if (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mDragHelper.isEdgeTouched(SliderPanel.this.mEdgePosition, pointerId)) {
                    edgeCase = true;
                } else {
                    edgeCase = false;
                }
                return child.getId() == SliderPanel.this.mDecorView.getId() && edgeCase;
            }

            public int clampViewPositionHorizontal(View child, int left, int dx) {
                return SliderPanel.clamp(left, 0, SliderPanel.this.mScreenWidth);
            }

            public int getViewHorizontalDragRange(View child) {
                return SliderPanel.this.mScreenWidth;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int left = releasedChild.getLeft();
                int settleLeft = 0;
                int leftThreshold = (int) (((float) SliderPanel.this.getWidth()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isVerticalSwiping = Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (xvel > 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    } else if (left > leftThreshold) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    }
                } else if (xvel == 0.0f && left > leftThreshold) {
                    settleLeft = SliderPanel.this.mScreenWidth;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(settleLeft, releasedChild.getTop());
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) left) / ((float) SliderPanel.this.mScreenWidth));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getLeft() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mRightCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                boolean edgeCase;
                if (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mDragHelper.isEdgeTouched(SliderPanel.this.mEdgePosition, pointerId)) {
                    edgeCase = true;
                } else {
                    edgeCase = false;
                }
                return child.getId() == SliderPanel.this.mDecorView.getId() && edgeCase;
            }

            public int clampViewPositionHorizontal(View child, int left, int dx) {
                return SliderPanel.clamp(left, -SliderPanel.this.mScreenWidth, 0);
            }

            public int getViewHorizontalDragRange(View child) {
                return SliderPanel.this.mScreenWidth;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int left = releasedChild.getLeft();
                int settleLeft = 0;
                int leftThreshold = (int) (((float) SliderPanel.this.getWidth()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isVerticalSwiping = Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (xvel < 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    } else if (left < (-leftThreshold)) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    }
                } else if (xvel == 0.0f && left < (-leftThreshold)) {
                    settleLeft = -SliderPanel.this.mScreenWidth;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(settleLeft, releasedChild.getTop());
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(left)) / ((float) SliderPanel.this.mScreenWidth));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getLeft() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mTopCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                return child.getId() == SliderPanel.this.mDecorView.getId() && (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mIsEdgeTouched);
            }

            public int clampViewPositionVertical(View child, int top, int dy) {
                return SliderPanel.clamp(top, 0, SliderPanel.this.mScreenHeight);
            }

            public int getViewVerticalDragRange(View child) {
                return SliderPanel.this.mScreenHeight;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int top = releasedChild.getTop();
                int settleTop = 0;
                int topThreshold = (int) (((float) SliderPanel.this.getHeight()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isSideSwiping = Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (yvel > 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    } else if (top > topThreshold) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    }
                } else if (yvel == 0.0f && top > topThreshold) {
                    settleTop = SliderPanel.this.mScreenHeight;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), settleTop);
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(top)) / ((float) SliderPanel.this.mScreenHeight));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getTop() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mBottomCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                return child.getId() == SliderPanel.this.mDecorView.getId() && (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mIsEdgeTouched);
            }

            public int clampViewPositionVertical(View child, int top, int dy) {
                return SliderPanel.clamp(top, -SliderPanel.this.mScreenHeight, 0);
            }

            public int getViewVerticalDragRange(View child) {
                return SliderPanel.this.mScreenHeight;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int top = releasedChild.getTop();
                int settleTop = 0;
                int topThreshold = (int) (((float) SliderPanel.this.getHeight()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isSideSwiping = Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (yvel < 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    } else if (top < (-topThreshold)) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    }
                } else if (yvel == 0.0f && top < (-topThreshold)) {
                    settleTop = -SliderPanel.this.mScreenHeight;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), settleTop);
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(top)) / ((float) SliderPanel.this.mScreenHeight));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getTop() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mVerticalCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                return child.getId() == SliderPanel.this.mDecorView.getId() && (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mIsEdgeTouched);
            }

            public int clampViewPositionVertical(View child, int top, int dy) {
                return SliderPanel.clamp(top, -SliderPanel.this.mScreenHeight, SliderPanel.this.mScreenHeight);
            }

            public int getViewVerticalDragRange(View child) {
                return SliderPanel.this.mScreenHeight;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int top = releasedChild.getTop();
                int settleTop = 0;
                int topThreshold = (int) (((float) SliderPanel.this.getHeight()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isSideSwiping = Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (yvel > 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    } else if (top > topThreshold) {
                        settleTop = SliderPanel.this.mScreenHeight;
                    }
                } else if (yvel < 0.0f) {
                    if (Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isSideSwiping) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    } else if (top < (-topThreshold)) {
                        settleTop = -SliderPanel.this.mScreenHeight;
                    }
                } else if (top > topThreshold) {
                    settleTop = SliderPanel.this.mScreenHeight;
                } else if (top < (-topThreshold)) {
                    settleTop = -SliderPanel.this.mScreenHeight;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), settleTop);
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(top)) / ((float) SliderPanel.this.mScreenHeight));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getTop() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mHorizontalCallback = new ViewDragHelper.Callback() {
            public boolean tryCaptureView(View child, int pointerId) {
                boolean edgeCase;
                if (!SliderPanel.this.mConfig.isEdgeOnly() || SliderPanel.this.mDragHelper.isEdgeTouched(SliderPanel.this.mEdgePosition, pointerId)) {
                    edgeCase = true;
                } else {
                    edgeCase = false;
                }
                return child.getId() == SliderPanel.this.mDecorView.getId() && edgeCase;
            }

            public int clampViewPositionHorizontal(View child, int left, int dx) {
                return SliderPanel.clamp(left, -SliderPanel.this.mScreenWidth, SliderPanel.this.mScreenWidth);
            }

            public int getViewHorizontalDragRange(View child) {
                return SliderPanel.this.mScreenWidth;
            }

            public void onViewReleased(View releasedChild, float xvel, float yvel) {
                super.onViewReleased(releasedChild, xvel, yvel);
                int left = releasedChild.getLeft();
                int settleLeft = 0;
                int leftThreshold = (int) (((float) SliderPanel.this.getWidth()) * SliderPanel.this.mConfig.getDistanceThreshold());
                boolean isVerticalSwiping = Math.abs(yvel) > SliderPanel.this.mConfig.getVelocityThreshold();
                if (xvel > 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    } else if (left > leftThreshold) {
                        settleLeft = SliderPanel.this.mScreenWidth;
                    }
                } else if (xvel < 0.0f) {
                    if (Math.abs(xvel) > SliderPanel.this.mConfig.getVelocityThreshold() && !isVerticalSwiping) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    } else if (left < (-leftThreshold)) {
                        settleLeft = -SliderPanel.this.mScreenWidth;
                    }
                } else if (left > leftThreshold) {
                    settleLeft = SliderPanel.this.mScreenWidth;
                } else if (left < (-leftThreshold)) {
                    settleLeft = -SliderPanel.this.mScreenWidth;
                }
                SliderPanel.this.mDragHelper.settleCapturedViewAt(settleLeft, releasedChild.getTop());
                SliderPanel.this.invalidate();
            }

            public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
                super.onViewPositionChanged(changedView, left, top, dx, dy);
                float percent = 1.0f - (((float) Math.abs(left)) / ((float) SliderPanel.this.mScreenWidth));
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onSlideChange(percent);
                }
                SliderPanel.this.applyScrim(percent);
            }

            public void onViewDragStateChanged(int state) {
                super.onViewDragStateChanged(state);
                if (SliderPanel.this.mListener != null) {
                    SliderPanel.this.mListener.onStateChanged(state);
                }
                switch (state) {
                    case 0:
                        if (SliderPanel.this.mDecorView.getLeft() == 0) {
                            if (SliderPanel.this.mListener != null) {
                                SliderPanel.this.mListener.onOpened();
                                return;
                            }
                            return;
                        } else if (SliderPanel.this.mListener != null) {
                            SliderPanel.this.mListener.onClosed();
                            return;
                        } else {
                            return;
                        }
                    default:
                        return;
                }
            }
        };
        this.mDecorView = decorView;
        this.mConfig = config == null ? new SlidrConfig.Builder().build() : config;
        init();
    }

    public void setOnPanelSlideListener(OnPanelSlideListener listener) {
        this.mListener = listener;
    }

    private void init() {
        ViewDragHelper.Callback callback;
        this.mScreenWidth = getResources().getDisplayMetrics().widthPixels;
        float minVel = 400.0f * getResources().getDisplayMetrics().density;
        switch (this.mConfig.getPosition()) {
            case LEFT:
                callback = this.mLeftCallback;
                this.mEdgePosition = 1;
                break;
            case RIGHT:
                callback = this.mRightCallback;
                this.mEdgePosition = 2;
                break;
            case TOP:
                callback = this.mTopCallback;
                this.mEdgePosition = 4;
                break;
            case BOTTOM:
                callback = this.mBottomCallback;
                this.mEdgePosition = 8;
                break;
            case VERTICAL:
                callback = this.mVerticalCallback;
                this.mEdgePosition = 12;
                break;
            case HORIZONTAL:
                callback = this.mHorizontalCallback;
                this.mEdgePosition = 3;
                break;
            default:
                callback = this.mLeftCallback;
                this.mEdgePosition = 1;
                break;
        }
        this.mDragHelper = ViewDragHelper.create(this, this.mConfig.getSensitivity(), callback);
        this.mDragHelper.setMinVelocity(minVel);
        this.mDragHelper.setEdgeTrackingEnabled(this.mEdgePosition);
        ViewGroupCompat.setMotionEventSplittingEnabled(this, false);
        this.mDimView = new View(getContext());
        this.mDimView.setBackgroundColor(this.mConfig.getScrimColor());
        this.mDimView.setAlpha(this.mConfig.getScrimStartAlpha());
        addView(this.mDimView);
        post(new Runnable() {
            public void run() {
                int unused = SliderPanel.this.mScreenHeight = SliderPanel.this.getHeight();
            }
        });
    }

    public boolean onInterceptTouchEvent(MotionEvent ev) {
        boolean interceptForDrag;
        if (this.mIsLocked) {
            return false;
        }
        if (this.mConfig.isEdgeOnly()) {
            this.mIsEdgeTouched = canDragFromEdge(ev);
        }
        try {
            interceptForDrag = this.mDragHelper.shouldInterceptTouchEvent(ev);
        } catch (Exception e) {
            interceptForDrag = false;
        }
        if (!interceptForDrag || this.mIsLocked) {
            return false;
        }
        return true;
    }

    public boolean onTouchEvent(MotionEvent event) {
        if (this.mIsLocked) {
            return false;
        }
        try {
            this.mDragHelper.processTouchEvent(event);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public void computeScroll() {
        super.computeScroll();
        if (this.mDragHelper.continueSettling(true)) {
            ViewCompat.postInvalidateOnAnimation(this);
        }
    }

    public void lock() {
        this.mDragHelper.abort();
        this.mIsLocked = true;
    }

    public void unlock() {
        this.mDragHelper.abort();
        this.mIsLocked = false;
    }

    private boolean canDragFromEdge(MotionEvent ev) {
        boolean z = false;
        float x = ev.getX();
        float y = ev.getY();
        switch (this.mConfig.getPosition()) {
            case LEFT:
                if (x >= this.mConfig.getEdgeSize((float) getWidth())) {
                    return false;
                }
                return true;
            case RIGHT:
                if (x <= ((float) getWidth()) - this.mConfig.getEdgeSize((float) getWidth())) {
                    return false;
                }
                return true;
            case TOP:
                if (y >= this.mConfig.getEdgeSize((float) getHeight())) {
                    return false;
                }
                return true;
            case BOTTOM:
                if (y <= ((float) getHeight()) - this.mConfig.getEdgeSize((float) getHeight())) {
                    return false;
                }
                return true;
            case VERTICAL:
                if (y < this.mConfig.getEdgeSize((float) getHeight()) || y > ((float) getHeight()) - this.mConfig.getEdgeSize((float) getHeight())) {
                    z = true;
                }
                return z;
            case HORIZONTAL:
                if (x < this.mConfig.getEdgeSize((float) getWidth()) || x > ((float) getWidth()) - this.mConfig.getEdgeSize((float) getWidth())) {
                    z = true;
                }
                return z;
            default:
                return false;
        }
    }

    public void applyScrim(float percent) {
        this.mDimView.setAlpha(((this.mConfig.getScrimStartAlpha() - this.mConfig.getScrimEndAlpha()) * percent) + this.mConfig.getScrimEndAlpha());
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
