package cn.walmart.app.wemother.address.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.style.ImageSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import cn.walmart.app.R;

public class AddressTagUtil {

    public static ImageSpan getTagSpan(Context context, int layoutId, String tagText) {
        View view = LayoutInflater.from(context).inflate(layoutId, null);//R.layout.tag是每个标签的布局
        TextView tv_tag = view.findViewById(R.id.tv_tag);
        tv_tag.setText(tagText);
        Bitmap bitmap = convertViewToBitmap(view);
        Drawable d = new BitmapDrawable(bitmap);
        d.setBounds(0, 0, tv_tag.getWidth(), tv_tag.getHeight());//缺少这句的话，不会报错，但是图片不回显示
        ImageSpan span = new ImageSpan(d, ImageSpan.ALIGN_CENTER);//图片将对齐底部边线
        return span;
    }

    private static Bitmap convertViewToBitmap(View view) {
        view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        Bitmap bitmap = view.getDrawingCache();
        return bitmap;
    }

}