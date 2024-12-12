package cn.walmart.app.utils;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;

import cn.walmart.app.R;

/**
 * Toast 工具类
 */
public class ToastUtil {

    // 当前显示的toast
    private static Toast currentToast;

    // 获取toast
    public static Toast getToast(Context context) {
        close();
        currentToast = new Toast(context);
        return currentToast;
    }

    // 关闭上一个toast
    public static void close() {
        if (currentToast != null) {
            currentToast.cancel();
            currentToast = null;
        }
    }

    public static void alert(Context context, CharSequence text) {
        close();
        if (TextUtils.isEmpty(text)) {
            currentToast = Toast.makeText(context, text, Toast.LENGTH_SHORT);
            currentToast.show();
        }

    }

    public static void alertCenter(Context context, CharSequence text) {
        alertCenter(context, text, 0, Gravity.CENTER);
    }

    public static void alertDefault(Context context, CharSequence text) {
        close();
        if (!TextUtils.isEmpty(text)) {
            currentToast = Toast.makeText(context, text, Toast.LENGTH_SHORT);
            currentToast.show();
        }
    }

    public static void alertCenter(Context context, CharSequence text, @DrawableRes int icon) {
        alertCenter(context, text, icon, Gravity.CENTER);
    }

    /**
     * 居中显示Toast (可带顶部图标)
     */
    public static void alertCenter(Context context, CharSequence text, @DrawableRes int icon, int gravity) {
        close();
        currentToast = new Toast(context);
        View view = View.inflate(context, R.layout.icon_text_toast, null);
        ImageView imageView = (ImageView) view.findViewById(R.id.icon);
        if (icon != 0) {
            imageView.setVisibility(View.VISIBLE);
            imageView.setImageResource(icon);
        } else {
            imageView.setVisibility(View.GONE);
        }

        TextView textView = (TextView) view.findViewById(R.id.text);
        textView.setText(text);

        currentToast.setGravity(gravity, 0, 0);
        currentToast.setView(view);
        currentToast.setDuration(Toast.LENGTH_SHORT);
        currentToast.show();
    }

    public static void alertCenterLong(Context context, CharSequence text) {
        alertCenterLong(context, text, 0, Gravity.CENTER);
    }

    /**
     * 居中显示Toast (时间长)
     */
    public static void alertCenterLong(Context context, CharSequence text, @DrawableRes int icon, int gravity) {
        close();
        currentToast = new Toast(context);
        View view = View.inflate(context, R.layout.icon_text_toast, null);
        ImageView imageView = (ImageView) view.findViewById(R.id.icon);
        if (icon != 0) {
            imageView.setVisibility(View.VISIBLE);
            imageView.setImageResource(icon);
        } else {
            imageView.setVisibility(View.GONE);
        }

        TextView textView = (TextView) view.findViewById(R.id.text);
        textView.setText(text);

        currentToast.setGravity(gravity, 0, 0);
        currentToast.setView(view);
        currentToast.setDuration(Toast.LENGTH_LONG);
        currentToast.show();
    }

}
