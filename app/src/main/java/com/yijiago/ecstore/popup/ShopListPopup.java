package com.yijiago.ecstore.popup;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.DensityUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.TimerHelper;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class ShopListPopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView recyclerView;
    private View bg_view;
    private List<ShopBean> shopList = new ArrayList<>();
    ///回调
    public CallBack mCallBack;

    //选中的店铺
    private int checkItemNum;

    public ShopListPopup(Context context, BaseFragment mFragment,  List<ShopBean> shopList,int checkItemNum) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.shopList = shopList;
        this.checkItemNum = checkItemNum;
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);
        checkStoreTime(shopList);
    }

    public void checkStoreTime(List<ShopBean> itemList) {
        ArrayList<String> storeList = new ArrayList<>();
        for (ShopBean obj : itemList) {
            storeList.add(String.valueOf(obj.getStoreId()));
        }
        Map<String, Object> options = new HashMap<>();
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService()
                .checkStoreTime(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<ShopStateBean> shopsIsOpen = result;
                    for(ShopBean shopBean : itemList){
                        for(ShopStateBean shopState : shopsIsOpen){
                            if(shopBean.getStoreId() == shopState.getStoreId()){
                                shopBean.setIsOpe(shopState.getStoreState());
                            }
                        }
                    }
                    initViews();

                }, throwable -> {
                    mFragment.hideLoading();
                    //兼容一下，查询报错的情况
                    for (int i = 0; i < itemList.size(); i++) {
                        itemList.get(i).setIsOpe(true);
                    }
                    initViews();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.phone_recy);
        bg_view = findViewById(R.id.bg_view);
        ShopItemAdapter adapter = new ShopItemAdapter(shopList);
        ViewGroup.LayoutParams lp = recyclerView.getLayoutParams();
        if (shopList.size() > 5) {
            lp.height = DensityUtil.dip2px(mContext,97 * 5 + 12);
        } else {
            lp.height = DensityUtil.dip2px(mContext,97 * shopList.size() + 12);
        }
        recyclerView.setLayoutParams(lp);
        recyclerView.setAdapter(adapter);

        bg_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                checkItemNum = i;
                ShopBean shopInfo = shopList.get(i);
                mCallBack.callBack(shopInfo);
                dismiss();
                if(adapter != null){
                    adapter.notifyDataSetChanged();
                }
            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_shop_list);
    }


    class ShopItemAdapter extends BaseQuickAdapter<ShopBean, BaseViewHolderExt> {
        public ShopItemAdapter(@Nullable List<ShopBean> data) {
            super(R.layout.popup_shop_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ShopBean item) {
            RelativeLayout rl_item = helper.getView(R.id.rl_item);
            if(checkItemNum == helper.getAdapterPosition()){
                //helper.setVisible(R.id.iv_shop_check,true);
                rl_item.setBackgroundResource(R.drawable.bg_ff4050_group_white_bg_12);
            }else {
                //helper.setVisible(R.id.iv_shop_check,false);
                rl_item.setBackgroundResource(R.drawable.bg_ffffff_r12);
            }
            ImageView iv_shop_icon = helper.getView(R.id.iv_shop_icon);
            helper.loadImage(R.id.iv_shop_icon, getContext(),item.getLogo());
            TextView tv_business_state = helper.getView(R.id.tv_business_state);
            if(item.getIsOpen()){
                //iv_shop_icon.setAlpha(1f);
                //helper.setGone(R.id.tv_failure_state, false);
                helper.setText(R.id.tv_business_state, "营业中");
                tv_business_state.setBackgroundResource(R.drawable.bg_ff2942_r4);
                tv_business_state.setVisibility(View.VISIBLE);
                helper.setGone(R.id.accept_reservation, false);

                List<BusinessTime> effectiveTime = item.getEffectiveTime();
                //是否支持预定
                boolean isAcceptReservation = item.getBusinessState() == 1;
                long nowTime = item.getNowTime();
                boolean isBusinessHours = false;
                String beginTimeStr = "";
                if (effectiveTime != null && !effectiveTime.isEmpty()) {
                    for (BusinessTime businessTime : effectiveTime) {
                        String beginTime = businessTime.getBeginTime();
                        //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                        String endTime = businessTime.getEndTime();
                        String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                        String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                        String endHour = endTime.substring(0, endTime.indexOf(":"));
                        String endMin = endTime.substring(endTime.indexOf(":") + 1, endTime.indexOf(":", endTime.indexOf(":") + 1));
                        isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime, Integer.parseInt(beginHour)
                                , Integer.parseInt(beginMin), Integer.parseInt(endHour), Integer.parseInt(endMin));
                        if (isBusinessHours) {
                            break;
                        }
                    }
                    if (!isBusinessHours) {
                        boolean isBeforeBusinessHours = false;
                        for (BusinessTime businessTime : effectiveTime) {
                            String beginTime = businessTime.getBeginTime();
                            String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                            String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                            isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime, Integer.parseInt(beginHour)
                                    , Integer.parseInt(beginMin));
                            if (isBeforeBusinessHours) {
                                beginTimeStr = beginTime.substring(0, beginTime.lastIndexOf(":"));
                                break;
                            }
                        }
                        //说明今天的时间段，都不在当前时间后面，那只有等明天了
                        if (!isBeforeBusinessHours) {
                            String beginTime = effectiveTime.get(0).getBeginTime();
                            beginTimeStr = "明天" + beginTime.substring(0, beginTime.lastIndexOf(":"));
                        }
                    }
                    if (isBusinessHours) {
                    } else {
                        if(isAcceptReservation){
                            tv_business_state.setVisibility(View.GONE);
                            helper.setVisible(R.id.accept_reservation, true);
                            helper.setText(R.id.tv_right, beginTimeStr + "开始配送");
                        }
                    }
                }

            }else {
                //iv_shop_icon.setAlpha(0.5f);
                //helper.setGone(R.id.tv_failure_state, true);
                tv_business_state.setBackgroundResource(R.drawable.bg_66222222_r4);
                helper.setText(R.id.tv_business_state, "休息中");
            }
            helper.setText(R.id.shop_name,item.getMerchantShopName())
                    .setGone(R.id.tv_shop_type,item.getStoreNewType() == 1)
                    .setText(R.id.tv_distance,"距离 "+item.getAwayFrom())
                    .setText(R.id.tv_month_sales,"月售 "+(/*item.getMonthSalesOrderNum() < 100 ? "小于100" : */item.getMonthSalesOrderNum()));
            List<BusinessTime> businessTime = item.getEffectiveTime();
            if(businessTime != null && !businessTime.isEmpty()){
                StringBuilder businessHours = new StringBuilder();
                for (int i=0;i<businessTime.size();i++){
                    BusinessTime time = businessTime.get(i);
                    String beginTime = time.getBeginTime();
                    String endTime = time.getEndTime();
                    businessHours.append("营业时间 "+beginTime.substring(0,beginTime.lastIndexOf(":"))+"-"+endTime.substring(0,endTime.lastIndexOf(":")));
                    if(i != businessTime.size() - 1){
                        businessHours.append("\n");
                    }
                }
                helper.setText(R.id.tv_business_time,businessHours);
            }
        }
    }

    public interface CallBack{
        void callBack(ShopBean shopInfo);
    }
}
