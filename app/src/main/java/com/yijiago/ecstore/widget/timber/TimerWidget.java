package com.yijiago.ecstore.widget.timber;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;

import com.yijiago.ecstore.R;

/**
 * 扩展 https://github.com/iwgang/CountdownView
 */
public class TimerWidget extends View {
    private BaseCountdown mCountdown;
    private CustomCountDownTimer mCustomCountDownTimer;
    private OnCountdownEndListener mOnCountdownEndListener;
    private OnCountdownIntervalListener mOnCountdownIntervalListener;

    private boolean isHideTimeBackground;
    private long mPreviousIntervalCallbackTime;
    private long mInterval;
    private long mRemainTime;

    public TimerWidget(Context context) {
        this(context, null);
    }

    public TimerWidget(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TimerWidget(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.TimerWidget);
        isHideTimeBackground = ta.getBoolean(R.styleable.TimerWidget_isHideTimeBackground, true);

        mCountdown = isHideTimeBackground ? new BaseCountdown() : new BackgroundCountdown();
        mCountdown.initStyleAttr(context, ta);
        ta.recycle();

        mCountdown.initialize();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int contentAllWidth = mCountdown.getAllContentWidth();
        int contentAllHeight = mCountdown.getAllContentHeight();
        int viewWidth = measureSize(1, contentAllWidth, widthMeasureSpec);
        int viewHeight = measureSize(2, contentAllHeight, heightMeasureSpec);
        setMeasuredDimension(viewWidth, viewHeight);

        mCountdown.onMeasure(this, viewWidth, viewHeight, contentAllWidth, contentAllHeight);
    }

    /**
     * measure view Size
     *
     * @param specType    1 width 2 height
     * @param contentSize all content view size
     * @param measureSpec spec
     * @return measureSize
     */
    private int measureSize(int specType, int contentSize, int measureSpec) {
        int result;
        int specMode = MeasureSpec.getMode(measureSpec);
        int specSize = MeasureSpec.getSize(measureSpec);

        if (specMode == MeasureSpec.EXACTLY) {
            result = Math.max(contentSize, specSize);
        } else {
            result = contentSize;

            if (specType == 1) {
                // width
                result += (getPaddingLeft() + getPaddingRight());
            } else {
                // height
                result += (getPaddingTop() + getPaddingBottom());
            }
        }

        return result;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        mCountdown.onDraw(canvas);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stop();
    }

    private void reLayout() {
        mCountdown.reLayout();
        requestLayout();
    }

    /**
     * 下面那个方法需要减当前时间 , 这个省略一步
     */
    public void startNew(long millisecond) {
        if (millisecond <= 0)
            return;

        start(millisecond - System.currentTimeMillis());
    }

    /**
     * start countdown
     *
     * @param millisecond millisecond
     */
    public void start(long millisecond) {
        if (millisecond <= 0)
            return;

        mPreviousIntervalCallbackTime = 0;

        if (null != mCustomCountDownTimer) {
            mCustomCountDownTimer.stop();
            mCustomCountDownTimer = null;
        }

        long countDownInterval;
        if (mCountdown.isShowMillisecond) {
            countDownInterval = 10;
            updateShow(millisecond);
        } else {
            countDownInterval = 1000;
        }

        mCustomCountDownTimer = new CustomCountDownTimer(millisecond, countDownInterval) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateShow(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                // countdown end
                allShowZero();
                // callback
                if (null != mOnCountdownEndListener) {
                    mOnCountdownEndListener.onEnd(TimerWidget.this);
                }
            }
        };
        mCustomCountDownTimer.start();
    }

    /**
     * stop countdown
     */
    public void stop() {
        if (null != mCustomCountDownTimer) mCustomCountDownTimer.stop();
    }

    /**
     * pause countdown
     */
    public void pause() {
        if (null != mCustomCountDownTimer) mCustomCountDownTimer.pause();
    }

    /**
     * pause countdown
     */
    public void restart() {
        if (null != mCustomCountDownTimer) mCustomCountDownTimer.restart();
    }

    /**
     * custom time show
     *
     * @param isShowDay         isShowDay
     * @param isShowHour        isShowHour
     * @param isShowMinute      isShowMinute
     * @param isShowSecond      isShowSecond
     * @param isShowMillisecond isShowMillisecond
     *                          <p>
     *                          use:{@link #dynamicShow(DynamicConfig)}
     */
    @Deprecated
    public void customTimeShow(boolean isShowDay, boolean isShowHour, boolean isShowMinute, boolean isShowSecond, boolean isShowMillisecond) {
        mCountdown.mHasSetIsShowDay = true;
        mCountdown.mHasSetIsShowHour = true;

        boolean isModCountdownInterval = mCountdown.refTimeShow(isShowDay, isShowHour, isShowMinute, isShowSecond, isShowMillisecond);

        // judgement modify countdown interval
        if (isModCountdownInterval) {
            start(mRemainTime);
        }
    }

    /**
     * set all time zero
     */
    public void allShowZero() {
        mCountdown.setTimes(0, 0, 0, 0, 0);
        invalidate();
    }

    /**
     * set countdown end callback listener
     *
     * @param onCountdownEndListener OnCountdownEndListener
     */
    public void setOnCountdownEndListener(OnCountdownEndListener onCountdownEndListener) {
        mOnCountdownEndListener = onCountdownEndListener;
    }

    /**
     * set interval callback listener
     *
     * @param interval                    interval time
     * @param onCountdownIntervalListener OnCountdownIntervalListener
     */
    public void setOnCountdownIntervalListener(long interval, OnCountdownIntervalListener onCountdownIntervalListener) {
        mInterval = interval;
        mOnCountdownIntervalListener = onCountdownIntervalListener;
    }

    /**
     * get day
     *
     * @return current day
     */
    public int getDay() {
        return mCountdown.mDay;
    }

    /**
     * get hour
     *
     * @return current hour
     */
    public int getHour() {
        return mCountdown.mHour;
    }

    /**
     * get minute
     *
     * @return current minute
     */
    public int getMinute() {
        return mCountdown.mMinute;
    }

    /**
     * get second
     *
     * @return current second
     */
    public int getSecond() {
        return mCountdown.mSecond;
    }

    /**
     * get remain time
     *
     * @return remain time ( millisecond )
     */
    public long getRemainTime() {
        return mRemainTime;
    }

    public void updateShow(long ms) {
        this.mRemainTime = ms;

        reSetTime(ms);

        // interval callback
        if (mInterval > 0 && null != mOnCountdownIntervalListener) {
            if (mPreviousIntervalCallbackTime == 0) {
                mPreviousIntervalCallbackTime = ms;
            } else if (ms + mInterval <= mPreviousIntervalCallbackTime) {
                mPreviousIntervalCallbackTime = ms;
                mOnCountdownIntervalListener.onInterval(this, mRemainTime);
            }
        }

        if (mCountdown.handlerAutoShowTime() || mCountdown.handlerDayLargeNinetyNine()) {
            reLayout();
        } else {
            invalidate();
        }
    }

    private void reSetTime(long ms) {
        int day = 0;
        int hour;

        if (!mCountdown.isConvertDaysToHours) {
            day = (int) (ms / (1000 * 60 * 60 * 24));
            hour = (int) ((ms % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        } else {
            hour = (int) (ms / (1000 * 60 * 60));
        }

        int minute = (int) ((ms % (1000 * 60 * 60)) / (1000 * 60));
        int second = (int) ((ms % (1000 * 60)) / 1000);
        int millisecond = (int) (ms % 1000);

        mCountdown.setTimes(day, hour, minute, second, millisecond);
    }

    public interface OnCountdownEndListener {
        void onEnd(TimerWidget cv);
    }

    public interface OnCountdownIntervalListener {
        void onInterval(TimerWidget cv, long remainTime);
    }

    /**
     * Dynamic show
     *
     * @param dynamicConfig DynamicConfig
     */
    public void dynamicShow(DynamicConfig dynamicConfig) {
        if (null == dynamicConfig) return;

        boolean isReLayout = false;
        boolean isInvalidate = false;

        Float timeTextSize = dynamicConfig.getTimeTextSize();
        if (null != timeTextSize) {
            mCountdown.setTimeTextSize(timeTextSize);
            isReLayout = true;
        }

        Float suffixTextSize = dynamicConfig.getSuffixTextSize();
        if (null != suffixTextSize) {
            mCountdown.setSuffixTextSize(suffixTextSize);
            isReLayout = true;
        }

        Integer timeTextColor = dynamicConfig.getTimeTextColor();
        if (null != timeTextColor) {
            mCountdown.setTimeTextColor(timeTextColor);
            isInvalidate = true;
        }

        Integer dayTextColor = dynamicConfig.getDayTextColor();
        if (null != dayTextColor) {
            mCountdown.setDayTextColor(dayTextColor);
            isInvalidate = true;
        }

        Integer suffixTextColor = dynamicConfig.getSuffixTextColor();
        if (null != suffixTextColor) {
            mCountdown.setSuffixTextColor(suffixTextColor);
            isInvalidate = true;
        }

        Boolean isTimeTextBold = dynamicConfig.isTimeTextBold();
        if (null != isTimeTextBold) {
            mCountdown.setTimeTextBold(isTimeTextBold);
            isReLayout = true;
        }

        Boolean isSuffixTimeTextBold = dynamicConfig.isSuffixTimeTextBold();
        if (null != isSuffixTimeTextBold) {
            mCountdown.setSuffixTextBold(isSuffixTimeTextBold);
            isReLayout = true;
        }

        // suffix text (all)
        String suffix = dynamicConfig.getSuffix();
        if (!TextUtils.isEmpty(suffix)) {
            mCountdown.setSuffix(suffix);
            isReLayout = true;
        }

        // suffix text
        String suffixDay = dynamicConfig.getSuffixDay();
        String suffixHour = dynamicConfig.getSuffixHour();
        String suffixMinute = dynamicConfig.getSuffixMinute();
        String suffixSecond = dynamicConfig.getSuffixSecond();
        String suffixMillisecond = dynamicConfig.getSuffixMillisecond();
        if (mCountdown.setSuffix(suffixDay, suffixHour, suffixMinute, suffixSecond, suffixMillisecond)) {
            isReLayout = true;
        }

        // suffix margin (all)
        Float suffixLRMargin = dynamicConfig.getSuffixLRMargin();
        if (null != suffixLRMargin) {
            mCountdown.setSuffixLRMargin(suffixLRMargin);
            isReLayout = true;
        }

        // suffix margin
        Float suffixDayLeftMargin = dynamicConfig.getSuffixDayLeftMargin();
        Float suffixDayRightMargin = dynamicConfig.getSuffixDayRightMargin();
        Float suffixHourLeftMargin = dynamicConfig.getSuffixHourLeftMargin();
        Float suffixHourRightMargin = dynamicConfig.getSuffixHourRightMargin();
        Float suffixMinuteLeftMargin = dynamicConfig.getSuffixMinuteLeftMargin();
        Float suffixMinuteRightMargin = dynamicConfig.getSuffixMinuteRightMargin();
        Float suffixSecondLeftMargin = dynamicConfig.getSuffixSecondLeftMargin();
        Float suffixSecondRightMargin = dynamicConfig.getSuffixSecondRightMargin();
        Float suffixMillisecondRightMargin = dynamicConfig.getSuffixMillisecondLeftMargin();
        if (mCountdown.setSuffixMargin(suffixDayLeftMargin, suffixDayRightMargin, suffixHourLeftMargin, suffixHourRightMargin,
                suffixMinuteLeftMargin, suffixMinuteRightMargin, suffixSecondLeftMargin, suffixSecondRightMargin, suffixMillisecondRightMargin)) {
            isReLayout = true;
        }

        Integer suffixGravity = dynamicConfig.getSuffixGravity();
        if (null != suffixGravity) {
            mCountdown.setSuffixGravity(suffixGravity);
            isReLayout = true;
        }

        // judgement time show
        Boolean tempIsShowDay = dynamicConfig.isShowDay();
        Boolean tempIsShowHour = dynamicConfig.isShowHour();
        Boolean tempIsShowMinute = dynamicConfig.isShowMinute();
        Boolean tempIsShowSecond = dynamicConfig.isShowSecond();
        Boolean tempIsShowMillisecond = dynamicConfig.isShowMillisecond();
        if (null != tempIsShowDay || null != tempIsShowHour || null != tempIsShowMinute || null != tempIsShowSecond || null != tempIsShowMillisecond) {
            boolean isShowDay = mCountdown.isShowDay;
            if (null != tempIsShowDay) {
                isShowDay = tempIsShowDay;
                mCountdown.mHasSetIsShowDay = true;
            } else {
                mCountdown.mHasSetIsShowDay = false;
            }
            boolean isShowHour = mCountdown.isShowHour;
            if (null != tempIsShowHour) {
                isShowHour = tempIsShowHour;
                mCountdown.mHasSetIsShowHour = true;
            } else {
                mCountdown.mHasSetIsShowHour = false;
            }
            boolean isShowMinute = null != tempIsShowMinute ? tempIsShowMinute : mCountdown.isShowMinute;
            boolean isShowSecond = null != tempIsShowSecond ? tempIsShowSecond : mCountdown.isShowSecond;
            boolean isShowMillisecond = null != tempIsShowMillisecond ? tempIsShowMillisecond : mCountdown.isShowMillisecond;

            boolean isModCountdownInterval = mCountdown.refTimeShow(isShowDay, isShowHour, isShowMinute, isShowSecond, isShowMillisecond);

            // judgement modify countdown interval
            if (isModCountdownInterval) {
                start(mRemainTime);
            }

            isReLayout = true;
        }

        DynamicConfig.BackgroundInfo backgroundInfo = dynamicConfig.getBackgroundInfo();
        if (!isHideTimeBackground && null != backgroundInfo) {
            BackgroundCountdown backgroundCountdown = (BackgroundCountdown) mCountdown;

            Float size = backgroundInfo.getSize();
            if (null != size) {
                backgroundCountdown.setTimeBgSize(size);
                isReLayout = true;
            }

            Integer color = backgroundInfo.getColor();
            if (null != color) {
                backgroundCountdown.setTimeBgColor(color);
                isInvalidate = true;
            }

            Float radius = backgroundInfo.getRadius();
            if (null != radius) {
                backgroundCountdown.setTimeBgRadius(radius);
                isInvalidate = true;
            }

            Boolean isShowTimeBgDivisionLine = backgroundInfo.isShowTimeBgDivisionLine();
            if (null != isShowTimeBgDivisionLine) {
                backgroundCountdown.setIsShowTimeBgDivisionLine(isShowTimeBgDivisionLine);

                if (isShowTimeBgDivisionLine) {
                    Integer divisionLineColor = backgroundInfo.getDivisionLineColor();
                    if (null != divisionLineColor) {
                        backgroundCountdown.setTimeBgDivisionLineColor(divisionLineColor);
                    }

                    Float divisionLineSize = backgroundInfo.getDivisionLineSize();
                    if (null != divisionLineSize) {
                        backgroundCountdown.setTimeBgDivisionLineSize(divisionLineSize);
                    }
                }
                isInvalidate = true;
            }

            Boolean isShowTimeBgBorder = backgroundInfo.isShowTimeBgBorder();
            if (null != isShowTimeBgBorder) {
                backgroundCountdown.setIsShowTimeBgBorder(isShowTimeBgBorder);

                if (isShowTimeBgBorder) {
                    Integer borderColor = backgroundInfo.getBorderColor();
                    if (null != borderColor) {
                        backgroundCountdown.setTimeBgBorderColor(borderColor);
                    }

                    Float borderSize = backgroundInfo.getBorderSize();
                    if (null != borderSize) {
                        backgroundCountdown.setTimeBgBorderSize(borderSize);
                    }

                    Float borderRadius = backgroundInfo.getBorderRadius();
                    if (null != borderRadius) {
                        backgroundCountdown.setTimeBgBorderRadius(borderRadius);
                    }
                }
                isReLayout = true;
            }
        }

        Boolean tempIsConvertDaysToHours = dynamicConfig.isConvertDaysToHours();
        if (null != tempIsConvertDaysToHours && mCountdown.setConvertDaysToHours(tempIsConvertDaysToHours)) {
            reSetTime(getRemainTime());
            isReLayout = true;
        }

        if (isReLayout) {
            reLayout();
        } else if (isInvalidate) {
            invalidate();
        }
    }

    /**
     * BaseCountdown
     */

    class BaseCountdown {
        private static final String DEFAULT_SUFFIX = ":";
        private static final float DEFAULT_SUFFIX_LR_MARGIN = 3; // dp

        public int mDay, mHour, mMinute, mSecond, mMillisecond;
        public boolean isShowDay, isShowHour, isShowMinute, isShowSecond, isShowMillisecond;

        public boolean isConvertDaysToHours;
        public boolean mHasSetIsShowDay, mHasSetIsShowHour;

        protected Context mContext;
        protected String mSuffix, mSuffixDay, mSuffixHour, mSuffixMinute, mSuffixSecond, mSuffixMillisecond;
        protected float mSuffixDayTextWidth, mSuffixHourTextWidth, mSuffixMinuteTextWidth, mSuffixSecondTextWidth, mSuffixMillisecondTextWidth;
        protected boolean isDayLargeNinetyNine;
        protected Paint mTimeTextPaint, mSuffixTextPaint, mMeasureHourWidthPaint, mDayTimeTextPaint;
        protected float mLeftPaddingSize;
        protected float mSuffixDayLeftMargin, mSuffixDayRightMargin;
        protected float mSuffixSecondLeftMargin, mSuffixSecondRightMargin;
        protected float mSuffixHourLeftMargin, mSuffixHourRightMargin;
        protected float mSuffixMinuteLeftMargin, mSuffixMinuteRightMargin;
        protected float mSuffixMillisecondLeftMargin;
        protected float mSuffixDayTextBaseline, mSuffixHourTextBaseline, mSuffixMinuteTextBaseline, mSuffixSecondTextBaseline, mSuffixMillisecondTextBaseline;
        protected float mTimeTextWidth, mTimeTextHeight, mTimeTextBottom;
        protected int mSuffixGravity;

        private boolean hasSetSuffixDay, hasSetSuffixHour, hasSetSuffixMinute, hasSetSuffixSecond, hasSetSuffixMillisecond;
        private boolean hasCustomSomeSuffix;
        private float mSuffixLRMargin;
        private int mTimeTextColor;
        private float mTimeTextSize;
        private boolean isTimeTextBold;
        private int mSuffixTextColor;
        private float mSuffixTextSize;
        private boolean isSuffixTextBold;
        private float mDayTimeTextWidth, mHourTimeTextWidth;
        private float mTimeTextBaseline;

        private float mTempSuffixDayLeftMargin, mTempSuffixDayRightMargin;
        private float mTempSuffixHourLeftMargin, mTempSuffixHourRightMargin;
        private float mTempSuffixMinuteLeftMargin, mTempSuffixMinuteRightMargin;
        private float mTempSuffixSecondLeftMargin, mTempSuffixSecondRightMargin;
        private float mTempSuffixMillisecondLeftMargin;
        private String mTempSuffixMinute, mTempSuffixSecond;

        protected boolean isShowUnit;
        protected String dayUnit;
        protected String hourUnit;
        protected String minuteUnit;
        protected String secondUnit;
        protected int mDayTextColor;

        public void initStyleAttr(Context context, TypedArray ta) {
            mContext = context;
            isTimeTextBold = ta.getBoolean(R.styleable.TimerWidget_isTimeTextBold, false);
            mTimeTextSize = ta.getDimension(R.styleable.TimerWidget_timeTextSize, sp2px(mContext, 12));
            mTimeTextColor = ta.getColor(R.styleable.TimerWidget_timeTextColor, 0xFF000000);
            isShowDay = ta.getBoolean(R.styleable.TimerWidget_isShowDay, false);
            isShowHour = ta.getBoolean(R.styleable.TimerWidget_isShowHour, false);
            isShowMinute = ta.getBoolean(R.styleable.TimerWidget_isShowMinute, true);
            isShowSecond = ta.getBoolean(R.styleable.TimerWidget_isShowSecond, true);
            isShowMillisecond = ta.getBoolean(R.styleable.TimerWidget_isShowMillisecond, false);
            if (ta.getBoolean(R.styleable.TimerWidget_isHideTimeBackground, true)) {
                isConvertDaysToHours = ta.getBoolean(R.styleable.TimerWidget_isConvertDaysToHours, false);
            }
            isSuffixTextBold = ta.getBoolean(R.styleable.TimerWidget_isSuffixTextBold, false);
            mSuffixTextSize = ta.getDimension(R.styleable.TimerWidget_suffixTextSize, sp2px(mContext, 12));
            mSuffixTextColor = ta.getColor(R.styleable.TimerWidget_suffixTextColor, 0xFF000000);
            mSuffix = ta.getString(R.styleable.TimerWidget_suffix);
            mSuffixDay = ta.getString(R.styleable.TimerWidget_suffixDay);
            mSuffixHour = ta.getString(R.styleable.TimerWidget_suffixHour);
            mSuffixMinute = ta.getString(R.styleable.TimerWidget_suffixMinute);
            mSuffixSecond = ta.getString(R.styleable.TimerWidget_suffixSecond);
            mSuffixMillisecond = ta.getString(R.styleable.TimerWidget_suffixMillisecond);
            mSuffixGravity = ta.getInt(R.styleable.TimerWidget_suffixGravity, 1);
            mSuffixLRMargin = ta.getDimension(R.styleable.TimerWidget_suffixLRMargin, -1);
            mSuffixDayLeftMargin = ta.getDimension(R.styleable.TimerWidget_suffixDayLeftMargin, -1);
            mSuffixDayRightMargin = ta.getDimension(R.styleable.TimerWidget_suffixDayRightMargin, -1);
            mSuffixHourLeftMargin = ta.getDimension(R.styleable.TimerWidget_suffixHourLeftMargin, -1);
            mSuffixHourRightMargin = ta.getDimension(R.styleable.TimerWidget_suffixHourRightMargin, -1);
            mSuffixMinuteLeftMargin = ta.getDimension(R.styleable.TimerWidget_suffixMinuteLeftMargin, -1);
            mSuffixMinuteRightMargin = ta.getDimension(R.styleable.TimerWidget_suffixMinuteRightMargin, -1);
            mSuffixSecondLeftMargin = ta.getDimension(R.styleable.TimerWidget_suffixSecondLeftMargin, -1);
            mSuffixSecondRightMargin = ta.getDimension(R.styleable.TimerWidget_suffixSecondRightMargin, -1);
            mSuffixMillisecondLeftMargin = ta.getDimension(R.styleable.TimerWidget_suffixMillisecondLeftMargin, -1);

            mHasSetIsShowDay = ta.hasValue(R.styleable.TimerWidget_isShowDay);
            mHasSetIsShowHour = ta.hasValue(R.styleable.TimerWidget_isShowHour);

            isShowUnit = ta.getBoolean(R.styleable.TimerWidget_isShowUnit, false);
            dayUnit = ta.getString(R.styleable.TimerWidget_dayUnit);
            dayUnit = TextUtils.isEmpty(dayUnit) ? "" : dayUnit;
            hourUnit = ta.getString(R.styleable.TimerWidget_hourUnit);
            hourUnit = TextUtils.isEmpty(hourUnit) ? "" : hourUnit;
            minuteUnit = ta.getString(R.styleable.TimerWidget_minuteUnit);
            minuteUnit = TextUtils.isEmpty(minuteUnit) ? "" : minuteUnit;
            secondUnit = ta.getString(R.styleable.TimerWidget_secondUnit);
            secondUnit = TextUtils.isEmpty(secondUnit) ? "" : secondUnit;
            mDayTextColor = ta.getColor(R.styleable.TimerWidget_dayTextColor, mTimeTextColor);

            initTempSuffixMargin();

            // time validate
            if (!isShowDay && !isShowHour && !isShowMinute) isShowSecond = true;
            if (!isShowSecond) isShowMillisecond = false;
        }

        public void initialize() {
            initSuffixBase();

            // initialize
            initPaint();
            initSuffix();

            // regular time data
            // pick one of two (minute and second)
//        if (!isShowMinute && !isShowSecond) isShowSecond = true;
            if (!isShowSecond) isShowMillisecond = false;

            initTimeTextBaseInfo();
        }

        private void initSuffixBase() {
            hasSetSuffixDay = !TextUtils.isEmpty(mSuffixDay);
            hasSetSuffixHour = !TextUtils.isEmpty(mSuffixHour);
            hasSetSuffixMinute = !TextUtils.isEmpty(mSuffixMinute);
            hasSetSuffixSecond = !TextUtils.isEmpty(mSuffixSecond);
            hasSetSuffixMillisecond = !TextUtils.isEmpty(mSuffixMillisecond);

            if ((isShowDay && hasSetSuffixDay)
                    || (isShowHour && hasSetSuffixHour)
                    || (isShowMinute && hasSetSuffixMinute)
                    || (isShowSecond && hasSetSuffixSecond)
                    || (isShowMillisecond && hasSetSuffixMillisecond)) {
                hasCustomSomeSuffix = true;
            }

            mTempSuffixMinute = mSuffixMinute;
            mTempSuffixSecond = mSuffixSecond;
        }

        private void initTempSuffixMargin() {
            // temporarily saved suffix left and right margins
            mTempSuffixDayLeftMargin = mSuffixDayLeftMargin;
            mTempSuffixDayRightMargin = mSuffixDayRightMargin;
            mTempSuffixHourLeftMargin = mSuffixHourLeftMargin;
            mTempSuffixHourRightMargin = mSuffixHourRightMargin;
            mTempSuffixMinuteLeftMargin = mSuffixMinuteLeftMargin;
            mTempSuffixMinuteRightMargin = mSuffixMinuteRightMargin;
            mTempSuffixSecondLeftMargin = mSuffixSecondLeftMargin;
            mTempSuffixSecondRightMargin = mSuffixSecondRightMargin;
            mTempSuffixMillisecondLeftMargin = mSuffixMillisecondLeftMargin;
        }

        /**
         * initialize Paint
         */
        protected void initPaint() {
            // time text
            mTimeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mTimeTextPaint.setColor(mTimeTextColor);
            mTimeTextPaint.setTextAlign(Paint.Align.CENTER);
            mTimeTextPaint.setTextSize(mTimeTextSize);
            if (isTimeTextBold) {
                mTimeTextPaint.setFakeBoldText(true);
            }

            mDayTimeTextPaint = new Paint(mTimeTextPaint);
            mDayTimeTextPaint.setColor(mDayTextColor);

            // suffix text
            mSuffixTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mSuffixTextPaint.setColor(mSuffixTextColor);
            mSuffixTextPaint.setTextSize(mSuffixTextSize);
            if (isSuffixTextBold) {
                mSuffixTextPaint.setFakeBoldText(true);
            }

            mMeasureHourWidthPaint = new Paint();
            mMeasureHourWidthPaint.setTextSize(mTimeTextSize);
            if (isTimeTextBold) {
                mMeasureHourWidthPaint.setFakeBoldText(true);
            }
        }

        private void initSuffix() {
            boolean isSuffixNull = true;
            float mSuffixTextWidth = 0;
            float mDefSuffixTextWidth = mSuffixTextPaint.measureText(DEFAULT_SUFFIX);

            if (!TextUtils.isEmpty(mSuffix)) {
                isSuffixNull = false;
                mSuffixTextWidth = mSuffixTextPaint.measureText(mSuffix);
            }

            if (isShowDay) {
                if (hasSetSuffixDay) {
                    mSuffixDayTextWidth = mSuffixTextPaint.measureText(mSuffixDay);
                } else {
                    if (!isSuffixNull) {
                        mSuffixDay = mSuffix;
                        mSuffixDayTextWidth = mSuffixTextWidth;
                    } else if (!hasCustomSomeSuffix) {
                        mSuffixDay = DEFAULT_SUFFIX;
                        mSuffixDayTextWidth = mDefSuffixTextWidth;
                    }
                }
            } else {
                mSuffixDayTextWidth = 0;
            }

            if (isShowHour) {
                if (hasSetSuffixHour) {
                    mSuffixHourTextWidth = mSuffixTextPaint.measureText(mSuffixHour);
                } else {
                    if (!isSuffixNull) {
                        mSuffixHour = mSuffix;
                        mSuffixHourTextWidth = mSuffixTextWidth;
                    } else if (!hasCustomSomeSuffix) {
                        mSuffixHour = DEFAULT_SUFFIX;
                        mSuffixHourTextWidth = mDefSuffixTextWidth;
                    }
                }
            } else {
                mSuffixHourTextWidth = 0;
            }

            if (isShowMinute) {
                if (hasSetSuffixMinute) {
                    mSuffixMinuteTextWidth = mSuffixTextPaint.measureText(mSuffixMinute);
                } else if (isShowSecond) {
                    if (!isSuffixNull) {
                        mSuffixMinute = mSuffix;
                        mSuffixMinuteTextWidth = mSuffixTextWidth;
                    } else if (!hasCustomSomeSuffix) {
                        mSuffixMinute = DEFAULT_SUFFIX;
                        mSuffixMinuteTextWidth = mDefSuffixTextWidth;
                    }
                } else {
                    mSuffixMinuteTextWidth = 0;
                }
            } else {
                mSuffixMinuteTextWidth = 0;
            }

            if (isShowSecond) {
                if (hasSetSuffixSecond) {
                    mSuffixSecondTextWidth = mSuffixTextPaint.measureText(mSuffixSecond);
                } else if (isShowMillisecond) {
                    if (!isSuffixNull) {
                        mSuffixSecond = mSuffix;
                        mSuffixSecondTextWidth = mSuffixTextWidth;
                    } else if (!hasCustomSomeSuffix) {
                        mSuffixSecond = DEFAULT_SUFFIX;
                        mSuffixSecondTextWidth = mDefSuffixTextWidth;
                    }
                } else {
                    mSuffixSecondTextWidth = 0;
                }
            } else {
                mSuffixSecondTextWidth = 0;
            }

            if (isShowMillisecond && hasCustomSomeSuffix && hasSetSuffixMillisecond) {
                mSuffixMillisecondTextWidth = mSuffixTextPaint.measureText(mSuffixMillisecond);
            } else {
                mSuffixMillisecondTextWidth = 0;
            }

            initSuffixMargin();
        }

        /**
         * initialize suffix margin
         */
        private void initSuffixMargin() {
            int defSuffixLRMargin = dp2px(mContext, DEFAULT_SUFFIX_LR_MARGIN);
            boolean isSuffixLRMarginNull = true;

            if (mSuffixLRMargin >= 0) {
                isSuffixLRMarginNull = false;
            }

            if (isShowDay && mSuffixDayTextWidth > 0) {
                if (mSuffixDayLeftMargin < 0) {
                    if (!isSuffixLRMarginNull) {
                        mSuffixDayLeftMargin = mSuffixLRMargin;
                    } else {
                        mSuffixDayLeftMargin = defSuffixLRMargin;
                    }
                }

                if (mSuffixDayRightMargin < 0) {
                    if (!isSuffixLRMarginNull) {
                        mSuffixDayRightMargin = mSuffixLRMargin;
                    } else {
                        mSuffixDayRightMargin = defSuffixLRMargin;
                    }
                }
            } else {
                mSuffixDayLeftMargin = 0;
                mSuffixDayRightMargin = 0;
            }

            if (isShowHour && mSuffixHourTextWidth > 0) {
                if (mSuffixHourLeftMargin < 0) {
                    if (!isSuffixLRMarginNull) {
                        mSuffixHourLeftMargin = mSuffixLRMargin;
                    } else {
                        mSuffixHourLeftMargin = defSuffixLRMargin;
                    }
                }

                if (mSuffixHourRightMargin < 0) {
                    if (!isSuffixLRMarginNull) {
                        mSuffixHourRightMargin = mSuffixLRMargin;
                    } else {
                        mSuffixHourRightMargin = defSuffixLRMargin;
                    }
                }
            } else {
                mSuffixHourLeftMargin = 0;
                mSuffixHourRightMargin = 0;
            }

            if (isShowMinute && mSuffixMinuteTextWidth > 0) {
                if (mSuffixMinuteLeftMargin < 0) {
                    if (!isSuffixLRMarginNull) {
                        mSuffixMinuteLeftMargin = mSuffixLRMargin;
                    } else {
                        mSuffixMinuteLeftMargin = defSuffixLRMargin;
                    }
                }

                if (isShowSecond) {
                    if (mSuffixMinuteRightMargin < 0) {
                        if (!isSuffixLRMarginNull) {
                            mSuffixMinuteRightMargin = mSuffixLRMargin;
                        } else {
                            mSuffixMinuteRightMargin = defSuffixLRMargin;
                        }
                    }
                } else {
                    mSuffixMinuteRightMargin = 0;
                }
            } else {
                mSuffixMinuteLeftMargin = 0;
                mSuffixMinuteRightMargin = 0;
            }

            if (isShowSecond) {
                if (mSuffixSecondTextWidth > 0) {
                    if (mSuffixSecondLeftMargin < 0) {
                        if (!isSuffixLRMarginNull) {
                            mSuffixSecondLeftMargin = mSuffixLRMargin;
                        } else {
                            mSuffixSecondLeftMargin = defSuffixLRMargin;
                        }
                    }

                    if (isShowMillisecond) {
                        if (mSuffixSecondRightMargin < 0) {
                            if (!isSuffixLRMarginNull) {
                                mSuffixSecondRightMargin = mSuffixLRMargin;
                            } else {
                                mSuffixSecondRightMargin = defSuffixLRMargin;
                            }
                        }
                    } else {
                        mSuffixSecondRightMargin = 0;
                    }
                } else {
                    mSuffixSecondLeftMargin = 0;
                    mSuffixSecondRightMargin = 0;
                }

                if (isShowMillisecond && mSuffixMillisecondTextWidth > 0) {
                    if (mSuffixMillisecondLeftMargin < 0) {
                        if (!isSuffixLRMarginNull) {
                            mSuffixMillisecondLeftMargin = mSuffixLRMargin;
                        } else {
                            mSuffixMillisecondLeftMargin = defSuffixLRMargin;
                        }
                    }
                } else {
                    mSuffixMillisecondLeftMargin = 0;
                }
            } else {
                mSuffixSecondLeftMargin = 0;
                mSuffixSecondRightMargin = 0;
                mSuffixMillisecondLeftMargin = 0;
            }
        }

        protected void initTimeTextBaseInfo() {
            // initialize time text width and height
            Rect rect = new Rect();
            mTimeTextPaint.getTextBounds("00", 0, 2, rect);
            mTimeTextWidth = rect.width();
            mTimeTextHeight = rect.height();
            mTimeTextBottom = rect.bottom;
        }

        private void initTimeTextBaseline(int viewHeight, int viewPaddingTop, int viewPaddingBottom) {
            if (viewPaddingTop == viewPaddingBottom) {
                // center
                mTimeTextBaseline = viewHeight / 2 + mTimeTextHeight / 2 - mTimeTextBottom;
            } else {
                // padding top
                mTimeTextBaseline = viewHeight - (viewHeight - viewPaddingTop) + mTimeTextHeight - mTimeTextBottom;
            }

            if (isShowDay && mSuffixDayTextWidth > 0) {
                mSuffixDayTextBaseline = getSuffixTextBaseLine(mSuffixDay);
            }

            if (isShowHour && mSuffixHourTextWidth > 0) {
                mSuffixHourTextBaseline = getSuffixTextBaseLine(mSuffixHour);
            }

            if (isShowMinute && mSuffixMinuteTextWidth > 0) {
                mSuffixMinuteTextBaseline = getSuffixTextBaseLine(mSuffixMinute);
            }

            if (mSuffixSecondTextWidth > 0) {
                mSuffixSecondTextBaseline = getSuffixTextBaseLine(mSuffixSecond);
            }

            if (isShowMillisecond && mSuffixMillisecondTextWidth > 0) {
                mSuffixMillisecondTextBaseline = getSuffixTextBaseLine(mSuffixMillisecond);
            }
        }

        private float getSuffixTextBaseLine(String suffixText) {
            Rect tempRect = new Rect();
            mSuffixTextPaint.getTextBounds(suffixText, 0, suffixText.length(), tempRect);

            float ret;
            switch (mSuffixGravity) {
                case 0:
                    // top
                    ret = mTimeTextBaseline - mTimeTextHeight - tempRect.top;
                    break;
                default:
                case 1:
                    // center
                    ret = mTimeTextBaseline - mTimeTextHeight / 2 + tempRect.height() / 2;
                    break;
                case 2:
                    // bottom
                    ret = mTimeTextBaseline - tempRect.bottom;
                    break;
            }

            return ret;
        }

        protected final float getAllContentWidthBase(float timeWidth) {
            float width = (mSuffixDayTextWidth + mSuffixHourTextWidth + mSuffixMinuteTextWidth + mSuffixSecondTextWidth + mSuffixMillisecondTextWidth);
            width += (mSuffixDayLeftMargin + mSuffixDayRightMargin + mSuffixHourLeftMargin + mSuffixHourRightMargin
                    + mSuffixMinuteLeftMargin + mSuffixMinuteRightMargin + mSuffixSecondLeftMargin + mSuffixSecondRightMargin + mSuffixMillisecondLeftMargin);

            if (isConvertDaysToHours) {
                width += getDayAndHourContentWidth();
            } else if (isShowHour) {
                width += timeWidth;
            }

            if (isShowMinute) {
                width += timeWidth;
            }

            if (isShowSecond) {
                width += timeWidth;
            }

            if (isShowMillisecond) {
                width += timeWidth;
            }
            return width;
        }

        private float getDayAndHourContentWidth() {
            float width = 0;

            Rect tempRect = new Rect();

            if (isShowDay) {
                String tempDay = formatNum(mDay);
                mTimeTextPaint.getTextBounds(tempDay, 0, tempDay.length(), tempRect);
                mDayTimeTextWidth = tempRect.width();

                width += mDayTimeTextWidth;
            }

            if (isShowHour) {
                String tempHour = formatNum(mHour);
                mMeasureHourWidthPaint.getTextBounds(tempHour, 0, tempHour.length(), tempRect);
                mHourTimeTextWidth = tempRect.width();

                width += mHourTimeTextWidth;
            }

            return width;
        }

        /**
         * get all view width
         *
         * @return all view width
         */
        public int getAllContentWidth() {
            float width = getAllContentWidthBase(mTimeTextWidth);

            if (!isConvertDaysToHours && isShowDay) {
                if (isDayLargeNinetyNine) {
                    Rect rect = new Rect();
                    String tempDay = String.valueOf(mDay);
                    mTimeTextPaint.getTextBounds(tempDay, 0, tempDay.length(), rect);
                    mDayTimeTextWidth = rect.width();
                    width += mDayTimeTextWidth;
                } else {
                    mDayTimeTextWidth = mTimeTextWidth;
                    width += mTimeTextWidth;
                }

                // TODO 扩展
                if (isShowUnit && isHideTimeBackground) {
                    final Rect rect = new Rect();
                    if (!TextUtils.isEmpty(dayUnit)) {
                        mTimeTextPaint.getTextBounds(dayUnit, 0, dayUnit.length(), rect);
                        mDayTimeTextWidth += rect.width();
                        width += rect.width();
                    }
                }
            }

            return (int) Math.ceil(width);
        }

        public int getAllContentHeight() {
            return (int) mTimeTextHeight;
        }

        public void onMeasure(View v, int viewWidth, int viewHeight, int allContentWidth, int allContentHeight) {
            initTimeTextBaseline(viewHeight, v.getPaddingTop(), v.getPaddingBottom());
            mLeftPaddingSize = v.getPaddingLeft() == v.getPaddingRight() ? (viewWidth - allContentWidth) / 2 : v.getPaddingLeft();
        }

        public void onDraw(Canvas canvas) {
            // not background
            float mHourLeft;
            float mMinuteLeft;
            float mSecondLeft;

            if (isShowDay) {
                // draw day text
                canvas.drawText(mDay + dayUnit, mLeftPaddingSize + mDayTimeTextWidth / 2, mTimeTextBaseline, mTimeTextPaint);
                if (mSuffixDayTextWidth > 0) {
                    // draw day suffix
                    canvas.drawText(mSuffixDay, mLeftPaddingSize + mDayTimeTextWidth + mSuffixDayLeftMargin, mSuffixDayTextBaseline, mSuffixTextPaint);
                }

                // hour left point
                mHourLeft = mLeftPaddingSize + mDayTimeTextWidth + mSuffixDayTextWidth + mSuffixDayLeftMargin + mSuffixDayRightMargin;
            } else {
                // hour left point
                mHourLeft = mLeftPaddingSize;
            }

            if (isShowHour) {
                // draw hour text
                float curTimeTextWidth = isConvertDaysToHours ? mHourTimeTextWidth : mTimeTextWidth;
                canvas.drawText(formatNum(mHour), mHourLeft + curTimeTextWidth / 2, mTimeTextBaseline, mTimeTextPaint);
                if (mSuffixHourTextWidth > 0) {
                    // draw hour suffix
                    canvas.drawText(mSuffixHour, mHourLeft + curTimeTextWidth + mSuffixHourLeftMargin, mSuffixHourTextBaseline, mSuffixTextPaint);
                }

                // minute left point
                mMinuteLeft = mHourLeft + curTimeTextWidth + mSuffixHourTextWidth + mSuffixHourLeftMargin + mSuffixHourRightMargin;
            } else {
                // minute left point
                mMinuteLeft = mHourLeft;
            }

            if (isShowMinute) {
                // draw minute text
                canvas.drawText(formatNum(mMinute), mMinuteLeft + mTimeTextWidth / 2, mTimeTextBaseline, mTimeTextPaint);
                if (mSuffixMinuteTextWidth > 0) {
                    // draw minute suffix
                    canvas.drawText(mSuffixMinute, mMinuteLeft + mTimeTextWidth + mSuffixMinuteLeftMargin, mSuffixMinuteTextBaseline, mSuffixTextPaint);
                }

                // second left point
                mSecondLeft = mMinuteLeft + mTimeTextWidth + mSuffixMinuteTextWidth + mSuffixMinuteLeftMargin + mSuffixMinuteRightMargin;
            } else {
                // second left point
                mSecondLeft = mMinuteLeft;
            }

            if (isShowSecond) {
                // draw second text
                canvas.drawText(formatNum(mSecond), mSecondLeft + mTimeTextWidth / 2, mTimeTextBaseline, mTimeTextPaint);
                if (mSuffixSecondTextWidth > 0) {
                    // draw second suffix
                    canvas.drawText(mSuffixSecond, mSecondLeft + mTimeTextWidth + mSuffixSecondLeftMargin, mSuffixSecondTextBaseline, mSuffixTextPaint);
                }

                if (isShowMillisecond) {
                    // millisecond left point
                    float mMillisecondLeft = mSecondLeft + mTimeTextWidth + mSuffixSecondTextWidth + mSuffixSecondLeftMargin + mSuffixSecondRightMargin;
                    // draw millisecond text
                    canvas.drawText(formatMillisecond(mMillisecond), mMillisecondLeft + mTimeTextWidth / 2, mTimeTextBaseline, mTimeTextPaint);
                    if (mSuffixMillisecondTextWidth > 0) {
                        // draw millisecond suffix
                        canvas.drawText(mSuffixMillisecond, mMillisecondLeft + mTimeTextWidth + mSuffixMillisecondLeftMargin, mSuffixMillisecondTextBaseline, mSuffixTextPaint);
                    }
                }
            }
        }

        public boolean refTimeShow(boolean isShowDay, boolean isShowHour, boolean isShowMinute, boolean isShowSecond, boolean isShowMillisecond) {
            if (!isShowSecond) isShowMillisecond = false;

            boolean isModCountdownInterval = false;
            if (this.isShowDay != isShowDay) {
                this.isShowDay = isShowDay;
                // reset day margins
                if (isShowDay) {
                    mSuffixDayLeftMargin = mTempSuffixDayLeftMargin;
                    mSuffixDayRightMargin = mTempSuffixDayRightMargin;
                }
            }

            if (this.isShowHour != isShowHour) {
                this.isShowHour = isShowHour;
                // reset hour margins
                if (isShowHour) {
                    mSuffixHourLeftMargin = mTempSuffixHourLeftMargin;
                    mSuffixHourRightMargin = mTempSuffixHourRightMargin;
                }
            }

            if (this.isShowMinute != isShowMinute) {
                this.isShowMinute = isShowMinute;
                // reset minute margins
                if (isShowMinute) {
                    mSuffixMinuteLeftMargin = mTempSuffixMinuteLeftMargin;
                    mSuffixMinuteRightMargin = mTempSuffixMinuteRightMargin;
                    mSuffixMinute = mTempSuffixMinute;
                }
            }

            if (this.isShowSecond != isShowSecond) {
                this.isShowSecond = isShowSecond;
                isModCountdownInterval = true;

                // reset second margins
                if (isShowSecond) {
                    mSuffixSecondLeftMargin = mTempSuffixSecondLeftMargin;
                    mSuffixSecondRightMargin = mTempSuffixSecondRightMargin;
                    mSuffixSecond = mTempSuffixSecond;
                } else {
                    mSuffixMinute = mTempSuffixMinute;
                }

                mSuffixMinuteLeftMargin = mTempSuffixMinuteLeftMargin;
                mSuffixMinuteRightMargin = mTempSuffixMinuteRightMargin;
            }

            if (this.isShowMillisecond != isShowMillisecond) {
                this.isShowMillisecond = isShowMillisecond;
                isModCountdownInterval = true;

                // reset millisecond margins
                if (isShowMillisecond) {
                    mSuffixMillisecondLeftMargin = mTempSuffixMillisecondLeftMargin;
                } else {
                    mSuffixSecond = mTempSuffixSecond;
                }

                mSuffixSecondLeftMargin = mTempSuffixSecondLeftMargin;
                mSuffixSecondRightMargin = mTempSuffixSecondRightMargin;
            }

            return isModCountdownInterval;
        }

        public boolean handlerAutoShowTime() {
            boolean isReLayout = false;
            if (!mHasSetIsShowDay) {
                if (!isShowDay && mDay > 0) {
                    // auto show day
                    // judgement auto show hour
                    if (!mHasSetIsShowHour) {
                        refTimeShow(true, true, isShowMinute, isShowSecond, isShowMillisecond);
                    } else {
                        refTimeShow(true, isShowHour, isShowMinute, isShowSecond, isShowMillisecond);
                    }
                    isReLayout = true;
                } else if (isShowDay && mDay == 0) {
                    // auto hide day
                    refTimeShow(false, isShowHour, isShowMinute, isShowSecond, isShowMillisecond);
                    isReLayout = true;
                } else {
                    if (!mHasSetIsShowHour) {
                        if (!isShowHour && (mDay > 0 || mHour > 0)) {
                            // auto show hour
                            refTimeShow(isShowDay, true, isShowMinute, isShowSecond, isShowMillisecond);
                            isReLayout = true;
                        } else if (isShowHour && mDay == 0 && mHour == 0) {
                            // auto hide hour
                            refTimeShow(false, false, isShowMinute, isShowSecond, isShowMillisecond);
                            isReLayout = true;
                        }
                    }
                }
            } else {
                if (!mHasSetIsShowHour) {
                    if (!isShowHour && (mDay > 0 || mHour > 0)) {
                        // auto show hour
                        refTimeShow(isShowDay, true, isShowMinute, isShowSecond, isShowMillisecond);
                        isReLayout = true;
                    } else if (isShowHour && mDay == 0 && mHour == 0) {
                        // auto hide hour
                        refTimeShow(isShowDay, false, isShowMinute, isShowSecond, isShowMillisecond);
                        isReLayout = true;
                    }
                }
            }

            return isReLayout;
        }

        public boolean handlerDayLargeNinetyNine() {
            boolean isReLayout = false;
            if (isShowDay) {
                // handler large ninety nine
                if (!isDayLargeNinetyNine && mDay > 99) {
                    isDayLargeNinetyNine = true;
                    isReLayout = true;
                } else if (isDayLargeNinetyNine && mDay <= 99) {
                    isDayLargeNinetyNine = false;
                    isReLayout = true;
                }
            }
            return isReLayout;
        }

        public void setTimes(int day, int hour, int minute, int second, int millisecond) {
            mDay = day;
            mHour = hour;
            mMinute = minute;
            mSecond = second;
            mMillisecond = millisecond;
        }

        public void reLayout() {
            initSuffix();
            initTimeTextBaseInfo();
        }

        public void setTimeTextSize(float textSize) {
            if (textSize > 0) {
                mTimeTextSize = sp2px(mContext, textSize);
                mTimeTextPaint.setTextSize(mTimeTextSize);
            }
        }

        public void setTimeTextColor(int textColor) {
            mTimeTextColor = textColor;
            mTimeTextPaint.setColor(mTimeTextColor);
        }

        public void setDayTextColor(int dayTextColor) {
            mDayTextColor = dayTextColor;
            mDayTimeTextPaint.setColor(dayTextColor);
        }

        public void setTimeTextBold(boolean isBold) {
            isTimeTextBold = isBold;
            mTimeTextPaint.setFakeBoldText(isTimeTextBold);
        }

        public void setSuffixTextSize(float textSize) {
            if (textSize > 0) {
                mSuffixTextSize = sp2px(mContext, textSize);
                mSuffixTextPaint.setTextSize(mSuffixTextSize);
            }
        }

        public void setSuffixTextColor(int textColor) {
            mSuffixTextColor = textColor;
            mSuffixTextPaint.setColor(mSuffixTextColor);
        }

        public void setSuffixTextBold(boolean isBold) {
            isSuffixTextBold = isBold;
            mSuffixTextPaint.setFakeBoldText(isSuffixTextBold);
        }

        public void setSuffix(String suffix) {
            mSuffix = suffix;
            setSuffix(mSuffix, mSuffix, mSuffix, mSuffix, mSuffix);
        }

        public boolean setConvertDaysToHours(boolean isConvertDaysToHours) {
            if (this.isConvertDaysToHours == isConvertDaysToHours) return false;
            this.isConvertDaysToHours = isConvertDaysToHours;
            return true;
        }

        public boolean setSuffix(String suffixDay, String suffixHour, String suffixMinute, String suffixSecond, String suffixMillisecond) {
            boolean isRef = false;

            if (null != suffixDay) {
                mSuffixDay = suffixDay;
                isRef = true;
            }

            if (null != suffixHour) {
                mSuffixHour = suffixHour;
                isRef = true;
            }

            if (null != suffixMinute) {
                mSuffixMinute = suffixMinute;
                isRef = true;
            }

            if (null != suffixSecond) {
                mSuffixSecond = suffixSecond;
                isRef = true;
            }

            if (null != suffixMillisecond) {
                mSuffixMillisecond = suffixMillisecond;
                isRef = true;
            }

            if (isRef) initSuffixBase();

            return isRef;
        }

        public void setSuffixLRMargin(float suffixLRMargin) {
            mSuffixLRMargin = dp2px(mContext, suffixLRMargin);
            setSuffixMargin(mSuffixDayLeftMargin, mSuffixDayLeftMargin,
                    mSuffixDayLeftMargin, mSuffixDayLeftMargin,
                    mSuffixDayLeftMargin, mSuffixDayLeftMargin,
                    mSuffixDayLeftMargin, mSuffixDayLeftMargin,
                    mSuffixDayLeftMargin);
        }

        public boolean setSuffixMargin(Float suffixDayMarginL, Float suffixDayMarginR,
                                       Float suffixHourMarginL, Float suffixHourMarginR,
                                       Float suffixMinuteMarginL, Float suffixMinuteMarginR,
                                       Float suffixSecondMarginL, Float suffixSecondMarginR,
                                       Float suffixMillisecondMarginL) {
            boolean isRef = false;

            if (null != suffixDayMarginL) {
                mSuffixDayLeftMargin = dp2px(mContext, suffixDayMarginL);
                isRef = true;
            }
            if (null != suffixDayMarginR) {
                mSuffixDayRightMargin = dp2px(mContext, suffixDayMarginR);
                isRef = true;
            }

            if (null != suffixHourMarginL) {
                mSuffixHourLeftMargin = dp2px(mContext, suffixHourMarginL);
                isRef = true;
            }
            if (null != suffixHourMarginR) {
                mSuffixHourRightMargin = dp2px(mContext, suffixHourMarginR);
                isRef = true;
            }

            if (null != suffixMinuteMarginL) {
                mSuffixMinuteLeftMargin = dp2px(mContext, suffixMinuteMarginL);
                isRef = true;
            }
            if (null != suffixMinuteMarginR) {
                mSuffixMinuteRightMargin = dp2px(mContext, suffixMinuteMarginR);
                isRef = true;
            }

            if (null != suffixSecondMarginL) {
                mSuffixSecondLeftMargin = dp2px(mContext, suffixSecondMarginL);
                isRef = true;
            }
            if (null != suffixSecondMarginR) {
                mSuffixSecondRightMargin = dp2px(mContext, suffixSecondMarginR);
                isRef = true;
            }

            if (null != suffixMillisecondMarginL) {
                mSuffixMillisecondLeftMargin = dp2px(mContext, suffixMillisecondMarginL);
                isRef = true;
            }


            if (isRef) initTempSuffixMargin();

            return isRef;
        }

        public void setSuffixGravity(int suffixGravity) {
            mSuffixGravity = suffixGravity;
        }

    }

    /**
     * BackgroundCountdown
     */

    class BackgroundCountdown extends BaseCountdown {

        private static final float DEFAULT_TIME_BG_DIVISION_LINE_SIZE = 0.5f; // dp
        private static final float DEFAULT_TIME_BG_BORDER_SIZE = 1f; // dp

        private boolean isDrawBg;
        private boolean isShowTimeBgDivisionLine;
        private int mTimeBgDivisionLineColor;
        private float mTimeBgDivisionLineSize;
        private float mTimeBgRadius;
        private float mTimeBgSize;
        private int mTimeBgColor;
        private Paint mTimeBgPaint, mTimeBgBorderPaint, mTimeBgDivisionLinePaint, mDayTimeBgPaint;
        private float mDefSetTimeBgSize;
        private float mDayTimeBgWidth;
        private RectF mDayBgRectF, mHourBgRectF, mMinuteBgRectF, mSecondBgRectF, mMillisecondBgRectF;
        private RectF mDayBgBorderRectF, mHourBgBorderRectF, mMinuteBgBorderRectF, mSecondBgBorderRectF, mMillisecondBgBorderRectF;
        private float mTimeBgDivisionLineYPos;
        private float mTimeTextBaseY;
        private boolean isShowTimeBgBorder;
        private float mTimeBgBorderSize;
        private float mTimeBgBorderRadius;
        private int mTimeBgBorderColor;

        protected int mDayBgColor;

        @Override
        public void initStyleAttr(Context context, TypedArray ta) {
            super.initStyleAttr(context, ta);

            mTimeBgColor = ta.getColor(R.styleable.TimerWidget_timeBgColor, 0xFF444444);
            mTimeBgRadius = ta.getDimension(R.styleable.TimerWidget_timeBgRadius, 0);
            isShowTimeBgDivisionLine = ta.getBoolean(R.styleable.TimerWidget_isShowTimeBgDivisionLine, true);
            mTimeBgDivisionLineColor = ta.getColor(R.styleable.TimerWidget_timeBgDivisionLineColor, Color.parseColor("#30FFFFFF"));
            mTimeBgDivisionLineSize = ta.getDimension(R.styleable.TimerWidget_timeBgDivisionLineSize, dp2px(context, DEFAULT_TIME_BG_DIVISION_LINE_SIZE));
            mTimeBgSize = ta.getDimension(R.styleable.TimerWidget_timeBgSize, 0);
            mDefSetTimeBgSize = mTimeBgSize;
            mTimeBgBorderSize = ta.getDimension(R.styleable.TimerWidget_timeBgBorderSize, dp2px(context, DEFAULT_TIME_BG_BORDER_SIZE));
            mTimeBgBorderRadius = ta.getDimension(R.styleable.TimerWidget_timeBgBorderRadius, 0);
            mTimeBgBorderColor = ta.getColor(R.styleable.TimerWidget_timeBgBorderColor, 0xFF000000);
            isShowTimeBgBorder = ta.getBoolean(R.styleable.TimerWidget_isShowTimeBgBorder, false);

            mDayBgColor = ta.getColor(R.styleable.TimerWidget_dayBgColor, mTimeBgColor);

            isDrawBg = ta.hasValue(R.styleable.TimerWidget_timeBgColor) || !isShowTimeBgBorder;
        }

        @Override
        protected void initPaint() {
            super.initPaint();
            // time background
            mTimeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mTimeBgPaint.setStyle(Paint.Style.FILL);
            mTimeBgPaint.setColor(mTimeBgColor);

            mDayTimeBgPaint = new Paint(mTimeBgPaint);
            mDayTimeBgPaint.setColor(mDayBgColor);

            // time background border
            if (isShowTimeBgBorder) {
                initTimeBgBorderPaint();
            }

            // time background division line
            if (isShowTimeBgDivisionLine) {
                initTimeTextBgDivisionLinePaint();
            }
        }

        private void initTimeBgBorderPaint() {
            if (null != mTimeBgBorderPaint) return;

            mTimeBgBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mTimeBgBorderPaint.setColor(mTimeBgBorderColor);
            if (!isDrawBg) {
                mTimeBgBorderPaint.setStrokeWidth(mTimeBgBorderSize);
                mTimeBgBorderPaint.setStyle(Paint.Style.STROKE);
            }
        }

        private void initTimeTextBgDivisionLinePaint() {
            if (null != mTimeBgDivisionLinePaint) return;

            mTimeBgDivisionLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mTimeBgDivisionLinePaint.setColor(mTimeBgDivisionLineColor);
            mTimeBgDivisionLinePaint.setStrokeWidth(mTimeBgDivisionLineSize);
        }

        @Override
        protected void initTimeTextBaseInfo() {
            super.initTimeTextBaseInfo();

            if (mDefSetTimeBgSize == 0 || mTimeBgSize < mTimeTextWidth) {
                mTimeBgSize = mTimeTextWidth + (dp2px(mContext, 2) * 4);
            }
        }

        /**
         * initialize time initialize rectF
         */
        private void initTimeBgRect(float topPaddingSize) {
            float mHourLeft;
            float mMinuteLeft;
            float mSecondLeft;
            boolean isInitHasBackgroundTextBaseY = false;

            if (isShowDay) {
                // initialize day background and border rectF
                if (isShowTimeBgBorder) {
                    mDayBgBorderRectF = new RectF(mLeftPaddingSize, topPaddingSize, mLeftPaddingSize + mDayTimeBgWidth + (mTimeBgBorderSize * 2), topPaddingSize + mTimeBgSize + (mTimeBgBorderSize * 2));
                    mDayBgRectF = new RectF(mLeftPaddingSize + mTimeBgBorderSize, topPaddingSize + mTimeBgBorderSize, mLeftPaddingSize + mDayTimeBgWidth + mTimeBgBorderSize, topPaddingSize + mTimeBgSize + mTimeBgBorderSize);
                } else {
                    mDayBgRectF = new RectF(mLeftPaddingSize, topPaddingSize, mLeftPaddingSize + mDayTimeBgWidth, topPaddingSize + mTimeBgSize);
                }
                // hour left point
                mHourLeft = mLeftPaddingSize + mDayTimeBgWidth + mSuffixDayTextWidth + mSuffixDayLeftMargin + mSuffixDayRightMargin + (mTimeBgBorderSize * 2);

                if (!isShowHour && !isShowMinute && !isShowSecond) {
                    isInitHasBackgroundTextBaseY = true;
                    initHasBackgroundTextBaseY(mDayBgRectF);
                }
            } else {
                // hour left point
                mHourLeft = mLeftPaddingSize;
            }

            if (isShowHour) {
                // initialize hour background border rectF
                if (isShowTimeBgBorder) {
                    mHourBgBorderRectF = new RectF(mHourLeft, topPaddingSize, mHourLeft + mTimeBgSize + (mTimeBgBorderSize * 2), topPaddingSize + mTimeBgSize + (mTimeBgBorderSize * 2));
                    mHourBgRectF = new RectF(mHourLeft + mTimeBgBorderSize, topPaddingSize + mTimeBgBorderSize, mHourLeft + mTimeBgSize + mTimeBgBorderSize, topPaddingSize + mTimeBgSize + mTimeBgBorderSize);
                } else {
                    mHourBgRectF = new RectF(mHourLeft, topPaddingSize, mHourLeft + mTimeBgSize, topPaddingSize + mTimeBgSize);
                }
                // minute left point
                mMinuteLeft = mHourLeft + mTimeBgSize + mSuffixHourTextWidth + mSuffixHourLeftMargin + mSuffixHourRightMargin + (mTimeBgBorderSize * 2);

                if (!isInitHasBackgroundTextBaseY) {
                    isInitHasBackgroundTextBaseY = true;
                    initHasBackgroundTextBaseY(mHourBgRectF);
                }
            } else {
                // minute left point
                mMinuteLeft = mHourLeft;
            }

            if (isShowMinute) {
                // initialize minute background border rectF
                if (isShowTimeBgBorder) {
                    mMinuteBgBorderRectF = new RectF(mMinuteLeft, topPaddingSize, mMinuteLeft + mTimeBgSize + (mTimeBgBorderSize * 2), topPaddingSize + mTimeBgSize + (mTimeBgBorderSize * 2));
                    mMinuteBgRectF = new RectF(mMinuteLeft + mTimeBgBorderSize, topPaddingSize + mTimeBgBorderSize, mMinuteLeft + mTimeBgSize + mTimeBgBorderSize, topPaddingSize + mTimeBgSize + mTimeBgBorderSize);
                } else {
                    mMinuteBgRectF = new RectF(mMinuteLeft, topPaddingSize, mMinuteLeft + mTimeBgSize, topPaddingSize + mTimeBgSize);
                }
                // second left point
                mSecondLeft = mMinuteLeft + mTimeBgSize + mSuffixMinuteTextWidth + mSuffixMinuteLeftMargin + mSuffixMinuteRightMargin + (mTimeBgBorderSize * 2);

                if (!isInitHasBackgroundTextBaseY) {
                    isInitHasBackgroundTextBaseY = true;
                    initHasBackgroundTextBaseY(mMinuteBgRectF);
                }
            } else {
                // second left point
                mSecondLeft = mMinuteLeft;
            }

            if (isShowSecond) {
                // initialize second background border rectF
                if (isShowTimeBgBorder) {
                    mSecondBgBorderRectF = new RectF(mSecondLeft, topPaddingSize, mSecondLeft + mTimeBgSize + (mTimeBgBorderSize * 2), topPaddingSize + mTimeBgSize + (mTimeBgBorderSize * 2));
                    mSecondBgRectF = new RectF(mSecondLeft + mTimeBgBorderSize, topPaddingSize + mTimeBgBorderSize, mSecondLeft + mTimeBgSize + mTimeBgBorderSize, topPaddingSize + mTimeBgSize + mTimeBgBorderSize);
                } else {
                    mSecondBgRectF = new RectF(mSecondLeft, topPaddingSize, mSecondLeft + mTimeBgSize, topPaddingSize + mTimeBgSize);
                }

                if (isShowMillisecond) {
                    // millisecond left point
                    float mMillisecondLeft = mSecondLeft + mTimeBgSize + mSuffixSecondTextWidth + mSuffixSecondLeftMargin + mSuffixSecondRightMargin + (mTimeBgBorderSize * 2);

                    // initialize millisecond background border rectF
                    if (isShowTimeBgBorder) {
                        mMillisecondBgBorderRectF = new RectF(mMillisecondLeft, topPaddingSize, mMillisecondLeft + mTimeBgSize + (mTimeBgBorderSize * 2), topPaddingSize + mTimeBgSize + (mTimeBgBorderSize * 2));
                        mMillisecondBgRectF = new RectF(mMillisecondLeft + mTimeBgBorderSize, topPaddingSize + mTimeBgBorderSize, mMillisecondLeft + mTimeBgSize + mTimeBgBorderSize, topPaddingSize + mTimeBgSize + mTimeBgBorderSize);
                    } else {
                        mMillisecondBgRectF = new RectF(mMillisecondLeft, topPaddingSize, mMillisecondLeft + mTimeBgSize, topPaddingSize + mTimeBgSize);
                    }
                }

                if (!isInitHasBackgroundTextBaseY) {
                    initHasBackgroundTextBaseY(mSecondBgRectF);
                }
            }
        }

        private float getSuffixTextBaseLine(String suffixText, float topPaddingSize) {
            Rect tempRect = new Rect();
            mSuffixTextPaint.getTextBounds(suffixText, 0, suffixText.length(), tempRect);

            float ret;
            switch (mSuffixGravity) {
                case 0:
                    // top
                    ret = topPaddingSize - tempRect.top;
                    break;
                default:
                case 1:
                    // center
                    ret = topPaddingSize + mTimeBgSize - mTimeBgSize / 2 + tempRect.height() / 2 + mTimeBgBorderSize;
                    break;
                case 2:
                    // bottom
                    ret = topPaddingSize + mTimeBgSize - tempRect.bottom + (mTimeBgBorderSize * 2);
                    break;
            }

            return ret;
        }

        private void initHasBackgroundTextBaseY(RectF rectF) {
            // time text baseline
            Paint.FontMetrics timeFontMetrics = mTimeTextPaint.getFontMetrics();
            mTimeTextBaseY = rectF.top + (rectF.bottom - rectF.top - timeFontMetrics.bottom + timeFontMetrics.top) / 2 - timeFontMetrics.top - mTimeTextBottom;
            // initialize background division line y point
            mTimeBgDivisionLineYPos = rectF.centerY() + (mTimeBgDivisionLineSize == dp2px(mContext, DEFAULT_TIME_BG_DIVISION_LINE_SIZE) ? mTimeBgDivisionLineSize : mTimeBgDivisionLineSize / 2);
        }

        /**
         * initialize time text baseline
         * and
         * time background top padding
         */
        private float initTimeTextBaselineAndTimeBgTopPadding(int viewHeight, int viewPaddingTop, int viewPaddingBottom, int contentAllHeight) {
            float topPaddingSize;
            if (viewPaddingTop == viewPaddingBottom) {
                // center
                topPaddingSize = (viewHeight - contentAllHeight) / 2;
            } else {
                // padding top
                topPaddingSize = viewPaddingTop;
            }

            if (isShowDay && mSuffixDayTextWidth > 0) {
                mSuffixDayTextBaseline = getSuffixTextBaseLine(mSuffixDay, topPaddingSize);
            }

            if (isShowHour && mSuffixHourTextWidth > 0) {
                mSuffixHourTextBaseline = getSuffixTextBaseLine(mSuffixHour, topPaddingSize);
            }

            if (isShowMinute && mSuffixMinuteTextWidth > 0) {
                mSuffixMinuteTextBaseline = getSuffixTextBaseLine(mSuffixMinute, topPaddingSize);
            }

            if (mSuffixSecondTextWidth > 0) {
                mSuffixSecondTextBaseline = getSuffixTextBaseLine(mSuffixSecond, topPaddingSize);
            }

            if (isShowMillisecond && mSuffixMillisecondTextWidth > 0) {
                mSuffixMillisecondTextBaseline = getSuffixTextBaseLine(mSuffixMillisecond, topPaddingSize);
            }

            return topPaddingSize;
        }

        @Override
        public int getAllContentWidth() {
            float width = getAllContentWidthBase(mTimeBgSize + (mTimeBgBorderSize * 2));


            if (isShowDay) {
                if (isDayLargeNinetyNine) {
                    Rect rect = new Rect();
                    String tempDay = String.valueOf(mDay);
                    mTimeTextPaint.getTextBounds(tempDay, 0, tempDay.length(), rect);
                    mDayTimeBgWidth = rect.width() + (dp2px(mContext, 2) * 4);
                    width += mDayTimeBgWidth;
                } else {
                    mDayTimeBgWidth = mTimeBgSize;
                    width += mTimeBgSize;
                }

                width += (mTimeBgBorderSize * 2);

                // TODO 扩展
                if (isShowUnit) {
                    final Rect rect = new Rect();
                    if (!TextUtils.isEmpty(dayUnit)) {
                        mTimeTextPaint.getTextBounds(dayUnit, 0, dayUnit.length(), rect);
                        mDayTimeBgWidth += rect.width();
                        width += rect.width();
                    }
                }
            }

            return (int) Math.ceil(width);
        }

        @Override
        public int getAllContentHeight() {
            return (int) (mTimeBgSize + (mTimeBgBorderSize * 2));
        }

        @Override
        public void onMeasure(View v, int viewWidth, int viewHeight, int allContentWidth, int allContentHeight) {
            float retTopPaddingSize = initTimeTextBaselineAndTimeBgTopPadding(viewHeight, v.getPaddingTop(), v.getPaddingBottom(), allContentHeight);
            mLeftPaddingSize = v.getPaddingLeft() == v.getPaddingRight() ? (viewWidth - allContentWidth) / 2 : v.getPaddingLeft();
            initTimeBgRect(retTopPaddingSize);
        }

        @Override
        public void onDraw(Canvas canvas) {
            // show background
            float mHourLeft;
            float mMinuteLeft;
            float mSecondLeft;

            if (isShowDay) {
                // draw day background border
                if (isShowTimeBgBorder) {
                    canvas.drawRoundRect(mDayBgBorderRectF, mTimeBgBorderRadius, mTimeBgBorderRadius, mTimeBgBorderPaint);
                }
                if (isDrawBg) {
                    // draw day background
                    canvas.drawRoundRect(mDayBgRectF, mTimeBgRadius, mTimeBgRadius, mDayTimeBgPaint);
                    if (isShowTimeBgDivisionLine) {
                        // draw day background division line
                        canvas.drawLine(mLeftPaddingSize + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mLeftPaddingSize + mDayTimeBgWidth + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgDivisionLinePaint);
                    }
                }
                // draw day text
//                canvas.drawText(String.format("%d%s", mDay, dayUnit), mDayBgRectF.centerX(), mTimeTextBaseY, mTimeTextPaint);
                canvas.drawText(mDay + dayUnit, mDayBgRectF.centerX(), mTimeTextBaseY, mDayTimeTextPaint);
                if (mSuffixDayTextWidth > 0) {
                    // draw day suffix
                    canvas.drawText(mSuffixDay, mLeftPaddingSize + mDayTimeBgWidth + mSuffixDayLeftMargin + (mTimeBgBorderSize * 2), mTimeTextBaseY, mSuffixTextPaint);
                }

                // hour left point
                mHourLeft = mLeftPaddingSize + mDayTimeBgWidth + mSuffixDayTextWidth + mSuffixDayLeftMargin + mSuffixDayRightMargin + (mTimeBgBorderSize * 2);
            } else {
                // hour left point
                mHourLeft = mLeftPaddingSize;
            }

            if (isShowHour) {
                // draw hour background border
                if (isShowTimeBgBorder) {
                    canvas.drawRoundRect(mHourBgBorderRectF, mTimeBgBorderRadius, mTimeBgBorderRadius, mTimeBgBorderPaint);
                }
                if (isDrawBg) {
                    // draw hour background
                    canvas.drawRoundRect(mHourBgRectF, mTimeBgRadius, mTimeBgRadius, mTimeBgPaint);
                    if (isShowTimeBgDivisionLine) {
                        // draw hour background division line
                        canvas.drawLine(mHourLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgSize + mHourLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgDivisionLinePaint);
                    }
                }
                // draw hour text
                canvas.drawText(formatNum(mHour), mHourBgRectF.centerX(), mTimeTextBaseY, mTimeTextPaint);
                if (mSuffixHourTextWidth > 0) {
                    // draw hour suffix
                    canvas.drawText(mSuffixHour, mHourLeft + mTimeBgSize + mSuffixHourLeftMargin + (mTimeBgBorderSize * 2), mSuffixHourTextBaseline, mSuffixTextPaint);
                }

                // minute left point
                mMinuteLeft = mHourLeft + mTimeBgSize + mSuffixHourTextWidth + mSuffixHourLeftMargin + mSuffixHourRightMargin + (mTimeBgBorderSize * 2);
            } else {
                // minute left point
                mMinuteLeft = mHourLeft;
            }

            if (isShowMinute) {
                // draw minute background border
                if (isShowTimeBgBorder) {
                    canvas.drawRoundRect(mMinuteBgBorderRectF, mTimeBgBorderRadius, mTimeBgBorderRadius, mTimeBgBorderPaint);
                }
                if (isDrawBg) {
                    // draw minute background
                    canvas.drawRoundRect(mMinuteBgRectF, mTimeBgRadius, mTimeBgRadius, mTimeBgPaint);
                    if (isShowTimeBgDivisionLine) {
                        // draw minute background division line
                        canvas.drawLine(mMinuteLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgSize + mMinuteLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgDivisionLinePaint);
                    }
                }
                // draw minute text
                canvas.drawText(formatNum(mMinute), mMinuteBgRectF.centerX(), mTimeTextBaseY, mTimeTextPaint);
                if (mSuffixMinuteTextWidth > 0) {
                    // draw minute suffix
                    canvas.drawText(mSuffixMinute, mMinuteLeft + mTimeBgSize + mSuffixMinuteLeftMargin + (mTimeBgBorderSize * 2), mSuffixMinuteTextBaseline, mSuffixTextPaint);
                }

                // second left point
                mSecondLeft = mMinuteLeft + mTimeBgSize + mSuffixMinuteTextWidth + mSuffixMinuteLeftMargin + mSuffixMinuteRightMargin + (mTimeBgBorderSize * 2);
            } else {
                // second left point
                mSecondLeft = mMinuteLeft;
            }

            if (isShowSecond) {
                // draw second background border
                if (isShowTimeBgBorder) {
                    canvas.drawRoundRect(mSecondBgBorderRectF, mTimeBgBorderRadius, mTimeBgBorderRadius, mTimeBgBorderPaint);
                }
                if (isDrawBg) {
                    // draw second background
                    canvas.drawRoundRect(mSecondBgRectF, mTimeBgRadius, mTimeBgRadius, mTimeBgPaint);
                    if (isShowTimeBgDivisionLine) {
                        // draw second background division line
                        canvas.drawLine(mSecondLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgSize + mSecondLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgDivisionLinePaint);
                    }
                }
                // draw second text
                canvas.drawText(formatNum(mSecond), mSecondBgRectF.centerX(), mTimeTextBaseY, mTimeTextPaint);
                if (mSuffixSecondTextWidth > 0) {
                    // draw second suffix
                    canvas.drawText(mSuffixSecond, mSecondLeft + mTimeBgSize + mSuffixSecondLeftMargin + (mTimeBgBorderSize * 2), mSuffixSecondTextBaseline, mSuffixTextPaint);
                }

                if (isShowMillisecond) {
                    // draw millisecond background border
                    if (isShowTimeBgBorder) {
                        canvas.drawRoundRect(mMillisecondBgBorderRectF, mTimeBgBorderRadius, mTimeBgBorderRadius, mTimeBgBorderPaint);
                    }
                    // millisecond left point
                    float mMillisecondLeft = mSecondLeft + mTimeBgSize + mSuffixSecondTextWidth + mSuffixSecondLeftMargin + mSuffixSecondRightMargin + (mTimeBgBorderSize * 2);
                    if (isDrawBg) {
                        // draw millisecond background
                        canvas.drawRoundRect(mMillisecondBgRectF, mTimeBgRadius, mTimeBgRadius, mTimeBgPaint);
                        if (isShowTimeBgDivisionLine) {
                            // draw millisecond background division line
                            canvas.drawLine(mMillisecondLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgSize + mMillisecondLeft + mTimeBgBorderSize, mTimeBgDivisionLineYPos, mTimeBgDivisionLinePaint);
                        }
                    }
                    // draw millisecond text
                    canvas.drawText(formatMillisecond(mMillisecond), mMillisecondBgRectF.centerX(), mTimeTextBaseY, mTimeTextPaint);
                    if (mSuffixMillisecondTextWidth > 0) {
                        // draw millisecond suffix
                        canvas.drawText(mSuffixMillisecond, mMillisecondLeft + mTimeBgSize + mSuffixMillisecondLeftMargin + (mTimeBgBorderSize * 2), mSuffixMillisecondTextBaseline, mSuffixTextPaint);
                    }
                }
            }
        }

        public void setTimeBgSize(float size) {
            mTimeBgSize = dp2px(mContext, size);
        }


        public void setTimeBgColor(int color) {
            mTimeBgColor = color;
            mDayBgColor = color;
            mTimeBgPaint.setColor(mTimeBgColor);
            mDayTimeBgPaint.setColor(mDayBgColor);
            if (color == Color.TRANSPARENT && isShowTimeBgBorder) {
                isDrawBg = false;
                mTimeBgBorderPaint.setStrokeWidth(mTimeBgBorderSize);
                mTimeBgBorderPaint.setStyle(Paint.Style.STROKE);
            } else {
                isDrawBg = true;
                if (isShowTimeBgBorder) {
                    mTimeBgBorderPaint.setStrokeWidth(0);
                    mTimeBgBorderPaint.setStyle(Paint.Style.FILL);
                }
            }
        }

        public void setTimeBgRadius(float radius) {
            mTimeBgRadius = dp2px(mContext, radius);
        }

        public void setIsShowTimeBgDivisionLine(boolean isShow) {
            isShowTimeBgDivisionLine = isShow;
            if (isShowTimeBgDivisionLine) {
                initTimeTextBgDivisionLinePaint();
            } else {
                mTimeBgDivisionLinePaint = null;
            }
        }

        public void setTimeBgDivisionLineColor(int color) {
            mTimeBgDivisionLineColor = color;
            if (null != mTimeBgDivisionLinePaint) {
                mTimeBgDivisionLinePaint.setColor(mTimeBgDivisionLineColor);
            }
        }

        public void setTimeBgDivisionLineSize(float size) {
            mTimeBgDivisionLineSize = dp2px(mContext, size);
            if (null != mTimeBgDivisionLinePaint) {
                mTimeBgDivisionLinePaint.setStrokeWidth(mTimeBgDivisionLineSize);
            }
        }

        public void setIsShowTimeBgBorder(boolean isShow) {
            isShowTimeBgBorder = isShow;
            if (isShowTimeBgBorder) {
                initTimeBgBorderPaint();
            } else {
                mTimeBgBorderPaint = null;
                mTimeBgBorderSize = 0;
            }
        }

        public void setTimeBgBorderColor(int color) {
            mTimeBgBorderColor = color;
            if (null != mTimeBgBorderPaint) {
                mTimeBgBorderPaint.setColor(mTimeBgBorderColor);
            }
        }

        public void setTimeBgBorderSize(float size) {
            mTimeBgBorderSize = dp2px(mContext, size);
            if (null != mTimeBgBorderPaint && !isDrawBg) {
                mTimeBgBorderPaint.setStrokeWidth(mTimeBgBorderSize);
                mTimeBgBorderPaint.setStyle(Paint.Style.STROKE);
            }
        }

        public void setTimeBgBorderRadius(float size) {
            mTimeBgBorderRadius = dp2px(mContext, size);
        }

    }

    public static class DynamicConfig {
        private Builder mBuilder;

        private DynamicConfig(final Builder builder) {
            mBuilder = builder;
        }

        public Float getTimeTextSize() {
            return mBuilder.timeTextSize;
        }

        public Integer getTimeTextColor() {
            return mBuilder.timeTextColor;
        }

        public Integer getDayTextColor() {
            return mBuilder.dayTextColor;
        }

        public Boolean isTimeTextBold() {
            return mBuilder.isTimeTextBold;
        }

        public Float getSuffixTextSize() {
            return mBuilder.suffixTextSize;
        }

        public Integer getSuffixTextColor() {
            return mBuilder.suffixTextColor;
        }

        public Boolean isSuffixTimeTextBold() {
            return mBuilder.isSuffixTextBold;
        }

        public String getSuffix() {
            return mBuilder.suffix;
        }

        public String getSuffixDay() {
            return mBuilder.suffixDay;
        }

        public String getSuffixHour() {
            return mBuilder.suffixHour;
        }

        public String getSuffixMinute() {
            return mBuilder.suffixMinute;
        }

        public String getSuffixSecond() {
            return mBuilder.suffixSecond;
        }

        public String getSuffixMillisecond() {
            return mBuilder.suffixMillisecond;
        }

        public Integer getSuffixGravity() {
            return mBuilder.suffixGravity;
        }

        public Float getSuffixLRMargin() {
            return mBuilder.suffixLRMargin;
        }

        public Float getSuffixDayLeftMargin() {
            return mBuilder.suffixDayLeftMargin;
        }

        public Float getSuffixDayRightMargin() {
            return mBuilder.suffixDayRightMargin;
        }

        public Float getSuffixHourLeftMargin() {
            return mBuilder.suffixHourLeftMargin;
        }

        public Float getSuffixHourRightMargin() {
            return mBuilder.suffixHourRightMargin;
        }

        public Float getSuffixMinuteLeftMargin() {
            return mBuilder.suffixMinuteLeftMargin;
        }

        public Float getSuffixMinuteRightMargin() {
            return mBuilder.suffixMinuteRightMargin;
        }

        public Float getSuffixSecondLeftMargin() {
            return mBuilder.suffixSecondLeftMargin;
        }

        public Float getSuffixSecondRightMargin() {
            return mBuilder.suffixSecondRightMargin;
        }

        public Float getSuffixMillisecondLeftMargin() {
            return mBuilder.suffixMillisecondLeftMargin;
        }

        public Boolean isConvertDaysToHours() {
            return mBuilder.isConvertDaysToHours;
        }

        public Boolean isShowDay() {
            return mBuilder.isShowDay;
        }

        public Boolean isShowHour() {
            return mBuilder.isShowHour;
        }

        public Boolean isShowMinute() {
            return mBuilder.isShowMinute;
        }

        public Boolean isShowSecond() {
            return mBuilder.isShowSecond;
        }

        public Boolean isShowMillisecond() {
            return mBuilder.isShowMillisecond;
        }

        public BackgroundInfo getBackgroundInfo() {
            return mBuilder.backgroundInfo;
        }


        public static class Builder {
            private Float timeTextSize;
            private Integer timeTextColor, dayTextColor;
            private Boolean isTimeTextBold;
            private Float suffixTextSize;
            private Integer suffixTextColor;
            private Integer suffixGravity;
            private Boolean isSuffixTextBold;
            private Boolean isShowDay;
            private Boolean isShowHour;
            private Boolean isShowMinute;
            private Boolean isShowSecond;
            private Boolean isShowMillisecond;
            private boolean isConvertDaysToHours;
            private BackgroundInfo backgroundInfo;
            private String suffix, suffixDay, suffixHour, suffixMinute, suffixSecond, suffixMillisecond;
            private Float suffixLRMargin;
            private Float suffixDayLeftMargin, suffixDayRightMargin;
            private Float suffixSecondLeftMargin, suffixSecondRightMargin;
            private Float suffixHourLeftMargin, suffixHourRightMargin;
            private Float suffixMinuteLeftMargin, suffixMinuteRightMargin;
            private Float suffixMillisecondLeftMargin;

            /**
             * Set time text size
             *
             * @param size text size（Unit sp）
             */
            public Builder setTimeTextSize(float size) {
                this.timeTextSize = size;
                return this;
            }

            /**
             * Set time text color
             *
             * @param color text color
             */
            public Builder setTimeTextColor(int color) {
                this.timeTextColor = color;
                return this;
            }

            public Builder setDayTextColor(int color) {
                this.dayTextColor = color;
                return this;
            }

            /**
             * Set time text bold
             *
             * @param isBold true bold, false cancel bold
             */
            public Builder setTimeTextBold(boolean isBold) {
                this.isTimeTextBold = isBold;
                return this;
            }

            /**
             * Set suffix text size
             *
             * @param size text size（Unit sp）
             */
            public Builder setSuffixTextSize(float size) {
                this.suffixTextSize = size;
                return this;
            }

            /**
             * Set suffix text color
             *
             * @param color text color
             */
            public Builder setSuffixTextColor(int color) {
                this.suffixTextColor = color;
                return this;
            }

            /**
             * Set suffix text bold
             *
             * @param isBold true bold, false cancel bold
             */
            public Builder setSuffixTextBold(boolean isBold) {
                this.isSuffixTextBold = isBold;
                return this;
            }

            /**
             * Set suffix (All)
             *
             * @param suffix suffix text
             */
            public Builder setSuffix(String suffix) {
                this.suffix = suffix;
                return this;
            }

            /**
             * Set day suffix
             *
             * @param suffix suffix text
             */
            public Builder setSuffixDay(String suffix) {
                this.suffixDay = suffix;
                return this;
            }

            /**
             * Set hour suffix
             *
             * @param suffix suffix text
             */
            public Builder setSuffixHour(String suffix) {
                this.suffixHour = suffix;
                return this;
            }

            /**
             * Set minute suffix
             *
             * @param suffix suffix text
             */
            public Builder setSuffixMinute(String suffix) {
                this.suffixMinute = suffix;
                return this;
            }

            /**
             * Set second suffix
             *
             * @param suffix suffix text
             */
            public Builder setSuffixSecond(String suffix) {
                this.suffixSecond = suffix;
                return this;
            }

            /**
             * Set millisecond suffix
             *
             * @param suffix suffix text
             */
            public Builder setSuffixMillisecond(String suffix) {
                this.suffixMillisecond = suffix;
                return this;
            }

            /**
             * Set suffix margin (All)
             *
             * @param margin margin（Unit dp）
             */
            public Builder setSuffixLRMargin(float margin) {
                this.suffixLRMargin = margin;
                return this;
            }

            public Builder setSuffixDayLeftMargin(float margin) {
                this.suffixDayLeftMargin = margin;
                return this;
            }

            public Builder setSuffixDayRightMargin(float margin) {
                this.suffixDayRightMargin = margin;
                return this;
            }

            public Builder setSuffixHourLeftMargin(float margin) {
                this.suffixHourLeftMargin = margin;
                return this;
            }

            public Builder setSuffixHourRightMargin(float margin) {
                this.suffixHourRightMargin = margin;
                return this;
            }

            public Builder setSuffixMinuteLeftMargin(float margin) {
                this.suffixMinuteLeftMargin = margin;
                return this;
            }

            public Builder setSuffixMinuteRightMargin(float margin) {
                this.suffixMinuteRightMargin = margin;
                return this;
            }

            public Builder setSuffixSecondLeftMargin(float margin) {
                this.suffixSecondLeftMargin = margin;
                return this;
            }

            public Builder setSuffixSecondRightMargin(float margin) {
                this.suffixSecondRightMargin = margin;
                return this;
            }

            public Builder setSuffixMillisecondLeftMargin(float margin) {
                this.suffixMillisecondLeftMargin = margin;
                return this;
            }

            /**
             * Set suffix gravity
             *
             * @param suffixGravity See {@link SuffixGravity}
             */
            public Builder setSuffixGravity(int suffixGravity) {
                this.suffixGravity = suffixGravity;
                return this;
            }

            /**
             * Set convert days to hours
             *
             * @param isConvertDaysToHours true convert, false no convert
             */
            public Builder setConvertDaysToHours(Boolean isConvertDaysToHours) {
                this.isConvertDaysToHours = isConvertDaysToHours;
                return this;
            }

            /**
             * Set day show or hide
             *
             * @param isShowDay true show, false hide
             */
            public Builder setShowDay(Boolean isShowDay) {
                this.isShowDay = isShowDay;
                return this;
            }

            /**
             * Set hour show or hide
             *
             * @param isShowHour true show, false hide
             */
            public Builder setShowHour(Boolean isShowHour) {
                this.isShowHour = isShowHour;
                return this;
            }

            /**
             * Set minute show or hide
             *
             * @param isShowMinute true show, false hide
             */
            public Builder setShowMinute(Boolean isShowMinute) {
                this.isShowMinute = isShowMinute;
                return this;
            }

            /**
             * Set second show or hide
             *
             * @param isShowSecond true show, false hide
             */
            public Builder setShowSecond(Boolean isShowSecond) {
                this.isShowSecond = isShowSecond;
                return this;
            }

            /**
             * Set millisecond show or hide
             *
             * @param isShowMillisecond true show, false hide
             */
            public Builder setShowMillisecond(Boolean isShowMillisecond) {
                this.isShowMillisecond = isShowMillisecond;
                return this;
            }

            /**
             * Set background info
             *
             * @param backgroundInfo BackgroundInfo
             */
            public Builder setBackgroundInfo(BackgroundInfo backgroundInfo) {
                this.backgroundInfo = backgroundInfo;
                return this;
            }

            private void checkData() {
                if (null != timeTextSize && timeTextSize <= 0) timeTextSize = null;

                if (null != suffixTextSize && suffixTextSize <= 0) suffixTextSize = null;

                if (null != backgroundInfo && !backgroundInfo.hasData) {
                    backgroundInfo = null;
                }
                if (null != backgroundInfo) {
                    Boolean isShowTimeBgDivisionLine = backgroundInfo.isShowTimeBgDivisionLine();
                    if (null == isShowTimeBgDivisionLine || !isShowTimeBgDivisionLine) {
                        backgroundInfo.setDivisionLineColor(null);
                        backgroundInfo.setDivisionLineSize(null);
                    }

                    Boolean isShowTimeBgBorder = backgroundInfo.isShowTimeBgBorder();
                    if (null == isShowTimeBgBorder || !isShowTimeBgBorder) {
                        backgroundInfo.setBorderColor(null);
                        backgroundInfo.setBorderRadius(null);
                        backgroundInfo.setBorderSize(null);
                    }

                    if (null != backgroundInfo.getSize() && backgroundInfo.getSize() <= 0) {
                        backgroundInfo.setSize(null);
                    }
                }

                if (null != suffixGravity && (suffixGravity < 0 || suffixGravity > 2))
                    suffixGravity = null;
            }

            public DynamicConfig build() {
                checkData();
                return new DynamicConfig(this);
            }

        }


        public static class BackgroundInfo {
            private boolean hasData = false;
            private Integer color;
            private Float size;
            private Float radius;
            private Boolean isShowDivisionLine;
            private Integer divisionLineColor;
            private Float divisionLineSize;
            private Boolean isShowBorder;
            private Integer borderColor;
            private Float borderRadius;
            private Float borderSize;

            public BackgroundInfo setColor(Integer color) {
                hasData = true;
                this.color = color;
                return this;
            }

            public BackgroundInfo setSize(Float size) {
                hasData = true;
                this.size = size;
                return this;
            }

            public BackgroundInfo setRadius(Float radius) {
                hasData = true;
                this.radius = radius;
                return this;
            }

            public BackgroundInfo setShowTimeBgDivisionLine(Boolean showTimeBgDivisionLine) {
                hasData = true;
                isShowDivisionLine = showTimeBgDivisionLine;
                return this;
            }

            public BackgroundInfo setDivisionLineSize(Float divisionLineSize) {
                hasData = true;
                this.divisionLineSize = divisionLineSize;
                return this;
            }

            public BackgroundInfo setDivisionLineColor(Integer divisionLineColor) {
                hasData = true;
                this.divisionLineColor = divisionLineColor;
                return this;
            }

            public BackgroundInfo setShowTimeBgBorder(Boolean showTimeBgBorder) {
                hasData = true;
                isShowBorder = showTimeBgBorder;
                return this;
            }

            public BackgroundInfo setBorderSize(Float borderSize) {
                hasData = true;
                this.borderSize = borderSize;
                return this;
            }

            public BackgroundInfo setBorderColor(Integer borderColor) {
                hasData = true;
                this.borderColor = borderColor;
                return this;
            }

            public BackgroundInfo setBorderRadius(Float borderRadius) {
                hasData = true;
                this.borderRadius = borderRadius;
                return this;
            }

            public Integer getColor() {
                return color;
            }

            public Integer getDivisionLineColor() {
                return divisionLineColor;
            }

            public Float getDivisionLineSize() {
                return divisionLineSize;
            }

            public Boolean isShowTimeBgDivisionLine() {
                return isShowDivisionLine;
            }

            public Float getRadius() {
                return radius;
            }

            public Float getSize() {
                return size;
            }

            public Boolean isShowTimeBgBorder() {
                return isShowBorder;
            }

            public Integer getBorderColor() {
                return borderColor;
            }

            public Float getBorderSize() {
                return borderSize;
            }

            public Float getBorderRadius() {
                return borderRadius;
            }
        }

        public static class SuffixGravity {
            public static final int TOP = 0;
            public static final int CENTER = 1;
            public static final int BOTTOM = 2;
        }
    }

    public abstract class CustomCountDownTimer {
        private static final int MSG = 1;
        private final long mMillisInFuture;
        private final long mCountdownInterval;
        private long mStopTimeInFuture;
        private long mPauseTimeInFuture;
        private boolean isStop = false;
        private boolean isPause = false;

        /**
         * @param millisInFuture    总倒计时时间
         * @param countDownInterval 倒计时间隔时间
         */
        public CustomCountDownTimer(long millisInFuture, long countDownInterval) {
            // 解决秒数有时会一开始就减去了2秒问题（如10秒总数的，刚开始就8999，然后没有不会显示9秒，直接到8秒）
            if (countDownInterval > 1000) millisInFuture += 15;
            mMillisInFuture = millisInFuture;
            mCountdownInterval = countDownInterval;
        }

        private synchronized CustomCountDownTimer start(long millisInFuture) {
            isStop = false;
            if (millisInFuture <= 0) {
                onFinish();
                return this;
            }
            mStopTimeInFuture = SystemClock.elapsedRealtime() + millisInFuture;
            mHandler.sendMessage(mHandler.obtainMessage(MSG));
            return this;
        }

        /**
         * 开始倒计时
         */
        public synchronized final void start() {
            start(mMillisInFuture);
        }

        /**
         * 停止倒计时
         */
        public synchronized final void stop() {
            isStop = true;
            mHandler.removeMessages(MSG);
        }

        /**
         * 暂时倒计时
         * 调用{@link #restart()}方法重新开始
         */
        public synchronized final void pause() {
            if (isStop) return;

            isPause = true;
            mPauseTimeInFuture = mStopTimeInFuture - SystemClock.elapsedRealtime();
            mHandler.removeMessages(MSG);
        }

        /**
         * 重新开始
         */
        public synchronized final void restart() {
            if (isStop || !isPause) return;

            isPause = false;
            start(mPauseTimeInFuture);
        }

        /**
         * 倒计时间隔回调
         *
         * @param millisUntilFinished 剩余毫秒数
         */
        public abstract void onTick(long millisUntilFinished);

        /**
         * 倒计时结束回调
         */
        public abstract void onFinish();


        private Handler mHandler = new Handler() {

            @Override
            public void handleMessage(Message msg) {

                synchronized (CustomCountDownTimer.this) {
                    if (isStop || isPause) {
                        return;
                    }

                    final long millisLeft = mStopTimeInFuture - SystemClock.elapsedRealtime();
                    if (millisLeft <= 0) {
                        onFinish();
                    } else {
                        long lastTickStart = SystemClock.elapsedRealtime();
                        onTick(millisLeft);

                        // take into account user's onTick taking time to execute
                        long delay = lastTickStart + mCountdownInterval - SystemClock.elapsedRealtime();

                        // special case: user's onTick took more than interval to
                        // complete, skip to next interval
                        while (delay < 0) delay += mCountdownInterval;

                        sendMessageDelayed(obtainMessage(MSG), delay);
                    }
                }
            }
        };
    }


    public int dp2px(Context context, float dpValue) {
        if (dpValue <= 0) return 0;
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    public float sp2px(Context context, float spValue) {
        if (spValue <= 0) return 0;
        final float scale = context.getResources().getDisplayMetrics().scaledDensity;
        return spValue * scale;
    }

    public String formatNum(int time) {
        return time < 10 ? "0" + time : String.valueOf(time);
    }

    public String formatMillisecond(int millisecond) {
        String retMillisecondStr;

        if (millisecond > 99) {
            retMillisecondStr = String.valueOf(millisecond / 10);
        } else if (millisecond <= 9) {
            retMillisecondStr = "0" + millisecond;
        } else {
            retMillisecondStr = String.valueOf(millisecond);
        }

        return retMillisecondStr;
    }

}
