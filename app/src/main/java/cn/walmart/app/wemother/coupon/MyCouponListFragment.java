package cn.walmart.app.wemother.coupon;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemhome.bean.MyCouponItemBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemother.coupon.adapter.CouponListAdapter;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;
import cn.walmart.app.wemwidget.YJGEmptyView;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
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
    CouponListAdapter couponsItemAdapter;
    private int mCurPageNum = 1;
    private final int mPageSize = 10;

    private boolean isHasNext = false;
    private final String mCurSelectCate = "";


    @Override
    protected int getLayoutId() {
        return R.layout.my_coupon_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        mCurPageNum = 1;
        if (couponsItemAdapter.getFooterLayoutCount() > 0) {
            couponsItemAdapter.removeAllFooterView();
        }
        mRefreshLy.setEnableLoadMore(true);
        if (!TextUtils.isEmpty(couponType)) {
            getCouponListByType(true);
        }
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        couponType = getArguments().getString(EXTRA_COUPON_TYPE);
        rv_coupons_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rv_coupons_list.setHasFixedSize(false);
        couponsItemAdapter = new CouponListAdapter(null, couponType);
//        couponsItemAdapter.setLoadMoreView(new YJGLoadMoreView());
//        couponsItemAdapter.setEnableLoadMore(false);
        couponsItemAdapter.setOnItemChildClickListener((baseQuickAdapter, view, i) -> {
            if (view.getId() == R.id.viewclick13 || view.getId() == R.id.viewclick1) {
//                showToast("跳转到优惠券凑单页");
                MyCouponItemBean.DataDTO canUseCouponList = (MyCouponItemBean.DataDTO) baseQuickAdapter.getData().get(i);

                List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
                ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
                paramExtCoupon.setStatus("2");
                paramExtCoupon.setCoupon_id(canUseCouponList.getHermesId() + "");
                paramExtCoupon.setCoupon_name(canUseCouponList.getTitle());
                paramExtCoupons.add(paramExtCoupon);
                String strParamExtCoupon = new Gson().toJson(paramExtCoupons);

                ((SupportFragment) getParentFragment()).start(ImproveOrderFragment.newInstancePromotion(
                        canUseCouponList.getHermesId() + "", canUseCouponList.getType() + "", canUseCouponList.getTitle(), strParamExtCoupon, String.valueOf(canUseCouponList.getSubType())));
            } else if (view.getId() == R.id.viewclick12) {
                MyCouponItemBean.DataDTO canUseCouponList = (MyCouponItemBean.DataDTO) baseQuickAdapter.getData().get(i);
                if (canUseCouponList.getCouponUsageStatus() == 10) {
                    ((SupportFragment) getParentFragment()).start(MyCouponDetail2Fragment.getInstance(canUseCouponList.getHermesId() + "", canUseCouponList.getCouponId(), couponType));
                }
            }
        });

//        couponsItemAdapter.setOnLoadMoreListener(() -> {
//            getCouponListByType(false);
//        }, rv_coupons_list);

        rv_coupons_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_9)
                .colorResId(R.color.color_transparent)
                .showFirstDivider(R.dimen.dp_12)
                .showLastDivider()
                .build());
        rv_coupons_list.setAdapter(couponsItemAdapter);
        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setEnableLoadMore(true);

        mRefreshLy.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                if (isHasNext) {
                    getCouponListByType(false);
                }
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mCurPageNum = 1;
                if (couponsItemAdapter.getFooterLayoutCount() > 0) {
                    couponsItemAdapter.removeAllFooterView();
                }
                mRefreshLy.setEnableLoadMore(true);
                getCouponListByType(false);
            }
        });
    }

    /**
     * 获取优惠券列表数据
     *
     * @param loading
     */
    @SuppressLint("CheckResult")
    private void getCouponListByType(boolean loading) {
        if (loading) {
            showLoading();
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getMycouponList(mCurPageNum, mPageSize, couponType, ShareInfo.getInstance().getPositioner())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    setPageData(result);
                }, throwable -> {
                    hideLoading();
                });
    }

    private void setPageData(MyCouponItemBean resultBean) {
        if (resultBean != null) {
            List<MyCouponItemBean.DataDTO> dataDTOs = resultBean.getData();
            if (mCurPageNum >= resultBean.getNextpage()) {
                isHasNext = false;
            } else {
                isHasNext = true;
            }
            if (mCurPageNum == 1) {
                if (dataDTOs == null || dataDTOs.isEmpty()) {
                    couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_MY_COUPONS, "#FFF3F5F6"));
                } else {
                    couponsItemAdapter.setNewData(dataDTOs);
                }
            } else {
                couponsItemAdapter.addData(dataDTOs);
            }
            mRefreshLy.finishRefresh();
            mRefreshLy.finishLoadMore();
            if (!isHasNext) {
                mRefreshLy.setEnableLoadMore(false);
                couponsItemAdapter.addFooterView(LayoutInflater.from(requireContext()).inflate(R.layout.footer_no_more, null));
            }else{
                mCurPageNum = resultBean.getNextpage();
            }
        }

//        couponsItemAdapter.addFooterView(LayoutInflater.from(requireContext()).inflate(R.layout.footer_no_more, null));
//        if (mCurPageNum == 1) {
//
//            if (resultBean.getData() == null || resultBean.getData().size() == 0) {
//                couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_MY_COUPONS, "#FFF3F5F6"));
//            }
//        } else {
//            couponsItemAdapter.addData(resultBean.getData());
//        }
//        checkNoMoreData(resultBean.getData().size());

    }

    /**
     * 分页加载是否没有更多数据了
     *
     * @param total
     */
    private void checkNoMoreData(int total) {
        couponsItemAdapter.loadMoreComplete();
        if (mPageSize > total) {
            couponsItemAdapter.setEnableLoadMore(false);
            mRefreshLy.finishLoadMore();
            mRefreshLy.setEnableLoadMore(false);
        } else {
            mCurPageNum++;
            couponsItemAdapter.setEnableLoadMore(true);
        }
    }
}
