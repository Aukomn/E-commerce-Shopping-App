package cn.walmart.app.wemutil;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

public class Base64ToImage {

    public static Bitmap getBase64ToImage(String baseImage) {
        if (baseImage.contains(",")) {
            baseImage = baseImage.split(",")[1];
        }
        byte[] decode = Base64.decode(baseImage, Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(decode, 0, decode.length);
        return bitmap;
    }
}
