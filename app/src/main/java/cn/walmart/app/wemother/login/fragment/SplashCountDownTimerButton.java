package cn.walmart.app.wemother.login.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import java.util.Timer;
import java.util.TimerTask;

@SuppressLint("AppCompatCustomView")
public class SplashCountDownTimerButton extends TextView implements View.OnClickListener {

    private final Context mContext;
    private OnClickListener mOnClickListener;
    private Timer mTimer;//调度器
    private TimerTask mTask;
    private final long duration = 5000;//倒计时时长 设置默认10秒
    private long temp_duration;
    private long skipTimeDuration;
    private final String clickBeffor = "";//点击前
    private final String clickAfter = "s";//点击后
    private boolean mCanStartTimer = false;

    public SplashCountDownTimerButton(Context context) {
        super(context);
        mContext = context;
        setOnClickListener(this);
    }

    public SplashCountDownTimerButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        mContext = context;
        setOnClickListener(this);
    }

    public void setStartTimerFlag(boolean start) {
        mCanStartTimer = start;
    }

    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            SplashCountDownTimerButton.this.setText(temp_duration / 1000 + clickAfter);
            if(temp_duration <= skipTimeDuration){
                SplashCountDownTimerButton.this.setText("跳过" + temp_duration / 1000 + clickAfter);
                SplashCountDownTimerButton.this.setEnabled(true);
            }
            temp_duration -= 1000;
            if (temp_duration < 0) {//倒计时结束
                SplashCountDownTimerButton.this.setEnabled(true);
                SplashCountDownTimerButton.this.setText(clickBeffor);
                stopTimer(true);
            }
        }
    };

    @Override
    public void setOnClickListener(OnClickListener onClickListener) {//提供外部访问方法
        if (onClickListener instanceof SplashCountDownTimerButton) {
            super.setOnClickListener(onClickListener);
        } else {
            this.mOnClickListener = onClickListener;
        }
    }

    @Override
    public void onClick(View view) {
        if (mOnClickListener != null) {
            mOnClickListener.onClick(view);
        }
        if (mCanStartTimer)
            startTimer();
    }
    public void startTimer() {
        temp_duration = duration;
        SplashCountDownTimerButton.this.setEnabled(false);
        mTimer = new Timer();
        mTask = new TimerTask() {
            @Override
            public void run() {
                mHandler.sendEmptyMessage(0x01);
            }
        };
        mTimer.schedule(mTask, 0, 1000);//调度分配，延迟0秒，时间间隔为1秒
    }
    //计时开始
    public void startTimer(long duration,long skipTime) {
        temp_duration = duration;
        skipTimeDuration = skipTime;
        SplashCountDownTimerButton.this.setEnabled(false);
        mTimer = new Timer();
        mTask = new TimerTask() {
            @Override
            public void run() {
                mHandler.sendEmptyMessage(0x01);
            }
        };
        mTimer.schedule(mTask, 0, 1000);//调度分配，延迟0秒，时间间隔为1秒
    }

    //计时结束
    public void stopTimer(boolean isClick) {
        if (mTask != null) {
            mTask.cancel();
            mTask = null;
        }
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        if(isClick){
            performClick();
        }
    }

    //计时开始
    private void setSuration(int duration) {
        temp_duration = duration;
    }
}
