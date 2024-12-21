package cn.walmart.app.order.myorder.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.ArrayMap;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.blankj.utilcode.util.ObjectUtils;
import com.bumptech.glide.Glide;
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
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.tencent.mm.opensdk.modelmsg.WXMediaMessage;
import com.tencent.mm.opensdk.modelmsg.WXWebpageObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.baseadapter.BaseViewHolder;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.event.MainTabSelectEvent;
import cn.walmart.app.event.OrderEvent;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.order.aftersales.fragment.AfterSalesDetailFragment;
import cn.walmart.app.order.aftersales.fragment.ApplyAfterSaleFragment;
import cn.walmart.app.order.aftersales.fragment.ApplyRefundFragment;
import cn.walmart.app.order.aftersales.fragment.ApplySaleListsFragment;
import cn.walmart.app.order.aftersales.fragment.ChooseAfterSalesFragment;
import cn.walmart.app.order.aftersales.fragment.OrderRelationAfterSalesListFragment;
import cn.walmart.app.order.aftersales.fragment.RefundDetailFragment;
import cn.walmart.app.order.myorder.OrderAdapter;
import cn.walmart.app.order.myorder.OrderViewModel;
import cn.walmart.app.order.myorder.TipsClass;
import cn.walmart.app.order.myorder.bean.ExtFieldBean;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.order.myorder.bean.OrderListBean;
import cn.walmart.app.order.myorder.bean.OrderListEntity;
import cn.walmart.app.order.myorder.bean.OrderReq;
import cn.walmart.app.order.platform.bean.CancelOrderReason;
import cn.walmart.app.order.platform.bean.ReturnAgainCartDataBean;
import cn.walmart.app.order.platform.dialog.CancelOrderReasonDialog;
import cn.walmart.app.order.platform.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.pay.model.PayGatewayInfo;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.usercenter.fragment.Invoicing.InvoicingNewFragment;
import cn.walmart.app.platform.usercenter.fragment.Invoicing.LookInvoiceFragment;
import cn.walmart.app.platform.usercenter.fragment.ToEvaluateShopFragment;
import cn.walmart.app.popup.LogisticsTracePopup;
import cn.walmart.app.popup.PaymentPopup;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.timber.TimerWidget;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.widget.view.CartEmptyView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * @author : DuZiHao
 * @version : 1.0
 * @date : 2021/7/15 1:47
 * @description : 我的订单 - 数据列表 ( 订单列表 )
 */
public class OrderListFragment extends BaseFragment {

    public static final String EXTRA_TRADE_TYPE = "orderTradeType";
    public static final String EXTRA_IS_GROUP = "isGroup";

    String orderTradeType;
    boolean isGroup;

    PaymentPopup mPaymentPopup;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_order_list)
    RecyclerView mOrderListRV;
    @BindView(R.id.networkErrorLayout)
    RelativeLayout networkErrorLayout;

    @BindView(R.id.retry)
    TextView retry;
    private String payOrder;

    private OrderAdapter mAdapter = new OrderAdapter();
    private OrderViewModel viewModel;
    private OrderReq params = new OrderReq();


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onOrderEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.TYPE_UPDATE_DATA) {
            if (mPaymentPopup != null && mPaymentPopup.isShowing()) {
                mPaymentPopup.dismiss();
            }
            params.firstPage();
            params.setOrderStatus(orderTradeType);
            getOrderList(true);
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_order_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        Log.i("OrderViewModel", "onSupportVisible");

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        TipsClass.position = 0;
    }
    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        Log.i("OrderViewModel", "onLazyInitViewExt");
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        orderTradeType = getArguments().getString(EXTRA_TRADE_TYPE);
        isGroup = getArguments().getBoolean(EXTRA_IS_GROUP);

        params.firstPage();
        params.setOrderStatus(orderTradeType);
        getOrderList(true);

        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setEnableLoadMore(true);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            params.firstPage();
            mRefreshLy.setEnableLoadMore(true);
            getOrderList(false);
        });
        YJGEmptyView yjgEmptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER_GO);
        mAdapter.setEmptyView(yjgEmptyView);
        mAdapter.setLoadMoreView(new YJGLoadMoreView());
        mAdapter.setEnableLoadMore(true);
        mAdapter.setUpFetchEnable(true);

        retry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d("===重新加载==","===");
                params.nextPage();
                mRefreshLy.setEnableLoadMore(true);
                getOrderList(false);
            }
        });
        mRefreshLy.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(RefreshLayout refreshLayout) {
                params.nextPage();
                getOrderList(false);
            }
        });
        mAdapter.setOnLoadMoreListener(() -> {
            params.nextPage();
            getOrderList(false);
        });
        yjgEmptyView.setEmptyActionText("去逛逛");
        yjgEmptyView.setEmptyActionBg(Color.parseColor("#FFFFFF"));
        yjgEmptyView.setEmptyActionStroke(Color.parseColor("#ffc9cdcf"));
        yjgEmptyView.setEmptyActionTextColor(Color.parseColor("#111314"));
        yjgEmptyView.setEmptyActionBgSe(Color.parseColor("#FFFFFF"));
        yjgEmptyView.setEmptyActionStrokeSe(Color.parseColor("#ffc9cdcf"));
        yjgEmptyView.setEmptyActionTextColorSe(Color.parseColor("#111314"));
        yjgEmptyView.setEmptyActionListener(view -> {
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_HOME));
            ((SupportFragment) getParentFragment()).popTo(MainFragment.class, false);
        });
        mAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            // TODO 进入订单详情
            String orderId = mAdapter.getItem(i).orderCode;
            ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(orderId, false));

        });
        mAdapter.setOnActionListener(new OrderAdapter.OnActionListener() {
            @Override
            public void goPay(OrderListEntity item, int position) {
                if (!TextUtils.isEmpty(item.parentOrderCode) && !item.parentOrderCode.equals("0")) {
                    if (item.orderStatus == 1010) {
                        getGoodList(item.parentOrderCode, true);//合并支付
                    } else {
                        showPaymentPopup(item.orderCode, item.paymentAmount, true);
                    }
                } else {

                    showPaymentPopup(item.orderCode, item.paymentAmount, true);
                }
            }

            @Override
            public void goMakeInvoice(OrderListEntity item, int position,boolean iszaiciOpeng) {
                if(iszaiciOpeng){
                    ((SupportFragment) getParentFragment()).start(InvoicingNewFragment.newInstance(item.orderCode, "2"));
                }else {
                    ((SupportFragment) getParentFragment()).start(InvoicingNewFragment.newInstance(item.orderCode, "1"));
                }

            }

            @Override
            public void buyAgain(OrderListEntity item, int position) {
                getCartAgainPay((item.orderCode));
            }

            @Override
            public void onCommon(OrderListEntity item, int position) {//去评价
//                String orderId = item.orderCode;
                String orderId = mAdapter.getItem(position).orderCode;
                ((SupportFragment) getParentFragment()).start(ToEvaluateShopFragment.newInstance(orderId, item.storeId + ""));

            }

            @Override
            public void onCancel(OrderListEntity item, int position) {
//                cancelOrder(item.orderCode, true);
                if(!TextUtils.isEmpty(item.parentOrderCode)&&!item.parentOrderCode.equals("0")){
                    if(item.orderStatus==1010){
                        getGoodList(item.parentOrderCode,false);//合并取消
                    }else {
                        getCancelReason(item.orderCode,item.orderSource);
                    }
                }else {
                    getCancelReason(item.orderCode,item.orderSource);
                }
            }

            @Override
            public void onRemoveOrder(OrderListEntity item, int position) {
                doDeleteOrder(position,item.orderCode);

            }
            @Override
            public void onSHOrder(OrderListEntity item, int position) {//申请售后
                getmyorderdetailOrderCode(item.orderCode);

            }
            @Override
            public void onImageClick(int itempos) {
                String orderId = mAdapter.getItem(itempos).orderCode;
             ((SupportFragment) getParentFragment()).start(PlatformOrderDetailFragment.newInstance(orderId, false));
            }
            @Override
            public void onLookInvoiceClick(OrderListEntity item) {//查看开票
                ((SupportFragment) getParentFragment()).start(LookInvoiceFragment.newInstance(item.orderCode, ""));
            }
            @Override
            public void onOpenInvoiceClick(OrderListEntity item) {//再次开票
                ((SupportFragment) getParentFragment()).start(InvoicingNewFragment.newInstance(item.orderCode,"2"));
            }
            @Override
            public void onMoreIsShowDialog(int itempos) {
                Log.d("====itempos==",viewModel.orderList.getValue().size()+"=="+itempos+"===");

                for (int i=0;i< mAdapter.getData().size();i++){

                    if(itempos==i){
                        OrderListEntity itementiy=mAdapter.getData().get(i);

                        if(itementiy.isSelectMore()){
                            itementiy.setSelectMore(false);
                        }else {
                            itementiy.setSelectMore(true);
                        }
                    }else {
                        mAdapter.getData().get(i).setSelectMore(false);
                    }

                }
                mAdapter.notifyDataSetChanged();
            }
        });
        mOrderListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_6)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        mOrderListRV.setAdapter(mAdapter);

        viewModel.orderList.observe(getViewLifecycleOwner(), data -> {
            if (mRefreshLy != null) {
                mRefreshLy.finishRefresh();
                mRefreshLy.finishLoadMore();
            }
            networkErrorLayout.setVisibility(View.GONE);
            mOrderListRV.setVisibility(View.VISIBLE);
            if (params.getCurrentPage() == 1) {
                mAdapter.setNewData(data);
                return;
            }else {
                mAdapter.addData(data);
            }
            if(data.size()==0){
                mAdapter.loadMoreEnd();

            }
        });
        viewModel.firstPageSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success) {
                networkErrorLayout.setVisibility(View.GONE);
                mOrderListRV.setVisibility(View.VISIBLE);
            } else {
                networkErrorLayout.setVisibility(View.VISIBLE);
            }
        });

    }

    private List<ReturnAgainCartDataBean.DataDTO.ItemListDTO> itemListDts = new ArrayList<>();

    //再次购买
    private void getCartAgainPay(String orderCode) {
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        AddCartReq.AddressReq params = AddCartReq.createAddress();
        option.put("processType", "3");
        option.put("addAddress", params);
        option.put("businessType", "1");
        option.put("activityPlatform", "1");
        option.put("positioner", ShareInfo.getInstance().getPositioner());
        option.put("areaCode", params.cityCode);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnAgainUpdate(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==", result.data.itemList.size()+"==" +new Gson().toJson(result) );
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        if (result.data.itemList != null && result.data.itemList.size() > 0) {
                            itemListDts.clear();
                            itemListDts.addAll(result.data.itemList);
                            Log.d("=====result==", "=222=" + result.data.itemList.size());

                            ShowCarPayDialog(result.data.itemList);
                        } else {
                            ShowDialogShopNull();
                        }
                    } else {
                        ShowDialogShopNull();
                    }
                }, throwable -> {
                    hideLoading();
                    ShowDialogShopNull();
                    Log.e("=====resultgetMessage==", "=22=" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private PopupWindow popupWindowCard;
    private int isxuanzheShop;

    //再次购买
    private void ShowCarPayDialog(List<ReturnAgainCartDataBean.DataDTO.ItemListDTO> itemListDTOS){
        if(popupWindowCard!=null){
            if(popupWindowCard.isShowing()){
                return;
            }
        }
        isxuanzheShop=0;
        View inflateCard = View.inflate(getActivity(), R.layout.show_activity_carlayout, null);
        popupWindowCard = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
//        if(itemListDTOS.size()>=4){
        int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 520, getResources().getDisplayMetrics());
        popupWindowCard.setHeight(heightInPx);
//       }
//        LinearLayout.LayoutParams layoutParams=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,500);
        popupWindowCard.setFocusable(true);
        popupWindowCard.setOutsideTouchable(true);
        popupWindowCard.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        popupWindowCard.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.btn_close_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowCard.dismiss();
            }
        });
        RecyclerView recyclerView_shop=inflateCard.findViewById(R.id.recyclerView_shop);
        recyclerView_shop.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        ImageView checkbox_shopAll=inflateCard.findViewById(R.id.checkbox_shopAll);

        TextView tv_yixuanNum=inflateCard.findViewById(R.id.tv_yixuanNum);

        inflateCard.findViewById(R.id.btn_submit_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int image=0;
                for (int i=0;i<itemListDTOS.size();i++){
                    if(itemListDTOS.get(i).isCheckBox==1) {
                        image++;
                    }
                }
                if(image==0){
                    showToast("请选择加入购物车的商品");
                    return;
                }
                isIntentCat=true;
                addCart();
            }
        });
//        for (int i=0;i<itemListDTOS.size();i++){
//            if(itemListDTOS.get(i).status==1||itemListDTOS.get(i).status==3){
//                isxuanzheShop=isxuanzheShop+itemListDTOS.get(i).num;
////                isxuanzheShop+=isxuanzheShop;
//
//            }
//        }
        BaseRVAdapter baseRVAdapter1= new BaseRVAdapter(getActivity(),itemListDTOS) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.item_item_order_reason;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position2) {
                TextView tv_price_shop=holder.getTextView(R.id.tv_price_shop);
                SpannableString spanprice= StringUtil.changTVsize("￥" + itemListDTOS.get(position2).price, 0.9f);
                tv_price_shop.setText(spanprice);
                ImageView iv_picture_shop=holder.getImageView(R.id.iv_picture_shop);
                TextView tv_title_shop=holder.getTextView(R.id.tv_title_shop);
                TextView tv_count_shop=holder.getTextView(R.id.tv_count_shop);
                Glide.with(mContext)
                        .load(itemListDTOS.get(position2).picUrl)
                        .apply(GlideUtils.circleCrop(8))
                        .into(iv_picture_shop);
                tv_title_shop.setText(itemListDTOS.get(position2).chineseName);
                ImageView checkbox_shop=holder.getView(R.id.checkbox_shop);
                tv_count_shop.setText("x"+itemListDTOS.get(position2).num);
                TextView tv_shopstatus=holder.getTextView(R.id.tv_shopstatus);
                tv_shopstatus.setVisibility(View.VISIBLE);
                View view_mengceng=holder.getView(R.id.view_mengceng);
                switch (itemListDTOS.get(position2).status){//商品状态 1-正常，2-无货，3-库存紧张，4-失效
                    case 1:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=1;
                        }
                        checkbox_shop.setImageResource(R.drawable.ic_checked);
                        tv_shopstatus.setVisibility(View.GONE);
                        view_mengceng.setVisibility(View.GONE);
                        break;
                    case 2:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=2;
                        }
                        tv_shopstatus.setText("无货");
                        checkbox_shop.setImageResource(R.mipmap.pay_enabled_icon);
                        view_mengceng.setVisibility(View.VISIBLE);

                        break;
                    case 3:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=0;
                        }
                        tv_shopstatus.setText("库存紧张");
                        checkbox_shop.setImageResource(R.mipmap.icon_uncheck);
                        view_mengceng.setVisibility(View.GONE);

                        break;
                    case 4:
                        if(itemListDTOS.get(position2).isCheckBox==-1){
                            itemListDTOS.get(position2).isCheckBox=2;
                        }
                        tv_shopstatus.setText("已失效");
                        checkbox_shop.setImageResource(R.mipmap.pay_enabled_icon);
                        view_mengceng.setVisibility(View.VISIBLE);

                        break;
                }
                if(itemListDTOS.get(position2).isCheckBox==1){
                    isxuanzheShop++;
                    checkbox_shop.setImageResource(R.drawable.ic_checked);
                }else  if(itemListDTOS.get(position2).isCheckBox==0){
                    checkbox_shop.setImageResource(R.mipmap.icon_uncheck);
                    isxuanzheShop--;
                }else {
                    checkbox_shop.setImageResource(R.mipmap.pay_enabled_icon);
                }

                if(isxuanzheShop>0){
                    checkbox_shopAll.setSelected(true);
                    tv_yixuanNum.setText("已选"+isxuanzheShop+"件");
                }else {
                    checkbox_shopAll.setSelected(false);
                    tv_yixuanNum.setText("已选0件");
                }

                holder.getView(R.id.ll_itemOnclick).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(itemListDTOS.get(position2).status==4){
                            showToast("商品已失效");
                            itemListDTOS.get(position2).isCheckBox=2;
                            return;
                        }else if(itemListDTOS.get(position2).status==2){
                            showToast("商品库存不足");
                            itemListDTOS.get(position2).isCheckBox=2;
                            return;
                        }

                        if(itemListDTOS.get(position2).isCheckBox==1){
//                            isxuanzheShop=isxuanzheShop-itemListDTOS.get(position2).num;
                            isxuanzheShop=isxuanzheShop-1;
                            checkbox_shop.setImageResource(R.mipmap.icon_uncheck);
                            itemListDTOS.get(position2).isCheckBox=0;
                        }else if(itemListDTOS.get(position2).isCheckBox==0){
//                            isxuanzheShop=isxuanzheShop+itemListDTOS.get(position2).num;
                            isxuanzheShop=isxuanzheShop+1;
                            checkbox_shop.setImageResource(R.drawable.ic_checked);
                            itemListDTOS.get(position2).isCheckBox=1;
                        }
                        if(isxuanzheShop>0){
                            checkbox_shopAll.setSelected(true);
                            tv_yixuanNum.setText("已选"+isxuanzheShop+"件");
                        }else {
                            checkbox_shopAll.setSelected(false);
                            tv_yixuanNum.setText("已选0件");
                        }
                    }
                });
            }

        };
        inflateCard.findViewById(R.id.ll_allXZ).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isxuanzheShop=0;
                if(checkbox_shopAll.isSelected()){
                    checkbox_shopAll.setSelected(false);
                    for (int i=0;i<itemListDTOS.size();i++){
                        if(itemListDTOS.get(i).status==1){
                            itemListDTOS.get(i).isCheckBox=0;
                        }else if(itemListDTOS.get(i).status==3){
                            itemListDTOS.get(i).isCheckBox=0;
                        }else {
                            itemListDTOS.get(i).isCheckBox=2;
                        }
                    }

                }else {
                    checkbox_shopAll.setSelected(true);
                    for (int i=0;i<itemListDTOS.size();i++){
                        if(itemListDTOS.get(i).status==1){
                            itemListDTOS.get(i).isCheckBox=1;
                        }else if(itemListDTOS.get(i).status==3){
                            itemListDTOS.get(i).isCheckBox=0;
                        }else {
                            itemListDTOS.get(i).isCheckBox=2;
                        }
                    }

                }

                baseRVAdapter1.notifyDataSetChanged();
            }
        });

        recyclerView_shop.setAdapter(baseRVAdapter1);
        popupWindowCard.showAtLocation(getActivity().findViewById(R.id.ly_pull_refresh),
                Gravity.BOTTOM, 0, 0);

    }
    private PopupWindow popupWindowNull;
    private void ShowDialogShopNull(){
        if(popupWindowNull!=null){
            if(popupWindowNull.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_shopnullcen_carlayout, null);
        popupWindowNull = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowNull.setFocusable(true);
        popupWindowNull.setOutsideTouchable(true);
        popupWindowNull.setAnimationStyle(R.style.anim_popup_centerbar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        popupWindowNull.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.tv_goKuangKuang).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowNull.dismiss();
//                getActivity().getSupportFragmentManager().popBackStack();
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                ((SupportFragment) getParentFragment()).popTo(MainFragment.class,false);


            }
        });
        popupWindowNull.showAtLocation(getActivity().findViewById(R.id.ly_pull_refresh),
                Gravity.CENTER, 0, 0);
    }
    private boolean isIntentCat;
    public void addCart() {
        showLoading();
        AddCartReq params = AddCartReq.getParams();
        List<AddCartReq.GoodsReq> goodsReqList=new ArrayList<>();
        for (int i=0;i<itemListDts.size();i++){
            if(itemListDts.get(i).isCheckBox==1){
                AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(
                        0, itemListDts.get(i).num, itemListDts.get(i).storeMpId+""
                );
                goodsReqList.add(req);
            }
        }
        params.details =goodsReqList;
        params.positioner = ShareInfo.getInstance().getPositioner();
        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.isSuccess()){
                        if(isxuanzheShop>0){
                            showToast("已有"+isxuanzheShop+"件商品加入购物车");
                        }else {
                            showToast("已有"+isxuanzheShopAdd+"件商品加入购物车");

                        }
                        if(isIntentCat){//再次购买 加入购物车时跳转购物车
                            EventBus.getDefault().post(new TabBarEvent()
                                    .setPageType(TabBarEvent.PAGE_HOME)
                                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                                    .setIndex(MainFragment.TAB_INDEX_CART));
                            ((SupportFragment) getParentFragment()).popTo(MainFragment.class, false);

                        }
                        if(popupWindowCard!=null){
                            popupWindowCard.dismiss();
                        }
                    } else {
                        showToast(""+result.getMessage());
                    }

                }, throwable -> {
                    hideLoading();
                    showToast("加入购物车失败");
                    ToastUtil.alertCenter(this.requireContext(), throwable.getMessage());
                });
    }
    private void getReturnDetailByOrderCode(OrderListBean.Data item, SupportFragment parentFragment, int position, boolean isApply) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnDetailByOrderCode(item.getOrderCode())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result != null && result.getData() != null) {
                        int returnType = result.getData().getReturnType();
                        if (returnType == 0) {
                            if (isApply) {
                                // 申请退款
                                parentFragment.start(ApplyRefundFragment.newInstance(item.getOrderCode()));
                            } else {
                                // 申请售后
                                if (item.getOrderType() == 104) {
                                    if (item.getOrders().get(0).getItems().get(0).getType() == 40) {
                                        parentFragment.start(ApplyAfterSaleFragment.newInstance(item.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN, true));
                                    } else {
                                        parentFragment.start(ApplyAfterSaleFragment.newInstance(item.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN));
                                    }
                                } else {
                                    if (item.getProductOperateType().getOperateType() != 0) {
                                        if (item.getOrderSource() == 17 && "24".equals(item.getOrders().get(0).getOrderDeliveryMethodId())) {
                                            List<OrderListBean.Items> OrderListItems = item.getOrders().get(0).getItems();
                                            boolean hasVerifyNum = false;
                                            if (OrderListItems != null && !OrderListItems.isEmpty()) {
                                                for (OrderListBean.Items orderListItem : OrderListItems) {
                                                    if (orderListItem.getVerifyNum() > 0) {
                                                        hasVerifyNum = true;
                                                    }
                                                }
                                            }
                                            if (hasVerifyNum) {
                                                showApplyAfterSalesPopup(item.getOrderCode());
                                            } else {
                                                parentFragment.start(ApplyAfterSaleFragment.newInstance(item.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME));
                                            }
                                        } else {
                                            showApplyAfterSalesPopup(item.getOrderCode());
                                        }

                                    } else {
                                        parentFragment.start(ApplyAfterSaleFragment.newInstance(item.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_HOME));
                                    }
                                }
                            }
                            TipsClass.position = position;
                        } else if (returnType == 1 || returnType == 2) {
                            parentFragment.start(ApplyAfterSaleFragment.newInstance(item.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_ONLY, true, true));
                            TipsClass.position = position;
                        } else if (returnType == 3) {
                            parentFragment.start(ApplyAfterSaleFragment.newInstance(item.getOrderCode(), ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_ONLY, true, false));
                            TipsClass.position = position;
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 跳转店铺详情
     */
    private void goToShopDetail(OrderListBean.Orders ordersBean, int inStoreFlag) {
//        int operateType = ordersBean.getProductOperateType().getOperateType();
//        long storeId = ordersBean.getStoreId();
//        boolean isInStore = inStoreFlag == 1;
//        //处理超市到家底部切换订单列表问题
//        SupportFragment parentFragment = null;
//        if (getParentFragment().getParentFragment() != null && getParentFragment().getParentFragment() instanceof CmsFormatFragment) {
//            parentFragment = (SupportFragment) getParentFragment().getParentFragment();
//        } else {
//            parentFragment = (SupportFragment) getParentFragment();
//        }
//        switch (operateType) {
//            case 0: // 到家商家
//                if (isInStore) {
//                    parentFragment.start(ArrivalShopCmsFragment.getInstance(ordersBean.getMerchantId(), storeId));
//                } else {
//                    parentFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
//                }
//                break;
//            case 3: // 服务类商家
//                parentFragment.start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
//                break;
//            case 1: // 实物类商家
//            case 2: // 跨境购商家
//            case 4: // 全平台
//                parentFragment.start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
//                break;
//            case 5: // 联盛团
//                parentFragment.start(new GroupFragment());
//                break;
//        }
    }

    /**
     * 退款详情 - 请求 售后列表
     */
    @SuppressLint("CheckResult")
    private void checkRefundNum(String orderNo) {
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("orderCode", orderNo);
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
                    DialogUtil.dismissYJGLoadingDialog();
                    //处理超市到家底部切换订单列表问题
                    SupportFragment parentFragment = null;
                    if (getParentFragment().getParentFragment() != null && getParentFragment().getParentFragment() instanceof CmsFormatFragment) {
                        parentFragment = (SupportFragment) getParentFragment().getParentFragment();
                    } else {
                        parentFragment = (SupportFragment) getParentFragment();
                    }
                    if (result.getData().size() == 1) {
                        String returnCode = result.getData().get(0).getReturnCode();
                        if (result.getData().get(0).getType() == 1 || result.getData().get(0).getType() == 5) {
                            parentFragment.start(RefundDetailFragment.newInstance(returnCode));
                        } else {
                            parentFragment.start(AfterSalesDetailFragment.newInstance(returnCode));
                        }
                    } else if (result.getData().size() > 1) {
                        parentFragment.start(OrderRelationAfterSalesListFragment.newInstance(orderNo));
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 申请售后 - 弹窗 售后服务选择
     */
    private void showApplyAfterSalesPopup(String orderCode) {
        QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_after_sales)
                .config(new QuickPopupConfig()
                        .gravity(Gravity.BOTTOM)
                        .dismissOnOutSideTouch(true)
                        .withShowAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400))
                        .withDismissAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400))
                        .withClick(R.id.iv_close, null, true)
                        .withClick(R.id.ly_return, v -> {
                            //处理超市到家底部切换订单列表问题
                            SupportFragment parentFragment = null;
                            if (getParentFragment().getParentFragment() != null && getParentFragment().getParentFragment() instanceof CmsFormatFragment) {
                                parentFragment = (SupportFragment) getParentFragment().getParentFragment();
                            } else {
                                parentFragment = (SupportFragment) getParentFragment();
                            }
                            parentFragment.start(ApplyAfterSaleFragment.newInstance(orderCode, ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_RETURN));
                        }, true)
                        .withClick(R.id.ly_refund, v -> {
                            //处理超市到家底部切换订单列表问题
                            SupportFragment parentFragment = null;
                            if (getParentFragment().getParentFragment() != null && getParentFragment().getParentFragment() instanceof CmsFormatFragment) {
                                parentFragment = (SupportFragment) getParentFragment().getParentFragment();
                            } else {
                                parentFragment = (SupportFragment) getParentFragment();
                            }
                            parentFragment.start(ApplyAfterSaleFragment.newInstance(orderCode, ApplyAfterSaleFragment.EXTRA_AFTER_SALE_REFUND_ONLY));
                        }, true)
                )
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void getOrderList(boolean loading) {
        if (viewModel == null) {
            return;
        }
        Log.d("===params==","=="+params.toString());
        viewModel.getOrderList(OrderListFragment.this, params, loading);

    }
    private List<OrderListBean.Orders>  orderList1=new ArrayList<>();
    private List<OrderListBean.Orders>  orderList2=new ArrayList<>();
    private List<OrderListBean.Orders>  orderList3=new ArrayList<>();

    //订单详情
    private void getGoodList(String orderCode2,boolean isPayOrcancle) {
        Map<String, Object> options = new HashMap<>();
//        options.put("flag", "fdpimcsr");
//        options.put("orderCode", orderCode);
//        options.put("platformId", 3);
        options.put("flag", "fdpimcsro");
        options.put("orderCode", orderCode2);
        options.put("platformId", 3);
        Log.d("==参数==","=="+options.toString());
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    orderList1.clear();
                    orderList2.clear();
                    orderList3.clear();
                    for (int i=0;i<result.getOrders().size();i++){
                        OrderListBean.Orders orders=result.getOrders().get(i);
                        if(orders.getExtField1().equals("1")){
                            orderList1.add(orders);
                        }
                        if(orders.getExtField1().equals("2")){
                            orderList2.add(orders);
                        }
                        if(orders.getExtField1().equals("3")){
                            orderList3.add(orders);
                        }
                    }


                    Log.d("====orderlist==",result.getExtField1()+"=="+result.getOrders().size());
                    orderListShow(orderCode2,result,isPayOrcancle);

                }, throwable -> {
                    hideLoading();
                    showToast("系统异常");
                });
    }

    private PopupWindow popupWindowOrder;

    //拆单支付Ot 取消订单
    private void orderListShow( String orderCode2,OrderListBean.Data result, boolean isPayOrcancle){
        if(popupWindowOrder!=null){
            if(popupWindowOrder.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_order_cdan_carlayout, null);
        popupWindowOrder = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        int listitem=orderList1.size()+orderList2.size()+orderList3.size();
        if(listitem>3){
            int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 540, getResources().getDisplayMetrics());
            popupWindowOrder.setHeight(heightInPx);
        }
        popupWindowOrder.setFocusable(true);
        popupWindowOrder.setOutsideTouchable(true);
        popupWindowOrder.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        popupWindowOrder.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        TextView tv_titleEG=inflateCard.findViewById(R.id.tv_titleEG);
        TextView tv_Title=inflateCard.findViewById(R.id.tv_Title);
        Button btn_cancle_shop=inflateCard.findViewById(R.id.btn_cancle_shop);
        Button btn_GoPai_shop=inflateCard.findViewById(R.id.btn_GoPai_shop);

        if(isPayOrcancle){
            tv_Title.setText("合并支付");
            tv_titleEG.setText("由于以下订单是合并下单的订单，需要一起支付");
            btn_cancle_shop.setText("暂不支付");
            btn_GoPai_shop.setText("继续支付");
        }else {
            tv_Title.setText("合并取消");
            tv_titleEG.setText("由于以下订单是合并下单的订单，需要一起取消");
            btn_cancle_shop.setText("暂不取消");
            btn_GoPai_shop.setText("继续取消");
        }

        RecyclerView recyclerView_CDshop=inflateCard.findViewById(R.id.recyclerView_CDshop);
        RecyclerView recyclerView_CDshop2=inflateCard.findViewById(R.id.recyclerView_CDshop2);
        RecyclerView recyclerView_CDshop3=inflateCard.findViewById(R.id.recyclerView_CDshop3);

        recyclerView_CDshop.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        recyclerView_CDshop2.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
        recyclerView_CDshop3.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));

        Log.d("====","==orderList=="+orderList1.size()+"==="+orderList2.size()+"=="+orderList3.size());
        recyclerView_CDshop.setAdapter(setRecyaAdpter(orderList1));
        recyclerView_CDshop2.setAdapter(setRecyaAdpter(orderList2));
        recyclerView_CDshop3.setAdapter(setRecyaAdpter(orderList3));
        btn_cancle_shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowOrder.dismiss();
            }
        });
        inflateCard.findViewById(R.id.btn_close_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowOrder.dismiss();
            }
        });
        btn_GoPai_shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowOrder.dismiss();
                if(isPayOrcancle){
                    showPaymentPopup(orderCode2, result.getPaymentAmount(), true);
                }else {
                     getCancelReason(result.getOrderCode(),result.getOrderSource());
                }

            }
        });
        popupWindowOrder.showAtLocation(getActivity().findViewById(R.id.ly_pull_refresh),
                Gravity.BOTTOM, 0, 0);
    }
    private  BaseRVAdapter setRecyaAdpter(List<OrderListBean.Orders> orders){
        BaseRVAdapter baseRVAdapter=new BaseRVAdapter(getActivity(),orders) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_order_cd_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                ConstraintLayout consrarLayout=holder.getView(R.id.consrarLayout);
                ImageView iv_delivery_type=holder.getImageView(R.id.iv_delivery_type);
                TextView tv_chadanTitle=holder.getTextView(R.id.tv_chadanTitle);
                tv_chadanTitle.setText("配送单"+(position+1));
                RecyclerView rv_pictureView=holder.getView(R.id.rv_pictureView);
                TextView tv_count=holder.getTextView(R.id.tv_count);
                TextView tv_price=holder.getTextView(R.id.tv_price);
                int num=0;
//                double shifu=0;
                for (int i=0;i<orders.get(position).getItems().size();i++){
                    num=num+orders.get(position).getItems().get(i).getProductItemNum();
//                    shifu=shifu+orders.get(position).getItems().get(i).getProductItemAmount();
                }
                if(position==0){
                    iv_delivery_type.setVisibility(View.VISIBLE);

                }else {
                    iv_delivery_type.setVisibility(View.GONE);
                }
//                iv_delivery_type.setVisibility(View.VISIBLE);
                tv_count.setText("共"+num+"件");
                SpannableString span6 = StringUtil.changTVsize("￥" + orders.get(position).getPaymentAmount(), 0.7f);
                tv_price.setText(span6);

                rv_pictureView.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.HORIZONTAL,false));
                rv_pictureView.setAdapter(new BaseRVAdapter(getActivity(),orders.get(position).getItems()) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.item_order_image_new;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder2, int position2) {
                        ImageView imageView = holder2.getView(R.id.imageView);
                        Glide.with(mContext)
                                .load(orders.get(position).getItems().get(position2).getProductPicPath())
                                .apply(GlideUtils.circleCrop(8))
                                .into(imageView);
                    }

                });
                switch (orders.get(position).getExtField1()){//1-极速达 2-准时达 3-全城配
                    case "1":
                        consrarLayout.setVisibility(View.VISIBLE);
                        iv_delivery_type.setImageResource(R.drawable.ic_order_fast_access);
                        break;
                    case "2":
                        consrarLayout.setVisibility(View.VISIBLE);
                        iv_delivery_type.setImageResource(R.mipmap.mine_half_day_delivery);
                        break;
                    case "3":
                        consrarLayout.setVisibility(View.VISIBLE);
                        iv_delivery_type.setImageResource(R.drawable.ic_citywide_delivery);
                        break;
//                    default:
//                        iv_delivery_type.setImageResource(R.drawable.ic_order_fast_access);
//                        break;
                }


            }
        };
        return baseRVAdapter;
    }
    /**
     * 查询物流弹窗
     *
     * @param item
     */
    private void showLogisticsTrackPopup(OrderListBean.Data item) {
        //不知道为啥要有一个orders数组，取第一个吧
        OrderListBean.Orders ordersBean = item.getOrders().get(0);
        String orderCode = ordersBean.getOrderCode();
        String consigneeInformation = item.getGoodReceiverName() + "," + item.getGoodReceiverMobile() + "," + item.getGoodReceiverAddress();
        if (ordersBean.getPackageList() != null) {
            List<OrderListBean.PackageList> packageCodeList = ordersBean.getPackageList();
            ArrayList<String> codeList = new ArrayList<>();
            for (OrderListBean.PackageList packageList : packageCodeList) {
                codeList.add(packageList.getPackageCode());
            }
            LogisticsTracePopup logisticsTracePopup = new LogisticsTracePopup(getContext(), this, orderCode, codeList, consigneeInformation);
            logisticsTracePopup.showPopupWindow();
        }

    }

    /**
     * 支付弹窗
     *
     * @param orderCode         订单code
     * @param needPaymentAmount 需要支付的金钱
     */
    private void showPaymentPopup(String orderCode, double needPaymentAmount, boolean isRecharge) {
        getPayGatewayNew(orderCode,needPaymentAmount);

    }
    public void getPayGatewayNew(String orderCode,double needPaymentAmount) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPayGatewayWalmart("0", orderCode, "1")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mPaymentPopup = new PaymentPopup(getContext(),result, (BaseFragment) getParentFragment(),orderCode,needPaymentAmount+"");
                    mPaymentPopup.setOnPaymentListener(() -> {
                        Log.d("===支付==","===");
                        params.firstPage();
                        params.setOrderStatus(orderTradeType);
                        getOrderList(true);
                    });
                    payOrder = orderCode;
//                    mPaymentPopup.setOrderNoWithPaymentAmount(orderCode, needPaymentAmount);
                    mPaymentPopup.showPopupWindow();
                    if(!result.getCode().equals("0")){
                        showToast(""+result.getMessage());
                    }
                   hideLoading();
                }, throwable -> {
                    hideLoading();
//                    showToast("系统异常："+throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 拨打电话
     *
     * @param tel 电话号码
     */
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

    /**
     * 弹窗 删除订单
     *
     * @param position 列表项数
     * @param orderNo  订单id
     */
    @SuppressLint("CheckResult")
    private void doDeleteOrder(int position, String orderNo) {
        new PromptNewPopup(getContext())
                .setTitle("提示")
                .setContent("确定删除订单吗？")
                .setLeftText("暂不删除")
                .setRightText("确认删除")
                .withRightClick(v -> {
                    DialogUtil.showYJGLoadingDialog(this.getContext());

                    RetrofitClient.getInstance()
                            .getNewApiService()
                            .orderDelete(orderNo)
                            .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribeOn(Schedulers.io())
                            .subscribe(result -> {
                                DialogUtil.dismissYJGLoadingDialog();
                                Log.d("===删除===",orderNo+"=="+result.toString());
                                if (result.getCode() == 0) {
                                    mAdapter.remove(position);
                                    showToast("删除订单成功");
                                }
                            }, throwable -> {
                                DialogUtil.dismissYJGLoadingDialog();
                                showToast(throwable.getMessage());
                                Log.d("===删除===",orderNo+"=="+throwable.getMessage());

                                Timber.e(throwable, throwable.getMessage());
                            });
                })
                .showPopupWindow();
    }

    /**
     * 弹窗 取消订单
     *
     * @param orderNo     订单id
     * @param isShowToast 是否展示取消订单的toast
     */
    @SuppressLint("CheckResult")
    private void cancelOrder(String orderNo, boolean isShowToast) {

        if (isShowToast) {
            new PromptNewPopup(getContext())
                    .setImg()
                    .setContent("确定取消订单吗？")
                    .setLeftText("取消")
                    .setRightText("确定")
                    .withRightClick(v -> {
                        DialogUtil.showYJGLoadingDialog(this.getContext());
                        getCancelReason(orderNo,0);
//                        Map<String, Object> options = new HashMap<>();
//                        options.put("orderCanceOperateType", "0");
//                        options.put("orderCancelReasonId", "4");
//                        options.put("orderCsCancelReason", "");
//                        options.put("platformId", 3);
//                        options.put("orderCode", orderNo);
//
//                        RetrofitClient.getInstance().getNewApiService()
//                                .cancelOrder(options)
//                                //.map(new ResultCodeTransformFunction<>())
//                                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                                .subscribeOn(Schedulers.io())
//                                .observeOn(AndroidSchedulers.mainThread())
//                                .subscribe(result -> {
//                                    DialogUtil.dismissYJGLoadingDialog();
//                                    if (isShowToast) {
//                                        showToast("订单已取消");
//                                    }
//                                    EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA));
//                                    //getOrderListByType(true, false);
////                                    mOrderItemAdapter.notifyDataSetChanged();
//                                    getOrderList(false);
//                                }, throwable -> {
//                                    DialogUtil.dismissYJGLoadingDialog();
//                                    Timber.e(throwable, throwable.getMessage());
//                                });
                    })
                    .showPopupWindow();
        } else {

            DialogUtil.showYJGLoadingDialog(this.getContext());

            Map<String, Object> options = new HashMap<>();
            options.put("orderCanceOperateType", "0");
            options.put("orderCancelReasonId", "4");
            options.put("orderCsCancelReason", "");
            options.put("platformId", 3);
            options.put("orderCode", orderNo);

            RetrofitClient.getInstance().getNewApiService()
                    .cancelOrder(options)
                    //.map(new ResultCodeTransformFunction<>())
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        if (isShowToast) {
                            showToast("订单已取消");
                        }
//                        getOrderListByType(true, false);
//                        mOrderItemAdapter.notifyDataSetChanged();
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        Timber.e(throwable, throwable.getMessage());
                    });

        }

    }
    @SuppressLint("CheckResult")
    private void getCancelReason(String orderNo,int orderSource) {
        List<String> list = new ArrayList<>();
        list.add("ORDER_CANCEL_REASON_NEW");
        Map<String, Object> params = new ArrayMap<>();
        params.put("categorys", list);
        params.put("platformId", 3);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getCancelReason(params)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        showCancelDialog(orderNo, result.getData().getCancelReasonList(),orderSource);
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private String orderCode;
    private int isxuanzheShopAdd;
    private void getCartAgainPayNew(){
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        AddCartReq.AddressReq params = AddCartReq.createAddress();
        option.put("processType", "3");
        option.put("addAddress", params);
        option.put("businessType", "1");
        option.put("activityPlatform", "1");
        option.put("positioner", ShareInfo.getInstance().getPositioner());
        option.put("areaCode", params.cityCode);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnAgainUpdate(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.data.itemList.size());
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        if(result.data.itemList!=null&&result.data.itemList.size()>0){
                            itemListDts.clear();
                            itemListDts.addAll(result.data.itemList);
                            isxuanzheShopAdd=0;
                            for (int i=0;i<itemListDts.size();i++){
                                itemListDts.get(i).isCheckBox=1;
//                                isxuanzheShopAdd=isxuanzheShopAdd+itemListDTOS.get(i).num;
                                isxuanzheShopAdd=isxuanzheShopAdd+1;

                            }
                            addCart();
                        }else {
                            ShowDialogShopNull();
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Log.e("=====resultgetMessage==","=="+throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private boolean isCheckedAdd=true;
    @SuppressLint("CheckResult")
    private void showCancelDialog(String orderNo, List<CancelOrderReason> list,int orderSource) {
        orderCode=orderNo;
        CancelOrderReasonDialog.newInstance(getContext(), list,orderSource)
                .setOnCheckListener(new CancelOrderReasonDialog.OnCheckListener() {
                    @Override
                    public void onCheck(CancelOrderReason item) {
                        Log.d("===isCheckedAdd==","=="+isCheckedAdd);
                        if(orderSource!=19){//省钱卡订单 不加购物车
                            if(isCheckedAdd){
                                getCartAgainPayNew();
                            }
                        }
                        Map<String, Object> options = new HashMap<>();
                        options.put("orderCancelReasonId", item.code);
                        options.put("orderCsCancelReason", item.value);
                        options.put("platformId", 3);
                        options.put("orderCode", orderNo);
                        showLoading();
                        RetrofitClient.getInstance().getNewApiService()
                                .cancelOrder(options)
                                .compose(OrderListFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                                .subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(result -> {
                                    hideLoading();
                                    EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, orderNo));
                                    if(!isCheckedAdd){
                                        showToast(""+result.getMessage());
                                    }
//
                                }, throwable -> {
                                    hideLoading();
                                    Timber.e(throwable, throwable.getMessage());
                                });
                    }

                    @Override
                    public void onISAddCheck(boolean isChecked) {
                        isCheckedAdd=isChecked;
                    }
                }).show();
    }

    /**
     * 弹窗 确认收货
     */
    @SuppressLint("CheckResult")
    private void doConfirmOrder(int position, String orderNo) {
        new PromptNewPopup(getContext())
                .setImg()
                .setContent("确定是否已收到货？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(v -> {
                    DialogUtil.showYJGLoadingDialog(this.getContext());
                    RetrofitClient.getInstance()
                            .getNewApiService()
                            .confirmReceived(orderNo, "3")
                            .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribeOn(Schedulers.io())
                            .subscribe(result -> {
                                DialogUtil.dismissLoadingDialog();
//                                getOrderListByType(true, false);
//                                mOrderItemAdapter.notifyDataSetChanged();
                                EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, orderNo));
                            }, throwable -> {
                                DialogUtil.dismissLoadingDialog();
                                Timber.e(throwable, throwable.getMessage());
                            });

                })
                .showPopupWindow();
    }


    /**
     * 订单中的图片adapter
     */
    class GoodsImgItemAdapter extends BaseQuickAdapter<OrderListBean.Items, BaseViewHolderExt> {
        public GoodsImgItemAdapter(@Nullable List<OrderListBean.Items> data) {
            super(R.layout.fragment_order_list_img_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Items item) {
            helper.loadImage(R.id.iv_picture, getContext(), item.getProductPicPath(), 20);
        }
    }

    /**
     * 订单承诺adapter
     */
    class TipsItemAdapter extends BaseQuickAdapter<ExtFieldBean, BaseViewHolderExt> {
        public TipsItemAdapter(@Nullable List<ExtFieldBean> data) {
            super(R.layout.service_order_detail_goods_promise_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ExtFieldBean item) {
            helper.setText(R.id.tv_promise_desc, item.title);
            helper.loadImage(R.id.iv_promise_logo, getContext(), item.url);
        }
    }


    /**
     * 订单一级列表
     */
    class OrderListItemAdapter extends BaseQuickAdapter<OrderListBean.Orders, BaseViewHolderExt> {
        List<ExtFieldBean> tipsList = new ArrayList<>();
        double firstPaymentAmount, needPaymentAmount, pmUsedPoints;
        int orderPaymentStatus;
        int inStoreFlag;
        String getCountDownEndTimeStr;
        String getOrderCode;

        public OrderListItemAdapter(@Nullable List<OrderListBean.Orders> data, String countDownEndTimeStr, String orderCode, double firstPaymentAmount, double needPaymentAmount, int orderPaymentStatus, int inStoreFlag, double pmUsedPoints) {
            super(R.layout.item_order_list_new, data);
            this.firstPaymentAmount = firstPaymentAmount;
            this.needPaymentAmount = needPaymentAmount;
            this.pmUsedPoints = pmUsedPoints;
            this.orderPaymentStatus = orderPaymentStatus;
            this.inStoreFlag = inStoreFlag;
            this.getCountDownEndTimeStr = countDownEndTimeStr;
            this.getOrderCode = orderCode;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Orders ordersBean) {
            List<OrderListBean.Items> goodsBeanList = ordersBean.getItems();
            if (goodsBeanList != null && !goodsBeanList.isEmpty()) {


                final OrderListBean.Items goodsInfo = goodsBeanList.get(0);


                SpannableString spanProductPriceOriginal;
                try {
                    String needPaymentAmount = PriceUtils.zHuan2(goodsInfo.getProductPriceOriginal());
                    spanProductPriceOriginal = StringUtil.changTVsize2("￥" + needPaymentAmount, 0.7f);
                } catch (Exception e) {
                    spanProductPriceOriginal = new SpannableString("￥" + goodsInfo.getProductPriceOriginal());
                    e.printStackTrace();
                }

                helper.setText(R.id.tv_sale_price, spanProductPriceOriginal);
                final List<OrderListBean.Items> targetImgList = goodsBeanList.subList(0, Math.min(3, goodsBeanList.size()));
                RecyclerView mGoodsListRV = helper.getView(R.id.rv_goods_list);
                RecyclerView rv_consume_promise_list = helper.getView(R.id.rv_consume_promise_list);

                try {
                    tipsList = new Gson().fromJson(goodsInfo.getExtField2(), new TypeToken<List<ExtFieldBean>>() {
                    }.getType());
                } catch (Exception e) {
                    tipsList = new ArrayList<>();
                }


                if (mGoodsListRV.getItemDecorationCount() == 0) {
                    mGoodsListRV.addItemDecoration(new VerticalDividerItemDecoration.Builder(mContext)
                            .colorResId(R.color.transparent)
                            .sizeResId(R.dimen.dp_10)
                            .build());
                }
                mGoodsListRV.setAdapter(new GoodsImgItemAdapter(targetImgList));
                rv_consume_promise_list.setAdapter(new TipsItemAdapter(tipsList));


                final boolean isPickup = "快递物流".equals(ordersBean.getOrderDeliveryMethod());// 是否自提

//                StateButton shop_type = helper.getView(R.id.shop_type);
//                if (ordersBean.getProductOperateType() != null) {
//                    if (ordersBean.getProductOperateType().getBgColor() != null && !ordersBean.getProductOperateType().getBgColor().isEmpty()) {
//                        if (ordersBean.getProductOperateType().getBgColor().contains("#")) {
//                            shop_type.setNormalBackgroundColor(ColorUtil.hex2Int(ordersBean.getProductOperateType().getBgColor()
//                                    , Color.parseColor("#f7f7f7")));
//                        } else {
//                            shop_type.setNormalBackgroundColor(ColorUtil.hex2Int("#" + ordersBean.getProductOperateType().getBgColor()
//                                    , Color.parseColor("#f7f7f7")));
//                        }
//                    }
//
//                    if (ordersBean.getProductOperateType().getFontColor() != null && !ordersBean.getProductOperateType().getFontColor().isEmpty()) {
//                        if (ordersBean.getProductOperateType().getFontColor().contains("#")) {
//                            shop_type.setNormalTextColor(ColorUtil.hex2Int(ordersBean.getProductOperateType().getFontColor()
//                                    , Color.parseColor("#f7f7f7")));
//                        } else {
//                            shop_type.setNormalTextColor(ColorUtil.hex2Int("#" + ordersBean.getProductOperateType().getFontColor()
//                                    , Color.parseColor("#f7f7f7")));
//                        }
//                    }
//
//                    if (ordersBean.getOrderSource() == 6) {
//                        shop_type.setText("");
//                        shop_type.setBackgroundResource(R.mipmap.integrate_label_icon);
//                    } else if (ordersBean.getProductOperateType().getOperateType() == 2) {
//                        shop_type.setText("");
//                        shop_type.setBackgroundResource(R.mipmap.cart_quanqiu_icon);
//                    } else if (ordersBean.getProductOperateType().getStoreNewType() == 1) {
//                        shop_type.setText("Plus会员店");
//                        shop_type.setBackgroundResource(R.drawable.bg_plus_type_bg);
//                    } else {
//                        shop_type.setText(ordersBean.getProductOperateType().getIconText());
//                    }
//
//                }

                if (ordersBean.getOrderStatusStr() != null && !ordersBean.getOrderStatusStr().isEmpty()) {
                    if (orderTradeType.equals("1010")) {
                        helper.setText(R.id.tv_zfje_tips, "待支付金额：");
                        helper.setVisible(R.id.tv_order_state, false);
                        helper.setVisible(R.id.tv_order_state_linear, true);
                        TimerWidget mPaymentTimeoutLy = helper.getView(R.id.ly_payment_timeout);
                        if (mPaymentTimeoutLy.getVisibility() != View.VISIBLE) {
                            mPaymentTimeoutLy.setVisibility(View.VISIBLE);
                        }

                        String endTime = getCountDownEndTimeStr;
                        if (!TextUtils.isEmpty(endTime)) {
                            long longEndTime = DateUtil.timestampFromTime(endTime, DateUtil.DateFormatYMdHms);

                            mPaymentTimeoutLy.startNew(longEndTime);
                        } else {
                            mPaymentTimeoutLy.start(0);
                        }

                        mPaymentTimeoutLy.setOnCountdownEndListener(cv -> new Handler().postDelayed(() -> {
                            cancelOrder(getOrderCode, false);
                        }, 2000));


                    } else {
                        if (ordersBean.getOrderStatusStr().contains("待付款")) {
                            helper.setText(R.id.tv_zfje_tips, "待支付金额：");
                            helper.setVisible(R.id.tv_order_state_linear, true);
                            helper.setVisible(R.id.tv_order_state, false);

                            TimerWidget mPaymentTimeoutLy = helper.getView(R.id.ly_payment_timeout);
                            if (mPaymentTimeoutLy.getVisibility() != View.VISIBLE) {
                                mPaymentTimeoutLy.setVisibility(View.VISIBLE);
                            }
                            String endTime = getCountDownEndTimeStr;
                            if (!TextUtils.isEmpty(endTime)) {
                                long longEndTime = DateUtil.timestampFromTime(endTime, DateUtil.DateFormatYMdHms);
                                mPaymentTimeoutLy.startNew(longEndTime);
                            } else {
                                mPaymentTimeoutLy.start(0);
                            }

                            mPaymentTimeoutLy.setOnCountdownEndListener(cv -> new Handler().postDelayed(() -> {
                                cancelOrder(getOrderCode, false);
                            }, 2000));


                        } else {
                            helper.setVisible(R.id.tv_order_state_linear, false);
                            helper.setVisible(R.id.tv_order_state, true);
                            if (ordersBean.getOrderStatusStr().contains("已取消")) {
                                if (orderPaymentStatus == 0) {
                                    helper.setText(R.id.tv_zfje_tips, "待支付金额：");
                                } else {
                                    helper.setText(R.id.tv_zfje_tips, "实付金额：");
                                }

                            } else {
                                helper.setText(R.id.tv_zfje_tips, "实付金额：");
                            }
                        }
                    }
                } else {
                    helper.setVisible(R.id.tv_order_state_linear, false);
                }


                if (!StringUtil.isEmpty(ordersBean.getOrderStatusStr())) {
                    ((TextView) helper.getView(R.id.tv_shop_name)).setMaxEms(19 - ordersBean.getOrderStatusStr().length());
                }
                helper.setText(R.id.tv_shop_name, String.format("%s ", ordersBean.getStoreName()))
                        .setText(R.id.tv_order_state, ordersBean.getOrderStatusStr())
                        .setText(R.id.tv_order_desc, goodsInfo.getProductCname())
                        .setText(R.id.tv_count, String.format("x%d", ordersBean.getTotalProductNum()))
                        //.setText(R.id.tv_order_no, String.format("订单号：%s", item.getOrderCode()))
                        .setGone(R.id.ly_description, goodsBeanList.size() == 1);

                if (!TextUtils.isEmpty(goodsInfo.getCheckProductAttr())) {
                    helper.setText(R.id.tv_standards_desc, goodsInfo.getStandard() + "," + goodsInfo.getCheckProductAttr());
                } else {
                    helper.setText(R.id.tv_standards_desc, goodsInfo.getStandard());
                }


//                if (ordersBean.getProductOperateType() != null) {
//                    if (ordersBean.getProductOperateType().getIconText().equals("买单")) {
//                        if (targetImgList.size() > 1) {
//                            helper.setGone(R.id.ll_bh_jg, false);
//                            helper.setGone(R.id.tv_count, false);
//                            helper.setGone(R.id.tv_zfje_linear, false);
//                            helper.setGone(R.id.tv_amount_count_linear, false);
//                        } else {
//                            helper.setGone(R.id.ll_bh_jg, true);
//                            helper.setGone(R.id.tv_count, false);
//                            helper.setGone(R.id.tv_zfje_linear, true);
//                            helper.setGone(R.id.tv_amount_count_linear, false);
//                            helper.setText(R.id.tv_bh, "订单编号：" + ordersBean.getOrderCode());
//                            SpannableString getSpanPaymentAmount;
//                            getSpanPaymentAmount = StringUtil.changTVsize("￥" + String.format("%.2f", firstPaymentAmount), 0.8f);
//                            helper.setText(R.id.tv_je, getSpanPaymentAmount);
//
//
//                        }
//
//                    } else if (ordersBean.getProductOperateType().getIconText().equals("自营")) {
//
//                        if (!TextUtils.isEmpty(ordersBean.getOrderDeliveryMethodId())) {
//                            //自营自提产品
//                            if ("24".equals(ordersBean.getOrderDeliveryMethodId())) {
//
//                                if (ordersBean.getSoCommunityGroupon() != null) {
//                                    helper.setGone(R.id.tv_action_tihuo_time, true);
//                                    helper.setGone(R.id.tv_zfje_linear, false);
//                                    helper.setGone(R.id.tv_amount_count_linear, true);
//                                    String endTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getEndDeliverGoodTime(), DateUtil.DateFormatYMdHmHan);
//                                    String startTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getStartDeliverGoodTime(), DateUtil.DateFormatYMdHmHan);
//                                    helper.setText(R.id.tv_action_tihuo_time, "提货时间：" + startTime + " 至 " + endTime);
//                                } else {
//                                    helper.setGone(R.id.tv_action_tihuo_time, false);
//                                    helper.setGone(R.id.tv_zfje_linear, false);
//                                    helper.setGone(R.id.tv_amount_count_linear, true);
//                                }
//
//                            } else {
//
//                                OrderListBean.ProductOperateType productOperateType = ordersBean.getProductOperateType();
//                                int type = productOperateType.getOperateType();
//                                if (type == 1 & ordersBean.getItems().get(0).getType() == 40) {
//                                    rv_consume_promise_list.setVisibility(View.VISIBLE);
//                                } else {
//                                    rv_consume_promise_list.setVisibility(View.GONE);
//                                }
//                                helper.setGone(R.id.tv_action_tihuo_time, false);
//                                helper.setGone(R.id.tv_zfje_linear, false);
//                                helper.setGone(R.id.tv_amount_count_linear, true);
//                            }
//                        } else {
//                            helper.setGone(R.id.ll_bh_jg, false);
//                            helper.setGone(R.id.tv_count, true);
//                            helper.setGone(R.id.tv_zfje_linear, false);
//                            helper.setGone(R.id.tv_amount_count_linear, true);
//                            if (ordersBean.getProductOperateType().getOperateType() != 3) {
//                                rv_consume_promise_list.setVisibility(View.GONE);
//                                helper.setVisible(R.id.tv_standards_desc, !StringUtil.isEmpty(goodsInfo.getStandard()));
//                            } else if (ordersBean.getProductOperateType().getOperateType() == 1) {
//                                if (ordersBean.getItems().get(0).getType() == 40) {
//                                    rv_consume_promise_list.setVisibility(View.VISIBLE);
//                                } else {
//                                    rv_consume_promise_list.setVisibility(View.GONE);
//                                }
//                                helper.setVisible(R.id.tv_standards_desc, false);
//                            } else {
//                                rv_consume_promise_list.setVisibility(View.VISIBLE);
//                                helper.setVisible(R.id.tv_standards_desc, false);
//                            }
//
//                        }
//                    }
//                }


                if ("24".equals(ordersBean.getOrderDeliveryMethodId())) {
                    if (ordersBean.getSoCommunityGroupon() != null) {
                        helper.setGone(R.id.tv_action_tihuo_time, true);
//                        helper.setGone(R.id.tv_zfje_linear, false);
//                        helper.setGone(R.id.tv_amount_count_linear, true);
                        String endTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getEndDeliverGoodTime(), DateUtil.DateFormatYMdHmHan);
                        String startTime = DateUtil.formatTime(ordersBean.getSoCommunityGroupon().getStartDeliverGoodTime(), DateUtil.DateFormatYMdHmHan);
                        helper.setText(R.id.tv_action_tihuo_time, "提货时间：" + startTime + " 至 " + endTime);
                    } else {
                        helper.setGone(R.id.tv_action_tihuo_time, false);
//                        helper.setGone(R.id.tv_zfje_linear, false);
//                        helper.setGone(R.id.tv_amount_count_linear, true);
                    }

                }


                SpannableString spanPaymentAmount;
                SpannableString spanNeedPaymentAmount;
                try {
                    String paymentAmount = PriceUtils.zHuan2(ordersBean.getOrderAmount());
                    String needPaymentAmount = PriceUtils.zHuan2(ordersBean.getOrderAmount());
                    spanPaymentAmount = StringUtil.changTVsize2("￥" + paymentAmount, 0.7f);
                    spanNeedPaymentAmount = StringUtil.changTVsize2("￥" + needPaymentAmount, 0.7f);
                } catch (Exception e) {
                    spanPaymentAmount = new SpannableString("￥" + ordersBean.getOrderAmount());
                    spanNeedPaymentAmount = new SpannableString("￥" + ordersBean.getOrderAmount());
                    e.printStackTrace();
                }
                TextView tv_zfje_tips = helper.getView(R.id.tv_zfje_tips);
//                if (ordersBean.getProductOperateType().getIconText().equals("买单")) {
//                    if ("待支付金额：".equals(tv_zfje_tips.getText())) {
//                        helper.setText(R.id.tv_zfje_tv_amount_real, spanNeedPaymentAmount);
//                        helper.setGone(R.id.tv_zfje_linear, true);
//                        helper.setGone(R.id.tv_zfje_tv_amount_real, true);
//                    }
//                    if ("实付金额：".equals(tv_zfje_tips.getText())) {
//                        helper.setText(R.id.tv_zfje_tv_amount_real, spanPaymentAmount);
//                        helper.setGone(R.id.tv_zfje_linear, true);
//                        helper.setGone(R.id.tv_zfje_tv_amount_real, true);
//                    }
//                } else {
//                    if ("待支付金额：".equals(tv_zfje_tips.getText())) {
//                        helper.setText(R.id.tv_amount, spanNeedPaymentAmount);
//                        helper.setGone(R.id.tv_zfje_linear, false);
//                        helper.setGone(R.id.tv_zfje_tv_amount_real, false);
//                    }
//                    if ("实付金额：".equals(tv_zfje_tips.getText())) {
//                        helper.setText(R.id.tv_amount, spanPaymentAmount);
//                        helper.setGone(R.id.tv_zfje_linear, false);
//                        helper.setGone(R.id.tv_zfje_tv_amount_real, false);
//                    }
//                }

                helper.setGone(R.id.tv_count, ordersBean.getOrderSource() != 6);
                if (ordersBean.getOrderSource() == 6) {
                    helper.setText(R.id.tv_sale_price, String.format("数量：%d", ordersBean.getTotalProductNum()));
                    helper.setText(R.id.tv_amount, PriceUtils.zHuan2(pmUsedPoints) + "积分" + (needPaymentAmount != 0 ? "+" + needPaymentAmount + "元" : ""));
                }

                helper.setGone(R.id.iv_next_icon, ordersBean.getOrderSource() != 6);


//                if (ordersBean.getProductOperateType() != null) {
//                    helper.setGone(R.id.shop_type, !TextUtils.isEmpty(ordersBean.getProductOperateType().getIconText()));
//                }

                helper.setOnClickListener(R.id.tv_shop_name, v -> {
                    // 进入店铺
                    if (ordersBean.getOrderSource() == 6) {
                        return;
                    }
                    goToShopDetail(ordersBean, inStoreFlag);
                });

                /*helper.addOnClickListener(
                        R.id.tv_shop_name
                );*/
            }
        }


        @Override
        public void onViewAttachedToWindow(@NonNull BaseViewHolderExt holder) {
            super.onViewAttachedToWindow(holder);
            try {
                TimerWidget mPaymentTimeoutLy = holder.getView(R.id.ly_payment_timeout);
                if (mData.size() > 0) {
                    String endTime = getCountDownEndTimeStr;
                    if (!TextUtils.isEmpty(endTime)) {
                        long longEndTime = DateUtil.timestampFromTime(endTime, DateUtil.DateFormatYMdHms);
                        mPaymentTimeoutLy.start(longEndTime - System.currentTimeMillis());
                    } else {
                        mPaymentTimeoutLy.stop();
                        mPaymentTimeoutLy.allShowZero();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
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

    //获取支付信息
    @SuppressLint("CheckResult")
    private void getOrderInfoForResultNew(String orderCode) {
        Map<String, Object> options = new HashMap<>();
        options.put("orderCode", orderCode);
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryPayStatus(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(payResult -> {
                    if (payResult.getData() != null) {
                        if (payResult.getData().getPayStatus() == 2) {
                            EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA));
                        }
                    }
                }, throwable -> {
                    showToast(throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (!StringUtil.isEmpty(price) && price.contains(".")) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }
    String storeId;
    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode(String orderdetailCode) {
        List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> itemsDTOList=new ArrayList<>();
        List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> salefinshList=new ArrayList<>();

        RetrofitClient.getInstance()
                .getNewApiService()
                .getmyorderdetailOrderCode(orderdetailCode, "fdpimcsro")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    try {
                        String results = result.string();
                        MyorderdetailOrderBean myorderdetailOrderBean = JSON.parseObject(results, MyorderdetailOrderBean.class);
                        if (myorderdetailOrderBean.getCode().equals("0")) {
                            storeId=myorderdetailOrderBean.getData().getStoreId();
                            returnFlag=myorderdetailOrderBean.getData().getOrders().get(0).getReturnFlag();
                            List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO>  ordersDTOItems = myorderdetailOrderBean.getData().getOrders().get(0).getItems();
                            for(int index=0;index<ordersDTOItems.size();index++){
                                if(ordersDTOItems.get(index).getSupportedReturnTypes().isEmpty()){
                                    salefinshList.add(ordersDTOItems.get(index));
                                }else {
                                    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = ordersDTOItems.get(index).getSupportedReturnTypes();
                                    for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                        if(supportedReturnTypes.get(kkk).getType().equals("2")){
                                            itemsDTOList.add(ordersDTOItems.get(index));
                                            if(BigDecimalUtils.compareBig1(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum(),"0")){
                                                ordersDTOItems.get(index).setApplynum(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum());
                                                salefinshList.add(ordersDTOItems.get(index));
                                            }
                                        }
                                    }
                                }
                            }
                            for(int index=0;index<itemsDTOList.size();index++){
                                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = itemsDTOList.get(index).getSupportedReturnTypes();
                                for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                    BigDecimal bigDecimal = new BigDecimal(supportedReturnTypes.get(kkk).getAvailableReturnProductItemNum()).setScale(0, RoundingMode.DOWN);
                                    itemsDTOList.get(index).setApplynum(bigDecimal.toString());
                                }
                            }
                            if(itemsDTOList.size()==1){
                                if(BigDecimalUtils.compareBig2(itemsDTOList.get(0).getSupportedReturnTypes().get(0).getAvailableReturnProductItemNum(),"1")==0){
                                    Log.d("====申请售后===","===订单列表=="+myorderdetailOrderBean.getData().getOrders().get(0).getExtField1());
                                    if(salefinshList.size()==0){
                                        ((SupportFragment) getParentFragment()).start(ChooseAfterSalesFragment.newInstance(orderdetailCode, new Gson().toJson(itemsDTOList),storeId,"1",myorderdetailOrderBean.getData().getOrders().get(0).getExtField1()));
                                    }else {
                                        ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(orderdetailCode));
                                    }
                                }else {
                                    ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(orderdetailCode));
                                }
                            }else {
                                ((SupportFragment) getParentFragment()).start(ApplySaleListsFragment.newInstance(orderdetailCode));
                            }

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.v("--->Exception","getMessage="+e.getMessage());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                });
    }
    String returnFlag;

}
