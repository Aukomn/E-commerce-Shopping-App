package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongInterestsBean;
import com.yijiago.ecstore.platform.usercenter.bean.VipInterestsBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

/**
 * Description: jiu long预约adapter
 */
public class JiuLongInterestsListAdapter extends BaseQuickAdapter<JiuLongInterestsBean.Data, BaseViewHolderExt> {
    private Context mContext;
    private boolean isVip;

    public JiuLongInterestsListAdapter(Context context, ArrayList<JiuLongInterestsBean.Data> data) {
        super(R.layout.jiu_long_interests_list_item, data);
        this.mContext = context;
    }

    public void setVip(boolean isVip) {
        this.isVip = isVip;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, JiuLongInterestsBean.Data item) {
        LinearLayout ly_call_phone = helper.getView(R.id.ly_call_phone);
        ly_call_phone.setSelected(isVip);
        ly_call_phone.setEnabled(isVip);
        helper.loadImage(R.id.iv_icon, mContext, item.getImgUrl())
                .setText(R.id.tv_name, item.getName())
                .setText(R.id.tv_desc, item.getDescr().replaceAll("。", "。\n"))
                .addOnClickListener(R.id.ly_call_phone);
    }
}
