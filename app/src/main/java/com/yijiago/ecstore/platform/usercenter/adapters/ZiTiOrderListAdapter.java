package com.yijiago.ecstore.platform.usercenter.adapters;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.order.myorder.bean.NewVerIficationBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.SoVerificationCodeBean;
import com.yijiago.ecstore.order.myorder.bean.VerificationRecordOrderBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListBean;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListClassification;
import com.yijiago.ecstore.platform.usercenter.fragment.ZiTiOrderDetailFragment;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

/**
 * 创建时间：2022/3/128
 * 作者：lichao
 * 多核销订单adapter
 */
public class ZiTiOrderListAdapter extends BaseQuickAdapter<ZiTiOrderListClassification, BaseViewHolderExt> {

    private Context context;
    private BaseFragment fragment;

    public ZiTiOrderListAdapter(BaseFragment fragment,Context context, @Nullable List<ZiTiOrderListClassification> data) {
        super(R.layout.fragment_user_center_ziti_order_list, data);
        this.context = context;
        this.fragment = fragment;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ZiTiOrderListClassification item) {
        Log.v("dasdasss", "item==" + item);
        //helper.setText(R.id.tv_time, "核销时间：" + item.getCreateTime());
        ImageView ivSelect = helper.getView(R.id.iv_select);
        ivSelectItemSelect(ivSelect,item.getChecked());
        ImageView iv_open = helper.getView(R.id.iv_open);
        TextView tv_open = helper.getView(R.id.tv_open);
        RelativeLayout rl_open = helper.getView(R.id.rl_open);
        LinearLayout ll_open = helper.getView(R.id.ll_open);
        ImageView iv_to_one_order = helper.getView(R.id.iv_to_one_order);
        TextView tv_ziti_time = helper.getView(R.id.tv_ziti_time);
        TextView tv_order_num = helper.getView(R.id.tv_order_num);

        RecyclerView rv_can_ziti_list = helper.getView(R.id.rv_can_ziti_list);
        RecyclerView rv_already_ziti_list = helper.getView(R.id.rv_already_ziti_list);
        ZiTiNewOrderGoodAdapter canZiTiOrderGoodAdapter = new ZiTiNewOrderGoodAdapter(context, R.layout.fragment_user_center_ziti_good_item, null);
        ZiTiNewOrderGoodAdapter alreadyZiTiOrderGoodAdapter = new ZiTiNewOrderGoodAdapter(context, R.layout.fragment_user_center_ziti_good_item, null);
        rv_can_ziti_list.setAdapter(canZiTiOrderGoodAdapter);
        rv_already_ziti_list.setAdapter(alreadyZiTiOrderGoodAdapter);

        List<ZiTiOrderListBean.Data> allZiTiData = item.getAllZiTiData();
        List<ZiTiOrderListBean.Data> canZiTiData = new ArrayList<>();
        List<ZiTiOrderListBean.Data> alreadyZiTiData = new ArrayList<>();
        boolean allVerifiedNum = false;
        for (ZiTiOrderListBean.Data data : allZiTiData) {
            if (data.getCanVerifyNum() > 0) {
                allVerifiedNum = true;
                canZiTiData.add(data);
            } else {
                alreadyZiTiData.add(data);
            }
        }

        //核销完的时候，刷新界面。如果该笔订单全部核销，则隐藏不显示
        if (allVerifiedNum == false){
            CardView cv_item = helper.getView(R.id.cv_item);
            cv_item.setVisibility(View.GONE);
            ViewGroup.LayoutParams layoutParams = cv_item.getLayoutParams();
            layoutParams.height = 0;
            layoutParams.width = 0;
            cv_item.setLayoutParams(layoutParams);
            return;
        }

        if (!TextUtils.isEmpty(canZiTiData.get(0).getStartDeliverGoodTime()) & !TextUtils.isEmpty(canZiTiData.get(0).getEndDeliverGoodTime())) {
            tv_ziti_time.setText(DateUtil.formatTime(canZiTiData.get(0).getStartDeliverGoodTime(), "yyyy-MM-dd HH:mm") + " 至 " + DateUtil.formatTime(canZiTiData.get(0).getEndDeliverGoodTime(), "yyyy-MM-dd HH:mm"));
        }else {
            tv_ziti_time.setText("");
        }
        if (!TextUtils.isEmpty(canZiTiData.get(0).getOrderCode())) {
            tv_order_num.setText("订单号： "+canZiTiData.get(0).getOrderCode());
        }else {
            tv_order_num.setText("");
        }

        for (ZiTiOrderListBean.Data canZiTi : canZiTiData) {
            canZiTi.setAfterSaleNum(canZiTi.getCanVerifyNum() - canZiTi.getRefundingNum());
        }

        if(alreadyZiTiData.isEmpty()){
            rl_open.setVisibility(View.GONE);
        }

        Log.v("dasdasss", "==" + canZiTiData.size() + "===" + alreadyZiTiData.size());
        canZiTiOrderGoodAdapter.setNewData(canZiTiData);
        alreadyZiTiOrderGoodAdapter.setNewData(alreadyZiTiData);

        canZiTiOrderGoodAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                ZiTiOrderListBean.Data items = canZiTiOrderGoodAdapter.getData().get(position);
                switch (view.getId()) {
                    case R.id.iv_select:
                        if (items.getChecked()) {
                            ivSelect.setTag(false);
                            ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
                            items.setChecked(false);
                            if(callBack != null){
                                callBack.onCallBack();
                            }
                            //items.setAfterSaleNum(0);
                        } else {
                            items.setChecked(true);
                            //items.setAfterSaleNum(items.getCanVerifyNum());
                            checkAllItemSelect(canZiTiOrderGoodAdapter, ivSelect);
                        }
                        break;
                    case R.id.iv_plus:
                        if (items.getAfterSaleNum() == items.getCanVerifyNum()) {
                            return;
                        }
                        items.setAfterSaleNum(items.getAfterSaleNum() + 1);
                        if (items.getAfterSaleNum() == items.getProductItemNum() - items.getVerifiedNum()) {
                            //items.setChecked(true);
                        }
                        checkAllItemSelect(canZiTiOrderGoodAdapter, ivSelect);
                        break;
                    case R.id.iv_reduce:
                        if (items.getAfterSaleNum() <= 1) {
                            return;
                        }
                        items.setAfterSaleNum(items.getAfterSaleNum() - 1);
                        //items.setChecked(false);
                        checkAllItemSelect(canZiTiOrderGoodAdapter, ivSelect);
                        break;
                }
                canZiTiOrderGoodAdapter.notifyDataSetChanged();
            }
        });

        ivSelect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ((Boolean) v.getTag()) {
                    v.setTag(false);
                    ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
                    changeSelectState(canZiTiOrderGoodAdapter,false);
                } else {
                    v.setTag(true);
                    ivSelect.setImageResource(R.mipmap.icon_ziti_selected);
                    changeSelectState(canZiTiOrderGoodAdapter,true);
                }
                if(callBack != null){
                    callBack.onCallBack();
                }
            }
        });
        ll_open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if("展开".equals(tv_open.getText())){
                    tv_open.setText("收起");
                    ObjectAnimator.ofFloat(iv_open, "rotation", 0f, 180f)
                            .setDuration(400)
                            .start();
                    rv_already_ziti_list.setVisibility(View.VISIBLE);
                }else if("收起".equals(tv_open.getText())){
                    tv_open.setText("展开");
                    ObjectAnimator.ofFloat(iv_open, "rotation", 180f, 0f)
                            .setDuration(400)
                            .start();
                    rv_already_ziti_list.setVisibility(View.GONE);
                }
            }
        });
        iv_to_one_order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fragment.start(ZiTiOrderDetailFragment.getInstance(item.getAllZiTiData().get(0).getOrderCode()));
            }
        });
    }

    private void ivSelectItemSelect(ImageView ivSelect,boolean select) {
        if (select) {
            ivSelect.setTag(true);
            ivSelect.setImageResource(R.mipmap.icon_ziti_selected);
        } else {
            ivSelect.setTag(false);
            ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
        }
    }

    private void checkAllItemSelect(ZiTiNewOrderGoodAdapter canZiTiOrderGoodAdapter, ImageView ivSelect) {
        List<ZiTiOrderListBean.Data> data = canZiTiOrderGoodAdapter.getData();
        boolean select = true;
        for (ZiTiOrderListBean.Data item : data) {
            if (!item.getChecked()) {
                select = false;
            }
        }
        if (select) {
            ivSelect.setTag(true);
            ivSelect.setImageResource(R.mipmap.icon_ziti_selected);
        } else {
            ivSelect.setTag(false);
            ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
        }
        if(callBack != null){
            callBack.onCallBack();
        }
    }

    private void changeSelectState(ZiTiNewOrderGoodAdapter canZiTiOrderGoodAdapter, boolean select) {
        List<ZiTiOrderListBean.Data> data = canZiTiOrderGoodAdapter.getData();
        for (ZiTiOrderListBean.Data items : data) {
            items.setChecked(select);
        }
        canZiTiOrderGoodAdapter.notifyDataSetChanged();
    }

    private CheckedCallBack callBack;

    public void setCheckedCallBack(CheckedCallBack callBack) {
        this.callBack = callBack;
    }

    public interface CheckedCallBack {
        void onCallBack();
    }

}



