package com.yijiago.ecstore.utils;

import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.yijiago.ecstore.R;


public class GlideUtils {
    public static RequestOptions circleCrop() {
        return new RequestOptions()
                .placeholder(R.mipmap.ic_defualt_picture)
                .error(R.mipmap.ic_defualt_picture)
                .circleCrop();
    }

    public static RequestOptions circleCrop(int radius) {
        return new RequestOptions()
                .placeholder(R.mipmap.ic_defualt_picture)
                .bitmapTransform(new RoundedCorners(SizeUtils.dp2px(radius)));
    }


}
