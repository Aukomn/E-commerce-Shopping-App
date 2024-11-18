package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.MemberInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.BuyCouponBean;
import com.yijiago.ecstore.platform.usercenter.bean.JiuLongDetailsListBean;
import com.yijiago.ecstore.popup.OpenVipPaymentPopup;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class BuyCouponListFragment extends BaseFragment implements View.OnClickListener {


    CouponItemAdapter mDetailsListItemAdapter;

    @BindView(R.id.consumption_list)
    RecyclerView mRechargeListRV;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;

    @BindView(R.id.buy_record)
    TextView buy_record;

    private int pageNo = 1;
    private int pageSize = 10;


    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).autoDarkModeEnable(true).statusBarColor(R.color.color_f6f6f6).init();
        iv_goback.setOnClickListener(this);
        buy_record.setOnClickListener(this);

        mDetailsListItemAdapter = new CouponItemAdapter(null);
        mDetailsListItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
        mDetailsListItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mDetailsListItemAdapter.setEnableLoadMore(false);
        mDetailsListItemAdapter.setOnLoadMoreListener(() -> {
            getDetailsList();
        });
        mDetailsListItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.tv_buy_coupon:
                    BuyCouponBean.Data dataItem = mDetailsListItemAdapter.getItem(position);
                    toBuyCashCoupon(dataItem);
                    break;
            }
        });

        mRechargeListRV.setAdapter(mDetailsListItemAdapter);
        getDetailsList();
    }

    private void toBuyCashCoupon(BuyCouponBean.Data dataItem) {
        OpenVipPaymentPopup mPaymentPopup = new OpenVipPaymentPopup(getContext(),this,true);
        mPaymentPopup.setOnPaymentListener(() -> {
            //付款成功，刷新界面
        });
        mPaymentPopup.setDataItem(dataItem);
        mPaymentPopup.showPopupWindow();
    }

    public void getDetailsList(){
        Map<String, Object> option = new HashMap<>();
        option.put("currentPage",pageNo);
        option.put("itemsPerPage",pageSize);
        RetrofitClient.getInstance().getNewApiService()
                .listWalletCoupon(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null && !result.getData().isEmpty()){
                        setMultiItem(result.getData());
                    }
                }, throwable -> {
                    Timber.e(throwable);
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    public void setMultiItem(List<BuyCouponBean.Data> data) {
        if (pageNo == 1) {
            mDetailsListItemAdapter.setNewData(data);
        } else {
            mDetailsListItemAdapter.loadMoreComplete();
            mDetailsListItemAdapter.addData(data);
        }
        checkNoMoreData(data);
        pageNo++;
    }

    private void checkNoMoreData(List<BuyCouponBean.Data> data) {
        if (data == null || data.size() == 0 || data.size() < pageSize) {
            mDetailsListItemAdapter.loadMoreEnd(false);
        } else {
            mDetailsListItemAdapter.setEnableLoadMore(true);
        }
    }


    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.buy_record:
                start(new BuyCouponRecordFragment());
                break;
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_buy_coupon_list;
    }

    class CouponItemAdapter extends BaseQuickAdapter<BuyCouponBean.Data, BaseViewHolderExt> {
        public CouponItemAdapter(@Nullable ArrayList<BuyCouponBean.Data> data) {
            super(R.layout.buy_coupon_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, BuyCouponBean.Data item) {
            helper.loadImage(R.id.iv_coupon_picture, getContext(), item.getActivityImg())
                    .setText(R.id.tv_price, getPrice2("¥" + PriceUtils.zHuan22(item.getThreshold())))
                    .setText(R.id.tv_goods_description, item.getActivityName())
                    .setText(R.id.tv_goods_sub_title, item.getActivityDesc())
                    .addOnClickListener(R.id.tv_buy_coupon);
        }
    }

    private SpannableString getPrice2(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

}
