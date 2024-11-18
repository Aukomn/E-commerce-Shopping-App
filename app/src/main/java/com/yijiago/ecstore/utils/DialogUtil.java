package com.yijiago.ecstore.utils;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

import com.yijiago.ecstore.widget.dialog.LoadingDialog;
import com.yijiago.ecstore.widget.dialog.YJGLoadingDialog;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;

/**
 * 弹窗工具类
 */

public class DialogUtil {

    private static LoadingDialog mLoadingDialog;
    //易佳购gif样式
    private static YJGLoadingDialog sYJGLoadingDialog;

    //隐藏加载菊花
    public static void dismissLoadingDialog() {
        dismissYJGLoadingDialog();
        /*if (mLoadingDialog != null) {
            if (mLoadingDialog.isShowing()) {
                Context context = mLoadingDialog.getContext();
                Activity activity = ContextUtil.getActivity(context);
                if (activity != null) {
                    if (activity.isFinishing())
                        return;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed())
                        return;
                }

                mLoadingDialog.dismiss();
//                Log.d("", "菊花隐藏了");
            }
            mLoadingDialog = null;
        }*/
    }

    public static boolean isShowing() {
        return mLoadingDialog != null && mLoadingDialog.isShowing();
    }

    public static void showLoadingDialog(Context context) {
        showYJGLoadingDialog(context);
    }

    //显示加载菊花
    public static void showLoadingDialog(Context context, long delay, boolean cancelable, DialogInterface.OnCancelListener onCancelListener) {
        if (mLoadingDialog != null && mLoadingDialog.isShowing())
            return;
        if (context == null) {
            return;
        }
        mLoadingDialog = new LoadingDialog(context, delay);
        mLoadingDialog.setCancelable(cancelable);
        mLoadingDialog.setCanceledOnTouchOutside(false);
        mLoadingDialog.setOnCancelListener(onCancelListener);
        mLoadingDialog.show();
//        Log.d("", "菊花显示了");
    }

    /**
     * 提示短信息
     */
    public static void alert(Context context, CharSequence text) {

        Toast toast = ToastUtil.getToast(context);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, SizeUtil.pxFormDip(150, context));
        TextView textView = new TextView(context);

        CornerBorderDrawable.setDrawable(textView, 8, Color.BLACK);

        textView.setText(text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        textView.setTextColor(Color.WHITE);
        textView.setGravity(Gravity.CENTER);
        int padding = SizeUtil.pxFormDip(10, context);
        textView.setPadding(padding, padding, padding, padding);
        toast.setView(textView);

        toast.show();
    }

    //  ---------------易佳购gif样式
    public static void showYJGLoadingDialog(Context context) {
        showLoadingDialog(context, false, null);
    }

    public static boolean isYJGShowing() {
        return sYJGLoadingDialog != null && sYJGLoadingDialog.isShowing();
    }

    //显示加载易佳购gif样式
    public static void showLoadingDialog(Context context, boolean cancelable, DialogInterface.OnCancelListener onCancelListener) {
        if (sYJGLoadingDialog != null && sYJGLoadingDialog.isShowing())
            return;
        sYJGLoadingDialog = new YJGLoadingDialog(context);
        sYJGLoadingDialog.setCancelable(cancelable);
        sYJGLoadingDialog.setCanceledOnTouchOutside(false);
        sYJGLoadingDialog.setOnCancelListener(onCancelListener);
        sYJGLoadingDialog.show();
    }

    //隐藏易佳购gif样式
    public static void dismissYJGLoadingDialog() {
        if (sYJGLoadingDialog != null) {
            if (sYJGLoadingDialog.isShowing()) {
                Context context = sYJGLoadingDialog.getContext();
                Activity activity = ContextUtil.getActivity(context);
                if (activity != null) {
                    if (activity.isFinishing())
                        return;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed())
                        return;
                }

                sYJGLoadingDialog.dismiss();
            }
            sYJGLoadingDialog = null;
        }
    }
}
