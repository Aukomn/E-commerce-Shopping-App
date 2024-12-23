package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;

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
    private final int buttonPosition;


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
        Log.d("aa-----", "Glide 加载");

         RequestManager glideRequestManager;
        glideRequestManager = Glide.with(getContext());
        glideRequestManager.pauseRequests();

        long startTime=System.currentTimeMillis();

        RequestOptions progressiveOptions = RequestOptions
                .fitCenterTransform()
                .format(DecodeFormat.PREFER_ARGB_8888)
                .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL) // 保持原始尺寸
                .priority(Priority.HIGH);

        Glide.with(getContext().getApplicationContext())
                .load(url)
//                .apply(progressiveOptions)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        // 处理重要图片加载失败情况，然后恢复请求
                        glideRequestManager.resumeRequests();
                        Log.d("aa-----", "Glide 加载异常");

                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        Log.d("aa-----", "Glide 加载完成"+(System.currentTimeMillis()-startTime));
                        // 处理重要图片加载失败情况，然后恢复请求
                        glideRequestManager.resumeRequests();

                        return false;
                    }
                })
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