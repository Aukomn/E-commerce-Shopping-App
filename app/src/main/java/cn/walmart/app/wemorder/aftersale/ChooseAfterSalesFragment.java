package cn.walmart.app.wemorder.aftersale;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import static cn.walmart.app.wemutil.PermissionsUtils.PERMISSION_CAMERA;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.ArrayMap;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.shuyu.gsyvideoplayer.utils.NetworkUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import com.zhihu.matisse.internal.entity.CaptureStrategy;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.location.CurrentAddressInfo;
import cn.walmart.app.wemorder.aftersale.adapter.ChooseAfterSalesAdapter;
import cn.walmart.app.wemorder.aftersale.adapter.SelectPicAdapter;
import cn.walmart.app.wemorder.allorder.ToEvaluateShopFragment;
import cn.walmart.app.wemorder.allorder.bean.ImageLocalMedia;
import cn.walmart.app.wemorder.allorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.wemorder.allorder.bean.MyreverseordercenterRequest;
import cn.walmart.app.wemorder.dialog.ApplySaleOrderReasonDialog1;
import cn.walmart.app.wemorder.dialog.StoreaAddressDialog;
import cn.walmart.app.wemorder.order.aftersales.bean.MyreverseordercenterBean;
import cn.walmart.app.wemorder.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.wemorder.order.platform.bean.CancelOrderReason;
import cn.walmart.app.wemorder.orderbean.LocalMedia;
import cn.walmart.app.wemother.address.viewmodel.AddressViewModel;
import cn.walmart.app.wemusercenter.usercenter.bean.GetUrlPicBean;
import cn.walmart.app.wemutil.BigDecimalUtils;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.FileUtil;
import cn.walmart.app.wemutil.NewGlideEngine;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

//申请售后
public class ChooseAfterSalesFragment extends BaseFragment implements EasyPermissions.PermissionCallbacks{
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
    LinearLayout ly_bottom;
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

    SelectPicAdapter selectPicAdapter;

    ArrayList<String> returnPicList;
    ConstraintLayout ctl_store_address;
    ConstraintLayout ctl_update_address;
    StoreaAddressDialog storeaAddressDialog;
    TextView tv_store_address;
    TextView tv_phone;
    String contactMobileNo = "";
    TextView tv_name_phone;
    TextView tv_address;
    MyorderdetailOrderBean myorderdetailOrderBean;
    @BindView(R.id.tv_return_fee)
    TextView tv_return_fee;
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    private AddressViewModel mAddressViewModel;
    String returnFlag;
    Uri photoUri;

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
    public static final String RETURNFLAG = "returnFlag";
    public static final String extField1O = "extField1Order";
    public   String extField1Order="" ;
    private String orderCode;

    public static ChooseAfterSalesFragment newInstance(String orderCode, String selectresult, String storeId, String returnFlag ,String extField1) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putString(ITEMLIST, selectresult);
        bundle.putString(STOREID, storeId);
        bundle.putString(RETURNFLAG, returnFlag);
        bundle.putString(extField1O, extField1);

        ChooseAfterSalesFragment fragment = new ChooseAfterSalesFragment();
        fragment.setArguments(bundle);
        return fragment;
    }
    public static boolean checkStoragePermission(Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }
    @SuppressLint({"CheckResult", "MissingInflatedId"})
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        orderCode= getArguments().getString(EXTRA_ORDER_CODE);
        storeaAddressDialog = new StoreaAddressDialog(requireContext());
        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });
        returnPicList = new ArrayList<>();
        returnPicList.add("");
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        chooseAfterSalesAdapter = new ChooseAfterSalesAdapter();
        //添加默认的分割线
        try {
            returnFlag= getArguments().getString(RETURNFLAG);
            extField1Order=getArguments().getString(extField1O);
            selectresultlist = JSON.parseArray(getArguments().getString(ITEMLIST, ""), MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.class);
            Log.d("=====selectresultlist", new Gson().toJson(selectresultlist));

            for (int index = 0; index < selectresultlist.size(); index++) {

                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = selectresultlist.get(index).getSupportedReturnTypes();
                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionBean> proportionBeanList = new ArrayList<>();
                for (int kkk = 0; kkk < supportedReturnTypes.size(); kkk++) {
                    if (supportedReturnTypes.get(kkk).getType().equals("2")) {
                        if(supportedReturnTypes.get(kkk).getProportionMap()!=null){
                            Map map = JSONObject.parseObject(supportedReturnTypes.get(kkk).getProportionMap(), Map.class);
//                        Log.d("====map==","=="+map.toString());
                            if (map.size() > 0) {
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
                                    int listSize = proportionBeanList.size();
                                    if (listSize>0){
                                        for (int j = listSize-1; j > -1;j--){
                                            String old = proportionBeanList.get(j).getDecimal();
                                            if (BigDecimalUtils.compareBig2(proportionDTO3.getDecimal(), old) == 1){
                                                if (j == listSize-1){
                                                    proportionBeanList.add(proportionDTO3);
                                                }else {
                                                    proportionBeanList.add(j+1,proportionDTO3);
                                                }
                                                break;
                                            }
                                        }
                                    }else {
                                        proportionBeanList.add(proportionDTO3);
                                    }

                                }

                            }
                        }

                    }
                }

                selectresultlist.get(index).setProportionlist(proportionBeanList);

                for (int kkk = 0; kkk < selectresultlist.get(index).getSupportedReturnTypes().size(); kkk++) {
                    Log.v("--->selectresultlist", "getSupportedReturnTypes=" + selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getType());
                    if (selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getType().equals("2")||selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getType().equals("3")) {
                        selectresultlist.get(index).setTotalAmount(BigDecimalUtils.multiply1(selectresultlist.get(index).getProductPriceSale(), selectresultlist.get(index).getApplynum()).toString());
                    }
                }
                Log.v("--->selectresultlist", "2");
            }

            tv_apply.setText("提交申请(" + selectresultlist.size() + ")");
            chooseAfterSalesAdapter.setNewData(selectresultlist);

            recyclerview.setAdapter(chooseAfterSalesAdapter);
            for (int index = 0; index < selectresultlist.size(); index++) {
                addresult = BigDecimalUtils.add1(addresult, selectresultlist.get(index).getTotalAmount()).toString();
            }

            tvPrice.setText(PriceUtils.formatPrice(addresult));
            chooseAfterSalesAdapter.setChoosepercent(new ChooseAfterSalesAdapter.Choosepercent() {
                @Override
                public void selectResultVoid() {
                    addresult = "0";
                    for (int index = 0; index < selectresultlist.size(); index++) {
                        addresult = BigDecimalUtils.add1(addresult, selectresultlist.get(index).getTotalAmount()).toString();
                    }
                    if(returnFlag.equals("1")){
                        double addresultprice=myorderdetailOrderBean.getData().getOrderShareAmount().getAmountSharePackaging()+Double.parseDouble(myorderdetailOrderBean.getData().getOrderShareAmount().getAmountShareDeliveryFee());
                        double priceAll=Double.parseDouble(addresult)+addresultprice;
                        tvPrice.setText(PriceUtils.formatPrice(priceAll));
                    }else {
                        double priceAll=Double.parseDouble(addresult);
                        tvPrice.setText(PriceUtils.formatPrice(priceAll));
                    }


                }
            });
        } catch (Exception e) {
            e.printStackTrace();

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
        TextView tv_wordText=foot_chooseaftersales.findViewById(R.id.tv_wordText);
        et_reason.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
            @Override
            public void afterTextChanged(Editable s) {
                String content=s.toString().trim();
                if(content.length()>0){
                    if (s.length()>=200){
                        showToast("字数超出范围");
                    }
                    if(s.length()>200){
                        String content2=et_reason.getText().toString();
                        String sss=content2.substring(0,200);
                        et_reason.setText(sss);
                        tv_wordText.setText(Html.fromHtml("<font color='#111314'>" + sss.length() + "</font>"+"/200"));

                    }else {
                        tv_wordText.setText(Html.fromHtml("<font color='#111314'>" + content.length() + "</font>"+"/200"));
                    }

                }
            }
        });
        et_reason.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent motionEvent) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
                switch (motionEvent.getAction() & MotionEvent.ACTION_MASK) {
                    case MotionEvent.ACTION_MOVE:
                        et_reason.setFocusable(false);
                        break;
                    case MotionEvent.ACTION_UP:
                        et_reason.setFocusable(true);
                        et_reason.setFocusableInTouchMode(true);
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                        break;
                }
                return false;
            }
        });

        ctl_store_refund = foot_chooseaftersales.findViewById(R.id.ctl_store_refund);
        ctl_floor_return = foot_chooseaftersales.findViewById(R.id.ctl_floor_return);
        picry = foot_chooseaftersales.findViewById(R.id.picry);
        ctl_store_address = foot_chooseaftersales.findViewById(R.id.ctl_store_address);
        ctl_store_address.setVisibility(View.GONE);
        ctl_update_address = foot_chooseaftersales.findViewById(R.id.ctl_update_address);
        ly_bottom = foot_chooseaftersales.findViewById(R.id.ly_bottom);
        tv_store_address = foot_chooseaftersales.findViewById(R.id.tv_store_address);
        tv_phone = foot_chooseaftersales.findViewById(R.id.tv_phone);
        tv_name_phone = foot_chooseaftersales.findViewById(R.id.tv_name_phone);
        tv_address = foot_chooseaftersales.findViewById(R.id.tv_address);

        ctl_update_address.setVisibility(View.GONE);
        picry.setLayoutManager(new GridLayoutManager(requireContext(), 4));

        selectPicAdapter = new SelectPicAdapter();

        picry.setAdapter(selectPicAdapter);
        selectPicAdapter.setList(returnPicList);
        selectPicAdapter.setOnItem(new SelectPicAdapter.OnItemClick() {
            @Override
            public void Click(int position) {
                if (!NetworkUtils.isConnected(requireContext())) {
                    ToastUtils.show(R.string.network_errormsg);
                    return;
                }
                if (TextUtils.isEmpty(returnPicList.get(position))) {
                    //addImage();
                    if ( checkStoragePermission(getActivity())) {
                        Matisse.from(getActivity())
                                .choose(MimeType.ofImage(), false)
                                .countable(true)
                                .capture(true)//相机是否使用
                                .theme(R.style.Matisse_Dracula)
                                .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
                                .maxSelectable(7- returnPicList.size())
                                .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                                .thumbnailScale(0.85f)
                                .imageEngine(new NewGlideEngine())
                                .showSingleMediaType(true)
                                .originalEnable(true)
                                .maxOriginalSize(1)
                                .autoHideToolbarOnSingleTap(true)
                                .forResult(Constant.CHOOSE_REQUEST);
                    }else {
                        PermissionsUtils.getInstance(ChooseAfterSalesFragment.this, new PermissionsUtils.OnPermissionListener() {
                            @Override
                            public void isResult(boolean isSuccess) {
                                Log.d("===权限==","=="+isSuccess);
                                if (isSuccess){
                                    Dexter.withActivity(getActivity())
                                            .withPermissions(
                                                    Manifest.permission.CAMERA,
                                                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                                    Manifest.permission.READ_MEDIA_IMAGES,
                                                    Manifest.permission.READ_EXTERNAL_STORAGE)
                                            .withListener(new BaseMultiplePermissionsListener() {
                                                @Override
                                                public void onPermissionsChecked(MultiplePermissionsReport report) {
                                                    super.onPermissionsChecked(report);
                                                    Log.d("===report=1=","report=="+report.areAllPermissionsGranted());
//                                                    if (report.areAllPermissionsGranted()) {
                                                    Matisse.from(getActivity())
                                                            .choose(MimeType.ofImage(), false)
                                                            .countable(true)
                                                            .capture(true)//相机是否使用
                                                            .theme(R.style.Matisse_Dracula)
                                                            .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
                                                            .maxSelectable(7- returnPicList.size())
                                                            .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                                                            .thumbnailScale(0.85f)
                                                            .imageEngine(new NewGlideEngine())
                                                            .showSingleMediaType(true)
                                                            .originalEnable(true)
                                                            .maxOriginalSize(1)
                                                            .autoHideToolbarOnSingleTap(true)
                                                            .forResult(Constant.CHOOSE_REQUEST);
//
//                                                    }
                                                }
                                            })
                                            .check();
                                }
                            }
                        }).showPermissionDialog(PERMISSION_CAMERA);
                    }
                }
            }

            @Override
            public void delete(int position) {
                returnPicList.remove(position);
                if (returnPicList.size() < 6) {
                    if (!TextUtils.isEmpty(returnPicList.get(returnPicList.size() - 1))) {
                        returnPicList.add("");
                    }
                }
                selectPicAdapter.setList(returnPicList);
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
        ctl_store_address.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                storeaAddressDialog.show();
            }
        });
        ly_bottom.setVisibility(View.INVISIBLE);
        ctl_refund.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ly_bottom.setVisibility(View.INVISIBLE);
                type = "2";
                cb_refund.setChecked(true);
                cb_refund_return.setChecked(false);
                selectPicAdapter.setRefree(2);

            }
        });

        ctl_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ly_bottom.setVisibility(View.VISIBLE);
                type = "3";
                selectPicAdapter.setRefree(3);

                cb_refund.setChecked(false);
                cb_refund_return.setChecked(true);
                if(!TextUtils.isEmpty(extField1Order)&&extField1Order.equals("1")){//仅极速达订单可选前往门店
                    ctl_store_refund.setVisibility(View.VISIBLE);
                }else {
                    ctl_store_refund.setVisibility(View.GONE);

                }



            }
        });
//        ctl_update_address.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                startForResult(ShopAddressSelectFragment.newInstance("1"),1000);
//            }
//        });
        tv_apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!NetworkUtils.isConnected(requireContext())) {
                    ToastUtils.show(R.string.network_errormsg);
                    return;
                }

                if (type.isEmpty()) {
                    showToast("请选择我要退款（无需退货）或者我要退货退款");

                    return;
                }
                if (type.equals("3") && goodsReturnType.isEmpty()) {
                    showToast("请选择前往门店或上门取货");
                    recyclerview.scrollToPosition(chooseAfterSalesAdapter.getItemCount()-1);

                    return;
                }

                MyreverseordercenterRequest myreverseordercenterRequest = new MyreverseordercenterRequest();
                List<MyreverseordercenterRequest.ItemListDTO> itemListDTOList = new ArrayList<>();
                myreverseordercenterRequest.setGoodsStatus(1);
                for (int index = 0; index < selectresultlist.size(); index++) {
                    MyreverseordercenterRequest.ItemListDTO itemListDTO = new MyreverseordercenterRequest.ItemListDTO();
                    for (int kkk = 0; kkk < selectresultlist.get(index).getSupportedReturnTypes().size(); kkk++) {
                        if (selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getType().equals("2")||selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getType().equals("3")) {
                            if(!TextUtils.isEmpty(selectresultlist.get(index).getProportion())){
                                String amount=BigDecimalUtils.multiply1(selectresultlist.get(index).getApplynum(), selectresultlist.get(index).getProductPriceSale()).toString();
                                double amountall=Double.parseDouble(selectresultlist.get(index).getProportion())*Double.parseDouble(amount);
                                double shouhou=Double.parseDouble(selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getAvailableReturnProductAmount());
                                Log.d("====大于可售后金额=1=",amountall+"=="+shouhou);
                                if(Double.parseDouble(amount)>shouhou){
                                    itemListDTO.setApplyUnionReturnAmount(shouhou+"");
                                }else {
                                    itemListDTO.setApplyUnionReturnAmount(amountall+"");
                                }
                            }else {
                                String amountall=BigDecimalUtils.multiply1(selectresultlist.get(index).getApplynum(), selectresultlist.get(index).getProductPriceSale()).toString();
                                double shouhou=Double.parseDouble(selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getAvailableReturnProductAmount());
                                Log.d("====大于可售后金额=2=",amountall+"=="+shouhou);
                                if(Double.parseDouble(amountall)>shouhou){
                                    itemListDTO.setApplyUnionReturnAmount(shouhou+"");
                                }else {
                                    itemListDTO.setApplyUnionReturnAmount(amountall);
                                }
                            }
                        }else {
                            String amountall=BigDecimalUtils.multiply1(selectresultlist.get(index).getApplynum(), selectresultlist.get(index).getProductPriceSale()).toString();
                            double shouhou=Double.parseDouble(selectresultlist.get(index).getSupportedReturnTypes().get(kkk).getAvailableReturnProductAmount());
                            Log.d("====大于可售后金额=3=",amountall+"=="+shouhou);
                            if(Double.parseDouble(amountall)>shouhou){
                                itemListDTO.setApplyUnionReturnAmount(shouhou+"");
                            }else {
                                itemListDTO.setApplyUnionReturnAmount(amountall);
                            }
                        }
                    }
                    Log.d("===getProportion==","==1=="+selectresultlist.get(index).getProportion());

                    itemListDTO.setReturnProductItemNum(Integer.parseInt(selectresultlist.get(index).getApplynum()));
                    if (!TextUtils.isEmpty(selectresultlist.get(index).getProportion())) {
//                        itemListDTO.setProportion("1");
                        itemListDTO.setProportion(selectresultlist.get(index).getProportion());
                    }
                    itemListDTO.setSoItemId(selectresultlist.get(index).getSoItemId());
                    itemListDTOList.add(itemListDTO);
                }
                if (TextUtils.isEmpty(et_reason.getText().toString())) {
                    showToast("请填写退款说明");

                    return;
                } else {
                    myreverseordercenterRequest.setReturnRemark(et_reason.getText().toString());
                }

                if (TextUtils.isEmpty(returnReason)) {
                    showToast("请选择退款原因");

                    return;
                } else {
                    myreverseordercenterRequest.setReturnReason(returnReasonId);
                    myreverseordercenterRequest.setReturnReasonId(returnReason);
                }
                if(type.equals("3")&&returnPicList.size()<=1){
                    showToast("请上传凭证");
                    return;
                }

                myreverseordercenterRequest.setItemList(itemListDTOList);
                myreverseordercenterRequest.setType(type);
                myreverseordercenterRequest.setOrderCode(getArguments().getString(EXTRA_ORDER_CODE));
                for (int index = 0; index < returnPicList.size(); index++) {
                    if (TextUtils.isEmpty(returnPicList.get(index))) {
                        returnPicList.remove(index);
                    }
                }

                myreverseordercenterRequest.setReturnPicList(returnPicList);
                Log.v("--->goodsReturnType", "goodsReturnType=" + goodsReturnType + ",type=" + type);
                myreverseordercenterRequest.setGoodsReturnType(goodsReturnType);
                Log.d("=====提交售后==", "=" + new Gson().toJson(myreverseordercenterRequest));
                showLoading();
                RetrofitClient.getInstance()
                        .getNewApiService()
                        .postMyreverseordercenter(myreverseordercenterRequest)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeOn(Schedulers.io())
                        .subscribe(result -> {
                            try {
                                hideLoading();
                                String results = result.string();
                                Log.v("====售后申请==", "myreverseordercenterRequest=" + results);
                                if (!TextUtils.isEmpty(results)) {
                                    MyreverseordercenterBean commonResultBean = new Gson().fromJson(results, MyreverseordercenterBean.class);
                                    if (commonResultBean.getCode().equals("0")) {
                                        showToast("提交成功，请耐心等待处理");
                                        startWithPop(AfterSaleDetailsFragment.newInstance(commonResultBean.getData().get(0)));
                                    } else {
                                        showToast(commonResultBean.getMessage());
                                    }

                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }, throwable -> {
                            Timber.e(throwable, throwable.getMessage());
                            hideLoading();
                        });
            }
        });

        tv_select_reason.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!NetworkUtils.isConnected(requireContext())) {
                    ToastUtils.show(R.string.network_errormsg);
                    return;
                }
                getCancelReason(getArguments().getString(EXTRA_ORDER_CODE));
            }
        });
        mAddressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        storeInfo();
        getmyorderdetailOrderCode();
        upStarEventPoint();
    }
    /**
     * 进入页面上报
     */
    private void upStarEventPoint(){
        if(getPreFragment()!=null){
            referPageUrl=getPreFragment().getClass().getName();
        }
        ParamExt paramExt=new ParamExt();
        paramExt.setOrder_id(orderCode);
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.serviceApply; // 页面主路径
        path.pageName="售后申请"; // 页面名称
        path.pageId=""+orderCode; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===进入上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true,path,paramExt);

    }
    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }
    /**
     * 页面离开上报
     */
    private void upEndEventPoint(){
        ParamExt paramExt=new ParamExt();
        paramExt.setOrder_id(orderCode);
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.serviceApply; // 页面主路径
        path.pageName="售后申请"; // 页面名称
        path.pageId=orderCode; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===离开上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path,paramExt);

    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateRecyImage(ImageLocalMedia event) {
        if(event!=null&&event.isImageShow()){
            List<LocalMedia> localList=event.getSelectList();
            Log.d("====回掉==","=333="+localList.size());
            for (int img=0;img<localList.size();img++) {
                doUploadPhoto(localList.get(img).getUriPath());
            }
//           baseRVAdapterImage.notifyItemChanged(imageSelPosinson);
//           baseRVAdapterAll.notifyItemChanged(imageSelPosinfather);
        }
    }
    @SuppressLint("CheckResult")
    public void storeInfo() {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShopMessageData(getArguments().getString(STOREID, ""))
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
//                    Log.d("=====STOREID==", "==" + new Gson().toJson(result.data));
                    hideLoading();
                    if (result != null && result.code.equals("0")) {
                        String address="门店地址：" + result.data.provinceName + result.data.cityName + result.data.regionName + result.data.detailAddress + result.data.storeName+"<font color='#0787F3'>" + " 联系方式" + "</font>";

                        tv_store_address.setText(Html.fromHtml(address));
                        contactMobileNo = result.data.contactMobileNo;
                        storeaAddressDialog.setdata(result.data);
                    }
                }, throwable -> {
                    hideLoading();
                    Log.e("=====resultgetMessage==", "==" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getmyorderdetailOrderCode(getArguments().getString(EXTRA_ORDER_CODE), "fdpimcsro")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    try {
                        String results = result.string();
                          myorderdetailOrderBean = JSON.parseObject(results, MyorderdetailOrderBean.class);
                        if (myorderdetailOrderBean.getCode().equals("0")) {
                            tv_name_phone.setText(myorderdetailOrderBean.getData().getGoodReceiverName() + "  " + myorderdetailOrderBean.getData().getGoodReceiverMobile());
                            tv_address.setText(myorderdetailOrderBean.getData().getFullGoodReceiverAddress());
                            if(returnFlag.equals("1")){
                                if (!TextUtils.isEmpty(myorderdetailOrderBean.getData().getOrderShareAmount().getAmountShareDeliveryFee())) {
//                                    tv_return_fee.setVisibility(View.VISIBLE);
                                    tv_return_fee.setText("(包装费" + PriceUtils.formatPrice(myorderdetailOrderBean.getData().getOrderShareAmount().getAmountSharePackaging()) + ",运费" +PriceUtils.formatPrice(Double.parseDouble(myorderdetailOrderBean.getData().getOrderShareAmount().getAmountShareDeliveryFee()))+ ")");
                                    double peiceall=0;
                                    for (int index = 0; index < selectresultlist.size(); index++) {
                                        peiceall =peiceall+Double.parseDouble(selectresultlist.get(index).getTotalAmount());
                                    }
                                    double addresultprice=myorderdetailOrderBean.getData().getOrderShareAmount().getAmountSharePackaging()+Double.parseDouble(myorderdetailOrderBean.getData().getOrderShareAmount().getAmountShareDeliveryFee());
                                    double priceAll=peiceall+addresultprice;
                                    tvPrice.setText(PriceUtils.formatPrice(priceAll));

                                } else {
                                    tv_return_fee.setVisibility(View.GONE);
                                }
                            }else {
                                tv_return_fee.setVisibility(View.GONE);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.v("--->Exception", "getMessage=" + e.getMessage());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                });
    }

    private void getCancelReason(String orderNo) {
        List<String> list = new ArrayList<>();
        list.add("RETURN_REASON_NEW");
        Map<String, Object> params = new ArrayMap<>();
        params.put("categorys", list);
        params.put("platformId", 3);
        showLoading();
//        RetrofitClient.getInstance().getNewApiService()
//                .getCancelReason(params)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    Log.v("--->getCancelReason", "" + new Gson().toJson(result));
//                    hideLoading();
//                    List<CancelOrderReason> cancelReasonList = result.getData().getCancelReasonList();
//
//                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
//                        showCancelDialog( result.getData().getCancelReasonList());
//                    }
//                }, throwable -> {
//                    hideLoading();
//
//                    Timber.e(throwable, throwable.getMessage());
//                });

        RetrofitClient.getInstance().getNewApiService()
                .getCancelReason1(params)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String result = responseBody.string();
//                            Log.d("===原因==","=="+result);
                            org.json.JSONObject jsonObject = new org.json.JSONObject(result);
                            List<CancelOrderReason> cancelOrderReasonList = new ArrayList<>();
                            ConcurrentHashMap<String, String> proportionMap = JSONObject.parseObject(jsonObject.getJSONObject("data").getJSONObject("RETURN_REASON_NEW").toString(), ConcurrentHashMap.class);
                            for (ConcurrentHashMap.Entry<String, String> entry : proportionMap.entrySet()) {
                                cancelOrderReasonList.add(new CancelOrderReason(entry.getKey(), entry.getValue()));
                            }
                            cancelOrderReasonList.add(cancelOrderReasonList.get(0));
                            cancelOrderReasonList.remove(0);
                            showCancelDialog(cancelOrderReasonList);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(Throwable e) {

                    }

                    @Override
                    public void onComplete() {
                        hideLoading();
                    }
                });
    }

    private void showCancelDialog(List<CancelOrderReason> list) {
        ApplySaleOrderReasonDialog1.newInstance(getContext(), list, returnReason)
                .setOnCheckListener(item -> {
                    tv_select_reason.setText(item.value);
                    cancelOrderReason = item;
                    returnReason = item.code;
                    returnReasonId = item.value;
                }).show();
    }

    CurrentAddressInfo currentAddressInfo;

//    @Override
//    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
//        super.onFragmentResult(requestCode, resultCode, data);
//        try {
//            if(requestCode==1000){
//                if(!TextUtils.isEmpty(data.getString(Constant.CURRENTADDRESSINFO))){
//                    currentAddressInfo=     new Gson().fromJson(data.getString(Constant.CURRENTADDRESSINFO),CurrentAddressInfo.class);
//                    tv_name_phone.setText(currentAddressInfo.deliveryAddressInfo.userName+"  "+currentAddressInfo.deliveryAddressInfo.mobile);
//                    tv_address.setText(currentAddressInfo.deliveryAddressInfo.detailAddress);
//                }
//            }
//        }catch (Exception e){
//        }
//    }
private List<Uri> mCurrentSelecteduri = new ArrayList<>();//图片集合
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d("===","==="+"=="+resultCode);
        if (data == null || data.getExtras() == null) {
            return;
        }
        if (requestCode == Constant.CHOOSE_REQUEST) {
            ImageLocalMedia imageLocalMedia = new ImageLocalMedia(true);
            List<LocalMedia> localList = new ArrayList<>();
            mCurrentSelecteduri = Matisse.obtainResult(data);
            Log.d("====回掉==", "=222=" + mCurrentSelecteduri.size());
            for (Uri uripath : mCurrentSelecteduri) {
//                LocalMedia localMedia = new LocalMedia();
//                localMedia.setUriPath(uripath);
//                localMedia.setPath(uripath.getPath());
//                localList.add(localMedia);
                doUploadPhoto(uripath);

            }
//            imageLocalMedia.setSelectList(localList);

        }

        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_TAKE_PHOTO:
                case REQUEST_CODE_CHOICE_PHOTO:
                    if (data != null) {
                        photoUri = data.getData();
                    }
                    doUploadPhoto(photoUri);
                    break;
            }
        }
    }

    @SuppressLint("CheckResult")
    private void doUploadPhoto(Uri photoUri) {
        DialogUtil.showLoadingDialog(getContext());
        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {

                        final InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                        Bitmap bm = BitmapFactory.decodeStream(inputStream);
                        String urlType = "";
                        if (uri != null && uri.toString().contains(".")) {
                            urlType = uri.toString().substring(uri.toString().lastIndexOf("."));
                        }
                        final byte[] bytes = FileUtil.bmpToByteArray(bm, urlType);
                        final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

                        String str = "data:image/png;base64," + photoBase64;
                        Timber.i("Uri: %s, Base64：%s ", uri.toString(), photoBase64);

                        HashMap<String, String> map = new HashMap<>();
                        map.put("file", str);
                        Log.v("accv", "photoBase64==" + photoBase64);
                        return RetrofitClient.getInstance().getNewApiService()
                                .putStringWithForm(map)
                                .map(new ResultCodeTransformFunction<>());
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(uploadVO -> {
                    Log.v("--->uploadVO", "getUrl=" + uploadVO.getUrl());
                    DialogUtil.dismissLoadingDialog();
                    returnPicList.add(returnPicList.size() - 1, uploadVO.getUrl());
                    if (returnPicList.size() == 7) {
                        for (int index = 0; index < returnPicList.size(); index++) {
                            if (TextUtils.isEmpty(returnPicList.get(index))) {
                                returnPicList.remove(index);
                            }
                        }
                    }
                    selectPicAdapter.setList(returnPicList);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //添加图片
    private void addImage() {
        QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_choice_picture_source)
                .config(new QuickPopupConfig()
                        .gravity(Gravity.BOTTOM)
                        .withShowAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(1f, 0f, 400))
                        .withDismissAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(0, 1f, 400))
                        .withClick(R.id.btn_cancel, null, true)
                        .withClick(R.id.tv_take_photo, v -> {
                            doTakePhotoWithVerifyPermissions();
                        }, true)
                        .withClick(R.id.tv_choice_photo, v -> {
                            doChoicePhotoWithVerifyPermissions();
                        }, true)
                )
                .show();
    }


    private void doTakePhotoWithVerifyPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.areAllPermissionsGranted()) {
                            doTakePhoto();
                        }
                    }
                })
                .check();
    }

    private void doTakePhoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        // Ensure that there's a camera activity to handle the intent
        if (takePictureIntent.resolveActivity(getContext().getPackageManager()) != null) {
            // Create the File where the photo should go
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                // Error occurred while creating the File
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                final String packageName = getContext().getPackageName();
                photoUri = FileProvider.getUriForFile(getContext(),
                        packageName + ".fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(takePictureIntent, REQUEST_CODE_TAKE_PHOTO);
            }
        }
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        Timber.e("File: %s", image.getAbsolutePath());

        return image;
    }

    private void doChoicePhotoWithVerifyPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.areAllPermissionsGranted()) {
                            doChoicePhoto();
                        }
                    }
                })
                .check();
    }

    private void doChoicePhoto() {
        final Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_CHOICE_PHOTO);
    }

    @Override
    public void onPermissionsGranted(int requestCode, List<String> perms) {
        if(perms.toString().contains("android.permission.READ_MEDIA_IMAGES")||perms.toString().contains("android.permission.CAMERA")){
            Matisse.from(this)
                    .choose(MimeType.ofImage(), false)
                    .countable(true)
                    .capture(true)//相机是否使用
                    .theme(R.style.Matisse_Dracula)
                    .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
                    .maxSelectable(7- returnPicList.size())
                    .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                    .thumbnailScale(0.85f)
                    .imageEngine(new NewGlideEngine())
                    .showSingleMediaType(true)
                    .originalEnable(true)
                    .maxOriginalSize(1)
                    .autoHideToolbarOnSingleTap(true)
                    .forResult(Constant.CHOOSE_REQUEST);
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, List<String> perms) {
        Log.d("===perms=22=",checkStoragePermission(App.getInstance())+"==000"+perms.toString());

    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        EasyPermissions.onRequestPermissionsResult(requestCode,permissions,grantResults,this);
    }
}
