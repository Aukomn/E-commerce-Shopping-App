package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.myorder.bean.VerificationRecordOrderBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.platform.usercenter.bean.GetMyCustomerBean;
import com.yijiago.ecstore.platform.usercenter.bean.PrizeListBean;
import com.yijiago.ecstore.popup.PrizesExchangePopup;
import com.yijiago.ecstore.popup.VipInterestsCodePopup;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 作者：张海清
 * 我的客户数据adapter
 */
public class PrizeListAdapter extends BaseQuickAdapter<PrizeListBean.ListObj, BaseViewHolderExt> {
    private Context context;
    private int state;
    OnSuccessListener onSuccessListener;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public PrizeListAdapter(int state,Context context,@Nullable List<PrizeListBean.ListObj> data) {
        super(R.layout.prize_center_list_item, data);
        this.context = context;
        this.state = state;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, PrizeListBean.ListObj item) {
        helper.setText(R.id.tv_activity_name, item.getActivityName());
        RecyclerView recyclerView = helper.getView(R.id.rv_container);
        PrizeListItemAdapter prizeListItemAdapter = new PrizeListItemAdapter(state,context, null);
        prizeListItemAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                switch (view.getId()) {
                    case R.id.tv_exchange:
                        PrizeListBean.PrizeCenterDetailVOS prizeCenterDetailVOS = prizeListItemAdapter.getData().get(i);
                        long awardsRefId = prizeCenterDetailVOS.getAwardsRefId();
                        int id = prizeCenterDetailVOS.getId();
                        int themeType = prizeCenterDetailVOS.getThemeType();
                        onSuccessListener.onSuccess(awardsRefId, id, themeType);
                        break;
                }
            }
        });
        recyclerView.setAdapter(prizeListItemAdapter);
        prizeListItemAdapter.setNewData(item.getPrizeCenterDetailVOS());
    }

    class PrizeListItemAdapter extends BaseQuickAdapter<PrizeListBean.PrizeCenterDetailVOS, BaseViewHolderExt> {
        private int round;
        private int state;
        public PrizeListItemAdapter(int state,Context context, List<PrizeListBean.PrizeCenterDetailVOS> data) {
            super(R.layout.prize_center_list_item_item, data);
            round = DisplayUtil.dip2px(context, 5);
            this.state = state;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PrizeListBean.PrizeCenterDetailVOS item) {
            RelativeLayout rl_item = helper.getView(R.id.rl_item);
            helper.setText(R.id.tv_name, item.getAwardsRefName())
                    .setText(R.id.tv_time, item.getEffStartTime()+"-"+item.getEffEndTime())
                    .setText(R.id.tv_address, item.getExchangeAddress());

            //图片设置圆角
            ImageLoaderUtil.displayPartialRoundImage(helper.getView(R.id.iv_icon), item.getAwardsRefPicUrl(), new ImageLoaderUtil.PartialRound(round, round, round, round));
            Log.v("dsaaaaa","22state=="+state);
            if(state == 0){
                helper.setText(R.id.tv_exchange, "兑换")
                        .setTextColor(R.id.tv_exchange,Color.parseColor("#ffffff"))
                        .setEnabled(R.id.tv_exchange,true)
                        .setBackgroundRes(R.id.tv_exchange, R.drawable.bg_ff4050_r20);
                rl_item.setAlpha(1f);
            } else if(state == 1){
                helper.setText(R.id.tv_exchange, "已兑换")
                        .setTextColor(R.id.tv_exchange,Color.parseColor("#66222222"))
                        .setEnabled(R.id.tv_exchange,false)
                        .setBackgroundRes(R.id.tv_exchange, R.drawable.bg_f3f0f3_r20);
                rl_item.setAlpha(1f);
            } else if(state == 3){
                helper.setText(R.id.tv_exchange, "已过期")
                        .setTextColor(R.id.tv_exchange,Color.parseColor("#66222222"))
                        .setEnabled(R.id.tv_exchange,false)
                        .setBackgroundRes(R.id.tv_exchange, R.drawable.bg_f3f0f3_r20);
                rl_item.setAlpha(0.5f);
            }

            helper.addOnClickListener(R.id.tv_exchange);

        }

    }

    public interface OnSuccessListener {
        void onSuccess(long awardsRefId, int id, int themeType);
    }
}
