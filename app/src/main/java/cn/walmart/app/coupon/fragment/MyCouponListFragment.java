package cn.walmart.app.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.GsonUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.sobot.chat.api.apiUtils.GsonUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONObject;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.coupon.adapters.CouponListAdapter;
import cn.walmart.app.coupon.bean.CouponItemBean;
import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.improveorder.ImproveOrderFragment;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import io.flutter.Log;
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
    private int mPageSize = 12;
    private String mCurSelectCate = "";


    @Override
    protected int getLayoutId() {
        return R.layout.my_coupon_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        mCurPageNum = 1;
        if (!TextUtils.isEmpty(couponType)) {
            getCouponListByType(true, false);
        }
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        couponType = getArguments().getString(EXTRA_COUPON_TYPE);
        rv_coupons_list.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        rv_coupons_list.setHasFixedSize(false);
        couponsItemAdapter = new CouponListAdapter(null, couponType);
        couponsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_MY_COUPONS, "#FFF3F5F6"));
        couponsItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        couponsItemAdapter.setEnableLoadMore(false);
        couponsItemAdapter.setOnItemChildClickListener((baseQuickAdapter, view, i) -> {
            if (view.getId() == R.id.viewclick13 || view.getId() == R.id.viewclick23 || view.getId() == R.id.viewclick1 || view.getId() == R.id.viewclick2) {
//                showToast("跳转到优惠券凑单页");
                MyCouponItemBean.DataDTO canUseCouponList = (MyCouponItemBean.DataDTO) baseQuickAdapter.getData().get(i);
                ((SupportFragment) getParentFragment()).start(ImproveOrderFragment.newInstancePromotion(
                        canUseCouponList.getHermesId() + "", canUseCouponList.getType() + ""));
            } else if (view.getId() == R.id.viewclick12 || view.getId() == R.id.viewclick22) {
                MyCouponItemBean.DataDTO canUseCouponList = (MyCouponItemBean.DataDTO) baseQuickAdapter.getData().get(i);
                if (canUseCouponList.getCouponUsageStatus() == 10) {
                    ((SupportFragment) getParentFragment()).start(MyCouponDetail2Fragment.getInstance(canUseCouponList.getHermesId() + "", canUseCouponList.getCouponId(), couponType));
                }
            }
        });

        couponsItemAdapter.setOnLoadMoreListener(() -> {
            getCouponListByType(false, true);
        }, rv_coupons_list);

        rv_coupons_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_9)
                .colorResId(R.color.color_transparent)
                .showFirstDivider(R.dimen.dp_12)
                .showLastDivider()
                .build());
        rv_coupons_list.setAdapter(couponsItemAdapter);
//        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            if (null != couponsItemAdapter) couponsItemAdapter.setEnableLoadMore(false);
            mCurPageNum = 1;
            getCouponListByType(false, false);
        });
        if ("0".equals(couponType) && !TextUtils.isEmpty(couponType)) {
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

        RetrofitClient.getInstance()
                .getNewApiService()
                .getMycouponList(mCurPageNum, mPageSize, couponType, ShareInfo.getInstance().getPositioner())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    setPageData((MyCouponItemBean) result, isLoadMore);
                }, throwable -> {
                    hideLoading();
                });
    }

    private void setPageData(MyCouponItemBean resultBean, boolean isLoadMore) {
        mRefreshLy.finishRefresh();

        if (mCurPageNum == 1) {
            couponsItemAdapter.setNewData(resultBean.getData());
        } else {
            couponsItemAdapter.addData(resultBean.getData());
        }
        checkNoMoreData(resultBean.getData().size());
        mCurPageNum++;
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
        } else {
            couponsItemAdapter.setEnableLoadMore(true);
        }
    }
}
