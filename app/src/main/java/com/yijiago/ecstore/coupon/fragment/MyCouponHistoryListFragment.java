package com.yijiago.ecstore.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.coupon.adapters.CouponChildAdapter;
import com.yijiago.ecstore.coupon.adapters.MyCouponAdapter;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.MyCouponListBean;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailChildShopFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopPaymentFragment;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/12 14:34
 * @description : 我的优惠券 - 数据列表
 */
public class MyCouponHistoryListFragment extends BaseFragment {
    public static final String EXTRA_COUPON_TYPE = "couponType";

    public static MyCouponHistoryListFragment getInstance(String couponType) {
        MyCouponHistoryListFragment myCouponListFragment = new MyCouponHistoryListFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_COUPON_TYPE, couponType);
        myCouponListFragment.setArguments(bundle);
        return myCouponListFragment;
    }


    String couponStatus;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_coupons_list)
    RecyclerView rv_coupons_list;

    MyCouponAdapter couponsItemAdapter;

    @BindView(R.id.rv_category_filter)
    RecyclerView rv_category_filter;

    private int mCurPageNum = 1;

    private String myCouponType = "1";

    @Override
    protected int getLayoutId() {
        return R.layout.my_coupon_list;
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        couponStatus = getArguments().getString(EXTRA_COUPON_TYPE);
        bindCate();
        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            if (null != couponsItemAdapter) couponsItemAdapter.setEnableLoadMore(false);
            mCurPageNum = 1;
            getCouponListByType(false, false);
        });
        getCouponListByType(true, false);
    }

    /**
     * 获取优惠券列表数据
     * @param loading
     * @param isLoadMore
     */
    @SuppressLint("CheckResult")
    private void getCouponListByType(boolean loading, boolean isLoadMore) {
        if (loading) {
            showLoading();
        }
        Map<String, Object> options = new HashMap<>();
        options.put("pageNo", mCurPageNum);
        options.put("pageSize", 10);
        options.put("platformId", 3);
        options.put("myCouponType", myCouponType);
        options.put("couponStatus", couponStatus);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .couponNew(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    hideLoading();
                    setPageData(resultBean, isLoadMore);
                }, throwable -> {
                    hideLoading();
                });
    }

    private void setPageData(MyCouponListBean resultBean, boolean isLoadMore) {
        mRefreshLy.finishRefresh();
        List<CouponItemBean> couponList = new ArrayList<>();
        //线上券
        if("1".equals(myCouponType)){
            couponList = resultBean.getCanUseCouponList();
        }
        //通用券
        if("2".equals(myCouponType)){
            couponList = resultBean.getUniversalCouponList();
        }
        //线下券
        if("3".equals(myCouponType)){
            couponList = resultBean.getOffLineCouponList();
        }
        if (null == couponsItemAdapter) {
            switch (couponStatus) {
                case "2"://已使用
                    couponsItemAdapter = new MyCouponAdapter(couponStatus, myCouponType, couponList);
                    checkNoMoreData(couponList);
                    couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_USED_COUPONS));
                    break;
                case "3"://已过期
                    couponsItemAdapter = new MyCouponAdapter(couponStatus, myCouponType, couponList);
                    checkNoMoreData(couponList);
                    couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_EXPARI_COUPONS));
                    break;
            }
            couponsItemAdapter.setLoadMoreView(new YJGLoadMoreView());
            couponsItemAdapter.setEnableLoadMore(false);
            couponsItemAdapter.setOnLoadMoreListener(() -> {
                getCouponListByType(false, true);
            });

            rv_coupons_list.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));
            rv_coupons_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_6)
                    .colorResId(R.color.color_transparent)
                    .showFirstDivider()
                    .showLastDivider()
                    .build());
            rv_coupons_list.setAdapter(couponsItemAdapter);

            couponsItemAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    switch (view.getId()) {
                        case R.id.tv_more_info:
                            CouponItemBean canUseCouponList = couponsItemAdapter.getData().get(i);
                            ((SupportFragment) getParentFragment()).start(MyCouponDetailFragment.getInstance(canUseCouponList, couponStatus));
                            break;
                    }
                }
            });
        } else {
                if (isLoadMore) {
                    couponsItemAdapter.addData(couponList);
                } else {
                    couponsItemAdapter.setNewData(couponList);
                }
                checkNoMoreData(couponList);
        }
        mCurPageNum++;
    }

    /**
     * 分页加载是否没有更多数据了
     */
    private void checkNoMoreData(List<CouponItemBean> couponList) {
        couponsItemAdapter.loadMoreComplete();
        if (couponList == null || couponList.size() == 10) {
            couponsItemAdapter.setEnableLoadMore(true);
        } else {
            couponsItemAdapter.loadMoreEnd(false);
        }
    }

    /**
     * 绑定种类
     */
    private void bindCate() {
        CouponChildAdapter adapter = new CouponChildAdapter(CouponChildAdapter.TYPE_MY_COUPONS_HISTORY, couponStatus);
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                switch (view.getId()) {
                    case R.id.tv_category_name:
                        String name = adapter.getItem(i).getName();
                        if (name.equals(myCouponType)) {
                            return;
                        }
                        adapter.refreshThreeColumns(adapter.getItem(i));
                        myCouponType = name;
                        mCurPageNum = 1;
                        getCouponListByType(true, false);
                        break;
                }
            }
        });
        if (rv_category_filter.getItemDecorationCount() == 0) {
            rv_category_filter.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .colorResId(R.color.color_transparent)
                    .sizeResId(R.dimen.dp_8)
                    .showLastDivider()
                    .build());
        }

        rv_category_filter.setAdapter(adapter);
    }

}
