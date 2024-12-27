package cn.walmart.app.wemutil;

import android.widget.TextView;

/**
 * @author Created by jinxl on 2019/4/11.
 */
public class StTextUtils {
    public static void ellipsizeEnd(int maxLins, TextView textView) {
        try {
            if (textView.getLineCount() > maxLins) {
                int lineEndIndex = textView.getLayout().getLineEnd(maxLins-1);
                String text = textView.getText().subSequence(0, lineEndIndex - 1) + "...";
                textView.setText(text);
            }
        } catch (Exception e) {
            //ingnore
        }
    }

    /**
     * 16进制直接转换成为字符串(无需Unicode解码)
     * @param hexStr
     * @return
     */
    public static String hexStr2Str(String hexStr) {
//        byte[] bn={(byte)0xe7,(byte)0xad,(byte)0xbe,(byte)0xe5,(byte)0x90,(byte)0x8d,(byte)0xe9,(byte)0x94,(byte)0x99,(byte)0xe8,(byte)0xaf,(byte)0xaf};
//        String s;
//        try{
//            s=new String(bn,"utf-8"); // 源码制 utf-8
//        }
//        catch(Exception e)
//        {
//            s="error";
//        }
//        System.out.println("转换后的:"+s);
//        return s;
        return revert(hexStr);
    }

    /**
     * 将unicode转成字符串
     * @param str 待转字符串
     * @return 普通字符串
     */
    public static String revert(String str)     {
        str = (str == null ? "" : str);
        if (str.indexOf("\\u") == -1)//如果不是unicode码则原样返回
            return str;

        StringBuffer sb = new StringBuffer(1000);

        for (int i = 0; i < str.length() - 6;) {
            String strTemp = str.substring(i, i + 6);
            String value = strTemp.substring(2);
            int c = 0;
            for (int j = 0; j < value.length(); j++) {
                char tempChar = value.charAt(j);
                int t = 0;
                switch (tempChar)
                {
                    case 'a':
                        t = 10;
                        break;
                    case 'b':
                        t = 11;
                        break;
                    case 'c':
                        t = 12;
                        break;
                    case 'd':
                        t = 13;
                        break;
                    case 'e':
                        t = 14;
                        break;
                    case 'f':
                        t = 15;
                        break;
                    default:
                        t = tempChar - 48;
                        break;
                }
                c += t * ((int) Math.pow(16, (value.length() - j - 1)));
            }
            sb.append((char) c);
            i = i + 6;
        }
        return sb.toString();
    }

}
