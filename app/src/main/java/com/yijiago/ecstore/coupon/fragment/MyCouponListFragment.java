package com.yijiago.ecstore.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.yijiago.ecstore.platform.search.fragment.classify.CouponGoodsFragment;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;

import java.util.HashMap;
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
public class MyCouponListFragment extends BaseFragment {
    public static final String EXTRA_COUPON_TYPE = "couponType";

    public static MyCouponListFragment getInstance(String couponType) {
        MyCouponListFragment myCouponListFragment = new MyCouponListFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_COUPON_TYPE, couponType);
        myCouponListFragment.setArguments(bundle);
        return myCouponListFragment;
    }


    String couponType;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_coupons_list)
    RecyclerView rv_coupons_list;

    MyCouponAdapter couponsItemAdapter;
    @BindView(R.id.rv_category_filter)
    RecyclerView rv_category_filter;
    private int mCurPageNum = 1;

    private String mCurSelectCate = "";

    @Override
    protected int getLayoutId() {
        return R.layout.my_coupon_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        mCurPageNum = 1;
        getCouponListByType(true, false);
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        couponType = getArguments().getString(EXTRA_COUPON_TYPE);
        rv_coupons_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rv_coupons_list.setHasFixedSize(true);
        bindCate();
        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            if (null != couponsItemAdapter) couponsItemAdapter.setEnableLoadMore(false);
            mCurPageNum = 1;
            getCouponListByType(false, false);
        });
        if ("1".equals(couponType)) {
            getCouponListByType(true, false);
        }
    }

    /**
     * 获取优惠券列表数据
     *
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
        options.put("pageSize", 99);
        options.put("platformId", 3);
        options.put("myCouponType", couponType);
        options.put("couponStatus", 1);
        options.put("companyId", "2100001");
        if (!TextUtils.isEmpty(mCurSelectCate)) {
            options.put("myCouponQueryType", mCurSelectCate);
        }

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
        if (null == couponsItemAdapter) {
            switch (couponType) {
                case "1":
                    couponsItemAdapter = new MyCouponAdapter(couponType, resultBean.getCanUseCouponList());
                    checkNoMoreData(resultBean.getCanUserCount());
                    break;
                case "2":
                    couponsItemAdapter = new MyCouponAdapter(couponType, resultBean.getUniversalCouponList());
                    checkNoMoreData(resultBean.getUniversalCount());
                    break;
                case "3":
                    couponsItemAdapter = new MyCouponAdapter(couponType, resultBean.getOffLineCouponList());
                    checkNoMoreData(resultBean.getOffLineCount());
                    break;
            }
            couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ADDRESS_LIST));
            couponsItemAdapter.setLoadMoreView(new YJGLoadMoreView());
            couponsItemAdapter.setEnableLoadMore(false);
            couponsItemAdapter.setOnLoadMoreListener(() -> {
                getCouponListByType(false, true);
            }, rv_coupons_list);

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
                    CouponItemBean canUseCouponList = couponsItemAdapter.getData().get(i);
                    switch (view.getId()) {
                        case R.id.tv_more_info:
                            ((SupportFragment) getParentFragment()).start(MyCouponDetailFragment.getInstance(canUseCouponList, couponType));
                            break;


                        case R.id.fl_root:
                            ((SupportFragment) getParentFragment()).start(MyCouponDetailFragment.getInstance(canUseCouponList, couponType));
                            break;


                        case R.id.get_coupon:
                        case R.id.get_coupon_yufei:
                            ((SupportFragment) getParentFragment()).start(CouponGoodsFragment.newInstance(canUseCouponList.getThemeId() + "", String.valueOf(canUseCouponList.getCouponId())));
                            break;
                    }
                }
            });
        } else {
            switch (couponType) {
                case "1":
                    if (isLoadMore) {
                        couponsItemAdapter.addData(resultBean.getCanUseCouponList());
                    } else {
                        couponsItemAdapter.setNewData(resultBean.getCanUseCouponList());
                    }
                    checkNoMoreData(resultBean.getCanUserCount());
                    break;
                case "2":
                    if (isLoadMore) {
                        couponsItemAdapter.addData(resultBean.getUniversalCouponList());
                    } else {
                        couponsItemAdapter.setNewData(resultBean.getUniversalCouponList());
                    }
                    checkNoMoreData(resultBean.getUniversalCount());
                    break;
                case "3":
                    if (isLoadMore) {
                        couponsItemAdapter.addData(resultBean.getOffLineCouponList());
                    } else {
                        couponsItemAdapter.setNewData(resultBean.getOffLineCouponList());
                    }
                    checkNoMoreData(resultBean.getOffLineCount());
                    break;
            }
        }
        mCurPageNum++;
    }

    /**
     * 分页加载是否没有更多数据了
     *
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

    /**
     * 绑定种类
     */
    private void bindCate() {
        CouponChildAdapter adapter = new CouponChildAdapter(CouponChildAdapter.TYPE_MY_COUPONS, couponType);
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
                    .sizeResId(R.dimen.dp_8)
                    .showLastDivider()
                    .build());
        }

        rv_category_filter.setAdapter(adapter);
    }

}
