package cn.walmart.app.order.o2ohome.adapter;

import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.order.aftersales.bean.OrderlogisticsBean;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;

public class AfterDetailsLogisticsAdapter extends BaseQuickAdapter<OrderlogisticsBean.DataDTO.DetailVOListDTO, BaseViewHolder> {

    public AfterDetailsLogisticsAdapter() {
        super(R.layout.item_afterdetailslogistics);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, OrderlogisticsBean.DataDTO.DetailVOListDTO itemsDTO) {
        try {
            TextView tv_remark = baseViewHolder.getView(R.id.tv_remark);
            TextView tv_logisticsTime = baseViewHolder.getView(R.id.tv_logisticsTime);
            tv_remark.setText(itemsDTO.getRemark());
            tv_logisticsTime.setText(itemsDTO.getLogisticsTime());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
