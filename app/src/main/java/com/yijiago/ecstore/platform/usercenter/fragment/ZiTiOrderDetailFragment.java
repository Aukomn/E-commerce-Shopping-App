package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;
import java.util.Set;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Map.Entry;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.nostra13.universalimageloader.utils.L;
import com.sobot.chat.widget.kpswitch.IFSPanelConflictLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.myorder.bean.NewVerIficationBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.SoVerificationCodeBean;
import com.yijiago.ecstore.order.myorder.bean.VerificationRecordOrderBean;
import com.yijiago.ecstore.platform.usercenter.adapters.ZiTiOrderGoodAdapter;
import com.yijiago.ecstore.platform.usercenter.adapters.ZiTiVerificationRecordsGoodAdapter;
import com.yijiago.ecstore.popup.AfterSaleGoodsPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 自提订单详情页
 */
public class ZiTiOrderDetailFragment extends BaseFragment {

    @BindView(R.id.iv_select)
    ImageView ivSelect;
    @BindView(R.id.fl_container)
    FrameLayout flContainer;
    @BindView(R.id.button_commit)
    TextView button_commit;

    @BindView(R.id.tv_phone_num)
    TextView tv_phone_num;

    @BindView(R.id.ziti_tihuo_address_linear)

    LinearLayout ziti_tihuo_address_linear;
    @BindView(R.id.ziti_tihuo_address_tv)
    TextView tv_address;

    @BindView(R.id.ziti_tihuo_time_tv)
    TextView ziti_tihuo_time_tv;


    @BindView(R.id.ziti_tihuo_time_linear)
    LinearLayout ziti_tihuo_time_linear;


    @BindView(R.id.tv_verification_records_list)
    RecyclerView tv_verification_records_list;
    @BindView(R.id.tv_verification_records_card)
    CardView tv_verification_records_card;

    private String mOrderCode;
    private OrderListBean.Data mOrderData;
    private RecyclerView mRcGoodList;
    private ZiTiOrderGoodAdapter ziTiOrderGoodAdapter;
    boolean hasCanVerifyNum = false;

    private ZiTiVerificationRecordsGoodAdapter ziTiVerificationRecordsGoodAdapter;


    public static ZiTiOrderDetailFragment getInstance(String orderCode) {
        ZiTiOrderDetailFragment fragment = new ZiTiOrderDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", orderCode);
        fragment.setArguments(bundle);
        return fragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center_ziti_detail;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_FE5A75)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mOrderCode = getArguments().getString("data");
        getOrderData();
        getOrderDataVerification(mOrderCode);
        mRcGoodList = findViewById(R.id.rc_good_list);
        mRcGoodList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        ziTiOrderGoodAdapter = new ZiTiOrderGoodAdapter(getContext(), R.layout.fragment_user_center_ziti_good_item, null);
        mRcGoodList.setAdapter(ziTiOrderGoodAdapter);
        List<NewVerIficationBean> data = new ArrayList<>();
        ziTiVerificationRecordsGoodAdapter = new ZiTiVerificationRecordsGoodAdapter(getContext(), data);
        tv_verification_records_list.setAdapter(ziTiVerificationRecordsGoodAdapter);


        ivSelect.setTag(true);
        ziTiOrderGoodAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                OrderListBean.Items items = ziTiOrderGoodAdapter.getData().get(position);
                switch (view.getId()) {
                    case R.id.iv_select:
                        if (items.getChecked()) {
                            ivSelect.setTag(false);
                            ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
                            items.setChecked(false);
                            //items.setAfterSaleNum(0);
                        } else {
                            items.setChecked(true);
                            //items.setAfterSaleNum(items.getCanVerifyNum());
                            checkAllItemSelect();
                        }
                        break;
                    case R.id.iv_plus:
                        if (items.getAfterSaleNum() == items.getCanVerifyNum()) {
                            return;
                        }
                        items.setAfterSaleNum(items.getAfterSaleNum() + 1);
                        if (items.getAfterSaleNum() == items.getProductItemNum() - items.getVerifyNum()) {
                            //items.setChecked(true);
                        }
                        checkAllItemSelect();
                        break;
                    case R.id.iv_reduce:
                        if (items.getAfterSaleNum() <= 1) {
                            return;
                        }
                        items.setAfterSaleNum(items.getAfterSaleNum() - 1);
                        //items.setChecked(false);
                        checkAllItemSelect();
                        break;
                }
                ziTiOrderGoodAdapter.notifyDataSetChanged();
            }
        });


        tv_phone_num.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String getMoile = tv_phone_num.getText().toString();
                doContractService(getMoile);
            }
        });

    }

    private void checkAllItemSelect() {
        List<OrderListBean.Items> data = ziTiOrderGoodAdapter.getData();
        boolean select = true;
        for (OrderListBean.Items item : data) {
            if (!item.getChecked()) {
                select = false;
            }
        }
        if (select) {
            ivSelect.setTag(true);
            ivSelect.setImageResource(R.mipmap.icon_ziti_selected);
        } else {
            ivSelect.setTag(false);
            ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
        }
    }


    private void setPageData(OrderListBean.Data data) {
        mOrderData = data;
        if (data.getOrderStatus() == 1060 || data.getOrderStatus() == 1050) {//待自提
            findViewById(R.id.fl_certain).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.fl_certain).setVisibility(View.GONE);
        }
        ((TextView) findViewById(R.id.tv_order_state)).setText(data.getOrderStatusStr());
        ((TextView) findViewById(R.id.tv_user_name)).setText(data.getGoodReceiverName());


        if (TextUtils.isEmpty(data.getGoodReceiverMobile())) {
            ((TextView) findViewById(R.id.tv_phone_num)).setVisibility(View.GONE);
        } else {
            tv_phone_num.setText(data.getGoodReceiverMobile());
        }
        //设置可提货数量
        List<SoVerificationCodeBean> soVerificationCodeList = data.getOrders().get(0).getSoVerificationCodeList();
        List<OrderListBean.Items> items = data.getOrders().get(0).getItems();
        List<OrderListBean.Items> refundingGoods = new ArrayList<>();


//        if ("待自提".equals(data.getOrderStatusStr())) {

            ziti_tihuo_address_linear.setVisibility(View.VISIBLE);
            ziti_tihuo_time_linear.setVisibility(View.VISIBLE);
            if (!TextUtils.isEmpty(data.getOrders().get(0).getSoCommunityGroupon().getStartDeliverGoodTime()) & !TextUtils.isEmpty(data.getOrders().get(0).getSoCommunityGroupon().getEndDeliverGoodTime())) {
                ziti_tihuo_time_tv.setText(DateUtil.formatTime(data.getOrders().get(0).getSoCommunityGroupon().getStartDeliverGoodTime(), "yyyy-MM-dd HH:mm") + " 至 " + DateUtil.formatTime(data.getOrders().get(0).getSoCommunityGroupon().getEndDeliverGoodTime(), "yyyy-MM-dd HH:mm"));
            }else {
                ziti_tihuo_time_tv.setText("");
            }

            if (!TextUtils.isEmpty(data.getOrders().get(0).getSoCommunityGroupon().getSelfPositionName())){
                tv_address.setText(data.getOrders().get(0).getSoCommunityGroupon().getSelfPositionName());
            }else {
                tv_address.setText("");
            }

//        } else {
//            ziti_tihuo_address_linear.setVisibility(View.GONE);
//            ziti_tihuo_time_linear.setVisibility(View.GONE);
//        }


        if (soVerificationCodeList != null && !soVerificationCodeList.isEmpty() && items != null && !items.isEmpty()) {
            for (SoVerificationCodeBean soVerification : soVerificationCodeList) {
                for (OrderListBean.Items item : items) {
                    if (soVerification.getBusinessId() == item.getSoItemId()) {
                        item.setCanVerifyNum(soVerification.getCanVerifyNum() - soVerification.getRefundingNum());
                        item.setAfterSaleNum(soVerification.getCanVerifyNum() - soVerification.getRefundingNum());
                        item.setRefundingNum(soVerification.getRefundingNum());
                        item.setRefundedNum(soVerification.getRefundedNum());
                        if (soVerification.getRefundingNum() > 0) {
                            refundingGoods.add(item);
                        }

                        //可以提货的数量减正在退货的数量大于0；
                        if (soVerification.getCanVerifyNum() - soVerification.getRefundingNum() > 0) {
                            hasCanVerifyNum = true;
                        }
                    }
                }
            }
            if (!hasCanVerifyNum) {
                findViewById(R.id.button_commit).setBackground(getResources().getDrawable(R.drawable.ziti_bg_notice_all_select_999999));
//                findViewById(R.id.fl_certain).setEnabled(false);
            }
            PopupRefunding(refundingGoods);
        }

        ziTiOrderGoodAdapter.setNewData(data.getOrders().get(0).getItems());
        changeSelectState(true);
        if (0 == data.getOrderPromotionDiscount()) {//促销优惠
            findViewById(R.id.fl_cuxiao_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_cuxiao_discount)).setText("-" + PriceUtils.formatPrice(data.getOrderPromotionDiscount(), true));
        }
        if (0 == data.getOrderPaidByCoupon()) {//优惠券
            findViewById(R.id.fl_coupun_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_shop_discount)).setText("-" + PriceUtils.formatPrice(data.getOrderPaidByCoupon(), true));
        }
        //支付方式一
        if (0 == data.getDeductAmount()) {
            findViewById(R.id.fl_pay_way_one_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_pay_way_one_name)).setText(data.getDeductType());
            ((TextView) findViewById(R.id.tv_pay_way_one_money)).setText(PriceUtils.formatPrice(data.getDeductAmount(), true));
        }
        //支付方式二
        if (0 == data.getPaymentChannelAmount()) {
            findViewById(R.id.fl_pay_way_two_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_pay_way_two_name)).setText(data.getPaymentChannelStr());
            ((TextView) findViewById(R.id.tv_pay_way_two_money)).setText(PriceUtils.formatPrice(data.getPaymentChannelAmount(), true));
        }
//        ((TextView) findViewById(R.id.tv_pay_way)).setText(data.getOrderPaymentTypeStr());
//        ((TextView) findViewById(R.id.tv_pay_way_money)).setText(PriceUtils.formatPrice(data.getOrderPromotionDiscount(), false));
        ((TextView) findViewById(R.id.tv_pay_num)).setText(PriceUtils.formatPrice(data.getPaymentAmount(), false));//实际支付
        ((TextView) findViewById(R.id.tv_youhui_num)).setText(PriceUtils.formatPrice((data.getOrderPromotionDiscount() + data.getOrderPaidByCoupon()), true));//已优惠
        ((TextView) findViewById(R.id.tv_order_num)).setText(data.getOrderCode());
        ((TextView) findViewById(R.id.tv_order_time)).setText(data.getOrderCreateTime());
        //积分
        if (0 == data.getOrderGivePoints()) {
            findViewById(R.id.ll_jifen_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_jifen_num)).setText(data.getOrderGivePoints() + "");
        }
        //发票
        if (null == data.getOrders() || data.getOrders().size() == 0 || TextUtils.isEmpty(data.getOrders().get(0).getInvoiceTitleContent())) {
            findViewById(R.id.ll_fapiao_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_fapiao)).setText(data.getOrders().get(0).getInvoiceTitleContent());
        }
        //备注
        if (null == data.getOrders() || data.getOrders().size() == 0 || TextUtils.isEmpty(data.getOrders().get(0).getOrderRemarkUser())) {
            findViewById(R.id.ll_benzhu_holder).setVisibility(View.GONE);
        } else {
            ((TextView) findViewById(R.id.tv_beizhu)).setText(data.getOrders().get(0).getOrderRemarkUser());
        }

        flContainer.setVisibility(View.VISIBLE);
    }

    public void PopupRefunding(List<OrderListBean.Items> refundingGoods) {
        if (refundingGoods != null && refundingGoods.size() > 0) {
            AfterSaleGoodsPopup afterSaleGoodsPopup = new AfterSaleGoodsPopup(getContext(), refundingGoods);
            afterSaleGoodsPopup.showPopupWindow();
            findViewById(R.id.button_commit).setBackground(getResources().getDrawable(R.drawable.ziti_bg_notice_all_select_999999));
            findViewById(R.id.fl_certain).setEnabled(false);
        }



        /*if(refundingGoods != null && refundingGoods.size() > 0){
            String goods = "";
            for (String str : refundingGoods){
                goods += "【"+str +"】";
            }
            new PromptNewPopup(getContext()).setImg()
                    .setImgGone()
                    .setContent("该笔订单中的"+goods+"存在未处理的售后单，无法提货，请先处理售后。")
                    .setRightText("我知道了")
                    .showPopupWindow();
            findViewById(R.id.button_commit).setBackground(getResources().getDrawable(R.drawable.ziti_bg_notice_all_select_999999));
        }*/
    }


    @OnClick({R.id.fl_certain, R.id.iv_goback, R.id.iv_select})
    void onClike(View view) {
        switch (view.getId()) {
            case R.id.fl_certain://确认提货
                if (!hasCanVerifyNum) {
                    ToastUtil.alertCenter(getContext(), "请收货管理后提货");
                    return;
                }

                new PromptNewPopup(getContext()).setImg()
                        .setContent("是否确认核销")
                        .setLeftText("取消")
                        .setRightText("确认")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {

                                int num = ziTiOrderGoodAdapter.getData().size();
                                ArrayList<Map<String, Object>> list = new ArrayList<>();
                                for (int i = 0; i < num; i++) {
                                    OrderListBean.Items items = ziTiOrderGoodAdapter.getData().get(i);
                                    Map<String, Object> temp = new HashMap<>();
                                    if (items.getAfterSaleNum() != 0 && items.getChecked()) {
                                        temp.put("businessId", items.getSoItemId());
                                        temp.put("verifyNum", items.getAfterSaleNum());
                                        list.add(temp);
                                    }
                                }
                                if (list.isEmpty() || list.size() == 0) {
                                    ToastUtil.alertCenter(getContext(), "请选择需要提货的商品");
                                    return;
                                }

                                certainGetGood(list);
                            }
                        })
                        .showPopupWindow();

                break;
            case R.id.iv_goback:
                pop();
                break;
            case R.id.iv_select:
                if ((Boolean) view.getTag()) {
                    view.setTag(false);
                    ivSelect.setImageResource(R.mipmap.icon_ziti_unselected);
                    changeSelectState(false);
                } else {
                    view.setTag(true);
                    ivSelect.setImageResource(R.mipmap.icon_ziti_selected);
                    changeSelectState(true);
                }
                break;
        }
    }

    private void changeSelectState(boolean select) {
        List<OrderListBean.Items> data = ziTiOrderGoodAdapter.getData();
        for (OrderListBean.Items items : data) {
            items.setChecked(select);
            //items.setAfterSaleNum(select ? items.getCanVerifyNum() : 0);
        }
        ziTiOrderGoodAdapter.notifyDataSetChanged();
    }

    /**
     * 获取订单数据
     */
    private void getOrderData() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fprsckh");
        options.put("orderCode", mOrderCode);
        options.put("platformId", 3);
        options.put("companyId", 2100001);
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setPageData(restut.getData());
                }, throwable -> {
                    hideLoading();
                });
    }


    /**
     * 获取订单数据
     */
    private void getOrderDataVerification(String orderCode) {
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getQueryVerificationRecordBySelf(orderCode)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    setPageDataVerification(result);
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void setPageDataVerification(VerificationRecordOrderBean.Data dataVerification) {
        if (dataVerification.getData().size() == 0 || dataVerification.getData() == null) {
            tv_verification_records_card.setVisibility(View.GONE);
            return;
        } else {
            tv_verification_records_card.setVisibility(View.VISIBLE);
        }
        List<VerificationRecordOrderBean.Data.DataItem> getList = dataVerification.getData();
        Map<String, List<VerificationRecordOrderBean.Data.DataItem>> map = new HashMap<>();
        //数据分组
        fenZu(getList, map);
    }


    public void fenZu(List<VerificationRecordOrderBean.Data.DataItem> list, Map<String, List<VerificationRecordOrderBean.Data.DataItem>> map) {//map是用来接收分好的组的
        if (null == list || null == map) {
            return;
        }
        String key;
        List<VerificationRecordOrderBean.Data.DataItem> listTmp;
        List<NewVerIficationBean> getNewList = new ArrayList<>();
        for (VerificationRecordOrderBean.Data.DataItem val : list) {

            NewVerIficationBean newVerIficationBean = new NewVerIficationBean();
            List<VerificationRecordOrderBean.Data.DataItem> dataItems = new ArrayList<>();
            key = val.getCreateTime();//按这个属性分组，map的Key
            listTmp = map.get(key);
            if (null == listTmp) {
                listTmp = new ArrayList<VerificationRecordOrderBean.Data.DataItem>();
                map.put(key, listTmp);
                newVerIficationBean.setCreateTime(key);
                newVerIficationBean.setDataItems(listTmp);
                getNewList.add(newVerIficationBean);
            }
            listTmp.add(val);

        }
        ziTiVerificationRecordsGoodAdapter.setNewData(getNewList);
    }


    /**
     * 确认收货
     */
    private void certainGetGood(ArrayList<Map<String, Object>> list) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("orderCode", mOrderData.getOrderCode());
        options.put("verificationCodeList", list);
        options.put("platformId", 3);
        options.put("companyId", 2100001);
        RetrofitClient.getInstance().getNewApiService()
                .verifyOrder(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    if ("0".equals(restut.getCode())) {
                        showToast("确认提货成功");
                        getOrderData();
                    } else {
                        hideLoading();
                        showToast("提货失败");
                    }
                }, throwable -> {
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    hideLoading();
                });
    }


    /**
     * 拨打电话
     *
     * @param tel 电话号码
     */
    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现提货人联系方式");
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
}
