package com.yijiago.ecstore.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.order.aftersales.RefundType;
import com.yijiago.ecstore.order.aftersales.bean.AfterSalesReasonsBean;
import com.yijiago.ecstore.order.aftersales.bean.RefundCauseBean;
import com.yijiago.ecstore.order.aftersales.bean.RefundChangeNumBean;
import com.yijiago.ecstore.order.aftersales.bean.RefundProductParametersBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.popup.AfterSalesReasonsPopup;
import com.yijiago.ecstore.popup.LogisticsTracePopup;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.business.BuyWidget2;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnCheckedChanged;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;


//申请售后
@SuppressLint("CheckResult")
public class ApplyAfterSaleFragment extends BaseFragment {

    public static final String EXTRA_AFTER_SALE_TYPE = "afterSaleType";
    public static final int EXTRA_AFTER_SALE_REFUND_HOME = 1;//到店
    public static final int EXTRA_AFTER_SALE_REFUND_ONLY = 2;//仅退款
    public static final int EXTRA_AFTER_SALE_REFUND_RETURN = 3;//退货退款

    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String EXTRA_COUPON_GOODS = "couponGoods";
    public static final String EXTRA_JD_GOODS = "JDGoods";
    public static final String EXTRA_UNRECEIVED_GOODS = "Unreceived";
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    public ArrayList<String> uriList = new ArrayList();
    List<RefundChangeNumBean> refundList = new ArrayList<>();
    int afterSalesType;
    String orderCode;
    @BindView(R.id.rv_after_sale_goods)
    RecyclerView rv_after_sale_goods;
    @BindView(R.id.rv_cause_list)
    RecyclerView rv_cause_list;
    @BindView(R.id.ll_popup)
    LinearLayout ll_popup;
    @BindView(R.id.btn_commit)
    StateButton btn_commit;
    @BindView(R.id.cb_all_choice)
    CheckBox cb_all_choice;
    @BindView(R.id.radio_group)
    RadioGroup radioGroup;
    @BindView(R.id.cb_refund)
    RadioButton cb_refund;
    @BindView(R.id.cb_return)
    RadioButton cb_return;
    @BindView(R.id.recycler_add_img)
    RecyclerView recycler_add_img;
    @BindView(R.id.ll_order_type)
    RelativeLayout ll_order_type;
    @BindView(R.id.tv_return)
    TextView tv_return;
    @BindView(R.id.tv_all_back)
    TextView tv_all_back;
    @BindView(R.id.tv_all_amount)
    TextView tv_all_amount;
    @BindView(R.id.cd_all_goods)
    CardView cd_all_goods;
    @BindView(R.id.ll_all_amount)
    LinearLayout ll_all_amount;
    @BindView(R.id.tv_refund_desc)
    EditText tv_refund_desc;
    @BindView(R.id.tv_tkje)
    TextView tv_tkje;
    @BindView(R.id.ll_orther_order)
    LinearLayout ll_orther_order;
    @BindView(R.id.cv_refund_type)
    CardView cv_refund_type;
    @BindView(R.id.cv_sale_type)
    CardView cv_sale_type;
    @BindView(R.id.tv_thfs_text)
    TextView tv_thfs_text;
    @BindView(R.id.tv_refund_tips)
    TextView tv_refund_tips;
    @BindView(R.id.tv_spje)
    TextView tv_spje;
    @BindView(R.id.ll_jd_explain)
    LinearLayout ll_jd_explain;
    @BindView(R.id.tv_reasons)
    TextView tv_reasons;

    Uri photoUri;
    ImageItemAdapter imageItemAdapter;
    //退款原因
    List<RefundCauseBean> causeList = new ArrayList<>();
    //选中的退款原因
    String checkCause;
    RefundCauseBean checkRefundCause;
    AfterSaleGoodsItemAdapter afterSaleGoodsItemAdapter;
    AfterSaleCauseItemAdapter afterSaleCauseItemAdapter;
    //需要提交的商品
    List<RefundChangeNumBean> commitRefundList = new ArrayList<>();
    //    private int orderType = 2;
    private double allMoney;
    private float packageFee;
    private String orderFee;
    private int sumNum = 0;
    private boolean isShowPS = false;
    private int goodsReturnType;
    private int operateType;
    private boolean isCouponGoods;
    private boolean isJdGoods;
    private boolean isUnreceived;

    public static ApplyAfterSaleFragment newInstance(String orderCode, int afterSalesType) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putInt(EXTRA_AFTER_SALE_TYPE, afterSalesType);

        ApplyAfterSaleFragment fragment = new ApplyAfterSaleFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    public static ApplyAfterSaleFragment newInstance(String orderCode, int afterSalesType, boolean isJdGoods, boolean isUnreceived) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putInt(EXTRA_AFTER_SALE_TYPE, afterSalesType);
        bundle.putBoolean(EXTRA_JD_GOODS,isJdGoods);
        bundle.putBoolean(EXTRA_UNRECEIVED_GOODS,isUnreceived);

        ApplyAfterSaleFragment fragment = new ApplyAfterSaleFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    public static ApplyAfterSaleFragment newInstance(String orderCode, int afterSalesType, boolean isCouponGoods) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putInt(EXTRA_AFTER_SALE_TYPE, afterSalesType);
        bundle.putBoolean(EXTRA_COUPON_GOODS,isCouponGoods);

        ApplyAfterSaleFragment fragment = new ApplyAfterSaleFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_TAKE_PHOTO:
                case REQUEST_CODE_CHOICE_PHOTO:
                    if (data != null) {
                        photoUri = data.getData();
                    }
                    //放到下面，不然拍照不能上传图片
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
                        final byte[] bytes = FileUtil.toByteArray(inputStream);
                        final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

                        StringBuilder stringBuilder = new StringBuilder().append("data:image/png;base64,").append(photoBase64);
                        String str = stringBuilder.toString();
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
                    DialogUtil.dismissLoadingDialog();
                    final String uploadVOUrl = uploadVO.getUrl();
                    uriList.add(uploadVOUrl);
                    imageItemAdapter.setNewData(uriList);
                    imageItemAdapter.notifyDataSetChanged();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @OnClick({R.id.btn_commit, R.id.iv_goback, R.id.add_img, R.id.ll_popup})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.btn_commit:
                if (TextUtils.isEmpty(checkCause)) {
                    reasonsPopup();
                    return;
                }
                commitApply();
                break;
            case R.id.add_img:
                if (imageItemAdapter.getData().size() >= 3) {
                    ToastUtil.alert(getContext(), "最多上传3张图片");
                } else {
                    addImage();
                }
                break;
            case R.id.ll_popup:
                reasonsPopup();
                break;
        }
    }

    public void reasonsPopup(){
        AfterSalesReasonsPopup afterSalesReasonsPopup = new AfterSalesReasonsPopup(getContext(), this, causeList);
        afterSalesReasonsPopup.setReasonsOnClickListener(new AfterSalesReasonsPopup.ReasonsOnClickListener() {
            @Override
            public void onClick(RefundCauseBean refundCauseBean) {
                afterSalesReasonsPopup.dismiss();
                checkRefundCause = refundCauseBean;
                checkCause = refundCauseBean.getCode();
                tv_reasons.setText(checkRefundCause.getName());
                btn_commit.setEnabled(refundList.size() != 0);
            }
        });
        afterSalesReasonsPopup.showPopupWindow();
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
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

        return R.layout.apply_after_sale;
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

    @OnCheckedChanged({R.id.cb_all_choice})
    void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (buttonView.isPressed()) {
            choiceAllClasses(isChecked, 0);
            Log.v("sasaasd", "all==" + isChecked);
            //afterSaleGoodsItemAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);


        imageItemAdapter = new ImageItemAdapter(null);
        imageItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.delete:
                    uriList.remove(position);
                    imageItemAdapter.notifyDataSetChanged();
                    break;
            }
        });
        recycler_add_img.setAdapter(imageItemAdapter);

        orderCode = getArguments().getString(EXTRA_ORDER_CODE);
        afterSalesType = getArguments().getInt(EXTRA_AFTER_SALE_TYPE);
        isCouponGoods = getArguments().getBoolean(EXTRA_COUPON_GOODS);
        isJdGoods = getArguments().getBoolean(EXTRA_JD_GOODS);
        isUnreceived = getArguments().getBoolean(EXTRA_UNRECEIVED_GOODS);

        afterSaleGoodsItemAdapter = new AfterSaleGoodsItemAdapter(null);
        rv_after_sale_goods.setAdapter(afterSaleGoodsItemAdapter);

        afterSaleCauseItemAdapter = new AfterSaleCauseItemAdapter(null);
        afterSaleCauseItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final RefundCauseBean item = afterSaleCauseItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.ly_item:
                    for (RefundCauseBean refundCauseBean : causeList) {
                        refundCauseBean.setCheck(false);
                    }
                    item.setCheck(true);
                    checkCause = item.getCode();

                    btn_commit.setEnabled(this.refundList.size() != 0);

                    afterSaleCauseItemAdapter.setNewData(causeList);
                    break;
            }
        });

        if (TextUtils.isEmpty(checkCause)) {
            //btn_commit.setEnabled(false);
        }
        //rv_cause_list.setAdapter(afterSaleCauseItemAdapter);
        rv_cause_list.setVisibility(View.GONE);

        if (afterSalesType == EXTRA_AFTER_SALE_REFUND_HOME) {
            afterSalesType = EXTRA_AFTER_SALE_REFUND_ONLY;
            cv_sale_type.setVisibility(View.GONE);
        } else {
            cv_sale_type.setVisibility(View.VISIBLE);
        }
        //京东隐藏退还模式
        if(isJdGoods){
            cv_sale_type.setVisibility(View.GONE);
            cb_all_choice.setVisibility(View.GONE);
        }
        //没收到货，需要隐藏商品选择
        if(isJdGoods && isUnreceived) {
            cd_all_goods.setVisibility(View.GONE);
            ll_all_amount.setVisibility(View.VISIBLE);
        }
        if(isJdGoods && !isUnreceived) {
            ll_jd_explain.setVisibility(View.VISIBLE);
        }

        setRefundTypeCheck(afterSalesType);

        if (afterSalesType == EXTRA_AFTER_SALE_REFUND_ONLY) {
            cv_refund_type.setVisibility(View.GONE);
        } else if (afterSalesType == EXTRA_AFTER_SALE_REFUND_RETURN) {
            //cv_refund_type.setVisibility(View.VISIBLE);
            cv_refund_type.setVisibility(View.GONE);
        }

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton r = findViewById(checkedId);
                if ("仅退款".equals(r.getText())) {
                    setRefundTypeCheck(EXTRA_AFTER_SALE_REFUND_ONLY);
                    cv_refund_type.setVisibility(View.GONE);
                    afterSalesType = EXTRA_AFTER_SALE_REFUND_ONLY;
//                    orderType = 2;
                } else {
                    setRefundTypeCheck(EXTRA_AFTER_SALE_REFUND_RETURN);
                    //cv_refund_type.setVisibility(View.VISIBLE);
                    cv_refund_type.setVisibility(View.GONE);
                    afterSalesType = EXTRA_AFTER_SALE_REFUND_RETURN;
//                    orderType = 2;
                }
            }
        });

        getGoods();
//        getReasonsForRefund();

    }

    private void setRefundTypeCheck(int afterSalesType) {
        cb_refund.setChecked(afterSalesType == EXTRA_AFTER_SALE_REFUND_ONLY);
        cb_return.setChecked(afterSalesType == EXTRA_AFTER_SALE_REFUND_RETURN);
    }

    private int returnType;
    private void getReturnDetailByOrderCode(int type) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReturnDetailByOrderCode(orderCode)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result != null && result.getData() != null){
                        returnType = result.getData().getReturnType();
                    }
                    if(returnType == 0){
                        getReasonsForRefund(type);
                    } else {
                        getApplyReason();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getApplyReason() {
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode", orderCode);
        option.put("returnType", returnType);
        if(returnType == 3 && commitRefundList.size() > 0){
            for (RefundChangeNumBean refundChangeNumBean : commitRefundList) {
                option.put("itemId", refundChangeNumBean.getId());
            }
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getApplyReason(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    List<AfterSalesReasonsBean.Data> itemList = result.getData();
                    causeList.clear();
                    for (AfterSalesReasonsBean.Data data : itemList) {
                        RefundCauseBean refundCauseBean = new RefundCauseBean();
                        refundCauseBean.setApplyReasonName(data.getApplyReasonName());
                        refundCauseBean.setName(data.getApplyReasonName());
                        refundCauseBean.setApplyReasonId(data.getApplyReasonId());
                        refundCauseBean.setNeedUploadPic(data.getNeedUploadPic());
                        causeList.add(refundCauseBean);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getReasonsForRefund(int type) {
        RetrofitClient.getInstance().getNewApiService()
                .ReasonForRefund(RefundType.getSHType(type), "1")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    List<RefundCauseBean> refundCauseList = result;
                    causeList = refundCauseList;
                    //afterSaleCauseItemAdapter.setNewData(refundCauseList);

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    int orderStatus;
    /**
     * 获取申请售后的相关数据
     */
    private void getGoods() {
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetailByCodeForReturn(orderCode)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    hideLoading();
                    orderStatus = result.getOrderStatus();
                    if (result.getProductOperateType().getOperateType() == 0) {
                        ll_order_type.setVisibility(View.GONE);
//                        orderType = 2;
                    } else {
                        ll_order_type.setVisibility(View.VISIBLE);
                    }

                    bindView(result);

                    OrderListBean.Orders ordersBean = result.getOrders().get(0);
                    List<OrderListBean.Items> items = ordersBean.getItems();
                    for (int i = 0; i < items.size(); i++) {
                        sumNum = sumNum + items.get(i).getAvailableReturnProductItemNum();
                    }
                    afterSaleGoodsItemAdapter.setNewData(items);
//                    for (int i = 0; i < items.size(); i++) {
//                        items.get(i).setChecked(true);
//                    }

                    if (result.getProductOperateType().getOperateType() == 0) {
                        isShowPS = true;
                        tv_refund_tips.setVisibility(View.GONE);
                        tv_spje.setText("退款金额：");
                    } else {
                        isShowPS = false;
                        tv_refund_tips.setVisibility(View.VISIBLE);
                        tv_spje.setText("退款金额：");
                    }

                    if(isCouponGoods){
                        tv_refund_tips.setVisibility(View.GONE);
                    }

                    if ("24".equals(result.getOrders().get(0).getOrderDeliveryMethodId())) {
                        tv_thfs_text.setText("到店退货");
                        goodsReturnType = 1;
                    } else {
                        tv_thfs_text.setText("自行寄回");
                        goodsReturnType = 0;
                    }

                    int type = result.getProductOperateType().getOperateType();
                    if(isCouponGoods){
                        type = 4;
                    }
                    if(isJdGoods){
                        getReturnDetailByOrderCode(type);
                    } else {
                        getReasonsForRefund(type);
                    }
                    //如果jd没收到货，由于商品详情被隐藏，setAfterSaleNum无法执行，请求商品金额时需要单独处理
                    if(isJdGoods && isUnreceived){
                        choiceAllClasses(true, 1);
                        //这种情况，需要choiceAll，用来售后的时候，用选中的商品售后，但是不要在setText金额了
                        //申请退款强行改为申请售后，getReturnAmount接口是查不出售后金额的，只能用availableReturnProductAmount
                        double availableReturnProductAmount = result.getAvailableReturnProductAmount();
                        tv_all_back.setText("￥ " + PriceUtils.zHuan2(availableReturnProductAmount));
                    } else {
                        choiceAllClasses(false, 1);
                    }

                    //券商品默认仅退款，隐藏退货方式UI
                    if(ordersBean.getItems() != null && !ordersBean.getItems().isEmpty()){
                        if(ordersBean.getItems().get(0).getType() == 40){
                            afterSalesType = EXTRA_AFTER_SALE_REFUND_RETURN;
                            cv_sale_type.setVisibility(View.GONE);
                            cv_refund_type.setVisibility(View.GONE);
                        }
                    }

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindView(OrderListBean.Data result) {
        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());

        operateType = result.getProductOperateType().getOperateType();
        if (result.getProductOperateType().getOperateType() == 1 || result.getProductOperateType().getOperateType() == 2 || result.getProductOperateType().getOperateType() == 4) {
            helper.setText(R.id.tv_psf_tips, "运费");
            helper.setGone(R.id.ll_baozhuang, false);
        } else {
            helper.setText(R.id.tv_psf_tips, "配送费");
            helper.setGone(R.id.ll_baozhuang, result.getOrders().get(0).getPackagingFee() != 0);
        }

        packageFee = result.getOrders().get(0).getPackagingFee();
        helper.setText(R.id.tv_baozhuang, "￥" + result.getOrders().get(0).getPackagingFee());
//        helper.setText(R.id.tv_tkje, Html.fromHtml("￥" + result.getPaymentAmount()));

        orderFee = result.getOrders().get(0).getOrderDeliveryFee();
        helper.setText(R.id.tv_apple_peisong, "￥" + result.getOrders().get(0).getOrderDeliveryFee());
        tv_tkje.setText("￥ " + String.format("%.2f", (packageFee + Float.parseFloat(orderFee))));
    }

    private void choiceAllClasses(boolean isChecked, int type) {
//        if (type == 1) {
//            allMoney = 0;
//        }
        List<OrderListBean.Items> items = afterSaleGoodsItemAdapter.getData();
        if (items != null && items.size() != 0) {
            for (OrderListBean.Items item : items) {
//                if (isChecked) {
//                    allMoney += item.getAllMoney();
//                } else {
//                    allMoney -= item.getAllMoney();
//                }

                item.setChecked(isChecked);
            }
//            tv_return.setText("￥ " + allMoney);
            afterSaleGoodsItemAdapter.notifyDataSetChanged();
            //单独处理
            if(isChecked && type == 1){
                updateAfterSaleGoods(items, true);
            } else {
                updateAfterSaleGoods(items, false);
            }

        }
    }

    public void updateAfterSaleGoods(List<OrderListBean.Items> items , boolean isJdGoods) {
        refundList.clear();
        //List<OrderListBean.Items> items = afterSaleGoodsItemAdapter.getData();
        if(isJdGoods){
            for (OrderListBean.Items item : items) {
                if (item.getChecked()) {
                    RefundChangeNumBean refundChangeNumBean = new RefundChangeNumBean();
                    refundChangeNumBean.setProductItemNum(item.getAfterSaleNum() == 0 ? item.getAvailableReturnProductItemNum() : item.getAfterSaleNum());
                    refundChangeNumBean.setId(item.getSoItemId());
                    refundList.add(refundChangeNumBean);
                }
            }
        } else {
            for (OrderListBean.Items item : items) {
                if (item.getChecked()) {
                    RefundChangeNumBean refundChangeNumBean = new RefundChangeNumBean();
                    refundChangeNumBean.setProductItemNum(item.getAfterSaleNum());
                    refundChangeNumBean.setId(item.getSoItemId());
                    refundList.add(refundChangeNumBean);
                }
            }
        }

        /*if (TextUtils.isEmpty(checkCause) && checkRefundCause == null) {
            btn_commit.setEnabled(false);
        } else {
            btn_commit.setEnabled(refundList.size() != 0);
        }*/
        btn_commit.setEnabled(refundList.size() != 0);


        cb_all_choice.setChecked(refundList.size() == items.size());

        Map<String, Object> options = new HashMap<>();
        options.put("orderCode", orderCode);
        options.put("soItemDTOS", refundList);
        if(orderStatus == 1051 || orderStatus == 1052){
            options.put("returnType", 1);
        }else {
            options.put("returnType", afterSalesType);
        }
        commitRefundList = refundList;
        if(returnType != 0){
            getApplyReason();
        }
        RetrofitClient.getInstance().getNewApiService()
                .getReturnAmount(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    if (result.data.returnAmount != null) {


                        tv_return.setText("￥ " + String.format("%.2f", (Float.parseFloat(result.data.returnAmount))));
                        if(!isJdGoods){
                            tv_all_back.setText("￥ " + String.format("%.2f", (Float.parseFloat(result.data.returnAmount))));
                        }
                        tv_all_amount.setText("￥ " + String.format("%.2f", (Float.parseFloat(result.data.returnAmount))));
                        tv_tkje.setText("￥ " + String.format("%.2f", (Float.parseFloat(result.data.returnAmount) + packageFee + Float.parseFloat(orderFee))));

                        int sum = 0;

                        for (RefundChangeNumBean bean : refundList) {
                            sum += bean.getProductItemNum();
                        }

                        //到家订单本山扼要显示退款金额已经配送费的，但是因为接口问题，接口返回的returnAmount，无法区分是否包含配送费，故而隐藏。
                        if (sum == sumNum) {
                            if (isShowPS) {
                                ll_orther_order.setVisibility(View.GONE);
                            } else {
                                ll_orther_order.setVisibility(View.GONE);
                            }

                        } else {
                            ll_orther_order.setVisibility(View.GONE);
                        }

                    } else {
                        tv_return.setText("￥ 0.00");
                        tv_tkje.setText("￥ " + String.format("%.2f", (packageFee + Float.parseFloat(orderFee))));
                        ll_orther_order.setVisibility(View.GONE);
                    }


                    hideLoading();

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void commitApply() {
        //需要提交的商品信息
        List<RefundProductParametersBean> itemList = new ArrayList<>();
        for (RefundChangeNumBean refundChangeNumBean : commitRefundList) {
            RefundProductParametersBean refundProductParametersBean = new RefundProductParametersBean();
            refundProductParametersBean.setApplyReturnAmount("0");
            refundProductParametersBean.setReturnProductItemNum(refundChangeNumBean.getProductItemNum());
            refundProductParametersBean.setSoItemId(refundChangeNumBean.getId());
            itemList.add(refundProductParametersBean);
        }

        Map<String, Object> options = new HashMap<>();
        //goodsReturnType //寄回方式 0 用户自行寄回 ,1 上门取件
        options.put("goodsReturnType", goodsReturnType);
        options.put("orderCode", orderCode);
        if(returnType == 0){
            options.put("returnReason", checkCause);
        } else {
            if(checkRefundCause != null){
                options.put("returnReason", checkRefundCause.getApplyReasonId());
                options.put("returnReasonName", checkRefundCause.getApplyReasonName());
                if(checkRefundCause.getNeedUploadPic() == 1){
                    if(uriList.isEmpty()){
                        showToast("必须上传图片");
                        return;
                    }
                }
                options.put("needUploadPic", checkRefundCause.getNeedUploadPic());
            }
        }
        options.put("returnRemark", tv_refund_desc.getText().toString());
        options.put("sysSource", "110001");
        if(isJdGoods){
            options.put("type", returnType);
        } else {
            if(isCouponGoods){
                options.put("type", 3);
            }else {
                //type //2:仅退款未发货 3:退货退款
                options.put("type", afterSalesType);
            }
        }
        // 4 前端 部分售后 5 前端全部售后
        options.put("source", "4");
        options.put("platformId", "3");
        if(isCouponGoods){
            options.put("isPickUp", 0);
        }else {
            //isPickUp // 是否取货：0 否  1 是
            options.put("isPickUp", afterSalesType - 2);
        }

        options.put("itemList", itemList);
        options.put("picList", uriList);

        RetrofitClient.getInstance().getNewApiService()
                .addReturn(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if("0".equals(result.getCode())){
                        List<String> data = result.getData();
                        String returnCode = data.get(0);
                        startWithPop(AfterSalesDetailFragment.newInstance(returnCode));
                    }else {
                        showToast(result.getMessage());
                    }

                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class AfterSaleCauseItemAdapter extends BaseQuickAdapter<RefundCauseBean, BaseViewHolderExt> {
        public AfterSaleCauseItemAdapter(@Nullable List<RefundCauseBean> data) {
            super(R.layout.after_sale_cause_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, RefundCauseBean item) {

            helper.setText(R.id.text_title, item.getName())
                    .setChecked(R.id.checkbox, item.getCheck())
                    .addOnClickListener(R.id.ly_item);
        }
    }

    class AfterSaleGoodsItemAdapter extends BaseQuickAdapter<OrderListBean.Items, BaseViewHolderExt> {
        public AfterSaleGoodsItemAdapter(@Nullable List<OrderListBean.Items> data) {
            super(R.layout.after_sale_goods_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Items item) {

            item.setAfterSaleNum(item.getAfterSaleNum() == 0 ? item.getAvailableReturnProductItemNum() : item.getAfterSaleNum());
            helper.loadImage(R.id.iv_picture, getContext(), item.getProductPicPath())
                    .setText(R.id.tv_title, item.getProductCname())
                    .setText(R.id.tv_standards_desc, item.getStandard())
                    .setText(R.id.tv_max_count, "可选数量:" + item.getAvailableReturnProductItemNum())
                    .setChecked(R.id.cb_item_choice, item.getChecked())
                    .setOnCheckedChangeListener(R.id.cb_item_choice, (buttonView, isChecked) -> {
                        if (buttonView.isPressed()) {
                            Log.v("chea", "cb_item_choice" + isChecked);
                            if(isJdGoods && !isUnreceived){
                                List<OrderListBean.Items> items = afterSaleGoodsItemAdapter.getData();
                                if (items != null && items.size() != 0) {
                                    for (OrderListBean.Items goodsItem : items) {
                                        goodsItem.setChecked(false);
                                    }
                                    afterSaleGoodsItemAdapter.notifyDataSetChanged();
                                }
                            }
                            item.setChecked(isChecked);
                            Log.v("sasaasd", "check==");
                            updateAfterSaleGoods(getData(), false);
//                            if (isChecked) {
//                                allMoney += item.getAllMoney();
//                            } else {
//                                allMoney -= item.getAllMoney();
//                            }
//                            tv_return.setText("￥ " + allMoney);

                        }
                    });

            helper.setGone(R.id.tv_standards_desc, item.getStandard() != null);
            BuyWidget2 buyWidget = helper.getView(R.id.ly_choice_count);

            if(item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1){
                //buyWidget.setMinPurchaseQty(item.getMinPurchaseQty());
                if(item.getMultiple() == 1){
                    buyWidget.setStep(item.getMinPurchaseQty());
                }
                //buyWidget.setBuyMin(item.getMinPurchaseQty());
            }

            buyWidget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
            //设置库存最大值
            //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
            buyWidget.setBuyMax(item.getAvailableReturnProductItemNum());
            /*if(isJdGoods) {
                buyWidget.setBuyMin(item.getAvailableReturnProductItemNum());
            }*/
            buyWidget.setCurrentNumber(item.getAfterSaleNum() == 0 ? item.getAvailableReturnProductItemNum() : item.getAfterSaleNum());
            buyWidget.setOnChangeValueListener((value, position) -> {
                //choiceAllClasses(true, 1);
//                allMoney = allMoney - item.getAllMoney();
                if(isJdGoods && !isUnreceived && !item.getChecked()){
                    List<OrderListBean.Items> items = afterSaleGoodsItemAdapter.getData();
                    if (items != null && items.size() != 0) {
                        for (OrderListBean.Items goodsItem : items) {
                            goodsItem.setChecked(false);
                        }
                        afterSaleGoodsItemAdapter.notifyDataSetChanged();
                    }
                }
                if (!item.getChecked()) {
                    helper.setChecked(R.id.cb_item_choice, true);
                    item.setChecked(true);
                }

//                allMoney = allMoney + (item.getProductPriceFinal() * value);
//                tv_return.setText("￥ " + allMoney);
                item.setAfterSaleNum(buyWidget.getNumber());
                updateAfterSaleGoods(getData(), false);
            });
            buyWidget.setOnWarnListener(new BuyWidget2.OnSimpleWareListener() {
                @Override
                public void onWarningForInventory(int inventory) {
                    super.onWarningForInventory(inventory);
                    ToastUtil.alert(getContext(), "您当前所购买的商品，已超出活动档期内可购买数量");
                }

                @Override
                public void onWarningForBuyMax(int max) {
                    super.onWarningForBuyMax(max);
                    showToast("已超过最大库存数量");
                }

                @Override
                public void onWarningForBuyMin(int min) {
                    super.onWarningForBuyMin(min);
                    showToast("已经最小了");
                }
            });
        }
    }

    class ImageItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public ImageItemAdapter(@Nullable ArrayList<String> data) {
            super(R.layout.image_upload_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.loadImage(R.id.img, getContext(), item)
                    .addOnClickListener(R.id.delete);
        }
    }

}
