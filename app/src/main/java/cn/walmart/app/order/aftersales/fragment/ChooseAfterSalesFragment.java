package cn.walmart.app.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.NetworkUtils;
import com.blankj.utilcode.util.ObjectUtils;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.luck.picture.lib.basic.PictureSelector;
import com.luck.picture.lib.config.PictureConfig;
import com.luck.picture.lib.config.SelectMimeType;
import com.luck.picture.lib.entity.LocalMedia;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.address.bean.AddressInfo;
import cn.walmart.app.address.fragment.LocationFragment;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.AddressChangeSuccessEvent;
import cn.walmart.app.order.aftersales.bean.MyreverseordercenterBean;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.order.myorder.bean.MyreverseordercenterRequest;
import cn.walmart.app.order.o2ohome.adapter.ChooseAfterSalesAdapter;
import cn.walmart.app.order.o2ohome.adapter.SelectPicAdapter;
import cn.walmart.app.order.o2ohome.model.GlideEngine;
import cn.walmart.app.order.platform.bean.CancelOrderReason;
import cn.walmart.app.order.platform.bean.ShopMessageDataBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.order.platform.dialog.ApplySaleOrderReasonDialog;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.FileUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import timber.log.Timber;

public class ChooseAfterSalesFragment extends BaseFragment {
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;
    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    @BindView(R.id.tv_apply)
    TextView tv_apply;

    @BindView(R.id.tv_price)
    TextView tvPrice;
    ConstraintLayout ctl_refund;

    ConstraintLayout ctl_return;

    TextView tv_select_reason;
    CheckBox cb_refund;
    CheckBox cb_refund_return;
    String type = "";
    CheckBox cb_store;
    CheckBox cb_floor;
    String goodsReturnType = "";
    String returnReason = "";

    String returnReasonId = "";
    ChooseAfterSalesAdapter chooseAfterSalesAdapter;
    CancelOrderReason cancelOrderReason;
    String addresult = "0";
    ConstraintLayout ctl_store_refund;
    ConstraintLayout ctl_floor_return;
    EditText et_reason;
    RecyclerView picry;
    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> selectresultlist;
    PictureSelector pictureSelector;
    SelectPicAdapter selectPicAdapter;
    ArrayList<LocalMedia> localMedialist;
    List<String> returnPicList;
    ConstraintLayout ctl_store_address;
    ConstraintLayout ctl_update_address;
    TextView tv_update_address;
    TextView tv_store_address;
    TextView tv_phone;
    String contactMobileNo = "";
    TextView tv_name_phone;
    TextView tv_address;
    ConstraintLayout ctl_hint_address;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_chooseaftersales;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }

    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String ITEMLIST = "itemList";
    public static final String STOREID = "storeId";
    public static final String ADDRESSINFO = "addressInfo";

    public static ChooseAfterSalesFragment newInstance(String orderCode, String selectresult, String storeId) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putString(ITEMLIST, selectresult);
        bundle.putString(STOREID, storeId);
        ChooseAfterSalesFragment fragment = new ChooseAfterSalesFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @SuppressLint({"CheckResult", "MissingInflatedId"})
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        Log.v("--->orderCode", "orderCode=" + getArguments().getString(EXTRA_ORDER_CODE).toString());
        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });
        returnPicList = new ArrayList<>();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        chooseAfterSalesAdapter = new ChooseAfterSalesAdapter();
        //添加默认的分割线
        try {
            selectresultlist = JSON.parseArray(getArguments().getString(ITEMLIST, ""), MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.class);
            Log.v("--->selectresultlist", new Gson().toJson(selectresultlist));
            for (int index = 0; index < selectresultlist.size(); index++) {
                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = selectresultlist.get(index).getSupportedReturnTypes();
                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionBean> proportionBeanList = new ArrayList<>();
                for (int kkk = 0; kkk < supportedReturnTypes.size(); kkk++) {
                    if (supportedReturnTypes.get(kkk).getType().equals("2")) {
                        Log.v("--->selectresultlist","proportionMap="+ supportedReturnTypes.get(kkk).getProportionMap().equals("{}"));
                        if (supportedReturnTypes.get(kkk).getProportionMap().equals("{}")) {
                            //就是没有比例分配的
                        } else {
                            String[] splits = supportedReturnTypes.get(kkk).getProportionMap().split(",");
                            for (int iii = 0; iii < splits.length; iii++) {
                                MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionBean proportionDTO3 = new MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionBean();
                                String[] split = splits[iii].split(":");
                                proportionDTO3.setProportion(split[0].replace("{", "").replace("}", "").replace("\"", "").trim());
                                proportionDTO3.setDecimal(split[1].replace("{", "").replace("}", "").replace("\"", "").trim());
                                if (BigDecimalUtils.compareBig2(proportionDTO3.getDecimal(), "1") == 0) {
                                    proportionDTO3.setCheck("1");
                                } else {
                                    proportionDTO3.setCheck("0");
                                }
                                proportionBeanList.add(proportionDTO3);
                            }
                        }
                    }
                }
                selectresultlist.get(index).setProportionlist(proportionBeanList);
                for (int kkk = 0; kkk < selectresultlist.get(index).getProportionlist().size(); kkk++) {
                    if (selectresultlist.get(index).getProportionlist().get(kkk).getCheck().equals("1") || selectresultlist.get(index).getProportionlist().get(kkk).getCheck().isEmpty()) {
                        selectresultlist.get(index).setTotalAmount(BigDecimalUtils.multiply1(selectresultlist.get(index).getSupportedReturnTypes().get(0).getProductItemUnionAmount(), selectresultlist.get(index).getApplynum()).toString());
                    }
                }
            }
            tv_apply.setText("提交申请(" + selectresultlist.size() + ")");
            chooseAfterSalesAdapter.setNewData(selectresultlist);

            recyclerview.setAdapter(chooseAfterSalesAdapter);

            for (int index = 0; index < selectresultlist.size(); index++) {
                addresult = BigDecimalUtils.add1(addresult, selectresultlist.get(index).getTotalAmount()).toString();
            }

            tvPrice.setText("¥ " + addresult);

            chooseAfterSalesAdapter.setChoosepercent(new ChooseAfterSalesAdapter.Choosepercent() {
                @Override
                public void selectResult() {
                    addresult = "0";
                    for (int index = 0; index < selectresultlist.size(); index++) {
                        addresult = BigDecimalUtils.add1(addresult, selectresultlist.get(index).getTotalAmount()).toString();

                    }
                    tvPrice.setText("¥ " + addresult);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Log.v("--->selectlist", "itemList=" + e.getMessage());
        }

        View head_chooseaftersales = LayoutInflater.from(requireContext()).inflate(R.layout.head_chooseaftersales, null);
        View foot_chooseaftersales = LayoutInflater.from(requireContext()).inflate(R.layout.foot_chooseaftersales, null);
        chooseAfterSalesAdapter.addHeaderView(head_chooseaftersales);
        chooseAfterSalesAdapter.addFooterView(foot_chooseaftersales);
        cb_refund = head_chooseaftersales.findViewById(R.id.cb_refund);
        cb_refund_return = head_chooseaftersales.findViewById(R.id.cb_refund_return);
        tv_select_reason = foot_chooseaftersales.findViewById(R.id.tv_select_reason);
        ctl_refund = head_chooseaftersales.findViewById(R.id.ctl_refund);
        ctl_return = head_chooseaftersales.findViewById(R.id.ctl_return);
        cb_store = foot_chooseaftersales.findViewById(R.id.cb_store);
        cb_floor = foot_chooseaftersales.findViewById(R.id.cb_floor);
        et_reason = foot_chooseaftersales.findViewById(R.id.et_reason);
        ctl_store_refund = foot_chooseaftersales.findViewById(R.id.ctl_store_refund);
        ctl_floor_return = foot_chooseaftersales.findViewById(R.id.ctl_floor_return);
        picry = foot_chooseaftersales.findViewById(R.id.picry);
        ctl_store_address = foot_chooseaftersales.findViewById(R.id.ctl_store_address);
        ctl_store_address.setVisibility(View.GONE);
        ctl_update_address = foot_chooseaftersales.findViewById(R.id.ctl_update_address);
        tv_update_address = foot_chooseaftersales.findViewById(R.id.tv_update_address);
        tv_store_address = foot_chooseaftersales.findViewById(R.id.tv_store_address);
        tv_phone = foot_chooseaftersales.findViewById(R.id.tv_phone);
        tv_name_phone = foot_chooseaftersales.findViewById(R.id.tv_name_phone);
        tv_address = foot_chooseaftersales.findViewById(R.id.tv_address);
        ctl_hint_address = foot_chooseaftersales.findViewById(R.id.ctl_hint_address);
        ctl_update_address.setVisibility(View.GONE);
        picry.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        pictureSelector = PictureSelector.create(requireActivity());
        localMedialist = new ArrayList<LocalMedia>();
        selectPicAdapter = new SelectPicAdapter();
        localMedialist.add(new LocalMedia());
        picry.setAdapter(selectPicAdapter);
        selectPicAdapter.setList(localMedialist);
        selectPicAdapter.setOnItem(new SelectPicAdapter.OnItemClick() {
            @Override
            public void Click(int position) {
                if (localMedialist.size() - 1 == position) {
                    if (TextUtils.isEmpty(localMedialist.get(position).getPath())) {
                        choicePic();
                    }
                }
            }

            @Override
            public void delete(int position) {
                localMedialist.remove(position);
                if (!TextUtils.isEmpty(localMedialist.get(localMedialist.size() - 1).getPath())) {
                    localMedialist.add(new LocalMedia());
                }
                selectPicAdapter.setList(localMedialist);
            }
        });
        //更换地址
        ctl_hint_address.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                start(ShopAddressSelectFragment.newInstance(true));
            }
        });
        ctl_update_address.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                start(ShopAddressSelectFragment.newInstance(true));
            }
        });
        tv_select_reason.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getCancelReason(getArguments().getString(EXTRA_ORDER_CODE));

            }
        });
        ctl_store_refund.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                goodsReturnType = "0";
                cb_store.setChecked(true);
                cb_floor.setChecked(false);
                //交易门店/主体
                ctl_store_address.setVisibility(View.VISIBLE);
                ctl_update_address.setVisibility(View.GONE);


            }
        });
        ctl_floor_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                goodsReturnType = "1";
                cb_floor.setChecked(true);
                cb_store.setChecked(false);
                ctl_store_address.setVisibility(View.GONE);
                ctl_update_address.setVisibility(View.VISIBLE);

            }
        });

        ctl_refund.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                type = "2";
                cb_refund.setChecked(true);
                cb_refund_return.setChecked(false);
            }
        });

        ctl_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                type = "3";
                cb_refund.setChecked(false);
                cb_refund_return.setChecked(true);
            }
        });

        tv_apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (type.isEmpty()) {
                    ToastUtils.show("请选择退款方式");
                    return;
                }
                if (goodsReturnType.isEmpty()) {
                    ToastUtils.show("请选择退货方式");
                    return;
                }

                MyreverseordercenterRequest myreverseordercenterRequest = new MyreverseordercenterRequest();
                List<MyreverseordercenterRequest.ItemListDTO> itemListDTOList = new ArrayList<>();

                for (int index = 0; index < selectresultlist.size(); index++) {
                    MyreverseordercenterRequest.ItemListDTO itemListDTO = new MyreverseordercenterRequest.ItemListDTO();
                    itemListDTO.setApplyUnionReturnAmount(BigDecimalUtils.multiply1(selectresultlist.get(index).getApplynum(), selectresultlist.get(index).getProductPriceSale()).toString());
                    itemListDTO.setGoodsStatus(1);
                    itemListDTO.setReturnProductItemNum(Integer.parseInt(selectresultlist.get(index).getApplynum()));
                    itemListDTO.setProportion(selectresultlist.get(index).getProportion());
                    itemListDTO.setSoItemId(selectresultlist.get(index).getSoItemId());
                    itemListDTOList.add(itemListDTO);
                }
                if (TextUtils.isEmpty(et_reason.getText().toString())) {
                    ToastUtils.show("请填写退款说明");
                    return;
                } else {
                    myreverseordercenterRequest.setReturnRemark(et_reason.getText().toString());
                }
                if (TextUtils.isEmpty(returnReason)) {
                    ToastUtils.show("请选择退款原因");
                    return;
                } else {
                    myreverseordercenterRequest.setReturnReason(returnReason);
                    myreverseordercenterRequest.setReturnReasonId(returnReasonId);
                }
                myreverseordercenterRequest.setItemList(itemListDTOList);
                myreverseordercenterRequest.setType(type);
                myreverseordercenterRequest.setGoodsReturnType(goodsReturnType);
                myreverseordercenterRequest.setOrderCode(getArguments().getString(EXTRA_ORDER_CODE));
                myreverseordercenterRequest.setReturnPicList(returnPicList);
                Log.v("--->myreverseo", "myreverseordercenterRequest=" + new Gson().toJson(myreverseordercenterRequest));
                showLoading();
                RetrofitClient.getInstance()
                        .getNewApiService()
                        .postMyreverseordercenter(myreverseordercenterRequest)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeOn(Schedulers.io())
                        .subscribe(result -> {
                            try {
                                String results = result.string();
                                Log.v("--->myreverseo", "myreverseordercenterRequest=" + results);
                                if (!TextUtils.isEmpty(results)) {
                                    MyreverseordercenterBean commonResultBean = new Gson().fromJson(results, MyreverseordercenterBean.class);
                                    if (commonResultBean.getCode().equals("0")) {
                                        startWithPop(AfterSaleDetailsFragment.newInstance(commonResultBean.getData().get(0)));
                                    } else {
                                        ToastUtils.show(commonResultBean.getMessage());
                                    }

                                }
                                hideLoading();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }, throwable -> {
                            Timber.e(throwable, throwable.getMessage());
                            hideLoading();
                        });
            }
        });
        tv_phone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doContractService(contactMobileNo);
            }
        });
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ADDRESSINFO);
        requireActivity().registerReceiver(broadcastReceiver, intentFilter);
        storeInfo();
    }

    private void getCancelReason(String orderNo) {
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
                        showCancelDialog(orderNo, result.getData().getCancelReasonList());
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void showCancelDialog(String orderNo, List<CancelOrderReason> list) {
        ApplySaleOrderReasonDialog.newInstance(getContext(), list)
                .setOnCheckListener(item -> {
                    tv_select_reason.setText(item.value);
                    cancelOrderReason = item;
                    returnReason = item.code;
                    returnReasonId = item.value;
                }).show();
    }

    private void choicePic() {
        for (int index = 0; index < localMedialist.size(); index++) {
            if (TextUtils.isEmpty(localMedialist.get(index).getPath())) {
                localMedialist.remove(index);
            }
        }
        pictureSelector.create(this)
                .openGallery(SelectMimeType.ofImage())
                .setImageEngine(new GlideEngine()) // 这里就是设置图片加载引擎
                .setMaxSelectNum(6)
                .setSelectedData(localMedialist) // 设置已被选中的数据
                .forResult(PictureConfig.CHOOSE_REQUEST);
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == PictureConfig.CHOOSE_REQUEST || requestCode == PictureConfig.REQUEST_CAMERA) {

                try {
                    ArrayList<LocalMedia> result = PictureSelector.obtainSelectorList(data);
                    updatePersonAvatar(result);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } else if (resultCode == RESULT_CANCELED) {
            if (localMedialist.size() == 0 || localMedialist.size() < 6) {
                localMedialist.add(new LocalMedia());
            }
            selectPicAdapter.setList(localMedialist);
        }
    }

    @SuppressLint("CheckResult")
    public void updatePersonAvatar(ArrayList<LocalMedia> urilist) throws Exception {
        localMedialist.clear();
        returnPicList.clear();
        showLoading();
        for (int index = 0; index < urilist.size(); index++) {
            final InputStream inputStream = getContext().getContentResolver().openInputStream(Uri.parse(urilist.get(index).getPath()));
            final byte[] bytes = FileUtil.toByteArray(inputStream);
            final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

            StringBuilder stringBuilder = new StringBuilder().append("data:image/png;base64,").append(photoBase64);
            String str = stringBuilder.toString();

            HashMap<String, String> map = new HashMap<>();
            map.put("file", str);

            RetrofitClient.getInstance().getNewApiService().updatePersonAvatar1(map)
                    .map(new ResultCodeTransformFunction<>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        if (!TextUtils.isEmpty(result.getUrl())) {
                            LocalMedia localMedia = new LocalMedia();
                            localMedia.setPath(result.getUrl());
                            localMedialist.add(localMedia);

                            returnPicList.add(result.getUrl());
                        }
                        if (urilist.size() == localMedialist.size()) {
                            if (localMedialist.size() < 6) {
                                localMedialist.clear();
                                localMedialist.addAll(urilist);
                                localMedialist.add(new LocalMedia());
                            }
                            selectPicAdapter.setList(localMedialist);
                            hideLoading();
                            Log.v("--->returnPicList", "gson=" + new Gson().toJson(returnPicList));
                        }

                    }, throwable -> {
                        hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });
        }

    }

    @SuppressLint("CheckResult")
    public void storeInfo() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShopMessageData(getArguments().getString(STOREID, "").toString())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==", "==" + result.data);
                    hideLoading();
                    if (result != null && result.code.equals("0")) {

                        tv_store_address.setText("门店地址:" + result.data.detailAddress);
                        contactMobileNo = result.data.contactMobileNo;
                    }
                }, throwable -> {
                    hideLoading();
                    Log.e("=====resultgetMessage==", "==" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private PopupWindow popupWindowShop;

    private void ShowCenterDialog(ShopMessageDataBean result) {
        if (popupWindowShop != null) {
            if (popupWindowShop.isShowing()) {
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_centershop_messagelayout, null);
        popupWindowShop = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowShop.setFocusable(true);
        popupWindowShop.setOutsideTouchable(true);
        popupWindowShop.setAnimationStyle(R.style.anim_popup_centerbar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        TextView tv_mendianMessage = inflateCard.findViewById(R.id.tv_mendianMessage);
        TextView tv_mendianAddress = inflateCard.findViewById(R.id.tv_mendianAddress);
        TextView tv_mendianPhone = inflateCard.findViewById(R.id.tv_mendianPhone);
        tv_mendianMessage.setText("" + result.data.storeName);
        tv_mendianAddress.setText("" + result.data.provinceName + result.data.cityName + result.data.regionName + result.data.detailAddress);
        tv_mendianPhone.setText("" + result.data.contactMobileNo);

        popupWindowShop.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.btn_closeBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowShop.dismiss();
            }
        });
        popupWindowShop.showAtLocation(getActivity().findViewById(R.id.all_linyout),
                Gravity.CENTER, 0, 0);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(AddressChangeSuccessEvent event) {
        switch (event.getType()) {
            case AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS:
                //修改地址成功
                Log.v("结算页", "修改地址成功");
                ISupportFragment fragment = getTopFragment();
                if (fragment instanceof ShopAddressSelectFragment) {
                    CheckStore();
                }
                break;
        }
    }

    private void CheckStore() {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> options = new HashMap<>();
        options.put("positioner", positioner);
        options.put("businessType", "1");
        options.put("activityPlatform", "1");
        String userAddressId = ShareInfo.getInstance().getAddressId();
        options.put("userAddressId", userAddressId);
        HttpObserver<WalmartCheckoutBean> httpObserver = new HttpObserver<WalmartCheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(WalmartCheckoutBean walmartCheckoutBean) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("--->WalmartCheckoutBean", "walmartCheckoutBean" + new Gson().toJson(walmartCheckoutBean));
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                DialogUtil.dismissYJGLoadingDialog();

            }
        };
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .initorder(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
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

    BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (intent.getAction().equals(ADDRESSINFO)) {
                    AddressInfo addressInfo = JSON.parseObject(intent.getStringExtra(ADDRESSINFO), AddressInfo.class);
                    Log.v("--->addressInfo", "addressInfo=" + intent.getStringExtra(ADDRESSINFO));
                    tv_name_phone.setText(addressInfo.userName + " " + addressInfo.mobile);
                    tv_address.setText(addressInfo.detailAddress);
                    if (TextUtils.isEmpty(addressInfo.detailAddress)) {
                        ctl_hint_address.setVisibility(View.VISIBLE);
                        tv_name_phone.setVisibility(View.GONE);
                        tv_address.setVisibility(View.GONE);
                    } else {
                        ctl_hint_address.setVisibility(View.GONE);
                        tv_name_phone.setVisibility(View.VISIBLE);
                        tv_address.setVisibility(View.VISIBLE);
                    }
                }
            } catch (Exception e) {

            }

        }
    };
}
