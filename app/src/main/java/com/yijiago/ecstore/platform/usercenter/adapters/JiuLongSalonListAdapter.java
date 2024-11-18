package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongInterestsBean;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongSalonBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: 沙龙预约adapter
 */
public class JiuLongSalonListAdapter extends BaseQuickAdapter<JiuLongSalonBean.ListObj, BaseViewHolderExt> {
    private Context mContext;
    private boolean isJiuLongVip;

    public JiuLongSalonListAdapter(Context context, ArrayList<JiuLongSalonBean.ListObj> data) {
        super(R.layout.jiu_long_salon_list_item, data);
        this.mContext = context;
    }

    public void setJiuLongVip(boolean isJiuLongVip) {
        this.isJiuLongVip = isJiuLongVip;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, JiuLongSalonBean.ListObj item) {
        LinearLayout ly_sign_up = helper.getView(R.id.ly_sign_up);
        ImageView image = helper.getView(R.id.image);
        Glide.with(mContext).load(item.getImgUrl()).into(image);
        String registrationCondition = item.getRegistrationCondition();
        if("1".equals(registrationCondition)){
            ly_sign_up.setSelected(item.getStatus() == 4);
            ly_sign_up.setEnabled(item.getStatus() == 4);
        }else if("2".equals(registrationCondition)){
            ly_sign_up.setSelected(isJiuLongVip && item.getStatus() == 4);
            ly_sign_up.setEnabled(isJiuLongVip && item.getStatus() == 4);
        }
        helper.setText(R.id.tv_state, getStateStr(item.getStatus()))
                .setText(R.id.tv_button, getStateStr2(item.getStatus()))
                .setGone(R.id.tv_sign_up_num, item.getStatus() == 4)
                .setText(R.id.tv_sign_up_num, "报名人数 " + item.getExtField1())
                .setText(R.id.tv_reg_time, "报名时间 " + DateUtil.formatTime(item.getRegistrationStartTime(), DateUtil.DateFormatYMdRod) + "-" + DateUtil.formatTime(item.getRegistrationEndTime(), DateUtil.DateFormatMd))
                .addOnClickListener(R.id.ly_sign_up);
    }

    public String getStateStr(int state) {
        switch (state) {
            case 0:
                return "活动未开始";
            case 1:
                return "活动进行中...";
            case 2:
                return "活动已结束";
            case 3:
                return "报名未开始";
            case 4:
                return "报名中...";
            case 5:
                return "报名已结束";
            case 6:
                return "关闭";
        }
        return "活动进行中";
    }

    public String getStateStr2(int state) {
        switch (state) {
            case 0:
                return "活动未开始";
            case 1:
                return "活动已开始";
            case 2:
                return "活动已结束";
            case 3:
                return "报名未开始";
            case 4:
                return "点击报名";
            case 5:
                return "报名已结束";
            case 6:
                return "活动已关闭";
        }
        return "活动进行中";
    }


}
