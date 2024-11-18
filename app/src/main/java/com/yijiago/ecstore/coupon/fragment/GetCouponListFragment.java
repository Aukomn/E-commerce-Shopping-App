package com.yijiago.ecstore.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.coupon.adapters.CouponChildAdapter;
import com.yijiago.ecstore.coupon.adapters.CouponsItemAdapter;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

public class GetCouponListFragment extends BaseFragment {

    public static GetCouponListFragment getInstance(String couponType) {
        GetCouponListFragment fragment = new GetCouponListFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", couponType);
        fragment.setArguments(bundle);
        return fragment;
    }

    //券查询类型，2.金额券、3.折扣券、4.余额券、5.运费券、6.商品券
    private String mCouponType;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_coupons_list)
    RecyclerView rv_coupons_list;

    @BindView(R.id.rv_category_filter)
    RecyclerView rv_category_filter;

    CouponsItemAdapter couponsItemAdapter;
    private int mCurPageNum = 1;

    private String mCurSelectCate = "";


    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        mCouponType = getArguments().getString("data");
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
     *
     * @param loading
     * @param isLoadMore
     */
    @SuppressLint("CheckResult")
    private void getCouponListByType(boolean loading, boolean isLoadMore) {
        if (!isLoadMore && loading) {
            showLoading();
        }
        //券查询类型，2.金额券、3.折扣券、4.余额券、5.运费券、6.商品券
        RetrofitClient.getInstance()
                .getNewApiService()
                .couponThemeList(mCurPageNum, 99, "2100001", "3", mCurSelectCate, "0", mCouponType,"0")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    setPageData(result.getData(), isLoadMore);

                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 设置数据
     * @param data
     * @param isLoadMore
     */
    private void setPageData(GetCouponListBean.Data data, boolean isLoadMore) {
        mRefreshLy.finishRefresh();
        if (null == couponsItemAdapter) {
            couponsItemAdapter = new CouponsItemAdapter(data.getListObj(), mCouponType);
            couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
            couponsItemAdapter.setLoadMoreView(new YJGLoadMoreView());
            couponsItemAdapter.setEnableLoadMore(false);
            couponsItemAdapter.setEnableLoadMore(false);
            couponsItemAdapter.setOnLoadMoreListener(() -> {
                getCouponListByType(false, true);
            });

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
                            CouponItemBean listObj = couponsItemAdapter.getData().get(i);
                            ((SupportFragment) getParentFragment()).startForResult(CouponDetailFragment.getInstance(listObj, mCouponType), 0);
                            break;
                        case R.id.get_coupon:
                        case R.id.get_coupon_yufei:
                            getConpous(couponsItemAdapter.getItem(i));
                            break;
                    }
                }
            });
        } else {
            if (isLoadMore) {
                couponsItemAdapter.addData(data.getListObj());
            } else {
                couponsItemAdapter.setNewData(data.getListObj());
            }
        }
        checkNoMoreData(data.getTotal());
        mCurPageNum++;
    }

    /**
     * 检查没有更多数据了
     * @param total
     */
    private void checkNoMoreData(int total) {
        couponsItemAdapter.loadMoreComplete();
        if (mCurPageNum * 99 >= total) {
            couponsItemAdapter.setEnableLoadMore(false);
        } else {
            couponsItemAdapter.setEnableLoadMore(true);
        }
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == 100) {
            mCurPageNum = 1;
            getCouponListByType(false, false);
        }
    }


    /**
     * 领取优惠券
     * @param item
     */
    @SuppressLint("CheckResult")
    private void getConpous(CouponItemBean item) {
        if (item.getReceiveStatus() != 1) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("eventId", item.getEventId());
        options.put("couponThemeId", item.getCouponThemeId());
        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    //每次领取成功需要调用优惠券详情接口，查询领取状态
                    if (result.isSuccessful()) {
                        if (item.getHasRandom() == 1) {//随机立减券
                            showToast("已领取成功，具体金额请至券包查看");
                        } else {
                            showToast("领取成功");
                        }
                    } else {
                        showToast(result.getErrorMessage());
                    }
                    getCouponsDetail(item);

                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 调用优惠券详情接口，拿到当前优惠券状态
     *
     * @param item
     */
    @SuppressLint("CheckResult")
    private void getCouponsDetail(CouponItemBean item) {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        options.put("eventId", "");
        options.put("limitFlag", 0);
        options.put("couponThemeId", item.getCouponThemeId());
        RetrofitClient.getInstance()
                .getNewApiService()
                .couponThemeInfo(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    item.setReceiveStatus(result.getData().getReceiveStatus());
                    couponsItemAdapter.notifyDataSetChanged();
                }, throwable -> {
                    hideLoading();
                });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.my_coupon_list;
    }

    /**
     * 绑定分类
     */
    private void bindCate() {
        CouponChildAdapter adapter = new CouponChildAdapter(CouponChildAdapter.TYPE_ALL_COUPONS, mCouponType);
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                switch (view.getId()) {
                    case R.id.tv_category_name:
                        String name = adapter.getItem(i).getName();
                        if (name.equals(mCurSelectCate)) {
                            return;
                        }
                        adapter.refreshThreeColumns(adapter.getItem(i));
                        mCurSelectCate = name;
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
                    .sizeResId(R.dimen.dp_10)
                    .showLastDivider()
                    .build());
        }

        rv_category_filter.setAdapter(adapter);
    }
}
