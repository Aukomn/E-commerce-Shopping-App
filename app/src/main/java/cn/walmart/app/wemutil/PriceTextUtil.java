package cn.walmart.app.wemutil;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;

public class PriceTextUtil {

    public static String addPointForZero(String value) {
        if (value.equals("0")) {
            value = "0.00";
        }
        return value;
    }

    public static SpannableString changTVsize(String value) {
        if (value.equals("0")) {
            value = "0.00";
        }
        SpannableString spannableString = new SpannableString(value);

        if (value.contains(".")) {
            spannableString.setSpan(new RelativeSizeSpan(0.7f), value.indexOf("."), value.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        }
        return spannableString;
    }

    /**
     *
     * @param value
     * @param addzero 补0
     * @return
     */
    public static SpannableString changTVsize(String value, boolean addzero) {
        if (!addzero) {
            if (value.equals("0.00")) {
                value = "0";
            }
        }
        SpannableString spannableString = new SpannableString(value);

        if (value.contains(".")) {
            spannableString.setSpan(new RelativeSizeSpan(0.7f), value.indexOf("."), value.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        }
        return spannableString;
    }


}
