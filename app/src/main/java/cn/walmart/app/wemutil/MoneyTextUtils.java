package cn.walmart.app.wemutil;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;

/**
 * 金额显示
 */
public class MoneyTextUtils {
    public static String toMoney2(double value) {
        NumberFormat nf = new DecimalFormat("0.##");
        String str = nf.format(value);
        return str;
    }

    public static String toMoney2(String f) {
        DecimalFormat format = new DecimalFormat("0.##");
        String a = format.format(new BigDecimal(f));
        return a;
    }

    public static String formatPriceValue(String value, boolean fillZero) {
        DecimalFormat format = new DecimalFormat(fillZero?"0.00":"0.##");
        return format.format(new BigDecimal(value));
    }

    public static String to00(double value) {
        NumberFormat nf = new DecimalFormat("0.00");
        String str = nf.format(value);
        return str;
    }

    public static String to00(String f) {
        DecimalFormat format = new DecimalFormat("0.00");
        String a = format.format(new BigDecimal(f));
        return a;
    }
}
