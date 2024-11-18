package com.yijiago.ecstore.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesBean;
import com.yijiago.ecstore.popup.AfterSalesLogisticsTracePopup;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.LogisticsFillPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 订单关联售后列表
 */
public class OrderRelationAfterSalesListFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    String orderCode;
    OrderItemAdapter mOrderItemAdapter;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;
    @BindView(R.id.rv_order_list)
    RecyclerView mOrderListRV;
    @BindView(R.id.ly_order_relation_sales)
    RelativeLayout ly_order_relation_sales;
    @BindView(R.id.tv_order_relation_sales)
    TextView tv_order_relation_sales;

    public static OrderRelationAfterSalesListFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);

        OrderRelationAfterSalesListFragment fragment = new OrderRelationAfterSalesListFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:

                pop();
                break;
        }
    }

    //手动刷新
    public void autoRefresh() {
        //回到第一项
        mOrderListRV.scrollToPosition(0);
        if (mRefreshLy != null) {
            mRefreshLy.autoRefresh();
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.order_after_sales;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        orderCode = getArguments().getString(EXTRA_ORDER_CODE);

        ly_order_relation_sales.setVisibility(View.VISIBLE);

        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            getOrderRefundListByType(false, false);
        });

        mOrderItemAdapter = new OrderItemAdapter(null);
        mOrderItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
        mOrderItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mOrderItemAdapter.setEnableLoadMore(false);
        mOrderItemAdapter.setPreLoadNumber(3);
        mOrderItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());

        mOrderListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_6)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        mOrderListRV.setAdapter(mOrderItemAdapter);

        getOrderRefundListByType(true, false);
    }

    public String zHuan(double f) {
        DecimalFormat df = new DecimalFormat("#.00");
        return df.format(f);

    }

    public String zHuan(String f) {
        if (!TextUtils.isEmpty(f)) {
            DecimalFormat format = new DecimalFormat("0.00");
            String a = format.format(new BigDecimal(f));
            return a;
        }
        return "";
    }

    @SuppressLint("CheckResult")
    private void getOrderRefundListByType(boolean loading, boolean isLoadMore) {
        if (loading) {
            showLoading();
        }

        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("orderCode", orderCode);
        options.put("limit", "99");
        options.put("page", 1);
        options.put("filters", filters);
        options.put("platformId", "3");

        RetrofitClient.getInstance().getNewApiService()
                .soReturnList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    mRefreshLy.finishRefresh();

                    if (result != null && result.getData() != null) {
                        final List<AfterSalesBean.Data> afterData = result.getData();
                        mOrderItemAdapter.setNewData(afterData);

                        tv_order_relation_sales.setText("订单号：" + orderCode + "  共有" + afterData.size() + "笔退款/售后记录");
                    }

                }, throwable -> {
                    hideLoading();
                    mRefreshLy.finishRefresh();
                    showToast(throwable.getMessage());
                });

    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            final AfterSalesBean.Data item = mOrderItemAdapter.getItem(position);

            switch (view.getId()) {
                case R.id.ly_order_item:

                    /*start(new YJGWebFragment.Builder()
                            .setUrl(String.format(Constant.web.URL_REFUND_DETAIL, item.getAftersales_bn()))
                            .build());*/
                    break;
                case R.id.tv_shop_name:
                    break;

                case R.id.btn_apply_cancel:
                    showCancelPrompt(position, item);
                    break;
                case R.id.btn_delivery:

                    Intent intent = new Intent(this.getActivity(), LogisticsFillPopup.class);
                    intent.putExtra("merchantId", item.getMerchantId());
                    intent.putExtra("returnCode", item.getReturnCode());
                    startActivity(intent);

                    break;
                case R.id.btn_logistics_track:
                    String consigneeMobile = item.getConsigneeMobile();
                    AfterSalesLogisticsTracePopup afterSalesLogisticsTracePopup = new AfterSalesLogisticsTracePopup(getContext(), this, item.getReturnCode(),
                            item.getLogisticsCompany(), item.getLogisticsCompanyId(), item.getReturnProduct().get(0).getProductPicPath(), item.getSendBackStatusStr(), "", consigneeMobile);
                    afterSalesLogisticsTracePopup.showPopupWindow();
                    break;
                case R.id.btn_contract_service:
                case R.id.btn_to_complain:
                    if (item.getTelPhones() != null) {
                        if (TextUtils.isEmpty(item.getCsTekGroupId()) && item.getTelPhones().size() == 1) {
                            doContractService(item.getTelPhones().get(0));
                            break;
                        }

                        if (!TextUtils.isEmpty(item.getCsTekGroupId())) {
                            ContactPopup contactPopup = new ContactPopup(getContext(), this, item.getCsTekGroupId(), item.getTelPhones());
                            contactPopup.showPopupWindow();
                            break;
                        }

                        if (item.getTelPhones().size() > 1) {
                            ContactPopup contactPopup = new ContactPopup(getContext(), this, item.getCsTekGroupId(), item.getTelPhones());
                            contactPopup.showPopupWindow();
                            break;
                        }
                    }

                    break;
                case R.id.ly_item:
                    //判断是去退款详情还是售后详情
                    if (item.getType() == 1 || item.getType() == 5) {
                        start(RefundDetailFragment.newInstance(item.getReturnCode()));
                    } else {
                        start(AfterSalesDetailFragment.newInstance(item.getReturnCode()));
                    }
                    break;
            }
        };
    }

    @SuppressLint("CheckResult")
    private void showCancelPrompt(int position, AfterSalesBean.Data item) {
        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("确定要取消申请吗？");
        promptPopup.withConfirmClick(v -> {

            showLoading();

            RetrofitClient.getInstance()
                    .getNewApiService()
                    .cancelReturn(item.getId(), "0")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        hideLoading();
                        if (result.isSuccessful()) {
                            //取消成功，刷新
                            autoRefresh();
                        }
                    }, throwable -> {
                        hideLoading();

                        showToast(throwable.getMessage());
                    });
        }, true);
        promptPopup.showPopupWindow();
    }

    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现商家联系方式");
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + tel);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(v -> {
            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(getView(), "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();

            Dexter.withActivity(getActivity())
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);

                            AppUtil.makeSafePhoneCall(getContext(), tel);
                        }
                    }, snackbarOnDeniedPermissionListener))
                    .check();
        }, true);
        promptPopup.showPopupWindow();
    }

    class GoodsImgItemAdapter extends BaseQuickAdapter<AfterSalesBean.ReturnProduct, BaseViewHolderExt> {
        public GoodsImgItemAdapter(@Nullable List<AfterSalesBean.ReturnProduct> data) {
            super(R.layout.fragment_order_list_img_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AfterSalesBean.ReturnProduct item) {
            helper.loadImage(R.id.iv_picture, getContext(), item.getProductPicPath(), 20);
        }
    }

    public class OrderItemAdapter extends BaseQuickAdapter<AfterSalesBean.Data, BaseViewHolderExt> {

        public OrderItemAdapter(@Nullable List<AfterSalesBean.Data> data) {
            super(R.layout.fragment_order_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AfterSalesBean.Data item) {
            final List<AfterSalesBean.ReturnProduct> pic = item.getReturnProduct();
            final AfterSalesBean.ReturnProduct picBean = pic.get(0);
            final List<AfterSalesBean.ReturnProduct> targetImgs = pic.subList(0, Math.min(3, pic.size()));
            final boolean isPickup = "0".equals(item.getIsPickUp());// 是否自提

            RecyclerView mGoodsListRV = helper.getView(R.id.rv_goods_list);
            if (mGoodsListRV.getItemDecorationCount() == 0) {
                mGoodsListRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                        .colorResId(R.color.transparent)
                        .sizeResId(R.dimen.dp_10)
                        .showLastDivider()
                        .build());
            }
            mGoodsListRV.setAdapter(new GoodsImgItemAdapter(targetImgs));

            helper.setGone(R.id.shop_type, false);
            helper.setGone(R.id.iv_next_icon, false);

            helper.setGone(R.id.ly_description, targetImgs.size() <= 1);

            helper.setText(R.id.tv_shop_name, "退款单号:" + item.getReturnCode())
                    .setText(R.id.tv_order_state, item.getReturnStatusStr())
                    .setText(R.id.tv_order_desc, picBean.getProductCname())
                    .setText(R.id.tv_amount, "￥" + zHuan(item.getReturnTotalAmount()))
                    .setText(R.id.tv_count, String.format("共%d件", item.getTotalReturnProductNum()))
                    //.setText(R.id.tv_order_no, String.format("订单号：%s", item.getReturnCode()))
                    .setText(R.id.tv_zfje_tips, "退款金额:")
                    .setGone(R.id.btn_contract_service, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_CONTRACT_SERVICE))
                    .setGone(R.id.btn_apply_cancel, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_APPLY_AFTER_CANCEL))
                    .setGone(R.id.btn_logistics_track, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_LOGISTICS))
                    .setGone(R.id.btn_delivery, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_FILL_LOGISTICS_NUM))
                    .setGone(R.id.btn_to_complain, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_COMPLAIN))

                    .addOnClickListener(
                            R.id.ly_order_item,
                            R.id.tv_shop_name,
                            R.id.btn_contract_service,
                            R.id.btn_apply_cancel,
                            R.id.btn_logistics_track,
                            R.id.btn_to_complain,
                            R.id.btn_delivery,
                            R.id.ly_item
                    );
            //最后一行还有待支付时间？如果有的话，还不能只判断按钮来决定是否隐藏，待处理
            //没有按钮时，返回的是"0"
            helper.setGone(R.id.order_item_bottom, !"0".equals(item.getStrButton()));
        }

    }


}
