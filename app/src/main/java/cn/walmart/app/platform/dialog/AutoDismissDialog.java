

package cn.walmart.app.platform.dialog;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.platform.cart.bean.NewCartBean;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.widget.AppBaseContainer;
import cn.walmart.app.widget.dialog.NewBaseDialog;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

//优惠券说明
public class AutoDismissDialog extends NewBaseDialog {

    private TextView tv_confim;


    private final Handler handler = new Handler();
    private TextView countdownView;
    private int secondsRemaining;

    public AutoDismissDialog(Context context) {
        super(context);


    }

    /**
     * 订单id
     */

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundResource(R.drawable.shape_16dp_white);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_auto_dismiss, parent, false);

        //关闭
//        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
//            AutoDismissDialog.this.dismiss();
//        });
        tv_confim = view.findViewById(R.id.tv_confim);

        return view;
    }

    @Override
    protected void onStart() {
        super.onStart();
        secondsRemaining = 3; // 设置初始倒计时时间为3秒
        updateCountdownText(); // 更新倒计时文本
        startCountdown(); // 开始倒计时
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.CENTER);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }


    @Override
    public boolean showNavigationBar() {
        return false;
    }

    Runnable runnable = new Runnable() {
        @Override
        public void run() {

            if (secondsRemaining > 0) {
                secondsRemaining--;
                updateCountdownText();
                handler.postDelayed(runnable, 1000);
            } else {
                dismiss();
            }
        }
    };

    private void startCountdown() {

        handler.postDelayed(runnable, 1000);

    }

    private void updateCountdownText() {
        countdownView.setText(String.valueOf(secondsRemaining));
    }


}
