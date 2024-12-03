package cn.walmart.app.utils;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/26 1:05
 * @description : 金钱计算的高精度运算类
 */
public class BigDecimalUtils {

    /**
     * 比较大小
     *
     * @param v1 被比较数
     * @param v2 比较数
     * @return 如果v1大于等于v2 则返回true 否则false
     */
    public static boolean compare(String v1, String v2) {
        try {
            BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) || !isNumber(v1) ? "0" : v1);
            BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) || !isNumber(v2) ? "0" : v2);
            int bj = b1.compareTo(b2);
            boolean res;
            res = bj >= 0;
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 比较大小
     *
     * @param v1 被比较数
     * @param v2 比较数
     * @return 如果v1大于v2 则返回true 否则false
     */
    public static boolean compareBig(String v1, String v2) {
        try {
            BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) || !isNumber(v1) ? "0" : v1);
            BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) || !isNumber(v2) ? "0" : v2);
            int bj = b1.compareTo(b2);
            boolean res;
            res = bj > 0;
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public static boolean compareBig1(String v1, String v2) {

            BigDecimal b1 = new BigDecimal(v1);
            BigDecimal b2 = new BigDecimal(v2);
            int bj = b1.compareTo(b2);
            if(bj==1){
                return true;
            }

      return  false;

    }
    public static int compareBig2(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
       return b1.compareTo(b2);
    }
    /**
     * 提供精确的加法运算
     *
     * @param v1 加数
     * @param v2 被加数
     */
    public static BigDecimal add(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) || !isNumber(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) || !isNumber(v2) ? "0" : v2);
        return b1.add(b2);
    }
    //加法 四舍五入
    public static BigDecimal add1(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.add(b2).setScale(2,BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 提供精确的减法运算。
     *
     * @param v1 减数
     * @param v2 被减数
     */
    public static BigDecimal sub(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) || !isNumber(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) || !isNumber(v2) ? "0" : v2);
        return b1.subtract(b2);
    }

    /**
     * 乘法
     */
    public static BigDecimal multiply(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) || !isNumber(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) || !isNumber(v2) ? "0" : v2);
        return b1.multiply(b2);
    }
    //乘法 四舍五入
    public static BigDecimal multiply1(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.multiply(b2).setScale(2,BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 乘法
     *
     * @param v1    乘数
     * @param v2    被乘数
     * @param scale 小数点保留位数
     */
    public static BigDecimal multiplyWithScale(String v1, String v2, int scale) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        BigDecimal result = b1.multiply(b2);
        return result.setScale(scale);
    }

    /**
     * 金钱除法
     */
    public static BigDecimal divide(String v1, String v2) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.divide(b2);
    }

    /**
     * 如果除不断，产生无限循环小数，那么就会抛出异常，解决方法就是对小数点后的位数做限制
     * 小数模式 ，DOWN，表示直接不做四舍五入，参考{@link RoundingMode}
     */
    public static BigDecimal divideWithRoundingDown(String v1, String v2) {
        return divideWithRoundingMode(v1, v2, 1);
    }

    /**
     * 选择小数部分处理方式
     */
    public static BigDecimal divideWithRoundingMode(String v1, String v2, int scale) {
        return divideWithRoundingModeAndScale(v1, v2, RoundingMode.DOWN, scale);
    }

    /**
     * 选择小数点后部分处理方式，以及保留几位小数
     *
     * @param v1           除数
     * @param v2           被除数
     * @param roundingMode 小数处理模式
     * @param scale        保留几位
     */
    public static BigDecimal divideWithRoundingModeAndScale(String v1, String v2, RoundingMode roundingMode, int scale) {
        BigDecimal b1 = new BigDecimal(v1);
        BigDecimal b2 = new BigDecimal(v2);
        return b1.divide(b2, scale, roundingMode);
    }

    /**
     * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入。
     *
     * @param v1    被除数
     * @param v2    除数
     * @param scale 表示表示需要精确到小数点以后几位。
     * @return 两个参数的商
     */
    public static BigDecimal div(double v1, double v2, int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b1 = new BigDecimal(Double.toString(v1));
        BigDecimal b2 = new BigDecimal(Double.toString(v2));
        return b1.divide(b2, scale, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 单位转换:分转元
     */
    public static String fen2yuan(int money) {
        BigDecimal bigMoney = new BigDecimal(String.valueOf(money));
        BigDecimal feedRate = new BigDecimal("100");
        String returnStr = String.valueOf(bigMoney.divide(feedRate).setScale(2));
        if (returnStr.indexOf(".") > 0) {
            //正则表达
            returnStr = returnStr.replaceAll("0+?$", "");//去掉后面无用的零
            returnStr = returnStr.replaceAll("[.]$", "");//如小数点后面全是零则去掉小数点
        }
        return returnStr;
    }

    /**
     * 单位转换:元转分
     */
    public static String yuan2fen(String money) {
        String returnMoney = "";
        if (isNumber(money)) {
            BigDecimal feedRate = new BigDecimal(100);
            returnMoney = new BigDecimal(money).multiply(feedRate).setScale(0).toString();
        }
        return returnMoney;
    }

    /**
     * 判断是否为金额
     */
    public static boolean isNumber(String str) {
        if (TextUtils.isEmpty(str)) return false;
        try {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("^(([1-9]{1}\\d*)|([0]{1}))(\\.(\\d){0,2})?$"); // 判断小数点后2位的数字的正则表达式
            java.util.regex.Matcher match = pattern.matcher(str);
            return match.matches();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String format(String text) {
        if (TextUtils.isEmpty(text)) return "";
        if (!isNumber(text)) return text;

        try {
            BigDecimal bigDecimal = new BigDecimal(text);
            DecimalFormat myformat = new DecimalFormat();
            if (text.contains(".")) {
                if (text.length() > 6) {
                    myformat.applyPattern("###,###,##0.##");
                } else {
                    myformat.applyPattern("##0.##");
                }
            } else {
                if (text.length() > 3) {
                    myformat.applyPattern("###,###,##0");
                } else {
                    return text;
                }
            }
            return myformat.format(bigDecimal.doubleValue());
        } catch (Exception e) {
            e.printStackTrace();
            return text;
        }
    }

    public static void format(TextView tv, String text, int size) {
        try {
            BigDecimal bigDecimal = new BigDecimal(text);
            DecimalFormat myformat = new DecimalFormat();
            if (text.length() > 6) {
                myformat.applyPattern("###,###,##0.00");
            } else {
                myformat.applyPattern("##0.00");
            }
            String money = myformat.format(bigDecimal.doubleValue());
            SpannableString spannableString = new SpannableString(money);
            AbsoluteSizeSpan sizeSpan = new AbsoluteSizeSpan(size, true);
            spannableString.setSpan(sizeSpan, money.length() - 3, money.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            tv.setText(spannableString);
        } catch (Exception e) {
            e.printStackTrace();
            tv.setText(text);
        }
    }

    public static void format2(TextView tv, String text, int size) {
        format2(tv, text, size, false);
    }

    public static void format2(TextView tv, String text, int size, boolean isSubtract) {
        try {
            BigDecimal bigDecimal = new BigDecimal(text);
            DecimalFormat myformat = new DecimalFormat();
            if (text.length() > 6) {
                myformat.applyPattern("###,###,##0.00");
            } else {
                myformat.applyPattern("##0.00");
            }
            String money;
            if (isSubtract) {
                money = "- ¥" + myformat.format(bigDecimal.doubleValue());
            } else {
                money = "¥" + myformat.format(bigDecimal.doubleValue());
            }
            SpannableString spannableString = new SpannableString(money);
            AbsoluteSizeSpan sizeSpan = new AbsoluteSizeSpan(size, true);
            spannableString.setSpan(sizeSpan, money.length() - 3, money.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            tv.setText(spannableString);
        } catch (Exception e) {
            e.printStackTrace();
            tv.setText(text);
        }
    }

    public static void format2(TextView tv, String left, String text, int size, boolean isSubtract) {
        try {
            BigDecimal bigDecimal = new BigDecimal(text);
            DecimalFormat myformat = new DecimalFormat();
            if (text.length() > 6) {
                myformat.applyPattern("###,###,##0.00");
            } else {
                myformat.applyPattern("##0.00");
            }
            String money;
            if (isSubtract) {
                money = "- ¥" + myformat.format(bigDecimal.doubleValue());
            } else {
                money = "¥" + myformat.format(bigDecimal.doubleValue());
            }
            money = left + money;
            SpannableString spannableString = new SpannableString(money);
            AbsoluteSizeSpan sizeSpan = new AbsoluteSizeSpan(size, true);
            spannableString.setSpan(sizeSpan, money.length() - 3, money.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            tv.setText(spannableString);
        } catch (Exception e) {
            e.printStackTrace();
            tv.setText(text);
        }
    }

    public static String format3(String text) {
        if (TextUtils.isEmpty(text)) return "";

        try {
            BigDecimal bigDecimal = new BigDecimal(text);
            DecimalFormat myformat = new DecimalFormat();
            if (text.contains(".")) {
                if (text.length() > 6) {
                    myformat.applyPattern("###,###,##0.##");
                } else {
                    myformat.applyPattern("##0.##");
                }
            } else {
                if (text.length() > 3) {
                    myformat.applyPattern("###,###,##0");
                } else {
                    return replace(text);
                }
            }
            return replace(myformat.format(bigDecimal.doubleValue()));
        } catch (Exception e) {
            e.printStackTrace();
            return replace(text);
        }
    }

    public static String replace(String text) {
        StringBuilder sb = new StringBuilder(text);
        sb.replace(0, 1, "*");
        return sb.toString();
    }

    public static String replace(int start, int end, String tag, String str) {
        StringBuilder sb = new StringBuilder(str);
        sb.replace(start, end, tag);
        return sb.toString();
    }

    /**
     * 截取整数部分
     */
    public static String formatInteger(String text) {
        DecimalFormat df = new DecimalFormat("#");
        df.setRoundingMode(RoundingMode.HALF_DOWN);
        return df.format(text);
    }

}
