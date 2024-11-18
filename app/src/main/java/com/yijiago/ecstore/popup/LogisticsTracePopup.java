package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.aftersales.bean.LogisticsInfoBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 物流轨迹信息(订单列表)
 */
public class LogisticsTracePopup extends BasePopupWindow {

    TextView mExpressCompanyTV;

    TextView mExpressNoTV;

    ImageView iv_goods;

    RecyclerView mLogisticsStateRV;

    LogisticsStateAdapter mLogisticsStateAdapter;

    BaseFragment mFragment;

    Context mContext;

    List<String> packageCodeList;
    String orderCode;
    TextView tv_consignee_information;
    String consigneeInformation;


    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
            }
        }
    };

    public LogisticsTracePopup(Context context, BaseFragment mFragment, String orderNo, List<String> packageCodeList, String consigneeInformation) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.packageCodeList = packageCodeList;
        this.orderCode = orderNo;
        this.consigneeInformation = consigneeInformation;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
        getLogisticsTrackInfo(orderNo, packageCodeList.get(0));
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_logistics_track);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {
        mExpressCompanyTV = findViewById(R.id.tv_express_company);
        mExpressNoTV = findViewById(R.id.tv_express_no);
        iv_goods = findViewById(R.id.iv_goods);
        tv_consignee_information = findViewById(R.id.tv_consignee_information);

        mLogisticsStateAdapter = new LogisticsStateAdapter(null);
        mLogisticsStateAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_LOGISTICS));

        mLogisticsStateRV = findViewById(R.id.rv_logistics_track);
        mLogisticsStateRV.setAdapter(mLogisticsStateAdapter);

        findViewById(R.id.iv_close).setOnClickListener(onClickListener);

        CommonTabLayout mInnerTabLy = findViewById(R.id.ly_tab_bar);
        if (packageCodeList.size() <= 1) {
            mInnerTabLy.setVisibility(View.GONE);
        } else {
            mInnerTabLy.setTabData(getTabEntities());
        }
        mInnerTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                getLogisticsTrackInfo(orderCode, packageCodeList.get(position));
            }
        });

        tv_consignee_information.setText(consigneeInformation);

    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        for (int i = 1; i <= packageCodeList.size(); i++) {
            tabEntityList.add(new TabEntity("包裹" + i));
        }
        return tabEntityList;
    }

    private void getLogisticsTrackInfo(String orderNo, String packageCode) {
        DialogUtil.showLoadingDialog(getContext());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getLogistics(orderNo, packageCode, "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    bindDeliveryInfo(result);

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindDeliveryInfo(LogisticsInfoBean logisticsTrackVO) {
        LogisticsInfoBean.OrderInfo orderInfo = logisticsTrackVO.getOrderInfo();
        List<LogisticsInfoBean.ProductList> productList = logisticsTrackVO.getOrderInfo().getProductList();

        if (orderInfo != null) {
            mExpressCompanyTV.setText(orderInfo.getDistributors());
            mExpressNoTV.setText(orderInfo.getTrackingNumber());

        }
        if (productList != null && productList.size() > 0) {
            iv_goods.setVisibility(View.VISIBLE);
            Glide.with(mContext).load(productList.get(0).getPicUrl()).fitCenter().into(iv_goods);
        }

        List<LogisticsInfoBean.OrderMessageList> trackList = logisticsTrackVO.getOrderMessageList();
        //Collections.reverse(trackList);
        if (trackList != null && trackList.size() > 0) {
            mLogisticsStateAdapter.setNewData(trackList);
        }

    }

    class LogisticsStateAdapter extends BaseQuickAdapter<LogisticsInfoBean.OrderMessageList, BaseViewHolderExt> {

        public LogisticsStateAdapter(@Nullable List<LogisticsInfoBean.OrderMessageList> data) {
            super(R.layout.popup_logistics_track_list_item_new, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, LogisticsInfoBean.OrderMessageList item) {
            final Date date = DateUtil.parseTime(item.getCreateTime(), DateUtil.DateFormatYMdHms);

            final int layoutPosition = helper.getLayoutPosition();
            final boolean isFirsItem = layoutPosition == 0;
            final boolean isLastItem = layoutPosition == getItemCount() - 1;
            final int textColorResId = isFirsItem ? R.color.color_ff101b : R.color.color_666666;
            final int textColor = getContext().getResources().getColor(textColorResId);
            final int stateResId = isFirsItem ? R.drawable.bg_ff2942_r8 : R.drawable.bg_40000000_r8;

            helper.setImageResource(R.id.iv_state, stateResId)
                    .setText(R.id.tv_time, DateUtil.formatTime(date.getTime(), "HH:mm"))
                    .setTextColor(R.id.tv_time, textColor)
                    .setText(R.id.tv_date, DateUtil.formatTime(date.getTime(), "MM-dd"))
                    .setTextColor(R.id.tv_date, textColor)
                    .setText(R.id.tv_state_desc, item.getMessage())
                    .setTextColor(R.id.tv_state_desc, textColor)
                    .setVisible(R.id.ly_top_line, !isFirsItem)
                    .setVisible(R.id.ly_bottom_line, !isLastItem);
            if(!StringUtil.isEmpty(item.getMessage())){
                if(item.getMessage().contains("已揽收")){

                } else if (item.getMessage().contains("已揽收")){

                }
            }

        }
    }

}
