package com.yijiago.ecstore.widget.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.SizeUtil;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;

/**
 * 加载中弹窗 易佳购gif样式
 */

public class YJGLoadingDialog extends Dialog {

    private Context mContext;

    public YJGLoadingDialog(@NonNull Context context) {
        super(context, R.style.Theme_dialog_loading);
        this.mContext = context;
        initialization();
    }

    public YJGLoadingDialog(@NonNull Context context, @StyleRes int themeResId) {
        super(context, themeResId);
        this.mContext = context;
        initialization();
    }

    public YJGLoadingDialog(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        this.mContext = context;
        initialization();
    }

    //初始化
    private void initialization() {

        View contentView = View.inflate(mContext,R.layout.yjg_loading_view,null);
        ImageView imageView = contentView.findViewById(R.id.iv_loading);
        //加载gif
        Glide.with(mContext).asGif().load(R.mipmap.gif_loading).into(imageView);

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
