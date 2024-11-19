package cn.walmart.app.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.coupon.adapters.CouponChildAdapter;
import cn.walmart.app.coupon.adapters.MyCouponAdapter;
import cn.walmart.app.coupon.bean.CouponItemBean;
import cn.walmart.app.coupon.bean.MyCouponListBean;
import cn.walmart.app.coupon.fragment.CouponDetailFragment;
import cn.walmart.app.coupon.fragment.MyCouponDetailFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.search.fragment.classify.CouponGoodsFragment;
import cn.walmart.app.platform.usercenter.adapters.PrizeListAdapter;
import cn.walmart.app.platform.usercenter.adapters.VipInterestsListAdapter;
import cn.walmart.app.platform.usercenter.bean.PrizeListBean;
import cn.walmart.app.popup.PrizesExchangePopup;
import cn.walmart.app.popup.VipInterestsCodePopup;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @description : 兑奖中心 - 数据列表
 */
public class PrizeCenterListFragment extends BaseFragment {
    public static final String EXTRA_STATE_TYPE = "state";

    public static PrizeCenterListFragment getInstance(int state) {
        PrizeCenterListFragment myCouponListFragment = new PrizeCenterListFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_STATE_TYPE, state);
        myCouponListFragment.setArguments(bundle);
        return myCouponListFragment;
    }

    int state;

    @BindView(R.id.rv_container)
    RecyclerView rv_container;

    PrizeListAdapter prizeListAdapter;

    private int mCurPageNum = 1;

    @Override
    protected int getLayoutId() {
        return R.layout.prize_center_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        state = getArguments().getInt(EXTRA_STATE_TYPE);
        rv_container.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        prizeListAdapter = new PrizeListAdapter(state,getContext(),null);
        prizeListAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_PRIZE_CENTER, "#F6F7FB"));
        prizeListAdapter.setOnSuccessListener(new PrizeListAdapter.OnSuccessListener(){
            @Override
            public void onSuccess(long awardsRefId, int id, int themeType) {
                showPopup(awardsRefId, id, themeType);
            }
        });
        rv_container.setAdapter(prizeListAdapter);
        getCouponListByType();
    }

    /**
     * 获取兑奖列表数据
     *
     */
    @SuppressLint("CheckResult")
    private void getCouponListByType() {
        String userId = AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getUserId();
        Map<String, Object> options = new HashMap<>();
        options.put("currentPage", mCurPageNum);
        options.put("itemsPerPage", 99);
        options.put("status", state);
        options.put("userId", userId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .prizeCenter(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    hideLoading();
                    List<PrizeListBean.ListObj> data = resultBean.getData().getListObj();
                    prizeListAdapter.setNewData(data);
                }, throwable -> {
                    hideLoading();
                });
    }

    private void showPopup(long awardsRefId, int id, int themeType) {
        PrizesExchangePopup popup = new PrizesExchangePopup(getContext(), ((BaseFragment) getParentFragment()));
        popup.setAwardsRefId(awardsRefId);
        popup.setId(id);
        popup.setThemeType(themeType);
        popup.setOnSuccessListener(new PrizesExchangePopup.OnSuccessListener(){
            @Override
            public void onSuccess() {
                getCouponListByType();
            }
        });
        if (!popup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            popup.showAtLocation(rv_container, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
    }

}
