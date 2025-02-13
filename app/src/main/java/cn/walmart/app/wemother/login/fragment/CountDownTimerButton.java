package cn.walmart.app.wemother.login.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import java.util.Timer;
import java.util.TimerTask;

import cn.walmart.app.wemutil.StringUtil;

@SuppressLint("AppCompatCustomView")
public class CountDownTimerButton extends TextView implements View.OnClickListener {

    private final Context mContext;
    private OnClickListener mOnClickListener;
    private Timer mTimer;//调度器
    private TimerTask mTask;
    private final long duration = 60000;//倒计时时长 设置默认10秒
    private long temp_duration;
    private String clickBeffor = "重新获取";//点击前
    private String clickAfter = "s";//点击后
    private String textColor = "";//结束后的字体颜色
    private boolean mCanStartTimer = false;

    public CountDownTimerButton(Context context) {
        super(context);
        mContext = context;
        setOnClickListener(this);
    }

    public CountDownTimerButton(Context context, AttributeSet attrs) {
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
            CountDownTimerButton.this.setText(temp_duration / 1000 + clickAfter);
            CountDownTimerButton.this.setTextColor(Color.parseColor("#111314"));
            temp_duration -= 1000;
            if (temp_duration < 0) {//倒计时结束
                CountDownTimerButton.this.setEnabled(true);
                CountDownTimerButton.this.setText(clickBeffor);
                if(!StringUtil.isEmpty(textColor)){
                    setTextColor(Color.parseColor(textColor));
                }
                stopTimer();
            }
        }
    };

    @Override
    public void setOnClickListener(OnClickListener onClickListener) {//提供外部访问方法
        if (onClickListener instanceof CountDownTimerButton) {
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

    //计时开始
    public void startTimer() {
        temp_duration = duration;
        CountDownTimerButton.this.setEnabled(false);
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
    private void stopTimer() {
        if (mTask != null) {
            mTask.cancel();
            mTask = null;
        }
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
    }

    public void setClickAfter(String clickAfter) {
        this.clickAfter = clickAfter;
    }
    public void setClickBeffor(String clickBeffor) {
        this.clickBeffor = clickBeffor;
    }
    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    //计时开始
    private void setSuration(int duration) {
        temp_duration = duration;
    }
}
