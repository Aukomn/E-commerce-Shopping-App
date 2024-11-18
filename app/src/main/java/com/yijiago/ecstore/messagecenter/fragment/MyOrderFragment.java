package com.yijiago.ecstore.messagecenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.sobot.chat.ZCSobotApi;
import com.sobot.chat.api.model.OrderCardContentModel;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.messagecenter.adapter.MyOrderListAdapter;
import com.yijiago.ecstore.messagecenter.listener.ServiceGoodsOrderListener;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * ClassName: MyOrderFragment
 * Description: 我的订单
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.messagecenter.fragment
 * @date 2021/7/17 9:16 PM
 */
@SuppressLint("CheckResult")
public class MyOrderFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout lyPullRefresh;

    @BindView(R.id.rv_container)
    RecyclerView mRecyclerView;

    /**
     * 页数
     */
    private int page = 1;

    /**
     * 我的订单适配器
     */
    private MyOrderListAdapter mAdapter;

    /**
     * 监听
     */
    private ServiceGoodsOrderListener orderListener;

    /**
     * 创建对象
     */
    public static MyOrderFragment newInstance() {
        return new MyOrderFragment();
    }

    /**
     * 设置客服订单弹框监听
     */
    public void setOrderListener(ServiceGoodsOrderListener orderListener) {
        this.orderListener = orderListener;
    }

    /**
     * 页面布局
     */
    @Override
    protected int getLayoutId() {
        return R.layout.message_center_my_order;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initRecyclerView();
        getMyOrderData(true);
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        mAdapter = new MyOrderListAdapter(getContext(), null);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_eeeeee)
                .sizeResId(R.dimen.dp_1)
                .margin(25, 25)
                .showFirstDivider()
                .showLastDivider()
                .build());
        mRecyclerView.setAdapter(mAdapter);

        //订单item点击
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                OrderListBean.Data data = (OrderListBean.Data) adapter.getData().get(i);
                if (data == null) {
                    return;
                }
                String productName = "", productPicPath = "";
                List<OrderListBean.Orders> orders = data.getOrders();
                if (orders != null && !orders.isEmpty()) {
                    OrderListBean.Orders ordersBean = orders.get(0);
                    if (ordersBean != null && ordersBean.getItems() != null && !ordersBean.getItems().isEmpty()) {
                        OrderListBean.Items items = ordersBean.getItems().get(0);
                        productName = items.getProductCname();
                        productPicPath = items.getProductPicPath();
                    }
                }
                List<OrderCardContentModel.Goods> goodsList = new ArrayList<>();
                goodsList.add(new OrderCardContentModel.Goods(productName, productPicPath));
                OrderCardContentModel orderCardContent = new OrderCardContentModel();
                //订单编号（必填）
                orderCardContent.setOrderCode(data.getOrderCode());
                //订单状态
                //待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
                //orderStatus: 1010待支付  1050待发货  1060已发货  1070待评价 1999已完成 9000已取消
                switch (data.getOrderStatus()) {
                    case 1010:
                        orderCardContent.setOrderStatus(1);
                        break;
                    case 1050:
                        orderCardContent.setOrderStatus(2);
                        break;
                    case 1060:
                        orderCardContent.setOrderStatus(3);
                        break;
                    case 1070:
                        orderCardContent.setOrderStatus(6);
                        break;
                    case 1999:
                        orderCardContent.setOrderStatus(5);
                        break;
                    case 9000:
                        orderCardContent.setOrderStatus(7);
                        break;
                    default:
                        break;
                }
                //2.9.7版本新增自定义订单状态名称 只有订单状态是0时才有效，其他值还按照原有逻辑
                //orderCardContent.setOrderStatus(0);
                //orderCardContent.setStatusCustom("您的自定义状态");
                //订单总金额(单位是分)
                orderCardContent.setTotalFee((int) data.getPaymentAmount());
                //订单商品总数
                orderCardContent.setGoodsCount("4");
                //订单链接
                orderCardContent.setOrderUrl("https://item.jd.com/1765513297.html");
                //订单创建时间
                orderCardContent.setCreateTime(DateUtil.timestampFromTime(data.getOrderCreateTime(), DateUtil.DateFormatYMdHms) + "");
                //订单商品集合
                orderCardContent.setGoods(goodsList);
                ZCSobotApi.sendOrderGoodsInfo(MyOrderFragment.this.getContext(), orderCardContent);

                if (orderListener != null) {
                    orderListener.dismiss();
                }
            }
        });
    }

    /**
     * 获取我的订单数据
     */
    private void getMyOrderData(boolean isShowLoading) {
        if (isShowLoading) {
            showLoading();
        }
        Map<String, Object> options = new HashMap<>();
        options.put("currentPage", page);
//        options.put("deleteStatus", 0);
        options.put("flag", "fprsci");
//        options.put("allChannel", "1");
        options.put("itemsPerPage", 10);
        options.put("platformId", 3);
        options.put("excludeOrderSourceList", "17,7");

        RetrofitClient.getInstance().getNewApiService()
                .getOrderList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
//                    bindData(result);
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 绑定数据
     */
    private void bindData(OrderListBean bean) {
        lyPullRefresh.finishRefresh();
        lyPullRefresh.finishLoadMore();
        if (bean == null) {
            if (page == 1 && mAdapter.getItemCount() <= 0) {
                mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            }
            return;
        }
        if (page == 1) {
            if (bean.getData() != null && !bean.getData().isEmpty()) {
                mAdapter.setNewData(bean.getData());
            } else if (mAdapter.getItemCount() <= 0) {
                mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            }
        } else {
            if (bean.getData() != null && !bean.getData().isEmpty()) {
                mAdapter.addData(bean.getData());
            }
        }
    }

    /**
     * 加载更多
     */
    @Override
    public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        page++;
        getMyOrderData(false);
    }

    /**
     * 刷新
     */
    @Override
    public void onRefresh(@NonNull RefreshLayout refreshLayout) {
        page = 1;
        getMyOrderData(false);
    }
}
