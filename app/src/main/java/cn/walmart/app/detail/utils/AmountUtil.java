package cn.walmart.app.detail.utils;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.widget.TextView;

import java.util.Locale;

public class AmountUtil {

    public static void formatAmount(TextView textView, double amount) {
        String formattedAmount = String.format(Locale.getDefault(), "%.2f", amount);
        String symbol = "¥";
        String integerPart = formattedAmount.split("\\.")[0]; // 整数部分
        String decimalPart = formattedAmount.split("\\.").length > 1 ? formattedAmount.split("\\.")[1] : ""; // 小数部分
        String fullText = symbol + integerPart + "." + decimalPart;
        SpannableString spannableString = new SpannableString(fullText);
        spannableString.setSpan(new AbsoluteSizeSpan(16, true), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new AbsoluteSizeSpan(28, true), 1, 1 + integerPart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new AbsoluteSizeSpan(18, true), 1 + integerPart.length() + 1, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(spannableString);
    }

}
