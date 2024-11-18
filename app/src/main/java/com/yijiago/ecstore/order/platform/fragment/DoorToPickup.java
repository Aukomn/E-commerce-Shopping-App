package com.yijiago.ecstore.order.platform.fragment;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.OrderEvent;
import com.yijiago.ecstore.order.aftersales.bean.FillLogisticsBean;
import com.yijiago.ecstore.order.aftersales.fragment.AfterSalesDetailFragment;
import com.yijiago.ecstore.order.o2ohome.dialog.DeliveryTimeListDialog;
import com.yijiago.ecstore.order.platform.bean.ExpressBean;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.dialog.ExpressDeliverySelection2Dialog;
import com.yijiago.ecstore.order.platform.dialog.ExpressDeliverySelectionDialog;
import com.yijiago.ecstore.order.platform.dialog.PickupTimeDialog;
import com.yijiago.ecstore.platform.search.fragment.NewPlatformSearchResultFragment;
import com.yijiago.ecstore.popup.LogisticsFillPopup;
import com.yijiago.ecstore.qrcode.QRCodeScanActivity;
import com.yijiago.ecstore.qrcode.QRCodeUtils;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import butterknife.BindView;
import butterknife.OnClick;
import butterknife.OnTextChanged;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class DoorToPickup extends BaseFragment implements TextWatcher {

    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_PHONE = "phone";
    public static final String EXTRA_ADDRESS = "address";
    public static final String EXTRA_POI = "poi";
    public static final String EXTRA_HOUSE = "house";
    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String EXTRA_MERCHANT_ID = "merchantId";
    public static final String EXTRA_RETURN_CODE = "returnCode";

    String name;
    String phone;
    String address;
    String poi;
    String house_number;
    String orderCode;
    String merchantId;
    String returnCode;
    String soReturnId;

    public static SupportFragment newInstance(String name, String phone, String address, String poi, String house) {
        DoorToPickup fragment = new DoorToPickup();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAME, name);
        bundle.putString(EXTRA_PHONE, phone);
        bundle.putString(EXTRA_ADDRESS, address);
        bundle.putString(EXTRA_POI, poi);
        bundle.putString(EXTRA_HOUSE, house);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String orderCode, String merchantId, String returnCode) {
        DoorToPickup fragment = new DoorToPickup();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putString(EXTRA_MERCHANT_ID, merchantId);
        bundle.putString(EXTRA_RETURN_CODE, returnCode);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.rl_go_home)
    TextView rl_go_home;

    @BindView(R.id.rl_let_me)
    TextView rl_let_me;

    @BindView(R.id.tv_consignee)
    TextView tv_consignee;

    @BindView(R.id.tv_mobile)
    TextView tv_mobile;

    @BindView(R.id.tv_distribute_address)
    TextView tv_distribute_address;

    @BindView(R.id.tv_add_address)
    TextView tv_add_address;

    @BindView(R.id.tv_company)
    TextView tv_company;

    @BindView(R.id.tv_company_mobile)
    TextView tv_company_mobile;

    @BindView(R.id.tv_company_address)
    TextView tv_company_address;

    @BindView(R.id.tv_express_delivery)
    TextView tv_express_delivery;

    @BindView(R.id.tv_time)
    TextView tv_time;

    @BindView(R.id.tv_money)
    TextView tv_money;

    @BindView(R.id.tv_money_way)
    TextView tv_money_way;

    @BindView(R.id.rl_distribute_address_info)
    RelativeLayout rl_distribute_address_info;

    @BindView(R.id.ll_express)
    LinearLayout ll_express;

    @BindView(R.id.ll_change_address)
    LinearLayout ll_change_address;

    @BindView(R.id.ll_express_info)
    LinearLayout ll_express_info;

    @BindView(R.id.select_wuliu)
    TextView select_wuliu;

    @BindView(R.id.input_danhao)
    EditText input_danhao;

    @BindView(R.id.tv_item_information)
    EditText tv_item_information;

    @BindView(R.id.save_btn)
    StateButton mActionBtn;

    @BindView(R.id.tv_self_return)
    TextView tv_self_return;

    private String switchType = "1";

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_to_pickup;
    }

    @OnClick({R.id.iv_goback, R.id.rl_go_home, R.id.rl_let_me, R.id.ll_change_address, R.id.tv_time, R.id.tv_express_delivery
            , R.id.select_wuliu, R.id.iv_scan, R.id.save_btn})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.rl_go_home:
                if ("1".equals(switchType)) {
                    //判断当前已经在该类型下
                    return;
                }
                switchType = "1";
                rl_go_home.setBackgroundResource(R.drawable.shape_4270ff_bg_r17);
                rl_go_home.setTextColor(Color.parseColor("#ffffff"));
                rl_let_me.setBackgroundResource(R.drawable.shape_1a222222_bg_r17);
                rl_let_me.setTextColor(Color.parseColor("#222222"));
                ll_express.setVisibility(View.VISIBLE);
                ll_change_address.setVisibility(View.VISIBLE);
                ll_express_info.setVisibility(View.GONE);
                tv_self_return.setVisibility(View.GONE);
                verifyInput();
                break;
            case R.id.rl_let_me:
                if ("2".equals(switchType)) {
                    //判断当前已经在该类型下
                    return;
                }
                switchType = "2";
                rl_go_home.setBackgroundResource(R.drawable.shape_1a222222_bg_r17);
                rl_go_home.setTextColor(Color.parseColor("#222222"));
                rl_let_me.setBackgroundResource(R.drawable.shape_4270ff_bg_r17);
                rl_let_me.setTextColor(Color.parseColor("#ffffff"));
                ll_express.setVisibility(View.GONE);
                ll_change_address.setVisibility(View.GONE);
                ll_express_info.setVisibility(View.VISIBLE);
                tv_self_return.setVisibility(View.VISIBLE);
                verifyInput();
                break;
            case R.id.ll_change_address:
                start(new FillShippingAddress());
                break;
            case R.id.tv_time:
                showDeliveryTime();
                break;
            case R.id.tv_express_delivery:
                showExpress();
                break;
            case R.id.select_wuliu:
                showExpress2();
                break;
            case R.id.iv_scan:
                Intent intent = new Intent(getContext(), QRCodeScanActivity.class);
                startActivity(intent);
                break;
            case R.id.save_btn:
                if ("1".equals(switchType)) {
                    kd100OrderCreate();
                }
                if ("2".equals(switchType)) {
                    submitExpressInfo();
                }
                break;
            default:
                break;
        }

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            orderCode = getArguments().getString(EXTRA_ORDER_CODE, "");
            merchantId = getArguments().getString(EXTRA_MERCHANT_ID, "");
            returnCode = getArguments().getString(EXTRA_RETURN_CODE, "");
        }

        tv_distribute_address.addTextChangedListener(this);
        tv_company_address.addTextChangedListener(this);
        tv_item_information.addTextChangedListener(this);
        tv_express_delivery.addTextChangedListener(this);

        getReceiveAddress();
        getReceivingInfo();

    }

    private void getReceiveAddress() {
        RetrofitClient.getInstance().getNewApiService()
                .getReceiveAddress(orderCode)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {
                    if(dataBean == null || dataBean.getData() == null){
                        tv_add_address.setVisibility(View.VISIBLE);
                        rl_distribute_address_info.setVisibility(View.GONE);
                        return;
                    }
                    tv_add_address.setVisibility(View.GONE);
                    rl_distribute_address_info.setVisibility(View.VISIBLE);
                    if (!StringUtil.isEmpty(dataBean.getData().getUserName())) {
                        tv_consignee.setText(dataBean.getData().getUserName());
                    }
                    if (!StringUtil.isEmpty(dataBean.getData().getUserMobile())) {
                        tv_mobile.setText(dataBean.getData().getUserMobile());
                    }
                    if (!StringUtil.isEmpty(dataBean.getData().getDetailAddress())) {
                        tv_distribute_address.setText(dataBean.getData().getDetailAddress());
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    private void getReceivingInfo() {
        RetrofitClient.getInstance().getNewApiService()
                .getReceivingInfo(returnCode)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {
                    if(dataBean == null || dataBean.getData() == null){
                        return;
                    }
                    soReturnId = dataBean.getData().getSoReturnId()+"";
                    if (!StringUtil.isEmpty(dataBean.getData().getConsigneeName())) {
                        tv_company.setText(dataBean.getData().getConsigneeName());
                    }
                    if (!StringUtil.isEmpty(dataBean.getData().getConsigneeMobile())) {
                        tv_company_mobile.setText(dataBean.getData().getConsigneeMobile());
                    }
                    if (!StringUtil.isEmpty(dataBean.getData().getConsigneeAddress())) {
                        tv_company_address.setText(dataBean.getData().getConsigneeAddress());
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    @Override
    public void onNewBundle(Bundle args) {
        super.onNewBundle(args);
        if (args != null) {
            name = args.getString(EXTRA_NAME, "");
            phone = args.getString(EXTRA_PHONE, "");
            address = args.getString(EXTRA_ADDRESS, "");
            poi = args.getString(EXTRA_POI, "");
            house_number = args.getString(EXTRA_HOUSE, "");
        }

        if (!StringUtil.isEmpty(name)) {
            tv_consignee.setText(name);
            tv_add_address.setVisibility(View.GONE);
            rl_distribute_address_info.setVisibility(View.VISIBLE);
        }
        if (!StringUtil.isEmpty(phone)) {
            tv_mobile.setText(phone);
        }
        if (!StringUtil.isEmpty(address) && !StringUtil.isEmpty(house_number)) {
            tv_distribute_address.setText(address + poi + house_number);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!TextUtils.isEmpty(QRCodeUtils.qrcode)) {
            input_danhao.setText(QRCodeUtils.qrcode);
        }

    }

    String dayType;
    String timeType;
    private void showDeliveryTime() {
        PickupTimeDialog timeListDialog = new PickupTimeDialog(getContext());
        timeListDialog.setUpdateTimeCallBack(new PickupTimeDialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(String data, String time) {
                if(!StringUtil.isEmpty(data)){
                    dayType = data;
                    timeType = time;
                    tv_time.setText(data + time);
                }
            }
        });
        if (!timeListDialog.isShowing()) {
            timeListDialog.show();
        }
    }

    String expressCode;
    private void showExpress() {
        ExpressDeliverySelectionDialog expressDeliverySelectionDialog = new ExpressDeliverySelectionDialog(getContext());
        expressDeliverySelectionDialog.setUpdateTimeCallBack(new ExpressDeliverySelectionDialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(ExpressBean.Data data) {
                if(!StringUtil.isEmpty(data.getName())){
                    expressCode = data.getCode();
                    tv_express_delivery.setText(data.getName());
                }
            }
        });
        if (!expressDeliverySelectionDialog.isShowing()) {
            expressDeliverySelectionDialog.show();
        }
    }

    FillLogisticsBean fillLogisticsItem;
    private void showExpress2() {
        ExpressDeliverySelection2Dialog expressDeliverySelectionDialog = new ExpressDeliverySelection2Dialog(getContext(), merchantId);
        //expressDeliverySelectionDialog.setMerchantId(merchantId);
        expressDeliverySelectionDialog.setUpdateTimeCallBack(new ExpressDeliverySelection2Dialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(FillLogisticsBean data) {
                fillLogisticsItem = data;
                if(!StringUtil.isEmpty(data.getDeliveryCompanyName())){
                    select_wuliu.setText(data.getDeliveryCompanyName());
                }
            }
        });
        if (!expressDeliverySelectionDialog.isShowing()) {
            expressDeliverySelectionDialog.show();
        }
    }

    @OnTextChanged({R.id.tv_distribute_address, R.id.tv_company_address, R.id.tv_item_information, R.id.tv_express_delivery, R.id.tv_time
                    , R.id.select_wuliu, R.id.input_danhao})
    void onNameTextChanged(CharSequence s, int start, int before, int count) {
        verifyInput();
    }

    private void verifyInput() {

        mActionBtn.setEnabled(false);

        if("1".equals(switchType)){
            final String distribute_address = tv_distribute_address.getText().toString().trim();
            final String company_address = tv_company_address.getText().toString().trim();
            final String item_information = tv_item_information.getText().toString().trim();
            final String express_delivery = tv_express_delivery.getText().toString().trim();
            final String time = tv_time.getText().toString().trim();

            if (TextUtils.isEmpty(distribute_address)) {
                mActionBtn.setEnabled(false);
                return;
            }

            if (TextUtils.isEmpty(company_address)) {
                mActionBtn.setEnabled(false);
                return;
            }

            if (TextUtils.isEmpty(item_information)) {
                mActionBtn.setEnabled(false);
                return;
            }

            if (TextUtils.isEmpty(express_delivery)) {
                mActionBtn.setEnabled(false);
                return;
            }

            if (TextUtils.isEmpty(time)) {
                mActionBtn.setEnabled(false);
                return;
            }

            mActionBtn.setEnabled(true);
        }

        if("2".equals(switchType)){
            final String selectWuliu = select_wuliu.getText().toString().trim();
            final String danhao = input_danhao.getText().toString().trim();

            if (TextUtils.isEmpty(selectWuliu)) {
                mActionBtn.setEnabled(false);
                return;
            }

            if (TextUtils.isEmpty(danhao)) {
                mActionBtn.setEnabled(false);
                return;
            }

            mActionBtn.setEnabled(true);

        }


    }

    private void priceGet(String distribute_address, String company_address) {
        Map<String, Object> option = new HashMap<>();
        option.put("sendManPrintAddr", distribute_address);
        option.put("recManPrintAddr", company_address);
        option.put("kuaidicom", expressCode);
        RetrofitClient.getInstance()
                .getNewApiService()
                .priceGet(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result != null && result.getData() != null){
                        tv_money.setText(result.getData().getPrice());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

    }

    @Override
    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        final String distribute_address = tv_distribute_address.getText().toString().trim();
        final String company_address = tv_company_address.getText().toString().trim();
        final String item_information = tv_item_information.getText().toString().trim();
        final String express_delivery = tv_express_delivery.getText().toString().trim();

        if (TextUtils.isEmpty(distribute_address)) {
            return;
        }

        if (TextUtils.isEmpty(company_address)) {
            return;
        }

        if (TextUtils.isEmpty(item_information)) {
            return;
        }

        if (TextUtils.isEmpty(express_delivery)) {
            return;
        }
        priceGet(distribute_address, company_address);

    }

    @Override
    public void afterTextChanged(Editable editable) {

    }

    private void submitExpressInfo() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("courierNumber", input_danhao.getText().toString());
        options.put("returnCode", returnCode);
        options.put("deliveryCompanyName", fillLogisticsItem.getDeliveryCompanyName());
        options.put("deliveryCompanyId", fillLogisticsItem.getId());
        options.put("takeGoodsMobile", "");

        RetrofitClient.getInstance().getNewApiService()
                .submitEditLogistics(options)
                //.map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccessful()) {
                        showToast("填写成功");
                        startWithPop(AfterSalesDetailFragment.newInstance(returnCode));
                    }
                    //发EventBus刷新售后列表

                    QRCodeUtils.qrcode = "";

                }, throwable -> {
                    hideLoading();
                });
    }

    private void kd100OrderCreate() {

        String[] parts = timeType.split("-");
        String startTime = parts[0];
        String endTime = parts[1];

        Map<String, Object> option = new HashMap<>();
        option.put("kuaidicom", expressCode);
        option.put("recManName", tv_company.getText().toString());
        option.put("sendManName", tv_consignee.getText().toString());
        option.put("recManMobile", tv_company_mobile.getText().toString());
        option.put("recManPrintAddr", tv_company_address.getText().toString().replace(" ", ""));
        option.put("sendManPrintAddr", tv_distribute_address.getText().toString());
        option.put("sendManMobile", tv_mobile.getText().toString());
        option.put("cargo", tv_item_information.getText().toString());
        option.put("dateStr", dayType);
        Pattern pattern = Pattern.compile("\\((.*?)\\)");
        Matcher matcher = pattern.matcher(dayType);
        if (matcher.find()) {
            option.put("dayType", matcher.group(1));
        }
        option.put("pickupStartTime", startTime);
        option.put("pickupEndTime", endTime);
        option.put("returnId", soReturnId);
        option.put("orderCode", orderCode);
        option.put("companyName", tv_express_delivery.getText().toString());
        option.put("returnCode", returnCode);

        RetrofitClient.getInstance()
                .getNewApiService()
                .kd100OrderCreate(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result != null && result.getSuccess()){
                        startWithPop(HomeVisitDetails.newInstance(soReturnId));
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
