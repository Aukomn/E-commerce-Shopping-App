package cn.walmart.app.order.o2ohome.adapter;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.PriceUtils;

public class ChooseAfterSalesAdapter extends BaseQuickAdapter<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO, BaseViewHolder> {
    public ChooseAfterSalesAdapter() {
        super(R.layout.item_chooseaftersales);
    }
   public Choosepercent choosepercent;

    public void setChoosepercent(Choosepercent choosepercent) {
        this.choosepercent = choosepercent;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO itemsDTO) {
                          try {
                              TextView tv_amount= baseViewHolder.getView(R.id.tv_amount);
                              View view= baseViewHolder.getView(R.id.view);
                              if(getData().size()==baseViewHolder.getLayoutPosition()){
                                  view.setVisibility(View.INVISIBLE);
                              }else {
                                  view.setVisibility(View.VISIBLE);
                              }
                              ImageView iv_food= baseViewHolder.getView(R.id.iv_food);
                              RecyclerView recyclerview= baseViewHolder.getView(R.id.recyclerview);
                              Glide.with(mContext).load(itemsDTO.productPicPath).apply(GlideUtils.circleCrop(8)).into(iv_food);
                              TextView tv_food_introduce= baseViewHolder.getView(R.id.tv_food_introduce);
                              tv_food_introduce.setText(itemsDTO.productCname);
                              TextView  tv_money= baseViewHolder.getView(R.id.tv_money);
                              TextView  tv_price= baseViewHolder.getView(R.id.tv_price);
                              MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO supportedReturnTypesDTO=  itemsDTO.getSupportedReturnTypes().get(0);
                              tv_price.setText(supportedReturnTypesDTO.getOnePrice());
                              TextView  tv_number= baseViewHolder.getView(R.id.tv_number);
                              TextView  tv_hint= baseViewHolder.getView(R.id.tv_hint);
                              tv_number.setText("x"+itemsDTO.getApplynum());
                              tv_amount.setText(itemsDTO.getTotalAmount());
                              recyclerview.setLayoutManager(new GridLayoutManager(mContext, 4));
                              ChooseAfterSalesSonAdapter chooseAfterSalesSonAdapter=new ChooseAfterSalesSonAdapter();
                              recyclerview.setAdapter(chooseAfterSalesSonAdapter);
                              Log.d("==getProportionlist==","=="+itemsDTO.getProportionlist().toString());
                               if(!itemsDTO.getProportionlist().isEmpty()&&itemsDTO.getProportionlist().size()>0){
                                   chooseAfterSalesSonAdapter.setNewData(itemsDTO.getProportionlist());
                                   recyclerview.setVisibility(View.VISIBLE);
                                   tv_hint.setVisibility(View.VISIBLE);
                                   tv_money.setVisibility(View.VISIBLE);
                                   tv_amount.setVisibility(View.VISIBLE);
                                   chooseAfterSalesSonAdapter.setOnItemClickListener(new OnItemClickListener() {
                                       @Override
                                       public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                           for(int index=0;index<itemsDTO.getProportionlist().size();index++){
                                               itemsDTO.getProportionlist().get(index).setCheck("0");
                                           }
                                           itemsDTO.getProportionlist().get(i).setCheck("1");
                                           itemsDTO.setProportion(itemsDTO.getProportionlist().get(i).getDecimal());
                                           itemsDTO.setTotalAmount(BigDecimalUtils.multiply1(itemsDTO.getProportionlist().get(i).getDecimal(),String.valueOf(Double.parseDouble(supportedReturnTypesDTO.getOnePrice())*Integer.parseInt(itemsDTO.getApplynum()))).toString());
                                           tv_amount.setText(itemsDTO.getTotalAmount());
                                           chooseAfterSalesSonAdapter.notifyDataSetChanged();
                                           choosepercent.selectResult();

                                       }
                                   });
                               }else {
                                   recyclerview.setVisibility(View.GONE);
                                   tv_hint.setVisibility(View.GONE);
                                   tv_money.setVisibility(View.GONE);
                                   tv_amount.setVisibility(View.GONE);
                               }


                          }catch (Exception e)
                          {e.printStackTrace();
            }
    }
    public interface  Choosepercent{
        public void selectResult();
    }
}
