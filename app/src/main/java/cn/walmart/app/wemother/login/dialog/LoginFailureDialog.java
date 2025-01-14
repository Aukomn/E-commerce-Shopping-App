

package cn.walmart.app.wemother.login.dialog;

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
import cn.walmart.app.wemutil.ScreenUtil;

//优惠券说明
public class LoginFailureDialog extends Dialog {

    private String content;

    public LoginFailureDialog(Context context, String content) {
        super(context);
        this.content = content;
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

        setContentView(R.layout.dialog_login_failure);
        TextView tv_login_failure_mes = findViewById(R.id.tv_login_failure_mes);
        tv_login_failure_mes.setText(content);
        TextView tv_confim = findViewById(R.id.tv_confim);
        tv_confim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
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

}
