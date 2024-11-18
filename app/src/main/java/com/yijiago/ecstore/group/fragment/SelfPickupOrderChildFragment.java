package com.yijiago.ecstore.group.fragment;

import static com.yijiago.ecstore.utils.DateUtil.DateFormatYMd;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.platform.usercenter.adapters.GroupOrderItemAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.GroupOrderBean;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 自提管理子页面
 */
public class SelfPickupOrderChildFragment extends BaseFragment {

    public static final String ZITI_POS = "pos";

    @BindView(R.id.rc_order_list)
    RecyclerView mRcOrderList;

    private Fragment preFragment;

    GroupOrderItemAdapter mOrderItemAdapter;

    private int mPageNum = 1;
    private int mOrderPos;

    private FilterParamBean filterParams;
    private boolean mLoadData = false;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mOrderPos = getArguments().getInt(ZITI_POS);
        mOrderItemAdapter = new GroupOrderItemAdapter(null);
        mOrderItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mOrderItemAdapter.setEnableLoadMore(false);

        mOrderItemAdapter.setOnLoadMoreListener(() -> {
            getListData();
        });

        mRcOrderList.setAdapter(mOrderItemAdapter);
        getListData();
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group_ziti_child;
    }

    /**
     * 重新加载数据
     *
     * @param filterParams
     */
    public void reLoadData(FilterParamBean filterParams) {
        this.filterParams = filterParams;
        mPageNum = 1;
        if (mLoadData) {
            getListData();
        }
    }

    private void getListData() {
        mLoadData = true;
        showLoading();
        String selfStationId = CacheUtil.getObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID);
        Map<String, Object> option = new HashMap<>();
        if (null != filterParams) {
            if (!TextUtils.isEmpty(filterParams.getStartTime())) {
                option.put("startTime", filterParams.getStartTime() + " 00:00:00");
                option.put("endTime", filterParams.getEndTime() + " 23:59:59");
            }
            if (!TextUtils.isEmpty(filterParams.getOrderName())) {
                option.put("mixParam", filterParams.getOrderName());
            }
            if (!TextUtils.isEmpty(filterParams.getOrderNum())) {
                option.put("orderCode", filterParams.getOrderNum());
            }
        }
        option.put("pageNum", mPageNum);
        option.put("pageSize", 10);
        option.put("flag", "1");
        option.put("selfStationId", selfStationId);
        switch (mOrderPos) {
            case 0://全部
                //option.put("orderStatus", "");
                break;
            case 1://待自提
                option.put("orderStatus", 1050);
                break;
            case 2://已完成
                option.put("orderStatus", 1999);
                break;
            case 3://已退款
                option.put("orderStatus", 9000);
                break;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getZiTiList(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setData(restut.getData(), restut.getTotal());
                }, throwable -> {
                    hideLoading();
                });

    }

    private void setData(List<GroupOrderBean.DataBean> data, int total) {

        if (mPageNum == 1) {
            mOrderItemAdapter.setNewData(data);
        } else {
            mOrderItemAdapter.loadMoreComplete();
            mOrderItemAdapter.addData(data);
        }
        if (mPageNum * 10 >= total) {
            mOrderItemAdapter.loadMoreEnd();
        } else {
            mOrderItemAdapter.setEnableLoadMore(true);
        }
        mPageNum++;
    }

    class GroupOrderItemAdapter extends BaseQuickAdapter<GroupOrderBean.DataBean, BaseViewHolderExt> {

        public GroupOrderItemAdapter(@Nullable List<GroupOrderBean.DataBean> data) {
            super(R.layout.fragment_group_ziti_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GroupOrderBean.DataBean item) {
            helper.setText(R.id.tv_order_num, "订单号:" + item.getOrderCode());
            helper.setText(R.id.tv_order_statue, item.getOrderStatusStr());
            ImageLoaderUtil.displayCircleImage(((ImageView) helper.getView(R.id.iv_head)), item.getHeadPicUrl());
            helper.setText(R.id.tv_nick, item.getUserName());
            helper.setText(R.id.tv_order_time, item.getOrderCreateTimeStr());
            helper.setText(R.id.tv_money_num, PriceUtils.formatPrice(item.getOrderAmount(), false));
            helper.setText(R.id.tv_yongjin_num, PriceUtils.formatPrice(item.getSelfStationAmount(), false));
        }

    }

}
