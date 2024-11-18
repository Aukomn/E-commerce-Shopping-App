package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.FloorStoreListBean;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.usercenter.bean.VipInterestsBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Description: vip预约adapter
 */
public class VipInterestsListAdapter extends BaseQuickAdapter<VipInterestsBean.Data, BaseViewHolderExt> {
    private Context mContext;
    private boolean isVip;

    public VipInterestsListAdapter(Context context, ArrayList<VipInterestsBean.Data> data) {
        super(R.layout.vip_interests_list_item, data);
        this.mContext = context;
    }

    public void setVip(boolean isVip) {
        this.isVip = isVip;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, VipInterestsBean.Data item) {
        ImageView iv_use = helper.getView(R.id.iv_use);
        ImageView iv_use2 = helper.getView(R.id.iv_use_2);
        ImageView iv_phone = helper.getView(R.id.iv_phone);
        String ext = item.getExt();
        VipInterestsBean.Ext extJson = JSON.parseObject(ext, VipInterestsBean.Ext.class);
        iv_use.setSelected(isVip);
        iv_use.setEnabled(isVip);
        iv_use2.setSelected(isVip);
        iv_use2.setEnabled(isVip);
        iv_phone.setSelected(isVip);
        iv_phone.setEnabled(isVip);
        if(isVip){
            iv_use.setSelected(extJson.getUsed() < extJson.getLimit());
            iv_use.setEnabled(extJson.getUsed() < extJson.getLimit());
            iv_use2.setSelected(extJson.getUsed() < extJson.getLimit());
            iv_use2.setEnabled(extJson.getUsed() < extJson.getLimit());
            iv_phone.setSelected(extJson.getUsed() < extJson.getLimit());
            iv_phone.setEnabled(extJson.getUsed() < extJson.getLimit());
        }

        helper.loadImage(R.id.iv_icon, mContext, item.getIcon())
                .setVisible(R.id.iv_use, !extJson.getIsReservation())
                .setVisible(R.id.ly_call_phone, extJson.getIsReservation())
                .setText(R.id.tv_vip, "每"+extJson.getDateTypeString()+extJson.getUsed()+"/"+extJson.getLimit())
                .setText(R.id.bene_fits_desc, extJson.getBenefitsDesc())
                .setText(R.id.tv_name, item.getName())
                .setText(R.id.tv_desc, item.getDesc())
                .setText(R.id.tv_address, "地点:"+item.getSite())
                .setGone(R.id.tv_phone, !StringUtil.isEmpty(item.getPhone()))
                .setText(R.id.tv_phone, extJson.getIsReservation() ? "预约电话:"+item.getPhone():"咨询电话:"+item.getPhone())
                .addOnClickListener(R.id.iv_phone, R.id.iv_use, R.id.iv_use_2);

    }
}
