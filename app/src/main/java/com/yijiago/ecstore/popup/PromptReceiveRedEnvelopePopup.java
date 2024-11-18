package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yijiago.ecstore.R;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/25 0:40
 * @description : 提示弹窗 - 可带顶部图标
 */
public class PromptReceiveRedEnvelopePopup extends BasePopupWindow {


    public ImageView tvContentShare;
    public ImageView tvContentClose;


    public PromptReceiveRedEnvelopePopup(Context context) {
        super(context);

        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_receive_red_envelope);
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
        tvContentShare = findViewById(R.id.tv_content_share);
        tvContentClose = findViewById(R.id.tv_content_close);

        //立即分享
        tvContentShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (goodsOnClickListener != null) {
                    goodsOnClickListener.onClick(v);
                }

            }
        });


        //关闭按钮
        tvContentClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (goodsOnClickListener != null) {
                    goodsOnClickListener.onClick(v);
                }
            }
        });


    }


    private GoodsOnClickListener goodsOnClickListener;

    public void setGoodsOnClickListener(GoodsOnClickListener listener) {
        this.goodsOnClickListener = listener;
    }

    public interface GoodsOnClickListener {
        void onClick(View v);
    }


}