package com.yijiago.ecstore.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.event.OrderEvent;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesBean;
import com.yijiago.ecstore.order.aftersales.bean.GroupSalesBean;
import com.yijiago.ecstore.order.myorder.bean.ExtFieldBean;
import com.yijiago.ecstore.order.platform.fragment.DoorToPickup;
import com.yijiago.ecstore.order.platform.fragment.HomeVisitDetails;
import com.yijiago.ecstore.popup.AfterSalesLogisticsTracePopup;
import com.yijiago.ecstore.popup.ContactPopup;
import com.yijiago.ecstore.popup.LogisticsFillPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * 售后列表
 */
public class AfterSalesListFragment extends BaseFragment {

    static final int PAGE_SIZE = 10;
    public static final String EXTRA_IS_GROUP = "isGroup";
    int page = 1;

    OrderItemAdapter mOrderItemAdapter;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_order_list)
    RecyclerView mOrderListRV;

    boolean isGroup;

    public static SupportFragment newInstance(Boolean isGroup) {
        AfterSalesListFragment fragment = new AfterSalesListFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean(EXTRA_IS_GROUP, isGroup);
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onOrderEvent(OrderEvent event) {
        if (mOrderItemAdapter != null) {
            autoRefresh();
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

        isGroup = getArguments().getBoolean(EXTRA_IS_GROUP, false);

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            page = 1;

            getOrderRefundListByType(false, false);
        });

        mOrderItemAdapter = new OrderItemAdapter(null);
        mOrderItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));
        mOrderItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mOrderItemAdapter.setEnableLoadMore(false);
        mOrderItemAdapter.setPreLoadNumber(3);
        mOrderItemAdapter.setOnLoadMoreListener(() -> {
            getOrderRefundListByType(false, true);
        });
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

    /**
     * 请求售后列表
     *
     * @param loading    是否加载loading 动画
     * @param isLoadMore 是否加载更多
     */
    @SuppressLint("CheckResult")
    private void getOrderRefundListByType(boolean loading, boolean isLoadMore) {
        if (loading) {
            DialogUtil.showYJGLoadingDialog(getContext());
        }

        Map<String, Object> options = new HashMap<>();
        options.put("limit", "10");
        options.put("page", page);
        options.put("platformId", "3");
        GroupSalesBean groupSalesBean = new GroupSalesBean();
        groupSalesBean.setOrderSource(17);
        if (isGroup) {
            options.put("filters", groupSalesBean);
        }

        RetrofitClient.getInstance().getNewApiService()
                .soReturnList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    DialogUtil.dismissYJGLoadingDialog();
                    mRefreshLy.finishRefresh();
                    if (isLoadMore) {
                        mOrderItemAdapter.loadMoreComplete();
                    }

                    if (result != null && result.getData() != null) {

                        final List<AfterSalesBean.Data> afterData = result.getData();

                        if (isLoadMore) {
                            mOrderItemAdapter.addData(afterData);
                        } else {
                            mOrderItemAdapter.setNewData(afterData);
                        }

                        if (afterData.size() == PAGE_SIZE) {
                            page++;
                            mOrderItemAdapter.setEnableLoadMore(true);
                        } else {
                            mOrderItemAdapter.loadMoreEnd();
                        }
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    mRefreshLy.finishRefresh();
                    if (isLoadMore) {
                        mOrderItemAdapter.loadMoreFail();
                    }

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
                    //店铺详情
                    if(item.getOrderSource() == 6){
                        return;
                    }
                    goToShopDetail(item);
                    break;

                case R.id.btn_apply_cancel:
                    //取消售后
                    showCancelPrompt(position, item);
                    break;
                case R.id.btn_delivery:
                    //填写物流信息
                    Intent intent = new Intent(this.getActivity(), LogisticsFillPopup.class);
                    intent.putExtra("merchantId", item.getMerchantId());
                    intent.putExtra("returnCode", item.getReturnCode());
                    startActivity(intent);
                    break;
                case R.id.btn_choose_door_method:
                    //选择退货方式
                    start(DoorToPickup.newInstance(item.getOrderCode(), item.getMerchantId()+"", item.getReturnCode()));
                    break;
                case R.id.btn_waiting_for_doorstep:
                    //等待上门取件
                    start(HomeVisitDetails.newInstance(item.getReturnProduct().get(0).getReturnId()));
                    break;
                case R.id.btn_logistics_track:
                    //查询物流信息
                    String consigneeMobile = item.getConsigneeMobile();
                    AfterSalesLogisticsTracePopup afterSalesLogisticsTracePopup = new AfterSalesLogisticsTracePopup(getContext(), this, item.getCourierNumber(),
                            item.getLogisticsCompany(), item.getLogisticsCompanyId(), item.getReturnProduct().get(0).getProductPicPath(), item.getSendBackStatusStr(), item.getReturnProduct().get(0).getReturnId(), consigneeMobile);
                    afterSalesLogisticsTracePopup.showPopupWindow();
                    break;
                case R.id.btn_contract_service:
                case R.id.btn_to_complain:
                    //联系商家或者客服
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
                    try {
                        if (item.getType() == 1 || item.getType() == 5) {
                            start(RefundDetailFragment.newInstance(item.getReturnCode(), item.getCourierNumber(),
                                    item.getLogisticsCompany(), item.getLogisticsCompanyId(), item.getReturnProduct().get(0).getProductPicPath(), item.getSendBackStatusStr()));
                        } else {
                            start(AfterSalesDetailFragment.newInstance(item.getReturnCode(), item.getCourierNumber(),
                                    item.getLogisticsCompany(), item.getLogisticsCompanyId(), item.getReturnProduct().get(0).getProductPicPath(), item.getSendBackStatusStr()
                                    , item.getInStoreFlag()));
                        }
                    } catch (Exception e) {
                        ToastUtil.alert(getContext(), "该订单异常！");
                    }

                    break;
            }
        };
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(AfterSalesBean.Data item) {
        int operateType = item.getProductOperateType().getOperateType();
        long storeId = item.getStoreId();
        boolean isInStore = item.getInStoreFlag() == 1;
        switch (operateType) {
            case 0: // 到家商家
                if (isInStore) {
                    start(ArrivalShopCmsFragment.getInstance(item.getMerchantId(), storeId));
                } else {
                    start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                }
                break;
            case 3: // 服务类商家
                start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                start(new GroupFragment());
                break;
        }
    }

    /**
     * 取消售后
     *
     * @param item
     */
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
            super(R.layout.fragment_order_list_img_item2, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AfterSalesBean.ReturnProduct item) {
            helper.loadImage(R.id.iv_picture, getContext(), item.getProductPicPath(), 20);
        }
    }

    public class OrderItemAdapter extends BaseQuickAdapter<AfterSalesBean.Data, BaseViewHolderExt> {

        List<ExtFieldBean> tipsList = new ArrayList<>();
        private float sumAll;

        public OrderItemAdapter(@Nullable List<AfterSalesBean.Data> data) {
            super(R.layout.fragment_order_list_item_points, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, AfterSalesBean.Data item) {

            try {


                final List<AfterSalesBean.ReturnProduct> pic = item.getReturnProduct();
                List<AfterSalesBean.ReturnProduct> targetImgs = new ArrayList<>();
                AfterSalesBean.ReturnProduct picBean = null;
                if (pic.size() != 0) {
                    picBean = pic.get(0);
                    targetImgs = pic.subList(0, Math.min(3, pic.size()));
                }

                final boolean isPickup = "0".equals(item.getIsPickUp());// 是否自提


                RecyclerView mGoodsListRV = helper.getView(R.id.rv_goods_list);

                RecyclerView rv_consume_promise_list = helper.getView(R.id.rv_consume_promise_list);

//            if (!TextUtils.isEmpty(item.getReturnProduct().get(0).getExtField2())) {

//                tips = goodsInfo.getExtField2().replace("[", "");
//                tips = tips.replace("]", "");
//
//                String[] tipsArr = tips.split(",");
//
//                tipsList.addAll(Arrays.asList(tipsArr));
//                tipsList.clear();

                try {
                    tipsList = new Gson().fromJson(item.getReturnProduct().get(0).getExtField2(), new TypeToken<List<ExtFieldBean>>() {
                    }.getType());
//                    rv_consume_promise_list.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    tipsList = new ArrayList<>();
//                    rv_consume_promise_list.setVisibility(View.GONE);

//                    List<String> strList = new ArrayList<>();
//                    strList = new Gson().fromJson(goodsInfo.getExtField2(), ArrayList.class);
//                    for (int i = 0; i < strList.size(); i++) {
//                        ExtFieldBean bean = new ExtFieldBean();
//                        bean.title = strList.get(i);
//                        bean.url = "";
//                        tipsList.add(bean);
//                    }

                }


//            } else {
//                rv_consume_promise_list.setVisibility(View.GONE);
//            }

                if (mGoodsListRV.getItemDecorationCount() == 0) {
                    mGoodsListRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                            .colorResId(R.color.transparent)
                            .sizeResId(R.dimen.dp_10)
                            .showLastDivider()
                            .build());
                }
                mGoodsListRV.setAdapter(new GoodsImgItemAdapter(targetImgs));
                rv_consume_promise_list.setAdapter(new TipsItemAdapter(tipsList));

                helper.setGone(R.id.ly_description, targetImgs.size() == 1);
//            helper.setGone(R.id.rv_consume_promise_list, targetImgs.size() <= 1);

                helper.setText(R.id.tv_shop_name, item.getStoreName())
                        .setText(R.id.tv_order_state, item.getReturnStatusStr())
                        .setText(R.id.tv_order_desc, picBean == null ? "" : picBean.getProductCname())
                        .setText(R.id.tv_sale_price, picBean == null ? "" : getPrice("¥" + PriceUtils.zHuan2String(picBean.getProductPriceSale())))
                        .setText(R.id.tv_count, String.format("x%d", item.getTotalReturnProductNum()))
//                    .setText(R.id.tv_standards_desc, item.getStandard())
                        //.setText(R.id.tv_order_no, String.format("订单号：%s", item.getReturnCode()))
                        .setGone(R.id.btn_contract_service, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_CONTRACT_SERVICE))
                        .setGone(R.id.btn_apply_cancel, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_APPLY_AFTER_CANCEL))
                        .setGone(R.id.btn_logistics_track, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_LOGISTICS))
                        .setGone(R.id.btn_delivery, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_FILL_LOGISTICS_NUM))
                        .setGone(R.id.btn_to_complain, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_COMPLAIN))
                        .setGone(R.id.btn_choose_door_method, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_CHOOSE_DOOR_METHOD))
                        .setGone(R.id.btn_waiting_for_doorstep, item.isOperationEnable(AfterSalesBean.Data.OPERATIONS_WAITING_FOR_DOORSTEP))

                        .addOnClickListener(
                                R.id.ly_order_item,
                                R.id.tv_shop_name,
                                R.id.btn_contract_service,
                                R.id.btn_apply_cancel,
                                R.id.btn_logistics_track,
                                R.id.btn_to_complain,
                                R.id.btn_delivery,
                                R.id.btn_choose_door_method,
                                R.id.btn_waiting_for_doorstep,
                                R.id.ly_item
                        );
                //最后一行还有待支付时间？如果有的话，还不能只判断按钮来决定是否隐藏，待处理
                //没有按钮时，返回的是"0"
                helper.setGone(R.id.order_item_bottom, item.getStrButton() != null);


                StateButton shop_type = helper.getView(R.id.shop_type);
                StateButton shop_type_points = helper.getView(R.id.shop_type_points);
                if (item.getProductOperateType() != null) {
                    if (item.getProductOperateType().getBgColor().contains("#")) {
                        shop_type.setNormalBackgroundColor(ColorUtil.hex2Int(item.getProductOperateType().getBgColor()
                                , getContext().getResources().getColor(R.color.color_f7f7f7)));
                    } else {
                        shop_type.setNormalBackgroundColor(ColorUtil.hex2Int("#" + item.getProductOperateType().getBgColor()
                                , getContext().getResources().getColor(R.color.color_f7f7f7)));
                    }


                    if (item.getProductOperateType().getFontColor().contains("#")) {
                        shop_type.setNormalTextColor(ColorUtil.hex2Int(item.getProductOperateType().getFontColor()
                                , getContext().getResources().getColor(R.color.color_f7f7f7)));
                    } else {
                        shop_type.setNormalTextColor(ColorUtil.hex2Int("#" + item.getProductOperateType().getFontColor()
                                , getContext().getResources().getColor(R.color.color_f7f7f7)));
                    }

//                    shop_type.setText(item.getProductOperateType().getIconText());
                    if (item.getProductOperateType().getIconText() != null && !item.getProductOperateType().getIconText().isEmpty()) {
                        shop_type.setVisibility(View.VISIBLE);
                        shop_type.setText(item.getProductOperateType().getIconText());
                    } else {
                        shop_type.setVisibility(View.GONE);
                    }
                    if ("买单".equals(item.getProductOperateType().getIconText())) {
                        shop_type.setNormalBackgroundColor(ColorUtil.hex2Int("#AE5DA1"
                                , Color.parseColor("#f7f7f7")));
                    }
                }

                if(item.getOrderSource() == 6){
                    shop_type_points.setVisibility(View.VISIBLE);
                    shop_type.setVisibility(View.GONE);
                    shop_type_points.setBackgroundResource(R.mipmap.integrate_label_icon);
                } else {
                    shop_type_points.setVisibility(View.GONE);
                    shop_type.setVisibility(View.VISIBLE);
                }

                helper.setGone(R.id.iv_next_icon, item.getOrderSource() != 6);

                if (item.getProductOperateType().getOperateType() != 3 || tipsList.isEmpty()) {
                    rv_consume_promise_list.setVisibility(View.GONE);
                    helper.setVisible(R.id.tv_standards_desc, true);
                } else {
                    rv_consume_promise_list.setVisibility(View.VISIBLE);
                    helper.setGone(R.id.tv_standards_desc, false);
                }

//                SpannableString span = StringUtil.changTVsize("￥" + zHuan(item.getApplyReturnAmount()+item.getActualReturnPackagingFee()), 0.7f);
                helper.setText(R.id.tv_amount, getPrice("¥" + PriceUtils.zHuan2String(item.getReturnTotalAmount())));

                helper.setGone(R.id.tv_count, item.getOrderSource() != 6);
                if(item.getOrderSource() == 6){
                    double doubleValue = 0;
                    try {
                        String returnTotalAmount = item.getReturnTotalAmount();
                        doubleValue = Double.parseDouble(returnTotalAmount);
                        // 使用转换后的double值
                    } catch (NumberFormatException e) {
                        // 处理转换错误
                    }
                    helper.setText(R.id.tv_sale_price, String.format("数量：%d", item.getTotalReturnProductNum()));
                    helper.setText(R.id.tv_amount, PriceUtils.zHuan2(item.getTotalPricePoint())+"积分"+ (doubleValue != 0 ? "+" + PriceUtils.zHuan2String(item.getReturnTotalAmount()) +"元" : ""));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        }else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

    class TipsItemAdapter extends BaseQuickAdapter<ExtFieldBean, BaseViewHolderExt> {
        public TipsItemAdapter(@Nullable List<ExtFieldBean> data) {
            super(R.layout.service_order_detail_goods_promise_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ExtFieldBean item) {
            helper.setText(R.id.tv_promise_desc, item.getTitle());
            helper.loadImage(R.id.iv_promise_logo, getContext(), item.getUrl());
        }
    }

}
