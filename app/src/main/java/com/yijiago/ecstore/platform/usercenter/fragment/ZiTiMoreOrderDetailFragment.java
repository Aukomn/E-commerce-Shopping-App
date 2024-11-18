package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.order.myorder.bean.NewVerIficationBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.SoVerificationCodeBean;
import com.yijiago.ecstore.order.myorder.bean.VerificationRecordOrderBean;
import com.yijiago.ecstore.platform.usercenter.adapters.ZiTiOrderGoodAdapter;
import com.yijiago.ecstore.platform.usercenter.adapters.ZiTiOrderListAdapter;
import com.yijiago.ecstore.platform.usercenter.adapters.ZiTiRefundingOrderListAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.HeXiaoRequestItem;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListBean;
import com.yijiago.ecstore.platform.usercenter.bean.ZiTiOrderListClassification;
import com.yijiago.ecstore.popup.AfterSaleGoodsPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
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

/**
 * 多笔自提订单详情页
 */
public class ZiTiMoreOrderDetailFragment extends BaseFragment {

    @BindView(R.id.iv_select)
    ImageView ivSelect;

    @BindView(R.id.tv_phone_num)
    TextView tv_phone_num;

    @BindView(R.id.ziti_tihuo_address_linear)

    LinearLayout ziti_tihuo_address_linear;
    @BindView(R.id.ziti_tihuo_address_tv)
    TextView tv_address;
    @BindView(R.id.tv_refunding)
    TextView tv_refunding;
    @BindView(R.id.cd_refundingNum_good_list)
    CardView cd_refundingNum_good_list;

    private ArrayList<String> mOrderCode;
    private RecyclerView mRcGoodList;
    private RecyclerView mRcRefundingGoodList;
    private ZiTiOrderListAdapter ziTiOrderOrderAdapter;
    private ZiTiRefundingOrderListAdapter ziTiRefundingOrderListAdapter;
    boolean hasCanVerifyNum = false;
    String mobile;

    public static ZiTiMoreOrderDetailFragment getInstance(ArrayList<String> orderCode,String mobile) {
        ZiTiMoreOrderDetailFragment fragment = new ZiTiMoreOrderDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("data", orderCode);
        bundle.putString("mobile", mobile);
        fragment.setArguments(bundle);
        return fragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center_ziti_more_detail_new;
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
        mOrderCode = getArguments().getStringArrayList("data");
        mobile = getArguments().getString("mobile");
        getOrderData();
        mRcGoodList = findViewById(R.id.rc_good_list);
        mRcRefundingGoodList = findViewById(R.id.rc_refundingNum_good_list);
        mRcGoodList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        mRcRefundingGoodList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        ziTiOrderOrderAdapter = new ZiTiOrderListAdapter(this,getContext(), null);
        ziTiRefundingOrderListAdapter = new ZiTiRefundingOrderListAdapter(getContext(), null);
        mRcGoodList.setAdapter(ziTiOrderOrderAdapter);
        mRcRefundingGoodList.setAdapter(ziTiRefundingOrderListAdapter);
        mRcRefundingGoodList.setAlpha(0.5f);

        ivSelect.setTag(true);
        tv_phone_num.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String getMoile = tv_phone_num.getText().toString();
                doContractService(getMoile);
            }
        });
        ziTiOrderOrderAdapter.setCheckedCallBack(new ZiTiOrderListAdapter.CheckedCallBack() {
            @Override
            public void onCallBack() {
                changeSelectState();
            }
        });

    }

    private void setPageData(ZiTiOrderListBean data) {
        List<ZiTiOrderListBean.Data> ziTiOrderList = data.getData();
        if (ziTiOrderList == null || ziTiOrderList.size() == 0){
            tv_refunding.setVisibility(View.GONE);
            cd_refundingNum_good_list.setVisibility(View.GONE);
            return;
        }
        //用最后一笔订单查询头部信息
        ZiTiOrderListBean.Data lastOrder = ziTiOrderList.get(ziTiOrderList.size() - 1);
        ((TextView) findViewById(R.id.tv_order_state)).setText("共" + mOrderCode.size() + "笔订单待提货");
        ((TextView) findViewById(R.id.tv_user_name)).setText(lastOrder.getGoodReceiverName());

        if (TextUtils.isEmpty(lastOrder.getMobile())) {
            ((TextView) findViewById(R.id.tv_phone_num)).setVisibility(View.GONE);
        } else {
            tv_phone_num.setText(lastOrder.getMobile());
        }

        if (!TextUtils.isEmpty(lastOrder.getPickupAddressName())) {
            tv_address.setText(lastOrder.getPickupAddressName());
        } else {
            tv_address.setText("");
        }

        Map<String, List<ZiTiOrderListBean.Data>> map = new HashMap<>();
        List<ZiTiOrderListClassification> getNewList = new ArrayList<>();
        List<ZiTiOrderListBean.Data> listTmp;
        String key;
        for (ZiTiOrderListBean.Data ziTiOrder : data.getData()) {
            ZiTiOrderListClassification newVerIficationBean = new ZiTiOrderListClassification();
            List<VerificationRecordOrderBean.Data.DataItem> dataItems = new ArrayList<>();
            key = ziTiOrder.getOrderCode();//按这个属性分组，map的Key
            listTmp = map.get(key);
            if (null == listTmp) {
                listTmp = new ArrayList<ZiTiOrderListBean.Data>();
                map.put(key, listTmp);
                newVerIficationBean.setAllZiTiData(listTmp);
                getNewList.add(newVerIficationBean);
            }
            listTmp.add(ziTiOrder);
        }
        List<ZiTiOrderListClassification> canZiTiData = new ArrayList<>();
        List<ZiTiOrderListClassification> refundingZiTiData = new ArrayList<>();
        boolean hasRefunding;
        for (ZiTiOrderListClassification allZiTiOrder : getNewList){
            hasRefunding = false;
            for (ZiTiOrderListBean.Data ziTiOrder : allZiTiOrder.getAllZiTiData()){
                if(ziTiOrder.getRefundingNum() > 0){
                    hasRefunding = true;
                    continue;
                }
            }
            if (hasRefunding){
                refundingZiTiData.add(allZiTiOrder);
            }else {
                canZiTiData.add(allZiTiOrder);
            }
        }

        ziTiOrderOrderAdapter.setNewData(canZiTiData);
        if(refundingZiTiData.isEmpty()){
            tv_refunding.setVisibility(View.GONE);
            cd_refundingNum_good_list.setVisibility(View.GONE);
        }else {
            tv_refunding.setVisibility(View.VISIBLE);
            cd_refundingNum_good_list.setVisibility(View.VISIBLE);
            ziTiRefundingOrderListAdapter.setNewData(refundingZiTiData);
        }
        changeSelectState(true);
    }

    @OnClick({R.id.tv_he_xiao, R.id.iv_goback, R.id.iv_select})
    void onClike(View view) {
        switch (view.getId()) {
            case R.id.tv_he_xiao://确认提货
                /*if (!hasCanVerifyNum) {
                    ToastUtil.alertCenter(getContext(), "请收货管理后提货");
                    return;
                }*/

                new PromptNewPopup(getContext()).setImg()
                        .setContent("是否确认核销")
                        .setLeftText("取消")
                        .setRightText("确认")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {

                                ArrayList<HeXiaoRequestItem> heXiaoRequestList = new ArrayList<>();
                                List<ZiTiOrderListClassification> dataList = ziTiOrderOrderAdapter.getData();
                                for (ZiTiOrderListClassification items : dataList) {
                                    HeXiaoRequestItem heXiaoRequestItem = new HeXiaoRequestItem();
                                    String orderCode = "";
                                    ArrayList<Map<String, Object>> list = new ArrayList<>();
                                    for(ZiTiOrderListBean.Data data : items.getAllZiTiData()){
                                        orderCode = data.getOrderCode();
                                        Map<String, Object> temp = new HashMap<>();
                                        if (data.getAfterSaleNum() != 0 && data.getChecked()) {
                                            temp.put("businessId", data.getSoItemId());
                                            temp.put("verifyNum", data.getAfterSaleNum());
                                            list.add(temp);
                                        }
                                    }
                                    if (!list.isEmpty()) {
                                        heXiaoRequestItem.setOrderCode(orderCode);
                                        heXiaoRequestItem.setVerificationCodeList(list);
                                        heXiaoRequestList.add(heXiaoRequestItem);
                                    }
                                }

                                /*int num = ziTiOrderOrderAdapter.getData().size();
                                ArrayList<HeXiaoRequestItem> heXiaoRequestList = new ArrayList<>();
                                for (int i = 0; i < num; i++) {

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

                                }*/
                                if (heXiaoRequestList.isEmpty() || heXiaoRequestList.size() == 0) {
                                    ToastUtil.alertCenter(getContext(), "请选择需要提货的商品");
                                    return;
                                }

                                certainGetGood(heXiaoRequestList);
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
        List<ZiTiOrderListClassification> dataList = ziTiOrderOrderAdapter.getData();
        for (ZiTiOrderListClassification items : dataList) {
            items.setChecked(select);
            for(ZiTiOrderListBean.Data data : items.getAllZiTiData()){
                data.setChecked(select);
            }
        }
        ziTiOrderOrderAdapter.notifyDataSetChanged();
    }

    private void changeSelectState() {
        List<ZiTiOrderListClassification> dataList = ziTiOrderOrderAdapter.getData();
        boolean select = true;
        for (ZiTiOrderListClassification items : dataList) {
            for(ZiTiOrderListBean.Data data : items.getAllZiTiData()){
                if (!data.getChecked()) {
                    select = false;
                }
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

    /**
     * 获取订单数据
     */
    private void getOrderData() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("orderCodes", mOrderCode);
        options.put("mobile", mobile);
        RetrofitClient.getInstance().getNewApiService()
                .queryUserPickupOrder(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setPageData(restut);
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 确认收货
     */
    private void certainGetGood(ArrayList<HeXiaoRequestItem> heXiaoRequestList) {
        Log.v("dassssas","heXiaoRequestList=="+heXiaoRequestList.size());
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("soVerificationDTOS", heXiaoRequestList);
        RetrofitClient.getInstance().getNewApiService()
                .batchVerifyOrder(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    if ("0".equals(restut.getCode())) {
                        showToast("确认提货成功");
                        getOrderData();
                    } else {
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
