package cn.walmart.app.wemutil;

import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;

import cn.walmart.app.R;


public class GlideUtils {
    public static RequestOptions circleCrop() {
        return new RequestOptions()
                .placeholder(R.mipmap.ic_defualt_picture)
                .error(R.mipmap.ic_defualt_picture)
                .circleCrop();
    }

    public static RequestOptions circleCrop(int radius) {
        new RequestOptions()
                .placeholder(R.mipmap.ic_defualt_picture);
        return RequestOptions
        .bitmapTransform(new RoundedCorners(SizeUtils.dp2px(radius)));
    }


}
