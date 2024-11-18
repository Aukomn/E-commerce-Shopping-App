package com.yijiago.ecstore.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Html;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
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
import com.yijiago.ecstore.order.aftersales.bean.RefundCauseBean;
import com.yijiago.ecstore.order.aftersales.bean.RefundProductParametersBean;
import com.yijiago.ecstore.order.comment.model.ImageUploadInfo;
import com.yijiago.ecstore.order.myorder.bean.ExtFieldBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.SoVerificationCodeBean;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.NoRecyclerView;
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
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 申请退款
 */
public class ApplyRefundFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    public ArrayList<ImageUploadInfo> uriList = new ArrayList();
    String orderCode;
    @BindView(R.id.rv_cause_list)
    RecyclerView rv_cause_list;
    @BindView(R.id.recycler_add_img)
    RecyclerView recycler_add_img;
    @BindView(R.id.tv_refund_desc)
    SeaEditText tv_refund_desc;
    @BindView(R.id.add_img)
    ImageView add_img;
    @BindView(R.id.btn_commit)
    StateButton btn_commit;
    //items集合
    List<RefundProductParametersBean> refundList = new ArrayList<>();
    //图片集合
    List<String> picList = new ArrayList<>();
    //退款原因
    List<RefundCauseBean> causeList = new ArrayList<>();
    //选中的退款原因
    String checkCause;

    ImageItemAdapter imageItemAdapter;

    AfterSaleCauseItemAdapter afterSaleCauseItemAdapter;
    Uri photoUri; //选择图片或者拍照的uri

    @BindView(R.id.rv_ticket_list)
    RecyclerView rv_ticket_list;
    @BindView(R.id.rv_consume_promise_list)
    NoRecyclerView rv_consume_promise_list;
    List<ExtFieldBean> tipsList = new ArrayList<>();
    private CodeListAdapter codeListAdapter;

    public static ApplyRefundFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);

        ApplyRefundFragment fragment = new ApplyRefundFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @OnClick({R.id.btn_commit, R.id.iv_goback, R.id.add_img})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.add_img:
                if (imageItemAdapter.getData().size() >= 3) {
                    ToastUtil.alert(getContext(), "最多上传3张图片");
                } else {
                    addImage();
                }

                break;
            case R.id.btn_commit:
                if(StringUtil.isEmpty(checkCause)){
                    showToast("请选择退款原因");
                    return;
                }
                commitApply();
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.apply_refund_fragment;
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
                    btn_commit.setEnabled(true);
                    afterSaleCauseItemAdapter.setNewData(causeList);
                    break;
            }
        });
        rv_cause_list.setAdapter(afterSaleCauseItemAdapter);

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

        //btn_commit.setEnabled(false);
        getGoods();
//        getAmountRefund();


        codeListAdapter = new CodeListAdapter(null);
        rv_ticket_list.setAdapter(codeListAdapter);

    }

    private void getGoods() {
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetailByCodeForReturn(orderCode)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    orderInfo(result);
                    int type = result.getProductOperateType().getOperateType();
                    getReasonsForRefund(type);
//                    getAmountRefund();
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void orderInfo(OrderListBean.Data result) {


        final List<OrderListBean.Orders> ordersBeanList = result.getOrders();
        OrderListBean.Orders ordersBean = ordersBeanList.get(0);
        OrderListBean.Items item = ordersBean.getItems().get(0);
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());


        if (result.getProductOperateType().getOperateType() == 3) {
            helper.setGone(R.id.ll_orther_order, false);
            helper.setGone(R.id.ly_consumed_header_header, true);
            helper.setGone(R.id.ll_fw_tkje, true);

            //有消费码
            if (ordersBean.getSoVerificationCodeList() != null && ordersBean.getSoVerificationCodeList().size() > 0) {
                helper.setGone(R.id.ly_tickets, true);

                List<SoVerificationCodeBean> soVerificationCodeList = ordersBean.getSoVerificationCodeList();
                codeListAdapter.setNewData(soVerificationCodeList);

            }

            helper.setGone(R.id.tv_ticket_validity, false);
            helper.setGone(R.id.ly_expands_tickets, false);
            helper.setGone(R.id.view_jiange1, false);
            helper.setGone(R.id.ll_shop_coupon, false);
            helper.setGone(R.id.ly_service_order_detail_amount_coupon, false);


            try {
                tipsList = new Gson().fromJson(item.getExtField2(), new TypeToken<List<ExtFieldBean>>() {
                }.getType());
                rv_consume_promise_list.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                tipsList = new ArrayList<>();
                rv_consume_promise_list.setVisibility(View.GONE);
            }
            rv_consume_promise_list.setAdapter(new TipsItemAdapter(tipsList));

            //header
            helper.loadImage(R.id.iv_consume_picture, getContext(), item.getProductPicPath(), 20)
                    .setText(R.id.tv_consume_order_desc, item.getProductCname());
            helper.setText(R.id.tv_consume_price, "￥ " + item.getProductPriceOriginal());
            helper.setText(R.id.tv_consume_count, "x" + item.getAvailableReturnProductItemNum());
            helper.setText(R.id.tv_fw_tkje, Html.fromHtml("￥" + result.getReturnAmount()));
        } else {
            helper.setGone(R.id.ll_orther_order, true);
            helper.setGone(R.id.ly_consumed_header_header, false);
            helper.setGone(R.id.ll_fw_tkje, false);
            helper.setGone(R.id.view_jiange1, true);

            helper.setGone(R.id.ll_shop_coupon, false);
            helper.setGone(R.id.ly_service_order_detail_amount_coupon, false);

            helper.setText(R.id.tv_apple_peisong, "￥" + result.getOrders().get(0).getOrderDeliveryFee());
            helper.setText(R.id.tv_baozhuang, "￥" + result.getOrders().get(0).getPackagingFee());
            helper.setText(R.id.tv_zonge, "￥" + result.getOrderAmount());
            helper.setText(R.id.tv_tkje, Html.fromHtml("￥" + result.getReturnAmount()));


            if (result.getProductOperateType().getOperateType() == 1 || result.getProductOperateType().getOperateType() == 2 || result.getProductOperateType().getOperateType() == 4) {
                helper.setText(R.id.tv_psf_tips, "运费");
                helper.setGone(R.id.ll_baozhuang, false);
            } else {
                helper.setText(R.id.tv_psf_tips, "配送费");
                helper.setGone(R.id.ll_baozhuang, result.getOrders().get(0).getPackagingFee() != 0);
            }
        }


        for (OrderListBean.Items item1 : ordersBean.getItems()) {
            //这里业务和ios取值保持一致，待测试全面测试审核数据
//            if (result.getProductOperateType().getIconText().equals("到店")) {
            RefundProductParametersBean refundProductParametersBean = new RefundProductParametersBean();
            refundProductParametersBean.setApplyReturnAmount(item1.getAvailableReturnProductAmount() + "");
            refundProductParametersBean.setReturnProductItemNum(item1.getAvailableReturnProductItemNum());
            refundProductParametersBean.setSoItemId(item1.getSoItemId());
            refundList.add(refundProductParametersBean);
//            } else {
//                RefundProductParametersBean refundProductParametersBean = new RefundProductParametersBean();
//                refundProductParametersBean.setApplyReturnAmount(item1.getProductItemAmount() + "");
//                refundProductParametersBean.setReturnProductItemNum(item1.getProductItemNum());
//                refundProductParametersBean.setSoItemId(item1.getSoItemId());
//                refundList.add(refundProductParametersBean);
//            }


        }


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

                    ImageUploadInfo imageUploadInfo = new ImageUploadInfo();
                    imageUploadInfo.setLocalUri(photoUri + "");
                    imageUploadInfo.setNetUri(uploadVOUrl);
                    uriList.add(imageUploadInfo);
                    imageItemAdapter.setNewData(uriList);
                    imageItemAdapter.notifyDataSetChanged();

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }

//    private void getAmountRefund() {
//        RetrofitClient.getInstance().getNewApiService()
//                .getOrderDetailByCode(orderCode)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    hideLoading();
//
//                    OrderListBean.Orders ordersBean = result.getOrders().get(0);
//                    List<OrderListBean.Items> items = ordersBean.getItems();
//                    refundList.clear();
//
//
//
//                }, throwable -> {
//                    hideLoading();
//
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

    private void getReasonsForRefund(int type) {
        RetrofitClient.getInstance().getNewApiService()
                .ReasonForRefund(RefundType.getType(type), "1")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    List<RefundCauseBean> refundCauseList = result;
                    causeList = refundCauseList;
                    Log.v("aczc", "refundCauseList==" + refundCauseList.size());
                    afterSaleCauseItemAdapter.setNewData(refundCauseList);

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void commitApply() {

        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("goodsReturnType", "");
        options.put("orderCode", orderCode);
        options.put("returnReason", checkCause);
        options.put("returnRemark", tv_refund_desc.getText());
        options.put("sysSource", "110001");
        options.put("type", "1");
        // 4 前端 部分售后 5 前端全部售后
        options.put("source", "5");
        options.put("platformId", "3");
        options.put("isPickUp", "0");
        // 4 前端 部分售后 5 前端全部售后
//        options.put("modeType", "1");
        options.put("itemList", refundList);

        picList.clear();
        for (int i = 0; i < uriList.size(); i++) {
            picList.add(uriList.get(i).getNetUri());
        }
        options.put("picList", picList);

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
                        startWithPop(RefundDetailFragment.newInstance(returnCode));
                    }else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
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

    class AfterSaleCauseItemAdapter extends BaseQuickAdapter<RefundCauseBean, BaseViewHolderExt> {
        public AfterSaleCauseItemAdapter(@Nullable List<RefundCauseBean> data) {
            super(R.layout.after_sale_cause_item, data);
            Log.v("aczc", "refundCauseList==" + data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, RefundCauseBean item) {
            Log.v("aczc", "convert==");
            helper.setText(R.id.text_title, item.getName())
                    .setChecked(R.id.checkbox, item.getCheck())
                    .addOnClickListener(R.id.ly_item);
        }
    }

    class ImageItemAdapter extends BaseQuickAdapter<ImageUploadInfo, BaseViewHolderExt> {
        public ImageItemAdapter(@Nullable ArrayList<ImageUploadInfo> data) {
            super(R.layout.image_upload_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ImageUploadInfo item) {
            helper.loadImage(R.id.img, getContext(), item.getLocalUri())
                    .addOnClickListener(R.id.delete);
        }
    }

    class CodeListAdapter extends BaseQuickAdapter<SoVerificationCodeBean, BaseViewHolderExt> {
        public CodeListAdapter(@Nullable List<SoVerificationCodeBean> data) {
            super(R.layout.platform_order_detail_consume_header_ticket_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, SoVerificationCodeBean item) {
            helper.setText(R.id.tv_ticket_code, item.getVerificationCode());
            helper.setGone(R.id.iv_ticket_qr_code, false);
            helper.setGone(R.id.view_fg, false);
            if (item.getVerifiedNum().equals("1") || item.getVerifiedNum().equals("1.0") || item.getVerifiedNum().equals("1.00")) {
                helper.setTextColor(R.id.tv_ticket_code, Color.parseColor("#999999"));
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#999999"));
                ((TextView) helper.getView(R.id.tv_ticket_code)).getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                helper.setGone(R.id.view_fg, false);
                helper.setGone(R.id.iv_ticket_qr_code, false);
                helper.setText(R.id.tv_ticket_state, "已使用");


            }

            if (item.getRefundedNum() == 1) {

                helper.setTextColor(R.id.tv_ticket_code, Color.parseColor("#999999"));
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#999999"));
                ((TextView) helper.getView(R.id.tv_ticket_code)).getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                helper.setGone(R.id.view_fg, false);
                helper.setGone(R.id.iv_ticket_qr_code, false);
                helper.setText(R.id.tv_ticket_state, "已取消");
            }


            if (item.getCanVerifyNum() - item.getRefundingNum() > 0) {
                helper.setTextColor(R.id.tv_ticket_code, Color.parseColor("#333333"));
                helper.setTextColor(R.id.tv_ticket_state, Color.parseColor("#FF4050"));
                helper.setGone(R.id.view_fg, false);
                helper.setGone(R.id.iv_ticket_qr_code, false);
                helper.setText(R.id.tv_ticket_state, "未使用");
            }
        }
    }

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
}
