package cn.walmart.app.detail.utils;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.widget.TextView;

import java.util.Locale;

public class AmountUtil {

    public static void formatAmount(TextView textView, double amount) {
        String formattedAmount;
        String symbol = "¥";
        String integerPart;
        String decimalPart = "";
        if (amount == (long) amount) {
            formattedAmount = String.format(Locale.getDefault(), "%.0f", amount);
            integerPart = formattedAmount;
        } else {
            formattedAmount = String.format(Locale.getDefault(), "%.2f", amount);
            integerPart = formattedAmount.split("\\.")[0];
            decimalPart = formattedAmount.split("\\.")[1];
            while (decimalPart.endsWith("0")) {
                decimalPart = decimalPart.substring(0, decimalPart.length() - 1);
            }
        }
        String fullText;
        if (decimalPart.isEmpty()) {
            fullText = symbol + integerPart;
        } else {
            fullText = symbol + integerPart + "." + decimalPart;
        }
        SpannableString spannableString = new SpannableString(fullText);
        spannableString.setSpan(new AbsoluteSizeSpan(16, true), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new AbsoluteSizeSpan(28, true), 1, 1 + integerPart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (!decimalPart.isEmpty()) {
            spannableString.setSpan(new AbsoluteSizeSpan(18, true), 1 + integerPart.length() + 1, fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        textView.setText(spannableString);
    }

    public static void formatCouponAmount(TextView textView, double amount) {
        String formattedAmount = String.format(Locale.getDefault(), "%.2f", amount);
        String integerPart = formattedAmount.split("\\.")[0];
        String decimalPart = formattedAmount.split("\\.").length > 1 ? formattedAmount.split("\\.")[1] : "";
        if (decimalPart.equals("00")) {
            formattedAmount = integerPart;
        } else if (decimalPart.endsWith("0")) {
            formattedAmount = integerPart + "." + decimalPart.charAt(0);
        } else {
            formattedAmount = integerPart + "." + decimalPart;
        }
        SpannableString spannableString = new SpannableString(formattedAmount);
        int integerLength = integerPart.length();
        int decimalLength = formattedAmount.length() - integerLength - 1;
        spannableString.setSpan(new AbsoluteSizeSpan(32, true), 0, integerLength, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (decimalLength > 0) {
            spannableString.setSpan(new AbsoluteSizeSpan(24, true), integerLength + 1, formattedAmount.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        textView.setText(spannableString);
    }

}
