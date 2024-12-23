package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;

import java.io.InputStream;

import cn.walmart.app.R;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @author : achen8
 * @version : 1.0
 * @date : 2024/11/23 0:40
 * @description : 首页广告弹窗
 */
public class HomeAdPopup extends BasePopupWindow {

    private final static int AD_STYLE_BOTTOM = 1;//1-正下方风格
    private final static int AD_STYLE_TOPRIGHT = 2;//2-右上角风格

    private ImageView ivImage;
    private ImageView ivClose_bottom;
    private ImageView ivClose_topRight;
    private int buttonPosition;


    public HomeAdPopup(Context context,int buttonPosition) {
        super(context);
        setOutSideDismiss(false);
        this.buttonPosition = buttonPosition;
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.ad_pop_view);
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
        ivClose_bottom = findViewById(R.id.iv_close_bottom);
        ivClose_topRight = findViewById(R.id.iv_close_topright);
        if(AD_STYLE_BOTTOM==buttonPosition){
            ivClose_bottom.setVisibility(View.VISIBLE);
            ivClose_topRight.setVisibility(View.GONE);
        }else{
            ivClose_bottom.setVisibility(View.GONE);
            ivClose_topRight.setVisibility(View.VISIBLE);
        }
        setDismiss(false);
//        findViewById(R.id.ad_root_view).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                dismiss();
//            }
//        });
    }

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

    public HomeAdPopup setImg(String url, View.OnClickListener listener) {

        Glide.with(getContext()).load(url)
                .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL)
                .into(ivImage);
        ivImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onClick(v);
            }
        });
        ivClose_bottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        ivClose_topRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        return this;
    }

}