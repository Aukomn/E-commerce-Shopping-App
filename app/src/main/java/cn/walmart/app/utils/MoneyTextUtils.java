package cn.walmart.app.utils;

import java.text.DecimalFormat;
import java.text.NumberFormat;

/**
 * 金额显示
 */
public class MoneyTextUtils {
    public static  String toMoney2(double value){
        NumberFormat nf = new DecimalFormat("0.00");
        String str = nf.format(value);
    return str;}
}
