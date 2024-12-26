package cn.walmart.app.order.o2ohome.adapter;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.widget.RatioImageView;

public class ApplySaleListFinshAdapter extends BaseQuickAdapter<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO, BaseViewHolder> {
    public ApplySaleListFinshAdapter() {
        super(R.layout.item_applysalelistfinsh);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO itemsDTO) {
          try {
              RatioImageView iv_food= baseViewHolder.getView(R.id.iv_food);
              Glide.with(mContext).load(itemsDTO.productPicPath).apply(GlideUtils.circleCrop(8)).into(iv_food);
              TextView tv_food_introduce= baseViewHolder.getView(R.id.tv_food_introduce);
              tv_food_introduce.setText(itemsDTO.productCname);
              TextView tv_price= baseViewHolder.getView(R.id.tv_price);
              TextView tv_sale_all= baseViewHolder.getView(R.id.tv_sale_all);
              TextView tv_number= baseViewHolder.getView(R.id.tv_number);
              tv_price.setText(itemsDTO.getProductPriceSale());
              Log.v("--->SaleListFinsh","SaleListFinsh="+new Gson().toJson(itemsDTO));
              if(itemsDTO.getSupportedReturnTypes().isEmpty()){
                  tv_sale_all.setVisibility(View.VISIBLE);
                  tv_number.setText("×"+new BigDecimal(itemsDTO.getProductItemNum()).setScale( 0, RoundingMode.DOWN).toString());
              }else {
                  for(int index=0;index<itemsDTO.getSupportedReturnTypes().size();index++){
                      if(itemsDTO.getSupportedReturnTypes().get(index).getType().equals("2")){
                          if(itemsDTO.getSupportedReturnTypes().get(index).getAvailableReturnProductItemNum().equals("0")){
                              tv_sale_all.setVisibility(View.VISIBLE);
                          }else {
                              tv_sale_all.setVisibility(View.GONE);
                          }
                          tv_number.setText("×"+new BigDecimal(itemsDTO.getSupportedReturnTypes().get(index).getReturnedReturnProductItemNum()).setScale( 0, RoundingMode.DOWN).toString());
                      }

                  }
              }

          }catch (Exception e){
              e.printStackTrace();
          }
    }
}
