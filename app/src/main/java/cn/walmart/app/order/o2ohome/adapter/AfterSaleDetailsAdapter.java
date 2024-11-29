package cn.walmart.app.order.o2ohome.adapter;

import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.utils.GlideUtils;

public class AfterSaleDetailsAdapter extends BaseQuickAdapter<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO, BaseViewHolder> {

    public AfterSaleDetailsAdapter() {
        super(R.layout.item_aftersaledetails);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO itemsDTO) {
         try {
             ImageView iv_food= baseViewHolder.getView(R.id.iv_food);
             Glide.with(mContext).load(itemsDTO.productPicPath).apply(GlideUtils.circleCrop(8)).into(iv_food);
             TextView tv_food_introduce= baseViewHolder.getView(R.id.tv_food_introduce);
             tv_food_introduce.setText(itemsDTO.productCname);
         }catch (Exception e){
             e.printStackTrace();
         }
    }
}
