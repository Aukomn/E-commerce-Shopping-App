package com.yijiago.ecstore.utils;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;

/**
 * ClassName: TagResourceUtils
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.utils
 * @date 2021/8/25 10:16 PM
 */
public class TagHelper {

    public static Drawable getDrawable(String color) {
        return getDrawable("", color, 6);
    }

    public static Drawable getDrawable(String content, String color) {
        return getDrawable(content, color, 6);
    }

    public static Drawable getDrawable(String content, String color, float radius) {
        try {
            if (!TextUtils.isEmpty(color)) {
                GradientDrawable drawable = new GradientDrawable();
                drawable.setColor(Color.parseColor(color));
                drawable.setCornerRadius(radius);
                return drawable;
            } else if (!TextUtils.isEmpty(content)) {
                return ResourcesCompat.getDrawable(App.getInstance().getResources(), LabelHelper.getRes(content), null);
            } else {
                return ResourcesCompat.getDrawable(App.getInstance().getResources(), R.drawable.bg_ff4050_r3, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResourcesCompat.getDrawable(App.getInstance().getResources(), R.drawable.bg_ff4050_r3, null);
    }
}
