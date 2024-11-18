package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.yijiago.ecstore.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/25 0:40
 * @description : 图片弹窗 - 活动
 */
public class ImageCartPopup extends BasePopupWindow {

    ImageView ivImage;

    public ImageCartPopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_image_cart);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(true);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(false);
    }

    private void initView() {
        ivImage = findViewById(R.id.iv_image);
        ivImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        setDismiss(true);
    }

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

}