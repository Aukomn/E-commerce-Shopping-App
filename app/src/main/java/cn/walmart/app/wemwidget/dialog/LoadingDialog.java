package cn.walmart.app.wemwidget.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.SizeUtil;
import cn.walmart.app.wemutil.constant.AppConstant;
import cn.walmart.app.wemwidget.loading.LoadingView;

/**
 * 加载中弹窗
 */

public class LoadingDialog extends Dialog {

    //延迟
    private long mDelay;

    public LoadingDialog(@NonNull Context context, long delay) {
        super(context, R.style.Theme_dialog_loading);
        mDelay = delay;
        initialization();
    }

    public LoadingDialog(@NonNull Context context, @StyleRes int themeResId) {
        super(context, themeResId);
        initialization();
    }

    public LoadingDialog(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        initialization();
    }

    //初始化
    private void initialization() {

        LoadingView contentView;
        if (AppConstant.loadViewClass != null) {
            try {
                contentView = (LoadingView) AppConstant.loadViewClass.getConstructor(Context.class).newInstance(getContext());
            } catch (Exception e) {
                e.printStackTrace();
                throw new IllegalStateException("pageLoadingViewClass 无法通过context实例化");
            }
        } else {
            contentView = (LoadingView) View.inflate(getContext(), R.layout.default_loading_view, null);
        }

        contentView.setDelay(mDelay);
        setContentView(contentView);

        setCancelable(false);
        setCanceledOnTouchOutside(false);

        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = window.getAttributes();
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
            layoutParams.gravity = Gravity.CENTER;
            layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
            layoutParams.height = SizeUtil.getWindowHeight(getContext());
            window.setAttributes(layoutParams);
        }
    }

}
