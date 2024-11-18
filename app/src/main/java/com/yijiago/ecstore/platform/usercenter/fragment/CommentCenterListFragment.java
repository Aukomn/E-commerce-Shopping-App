package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.comment.fragment.AddToCommentFragment;
import com.yijiago.ecstore.order.comment.fragment.CommentFragment;
import com.yijiago.ecstore.order.comment.fragment.PlatformCommentFragment;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.paybill.fragment.PayBillOrderDetailFragment;
import com.yijiago.ecstore.order.platform.fragment.PlatformOrderDetailFragment;
import com.yijiago.ecstore.order.service.fragment.ServiceOrderDetailFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/14 10:22
 * @description : 评价中心 - 数据列表
 */
public class CommentCenterListFragment extends BaseFragment {

    public static final String COMMENT_TYPE = "commentType";
    public static final String EXTRA_IS_GROUP = "isGroup";
    @BindView(R.id.rv_comment_list)
    RecyclerView rv_comment_list;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mLyPullRefresh;

    private CommentItemAdapter commentItemAdapter;

    //类型
    private int mType;
    //页码
    private int page = 1;
    private String status = "1070";//待评价

    boolean isGroup;

    private int PAGE_SIZE = 10;

    @Override
    protected int getLayoutId() {
        return R.layout.comment_center_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

        //loadCardList();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mType = getArguments().getInt(COMMENT_TYPE);
        isGroup = getArguments().getBoolean(EXTRA_IS_GROUP);
        mLyPullRefresh.setEnableRefresh(true);

        commentItemAdapter = new CommentItemAdapter(null);
        commentItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        commentItemAdapter.setEnableLoadMore(false);
        commentItemAdapter.setOnLoadMoreListener(() -> {
            loadCardList();
        });
        if (mType == 0) {
            commentItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_COMMENT_NO_EVALUATE));
        } else {
            commentItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_COMMENT_EVALUATED));
        }

        rv_comment_list.setLayoutManager(new LinearLayoutManager(getContext()));
        if (rv_comment_list.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            rv_comment_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .showLastDivider()
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_f8f8f8)
                    .build());
        }
        commentItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        commentItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                gotoOrderDetail(commentItemAdapter.getItem(i));
            }
        });
        rv_comment_list.setAdapter(commentItemAdapter);

        loadCardList();
    }


    //加载订单列表
    @SuppressLint("CheckResult")
    private void loadCardList() {

        if (mType == 1) {
            status = "10000";//已评价/追评
        }

        Map<String, Object> options = new HashMap<>();
        options.put("currentPage", page);
        options.put("deleteStatus", 0);
        options.put("flag", "fprsck");
        options.put("itemsPerPage", 10);
        options.put("platformId", 3);
        options.put("orderStatus", status);
        options.put("allChannel", 1);

        if (isGroup) {
            options.put("orderSource", 17);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .getOrderList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(orderListBean -> {
                    hideLoading();

//                    List<OrderListBean.Data> orderList = orderListBean.getData();

//                    if (orderList == null || orderList.isEmpty()) {
//                        if (page == 1) {
//                            commentItemAdapter.setNewData(orderList);
//                        }
//                    } else {
//                        if (page == 1) {
//                            commentItemAdapter.setNewData(orderList);
//                        } else {
//                            commentItemAdapter.loadMoreComplete();
//                            commentItemAdapter.addData(orderList);
//                        }
//                    }
//
//                    //设置tab文字   只有待评价需要
//                    if (mType == 0) {
//                        ((CommentCenterFragment) getParentFragment()).setTabText(mType, orderListBean.getTotal());
//                    }
//
//                    checkNoMoreData(orderListBean);
//                    page++;

                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
                });
    }

    private void checkNoMoreData(OrderListBean orderListBean) {
        if (PAGE_SIZE != orderListBean.getData().size()) {
            commentItemAdapter.loadMoreEnd();
        } else {
            commentItemAdapter.setEnableLoadMore(true);
        }
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            OrderListBean.Data item = commentItemAdapter.getItem(position);
            int operateType = 0;
            if (item != null && null != item.getProductOperateType()) {
                operateType = item.getProductOperateType().getOperateType();
            } else {
                ToastUtil.alertCenter(getContext(), "后台未提供判断参数");
                return;
            }
            switch (view.getId()) {
                case R.id.tv_immediately_comment:
                    //立即评价
                    // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
                    switch (operateType) {
                        case 0:
                            ((SupportFragment) getParentFragment()).start(CommentFragment.newInstance(item.getOrderCode(), item.getStoreId(), item.getOrders().get(0).getOrderDeliveryMethodId()));
                            break;
                        case 1:
                        case 2:
                        case 3:
                        case 4:
                            ((SupportFragment) getParentFragment()).start(PlatformCommentFragment.newInstance(item.getOrderCode(), item.getStoreId(), operateType));
                            break;
                    }
                    break;
                case R.id.tv_add_comment:
                    //追评

                    ((SupportFragment) getParentFragment()).start(AddToCommentFragment.newInstance(item.getOrderCode()));
                    break;
                case R.id.tv_shop_name:
                    goToShopDetail(operateType, item);
                    break;
                case R.id.tv_count:
                    gotoOrderDetail(item);
                    break;
            }
        };
    }

    /**
     * 跳转订单详情
     */
    private void gotoOrderDetail(OrderListBean.Data item) {
        int operateType = 0;
        if (item != null && null != item.getProductOperateType()) {
            operateType = item.getProductOperateType().getOperateType();
        } else {
            ToastUtil.alertCenter(getContext(), "后台未提供判断参数");
            return;
        }
        //跳转订单详情
        // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
        switch (operateType) {
            case 0:
            case 1:
            case 2:
            case 4:
                //由于订单详情里面那个接口不返回物流信息，这里需要判断一下，如果有，把查物流的code带过去
                final List<OrderListBean.Orders> ordersBeanList = item.getOrders();
                OrderListBean.Orders ordersBean = ordersBeanList.get(0);
                if (ordersBean.isOperationEnable(OrderListBean.Orders.OPERATIONS_LOGISTICS)) {
                    List<OrderListBean.PackageList> packageCodeList = ordersBean.getPackageList();
                    ArrayList<String> codeList = new ArrayList<>();
                    for (OrderListBean.PackageList packageList : packageCodeList) {
                        codeList.add(packageList.getPackageCode());
                    }
                    ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(item.getOrderCode(), codeList,isGroup));
                } else {
                    ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(item.getOrderCode(),isGroup));
                }
                break;
            case 3:
                if ("买单".equals(item.getProductOperateType().getIconText())) {
                    ((SupportFragment) getParentFragment()).start(PayBillOrderDetailFragment.newInstance(item.getOrderCode()));
                } else {
                    ((SupportFragment) getParentFragment()).start(ServiceOrderDetailFragment.newInstance(item.getOrderCode()));
                }
                break;
        }
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(int operateType, OrderListBean.Data detailInfo) {
        long storeId = detailInfo.getStoreId();
        boolean isInStore = detailInfo.getInStoreFlag() == 1;
        switch (operateType) {
            case 0: // 到家商家
                if (isInStore) {
                    if (detailInfo.getOrders() != null && !detailInfo.getOrders().isEmpty()) {
                        ((SupportFragment) getParentFragment()).start(ArrivalShopCmsFragment.getInstance(detailInfo.getOrders().get(0).getMerchantId(), storeId));
                    }
                } else {
                    ((SupportFragment) getParentFragment()).start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                }
                break;
            case 3: // 服务类商家
                ((SupportFragment) getParentFragment()).start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                ((SupportFragment) getParentFragment()).start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                ((SupportFragment) getParentFragment()).start(new GroupFragment());
                break;
        }
    }

    class CommentItemAdapter extends BaseQuickAdapter<OrderListBean.Data, BaseViewHolderExt> {

        public CommentItemAdapter(@Nullable List<OrderListBean.Data> data) {
            super(R.layout.comment_center_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Data item) {
            final List<OrderListBean.Orders> ordersBeanList = item.getOrders();
            //不知道为啥要有一个orders数组，取第一个吧
            OrderListBean.Orders ordersBean = ordersBeanList.get(0);
            List<OrderListBean.Items> goodsBeanList = ordersBean.getItems();
            if (goodsBeanList == null && goodsBeanList.isEmpty()) {
                return;
            }

            final OrderListBean.Items goodsInfo = goodsBeanList.get(0);
            final List<OrderListBean.Items> targetImgList = goodsBeanList.subList(0, Math.min(3, goodsBeanList.size()));

            final boolean isPickup = "快递物流".equals(ordersBean.getOrderDeliveryMethod());// 是否自提

            RecyclerView mGoodsListRV = helper.getView(R.id.rv_goods_list);
            if (mGoodsListRV.getItemDecorationCount() == 0) {
                mGoodsListRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                        .colorResId(R.color.transparent)
                        .sizeResId(R.dimen.dp_10)
                        .build());
            }
            mGoodsListRV.setAdapter(new GoodsImgItemAdapter(targetImgList));

            //设置店铺名称和标签
            if (item.getProductOperateType() != null) {
                SpanUtils.setGoodsName(getContext(), helper.getView(R.id.tv_shop_name), item.getProductOperateType().getIconText(), item.getStoreName());
            } else {
                helper.setText(R.id.tv_shop_name, item.getStoreName());
            }

            helper.setText(R.id.tv_order_desc, goodsInfo.getProductCname())
                    .setText(R.id.tv_count, String.format("共%d件", ordersBean.getTotalProductNum()))
                    .setGone(R.id.ly_description, goodsBeanList.size() == 1)
                    .setVisible(R.id.tv_immediately_comment, "1070".equals(status))
                    .addOnClickListener(
                            R.id.tv_immediately_comment,
                            R.id.tv_add_comment,
                            R.id.tv_shop_name,
                            R.id.tv_count
                    );

            if ("10000".equals(status)) {
                if (!TextUtils.isEmpty(item.getOrders().get(0).getExtField2())) {
                    helper.setGone(R.id.tv_add_comment, item.getOrders().get(0).getExtField2().equals("10"));
                } else {
                    helper.setGone(R.id.tv_add_comment, false);
                }
            } else {
                helper.setGone(R.id.tv_add_comment, false);
            }
        }

        @Override
        public void onViewAttachedToWindow(@NonNull BaseViewHolderExt holder) {
            super.onViewAttachedToWindow(holder);
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull BaseViewHolderExt holder) {
            super.onViewDetachedFromWindow(holder);

            TimerWidget mPaymentTimeoutLy = holder.getView(R.id.ly_payment_timeout);
            if (mPaymentTimeoutLy != null) {
                mPaymentTimeoutLy.stop();
            }
        }
    }

    class GoodsImgItemAdapter extends BaseQuickAdapter<OrderListBean.Items, BaseViewHolderExt> {
        public GoodsImgItemAdapter(@Nullable List<OrderListBean.Items> data) {
            super(R.layout.fragment_order_list_img_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Items item) {
            helper.loadImage(R.id.iv_picture, getContext(), item.getProductPicPath());
        }
    }

}
