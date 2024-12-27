package cn.walmart.app.wemutil;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 颜色工具类
 */

public class ColorUtil {

    /**
     * 获取白色的百分比颜色 可用于获取某种程度的灰色 或黑色
     *
     * @param percent 白色百分比 0 ~ 1.0
     * @param alpha   透明度 0 ~ 1.0
     * @return 颜色
     */
    public static int whitePercentColor(float percent, float alpha) {

        int v = (int) (0xff * percent);
        int a = (int) (0xff * alpha);

        return (a << 24) | (v << 16) | (v << 8) | v;
    }

    /**
     * 生成带透明度的颜色
     *
     * @param color 颜色
     * @param alpha 透明度 0-1.0
     * @return 颜色值
     */
    public static int colorWithAlpha(@ColorInt int color, float alpha) {

        int alphaHex = (int) (alpha * 255);
        return (color & 0x00ffffff) | (alphaHex << 24);
    }

    /**
     * 生成带透明度的颜色
     *
     * @param colorString 颜色16进制 不带透明度
     * @param alpha       透明度 0-1.0
     * @return 颜色值
     */
    public static int colorWithAlpha(@NonNull String colorString, float alpha) {

        if (colorString.length() == 7) {
            colorString = "#" + hexFromFloat(alpha) + colorString.replaceFirst("#", "");
            return Color.parseColor(colorString);
        }

        return Color.parseColor(colorString);
    }

    //小数转16进制字符串
    public static String hexFromFloat(float value) {
        if (value < 0) {
            value = 0;
        } else if (value > 1.0f) {
            value = 1.0f;
        }

        int a = (int) (0xff * value);
        return hexFromInt(a / 16) + hexFromInt(a % 16);
    }

    private static String hexFromInt(int value) {
        switch (value) {
            case 10:
                return "A";
            case 11:
                return "B";
            case 12:
                return "C";
            case 13:
                return "D";
            case 14:
                return "E";
            case 15:
                return "F";
        }
        return String.valueOf(value);
    }

    public static int rgb2Int(String rgb, int defaultColor) {
        if (!TextUtils.isEmpty(rgb)) {
            rgb = rgb.replace("rgb(", "");
            rgb = rgb.replace("argb(", "");
            final String[] rgbArr = rgb.split(",");

            if (rgb.length() == 3) {

                return Color.rgb(Integer.parseInt(rgbArr[0]), Integer.parseInt(rgbArr[1]), Integer.parseInt(rgbArr[2]));
            } else if (rgb.length() == 4) {

                return Color.argb(Integer.parseInt(rgbArr[0]), Integer.parseInt(rgbArr[1]), Integer.parseInt(rgbArr[2]), Integer.parseInt(rgbArr[4]));
            }
        }

        return defaultColor;
    }

    public static int hex2Int(String color, int defaultColor) {
        if (!TextUtils.isEmpty(color)) {
            try {
                // #CCC
                if (color.startsWith("#") && color.length() == 4) {
                    StringBuilder sb = new StringBuilder();
                    for (char c : color.toCharArray()) {
                        if (c == '#') {
                            sb.append(c);
                            continue;
                        } else {
                            sb.append(c).append(c);
                        }
                    }

                    return Color.parseColor(sb.toString());
                } else {

                    return Color.parseColor(color);
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }

        return defaultColor;
    }

    /**
     * 解析CSS样式的线性渐变数据
     * @param cssGradient
     * @return
     */
    public static Drawable parseLinearGradient(String cssGradient) {
        Pattern pattern = Pattern.compile("linear-gradient\\((\\d+)deg, (#[A-Fa-f0-9]{6}) (\\d+%)?, (#[A-Fa-f0-9]{6}) (\\d+%)?\\)");
        Matcher matcher = pattern.matcher(cssGradient);

        if (matcher.find()) {
            String angle = matcher.group(1);
            String startColor = matcher.group(2);
            String startPercent = matcher.group(3);
            String endColor = matcher.group(4);
            String endPercent = matcher.group(5);

            GradientDrawable gradientDrawable = new GradientDrawable();

            int[] colors = {Color.parseColor(startColor), Color.parseColor(endColor)};
            gradientDrawable.setColors(colors);

            int angleInt = Integer.parseInt(angle);
            switch (angleInt) {
                case 0:
                    gradientDrawable.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
                    break;
                case 90:
                    gradientDrawable.setOrientation(GradientDrawable.Orientation.BOTTOM_TOP);
                    break;
                case 180:
                    gradientDrawable.setOrientation(GradientDrawable.Orientation.RIGHT_LEFT);
                    break;
                case 270:
                    gradientDrawable.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
                    break;
                default:
                    gradientDrawable.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
                    break;
            }

            return gradientDrawable;
        }

        return null;
    }

}
