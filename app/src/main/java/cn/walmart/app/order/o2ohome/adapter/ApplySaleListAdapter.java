package cn.walmart.app.order.o2ohome.adapter;

import android.text.SpannableString;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.math.RoundingMode;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.StringUtil;

public class ApplySaleListAdapter extends BaseQuickAdapter<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO, BaseViewHolder> {
    public ApplySaleListAdapter() {
        super(R.layout.item_applysalelists);
    }
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO itemsDTO) {
              try {
                  TextView tv_apply_num= baseViewHolder.getView(R.id.tv_apply_num);
                  TextView tv_applyreturnamount= baseViewHolder.getView(R.id.tv_applyreturnamount);
                  ImageView iv_check= baseViewHolder.getView(R.id.iv_check);
                 ImageView iv_food= baseViewHolder.getView(R.id.iv_food);
                 TextView tv_food_introduce= baseViewHolder.getView(R.id.tv_food_introduce);
                  TextView tv_price= baseViewHolder.getView(R.id.tv_price);
                  TextView tv_number= baseViewHolder.getView(R.id.tv_number);
                  ImageView iv_reduce=baseViewHolder.getView(R.id.iv_reduce);
                  ImageView iv_add=baseViewHolder.getView(R.id.iv_add);


                  Glide.with(mContext).load(itemsDTO.productPicPath)
                          .placeholder(R.drawable.image_product_placeholder).error(R.drawable.image_product_placeholder)
                          .apply(GlideUtils.circleCrop(8)).into(iv_food);
                  tv_food_introduce.setText(itemsDTO.productCname);
                  MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO supportedReturnTypesDTO=  itemsDTO.getSupportedReturnTypes().get(0);
                  SpannableString span7 = StringUtil.changTVsize("￥" + itemsDTO.getProductPriceSale(), 0.73f);

                  tv_price.setText(span7);
                  if(Double.parseDouble(itemsDTO.getApplynum())<Double.parseDouble(supportedReturnTypesDTO.getAvailableReturnProductItemNum())){
                      iv_add.setImageResource(R.mipmap.appl_yicon_add);
                      if(Double.parseDouble(itemsDTO.getApplynum())>1){
                          iv_reduce.setImageResource(R.drawable.icon_sub);
                      }else {
                          iv_reduce.setImageResource(R.mipmap.jianjian_shop_icons);
                      }
                  }if(Double.parseDouble(itemsDTO.getApplynum())==Double.parseDouble(supportedReturnTypesDTO.getAvailableReturnProductItemNum())){
                      iv_add.setImageResource(R.mipmap.jiajia_iconss);
                      if(Double.parseDouble(itemsDTO.getApplynum())>1){
                          iv_reduce.setImageResource(R.drawable.icon_sub);
                      }else {
                          iv_reduce.setImageResource(R.mipmap.jianjian_shop_icons);
                      }
                  }

                   if(BigDecimalUtils.compareBig1(supportedReturnTypesDTO.getReturnedReturnProductItemNum(),"0")){
                       tv_applyreturnamount.setText("已售后"+new BigDecimal(supportedReturnTypesDTO.getReturnedReturnProductItemNum()).setScale( 0, RoundingMode.DOWN).toString()+"件");
                       tv_applyreturnamount.setVisibility(View.VISIBLE);
                   }else {
                       tv_applyreturnamount.setVisibility(View.GONE);
                   }
                  tv_number.setText("×"+new BigDecimal(supportedReturnTypesDTO.getAvailableReturnProductItemNum()).setScale( 0, RoundingMode.DOWN).toString());
                  tv_apply_num.setText(itemsDTO.getApplynum());
                  if(itemsDTO.checked!=null&&itemsDTO.getChecked().equals("1")){
                      iv_check.setBackgroundResource(R.mipmap.icon_check);
                  }else {
                      iv_check.setBackgroundResource(R.mipmap.icon_uncheck);
                  }
                  baseViewHolder.addOnClickListener(R.id.iv_check);
                  baseViewHolder.addOnClickListener(R.id.iv_reduce);
                  baseViewHolder.addOnClickListener(R.id.iv_add);

              }catch (Exception e){
                  e.printStackTrace();
              }
    }
}
