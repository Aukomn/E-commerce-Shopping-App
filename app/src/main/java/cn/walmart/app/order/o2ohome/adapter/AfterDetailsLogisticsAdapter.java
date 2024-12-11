package cn.walmart.app.order.o2ohome.adapter;

import android.widget.ImageView;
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
            ImageView view1 = baseViewHolder.getView(R.id.view1);
            ImageView view2 = baseViewHolder.getView(R.id.view2);
            ImageView iv = baseViewHolder.getView(R.id.iv);
            if(itemsDTO.getSelect().equals("1")){
                view1.setBackgroundResource(R.color.color_0787f3);
                view2.setBackgroundResource(R.color.color_0787f3);
                iv.setBackgroundResource(R.drawable.shape_c9cdcf_16);
            }else {
                view1.setBackgroundResource(R.color.color_c9cdcf);
                view2.setBackgroundResource(R.color.color_c9cdcf);
                iv.setBackgroundResource(R.drawable.shape_0787f3_16);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
