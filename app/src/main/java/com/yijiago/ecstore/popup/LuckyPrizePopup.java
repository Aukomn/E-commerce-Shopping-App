package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.LuckDrawBean;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @description : 奖品
 */
public class LuckyPrizePopup extends BasePopupWindow {

    ImageView ivImage;
    TextView tv_name;
    TextView tv_sure;
    TextView tv_luck_num;

    public LuckyPrizePopup(Context context) {
        super(context);
        setOutSideDismiss(false);
        initView();
    }

    private LuckDrawBean.AwardsVO awardsVO;
    public void setAwardsVO(LuckDrawBean.AwardsVO awardsVO){
        this.awardsVO = awardsVO;
        initView(awardsVO);
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_lucky_prize);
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
        tv_name = findViewById(R.id.tv_name);
        tv_sure = findViewById(R.id.tv_sure);
        tv_luck_num = findViewById(R.id.tv_luck_num);
        setDismiss(true);
    }

    private void initView(LuckDrawBean.AwardsVO awardsVO) {
        Glide.with(getContext()).load(awardsVO.getPicUrl()).into(ivImage);
        tv_name.setText("获得 "+awardsVO.getAwardsName());
        tv_luck_num.setText(getCmsType(awardsVO.getAwardsType()));
        tv_sure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
    }

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

    public String getCmsType(int awardsType) {
        switch (awardsType) {
            case 0:
                return "";
            case 1:
                return "请等待专属客服与您联系";
            case 2:
                return "请前往APP/小程序个人中心积分处查询到账情况";
            case 3:
                return "请前往APP/小程序个人中心优惠券处查询到账情况";
            case 4:
                return "请前往APP/小程序个人中心兑奖中心处查看详情";
        }
        return "";
    }

}