package cn.walmart.app.order.o2ohome.adapter;

import android.text.SpannableString;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.aftersales.bean.OrderdetailreturnBean;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.StringUtil;

public class AfterSaleDetailsAdapter extends BaseQuickAdapter<OrderdetailreturnBean.DataDTO.ReturnProductDTO, BaseViewHolder> {

    public AfterSaleDetailsAdapter() {
        super(R.layout.item_aftersaledetails);
    }
//tv_number
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder,OrderdetailreturnBean.DataDTO.ReturnProductDTO itemsDTO) {
         try {
             ImageView iv_food= baseViewHolder.getView(R.id.iv_food);

             if(itemsDTO.getOrderSource()==19){
                 iv_food.setImageResource(R.mipmap.shengqianka_image);
             }else {
                 Glide.with(mContext).load(itemsDTO.getPicUrl()).apply(GlideUtils.circleCrop(8)).into(iv_food);
             }

             TextView tv_food_introduce= baseViewHolder.getView(R.id.tv_food_introduce);
             tv_food_introduce.setText(itemsDTO.getName());
             TextView tv_price= baseViewHolder.getView(R.id.tv_price);
             SpannableString span3 = StringUtil.changTVsize("" + PriceUtils.formatPrice(itemsDTO.getProductPriceSale()), 0.7f);//包装费不显示负号

             tv_price.setText(span3);
             TextView tv_number= baseViewHolder.getView(R.id.tv_number);
             tv_number.setText("×"+itemsDTO.getNum());
             TextView tv_proportion= baseViewHolder.getView(R.id.tv_proportion);
             Log.d("===退款比列==","=="+itemsDTO.getProductProportion());
             if(TextUtils.isEmpty(itemsDTO.getProductProportion())){
                 tv_proportion.setVisibility(View.INVISIBLE);
             }else {
                 if(BigDecimalUtils.compareBig2(itemsDTO.getProductProportion(),"1")==0){
                     tv_proportion.setVisibility(View.INVISIBLE);
                 }else {

                     tv_proportion.setText("退款比例:"+BigDecimalUtils.multiply1(itemsDTO.getProductProportion(),"100")+"%");
                     tv_proportion.setVisibility(View.VISIBLE);
                 }
             }
         }catch (Exception e){
             e.printStackTrace();
         }
    }
}
