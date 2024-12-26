package cn.walmart.app.order.o2ohome.adapter;

import android.content.Intent;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import cn.walmart.app.R;
import cn.walmart.app.base.FindDateStatusUtil;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.PriceUtils;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//售后列表
public class OnLineAfterSalesListorderAdapter extends BaseQuickAdapter<AfterOrderBean.DataDTO, BaseViewHolder> {
    public OnLineAfterSalesListorderAdapter() {
        super(R.layout.item_onlineaftersaleslistorder);
    }

    OnClickItem onClickItem;

    public void setOnClickItem(OnClickItem onClickItem) {
        this.onClickItem = onClickItem;
    }

    //tv_state tv_id
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, AfterOrderBean.DataDTO dataDTO) {
        try {
            Log.v("--->AfterOrderBean", "AfterOrderBean=" + new Gson().toJson(dataDTO));
            TextView tv_applyTime = baseViewHolder.getView(R.id.tv_applyTime);
            ConstraintLayout ctl_address = baseViewHolder.getView(R.id.ctl_address);
            ctl_address.setVisibility(View.GONE);
            TextView tv_store_address = baseViewHolder.getView(R.id.tv_store_address);
            TextView tv_apply = baseViewHolder.getView(R.id.tv_apply);
            TextView tv_money = baseViewHolder.getView(R.id.tv_money);
            TextView tv_state = baseViewHolder.getView(R.id.tv_state);
            TextView tv_number = baseViewHolder.getView(R.id.tv_number);
            ConstraintLayout ctl_apply = baseViewHolder.getView(R.id.ctl_apply);
            TextView tv_pick_time = baseViewHolder.getView(R.id.tv_pick_time);
            TextView tv_hintTime=baseViewHolder.getView(R.id.tv_hintTime);
            TextView tv_hint = baseViewHolder.getView(R.id.tv_hint);
            tv_hintTime.setVisibility(View.GONE);
            tv_hintTime.setText(dataDTO.getReturnStatusNote());
            String result = "0";
            for (int index = 0; index < dataDTO.getReturnProduct().size(); index++) {
                result = BigDecimalUtils.add1(result, dataDTO.getReturnProduct().get(index).getReturnProductItemNum() + "").setScale(0, RoundingMode.DOWN).toString();
            }
            tv_number.setText("共" + result + "件");
            if (dataDTO.getType() == 3 && !TextUtils.isEmpty(dataDTO.getArriveStoreStartTime()) && dataDTO.getGoodsReturnType().equals("1")) {
                tv_pick_time.setVisibility(View.VISIBLE);
                tv_hint.setVisibility(View.VISIBLE);
                tv_pick_time.setText(dataDTO.getArriveStoreStartTime() + "-" + dataDTO.getArriveStoreEndTime().split(" ")[1]);
            } else {
                tv_pick_time.setVisibility(View.GONE);
                tv_hint.setVisibility(View.GONE);
            }
            TextView tv_goods_name = baseViewHolder.getView(R.id.tv_goods_name);

            RecyclerView pic_ry = baseViewHolder.getView(R.id.pic_ry);
            double getFreight=0;
            double getActualReturnPackagingFee=0;
            if(!TextUtils.isEmpty(dataDTO.getFreight())){
                getFreight=Double.parseDouble(dataDTO.getFreight());
            }
            if(!TextUtils.isEmpty(dataDTO.getActualReturnPackagingFee())){
                getActualReturnPackagingFee=Double.parseDouble(dataDTO.getActualReturnPackagingFee());
            }
            double pricess=dataDTO.getApplyUnionReturnAmount()+getFreight+getActualReturnPackagingFee;
            tv_money.setText("" + PriceUtils.formatPrice(pricess));

                if (!dataDTO.getReturnProduct().isEmpty() && dataDTO.getReturnProduct().size() > 0) {
                pic_ry.setLayoutManager(new LinearLayoutManager(baseViewHolder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
                StoreAfterListSonAdapter storeAfterListSonAdapter = new StoreAfterListSonAdapter();
                pic_ry.setAdapter(storeAfterListSonAdapter);
                storeAfterListSonAdapter.setNewData(dataDTO.getReturnProduct());
                pic_ry.setVisibility(View.VISIBLE);

                if (dataDTO.getReturnProduct().size() > 1) {
                    tv_goods_name.setVisibility(View.GONE);
                } else {
                    tv_goods_name.setVisibility(View.VISIBLE);
                    tv_goods_name.setText(dataDTO.getReturnProduct().get(0).getProductCname());
                }
                storeAfterListSonAdapter.setOnItemClickListener(new OnItemClickListener() {
                    @Override
                    public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                        onClickItem.onClick(baseViewHolder.getLayoutPosition(), i);
                    }
                });
            } else {
                pic_ry.setVisibility(View.GONE);
            }
            if (!TextUtils.isEmpty(dataDTO.getApplyTime())) {
                tv_applyTime.setText("申请时间：" + dataDTO.getApplyTime());
                tv_applyTime.setVisibility(View.VISIBLE);
            } else {
                tv_applyTime.setVisibility(View.INVISIBLE);
            }
            if (!TextUtils.isEmpty(dataDTO.getTypeStr())) {
                TextView tv_type = baseViewHolder.getView(R.id.tv_type);
                tv_type.setText(dataDTO.getTypeStr());
            }
            if (!TextUtils.isEmpty(dataDTO.getReturnStatusStr())) {
                tv_state.setText(dataDTO.getReturnStatusStr());
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (dataDTO.getReturnStatusStr().equals("未成功取货")) {
                        tv_state.setTextColor(baseViewHolder.itemView.getContext().getColor(R.color.color_ed220b));
                    } else if (dataDTO.getReturnStatusStr().equals("未通过审核")) {
                        tv_state.setTextColor(baseViewHolder.itemView.getContext().getColor(R.color.color_ed220b));
                    } else {
                        tv_state.setTextColor(baseViewHolder.itemView.getContext().getColor(R.color.color_111314));
                    }
                }
            }
            if (dataDTO.getReturnStatus() == 4000) {
                Log.d("==状态==",dataDTO.getReturnStatus()+"=111=");

                tv_apply.setText("取消申请");
                if (dataDTO.getReturnReason().equals("1009")) {
                    tv_apply.setText("缺货");
                }
                if (dataDTO.getReturnReason().equals("3009")) {
                    tv_apply.setText("拒收");
                }
                if(dataDTO.getType()!=1&& !dataDTO.getReturnReason().equals("3009")){
                    Log.d("==状态==",dataDTO.getReturnStatus()+"=222=");
                    if(!TextUtils.isEmpty(dataDTO.getIsCancel())&&dataDTO.getIsCancel().equals("1")){
                        tv_apply.setVisibility(View.GONE);
                        ctl_apply.setVisibility(View.GONE);
                    }else {
                        Log.d("==状态==",dataDTO.getReturnStatus()+"=222=");

                        tv_apply.setVisibility(View.VISIBLE);
                        ctl_apply.setVisibility(View.VISIBLE);
                    }
                }else {
                    Log.d("==状态==",dataDTO.getReturnStatus()+"=222=");

                    ctl_apply.setVisibility(View.GONE);
                }
            } else if (dataDTO.getReturnStatus() == 4010) {
                tv_apply.setVisibility(View.GONE);
                ctl_apply.setVisibility(View.GONE);
            } else if (dataDTO.getReturnStatus() == 4020) {
                tv_apply.setText(R.string.immediate_order);
                tv_apply.setVisibility(View.VISIBLE);
                ctl_apply.setVisibility(View.VISIBLE);
                tv_pick_time.setVisibility(View.GONE);
                tv_hint.setVisibility(View.GONE);

            } else if (dataDTO.getReturnStatus() == 4030) {
                tv_apply.setVisibility(View.GONE);

                if (dataDTO.getType() == 3 && dataDTO.getGoodsReturnType().equals("1") && !TextUtils.isEmpty(dataDTO.getArriveStoreStartTime())) {
                    tv_hint.setVisibility(View.VISIBLE);
                    tv_pick_time.setVisibility(View.VISIBLE);

                    LocalDate localDate=LocalDate.now();
                    LocalDate  tomorrow=  localDate.plusDays(1);

//                    Log.v("====--->", "=" + dataDTO.getArriveStoreStartTime() + "===" + dataDTO.getArriveStoreEndTime());
                    String startime=dataDTO.getArriveStoreStartTime().split(" ")[1];
                    String endtime=dataDTO.getArriveStoreEndTime().split(" ")[1];
                    String startimeD=startime.split(":")[0]+":"+startime.split(":")[1];
                    String endtimeD=endtime.split(":")[0]+":"+endtime.split(":")[1];

                    if(localDate.toString().equals(dataDTO.getArriveStoreStartTime().split(" ")[0])){
//                        Log.v("====--->", "=111=" + dataDTO.getArriveStoreStartTime().split(" ")[0]+ "===" + localDate.toString());
                        tv_pick_time.setText("今天"+startimeD+"-"+endtimeD+" 上门取件");
                    }else if(tomorrow.toString().equals(dataDTO.getArriveStoreStartTime().split(" ")[0])){
//                        Log.v("====--->", "=222=" + tomorrow+ "===" + dataDTO.getArriveStoreStartTime().split(" ")[0]);
                        tv_pick_time.setText("明天"+startimeD+"-"+endtimeD+" 上门取件");
                    }else {
                        tv_pick_time.setText(dataDTO.getArriveStoreStartTime().split(" ")[0]+" "+startimeD+"-"+endtimeD+"\n上门取件");
                    }

                    ctl_address.setVisibility(View.GONE);
                    ctl_apply.setVisibility(View.GONE);
                    tv_store_address.setText(dataDTO.getAddress());
                    tv_apply.setText(R.string.immediate_order);
                    if (TextUtils.isEmpty(dataDTO.getAddress())) {
                        Intent intent = new Intent("storeaddress");
                        intent.putExtra("storeaddress", dataDTO.getStoreId() + "");
                        intent.putExtra("position", baseViewHolder.getLayoutPosition());
                        baseViewHolder.itemView.getContext().sendBroadcast(intent);
                    }

                }else if(dataDTO.getType() == 3 && dataDTO.getGoodsReturnType().equals("0")){
//                    Log.d("===")
                    tv_pick_time.setText(dataDTO.getReturnStatusNote());
                    tv_store_address.setText(dataDTO.getAddress());
                    tv_pick_time.setVisibility(View.VISIBLE);
                    ctl_address.setVisibility(View.VISIBLE);
                    if (TextUtils.isEmpty(dataDTO.getAddress())) {
                        Intent intent = new Intent("storeaddress");
                        intent.putExtra("storeaddress", dataDTO.getStoreId() + "");
                        intent.putExtra("position", baseViewHolder.getLayoutPosition());
                        baseViewHolder.itemView.getContext().sendBroadcast(intent);
                    }

                }else {
                    tv_hint.setVisibility(View.GONE);
                    tv_hintTime.setVisibility(View.VISIBLE);
                    tv_pick_time.setVisibility(View.GONE);
                    tv_hintTime.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            onClickItem.onclickTimeSelecle(baseViewHolder.getLayoutPosition());

                        }
                    });

                }
            } else if (dataDTO.getReturnStatus() == 4041) {
                tv_apply.setText(R.string.immediate_order);
                tv_apply.setVisibility(View.VISIBLE);
                ctl_apply.setVisibility(View.VISIBLE);
            } else if(dataDTO.getReturnStatus() == 4099){
                tv_pick_time.setVisibility(View.GONE);
                ctl_address.setVisibility(View.GONE);
                tv_hint.setVisibility(View.GONE);
            }if (dataDTO.getReturnStatus() == 9000) {
                tv_apply.setText(R.string.immediate_order);
                tv_apply.setVisibility(View.VISIBLE);
                ctl_apply.setVisibility(View.VISIBLE);
            }
//            else {
//                tv_apply.setVisibility(View.GONE);
//                ctl_apply.setVisibility(View.GONE);
//            }
//            baseViewHolder.addOnClickListener(R.id.tv_apply);
            baseViewHolder.addOnClickListener(R.id.pic_ly);
            baseViewHolder.addOnClickListener(R.id.tv_apply);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //门店信息

    public interface OnClickItem {
        void onClick(int fatpostion, int sonpositon);
        void onclickTimeSelecle(int postion );
    }
}
