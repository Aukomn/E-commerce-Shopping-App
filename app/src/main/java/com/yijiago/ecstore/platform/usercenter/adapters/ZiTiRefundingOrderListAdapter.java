package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListBean;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListClassification;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

/**
 * 创建时间：2022/3/128
 * 作者：lichao
 * 多核销订单(售后中)adapter
 */
public class ZiTiRefundingOrderListAdapter extends BaseQuickAdapter<ZiTiOrderListClassification, BaseViewHolderExt> {

    private Context context;

    public ZiTiRefundingOrderListAdapter(Context context, @Nullable List<ZiTiOrderListClassification> data) {
        super(R.layout.fragment_user_center_ziti_order_list, data);
        this.context = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ZiTiOrderListClassification item) {
        Log.v("dasdasss", "item==" + item);
        //helper.setText(R.id.tv_time, "核销时间：" + item.getCreateTime());
        RelativeLayout rl_open = helper.getView(R.id.rl_open);
        rl_open.setVisibility(View.GONE);

        RecyclerView rv_can_ziti_list = helper.getView(R.id.rv_can_ziti_list);
        ZiTiNewOrderGoodAdapter canZiTiOrderGoodAdapter = new ZiTiNewOrderGoodAdapter(context, R.layout.fragment_user_center_ziti_good_item, null);
        rv_can_ziti_list.setAdapter(canZiTiOrderGoodAdapter);

        List<ZiTiOrderListBean.Data> allZiTiData = item.getAllZiTiData();

        for (ZiTiOrderListBean.Data canZiTi : allZiTiData) {
            canZiTi.setAfterSaleNum(canZiTi.getCanVerifyNum() - canZiTi.getRefundingNum());
        }

        canZiTiOrderGoodAdapter.setNewData(allZiTiData);

    }

}



