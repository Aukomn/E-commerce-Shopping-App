package com.yijiago.ecstore.platform.usercenter.adapters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.usercenter.bean.GetMyCustomerBean;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 作者：张海清
 * 我的客户数据adapter
 */
public class CustomerItemAdapter extends BaseQuickAdapter<GetMyCustomerBean.Item, BaseViewHolderExt> {

    public CustomerItemAdapter(@Nullable List<GetMyCustomerBean.Item> data) {
        super(R.layout.fragment_my_customer_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, GetMyCustomerBean.Item item) {
        ImageLoaderUtil.displayCircleImage(helper.getView(R.id.iv_iamge), item.getHeadPicUrl());
        helper.setText(R.id.tv_name, item.getUserName());
        helper.setText(R.id.tv_phone, item.getMemberMobile());
        helper.setText(R.id.tv_time, item.getCreateTime());

    }
}
