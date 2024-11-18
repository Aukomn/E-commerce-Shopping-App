package com.yijiago.ecstore.platform.goods.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.ServiceBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

public class ServiceAdapter extends BaseQuickAdapter<ServiceBean, BaseViewHolderExt> {
    public ServiceAdapter(@Nullable List<ServiceBean> data) {
        super(R.layout.platform_goods_detail_service_delivery_promise_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ServiceBean item) {
        helper.loadImage(R.id.iv_promise_logo, helper.itemView.getContext(), item.url)
                .setText(R.id.tv_promise_desc, item.title);
    }
}