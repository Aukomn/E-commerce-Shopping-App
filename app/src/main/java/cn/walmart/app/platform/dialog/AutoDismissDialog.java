

package cn.walmart.app.platform.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import cn.walmart.app.R;
import cn.walmart.app.utils.ScreenUtil;

//优惠券说明
public class AutoDismissDialog extends Dialog {

    private TextView tv_confim;


    private final Handler handler = new Handler();

    private int secondsRemaining;

    public AutoDismissDialog(Context context) {
        super(context);


    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Window window = getWindow();
        if (window != null) {
            // 设置背景为透明
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            onConfigure(window);
        }
        super.onCreate(savedInstanceState);    // 获取窗口对象

        setContentView(R.layout.dialog_auto_dismiss);
        tv_confim = findViewById(R.id.tv_confim);
        tv_confim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handler.removeCallbacks(runnable);
                dismiss();
            }
        });
    }


    @Override
    protected void onStart() {
        super.onStart();
        secondsRemaining = 3; // 设置初始倒计时时间为3秒
        updateCountdownText(); // 更新倒计时文本
        startCountdown(); // 开始倒计时
    }

    public void onConfigure(Window window) {
        //设置位置在屏幕底部

        window.setGravity(Gravity.CENTER);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = (int) (ScreenUtil.getDisplayWidth() * 0.85);

        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }


    Runnable runnable = new Runnable() {
        @Override
        public void run() {

            if (secondsRemaining > 0) {
                secondsRemaining--;
                updateCountdownText();
                handler.postDelayed(runnable, 1000);
            } else {
                Log.i("YAN", "dismiss");
                dismiss();
            }
        }
    };

    private void startCountdown() {

        handler.postDelayed(runnable, 1000);

    }

    private void updateCountdownText() {
        tv_confim.setText("确认 (" + String.valueOf(secondsRemaining) + "s)");
    }


}
