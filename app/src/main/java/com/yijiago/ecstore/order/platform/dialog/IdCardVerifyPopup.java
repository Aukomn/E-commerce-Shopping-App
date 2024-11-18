package com.yijiago.ecstore.order.platform.dialog;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.alibaba.fastjson.JSONObject;
import com.bumptech.glide.Glide;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.bean.ResultCode;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.popup.PermissionExplainPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.StateButton;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import retrofit2.http.Field;
import timber.log.Timber;

/**
 * ClassName: IdCardVerifyDialog
 * Description: 身份信息认证
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.platform.dialog
 * @date 2021/6/30 2:59 PM
 */
public class IdCardVerifyPopup extends PopupWindow {
    private SeaEditText tvName;
    private SeaEditText tvIdentificationNo;
    private ImageView ivPortrait;
    private ImageView ivEmblem;
    private StateButton btnSubmit;

    private boolean isPortrait;
    private Uri photoUri;
    String addressName;//收货地址的姓名

    // boolean 表示身份证正反面
    private Map<Boolean, Uri> photoUriMap = new HashMap();// 本地路径
    private Map<Boolean, String> photoUrlMap = new HashMap();// 服务端路径

    private Activity mActivity;

    public static final int REQUEST_CODE_TAKE_PHOTO = 1;
    public static final int REQUEST_CODE_CHOICE_PHOTO = 2;

    public IdCardVerifyPopup(Activity activity) {
        super(activity);
        this.mActivity = activity;
//        setOutSideDismiss(true);
//        setPopupGravity(Gravity.BOTTOM);
        LayoutInflater inflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_id_card_verify, null);
        initViews(view);

        //设置SelectPicPopupWindow的View
        this.setContentView(view);

        //设置SelectPicPopupWindow弹出窗体的宽
        this.setWidth(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体的高
        this.setHeight(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体可点击
        this.setFocusable(true);
        //设置SelectPicPopupWindow弹出窗体动画效果
        this.setAnimationStyle(R.style.take_photo_anim);
        //实例化一个ColorDrawable颜色为半透明
        ColorDrawable dw = new ColorDrawable(0xb0000000);
        //设置SelectPicPopupWindow弹出窗体的背景
        this.setBackgroundDrawable(dw);
    }

//    @Override
//    public View onCreateContentView() {
//        return createPopupById(R.layout.popup_id_card_verify);
//    }
//
//    @Override
//    protected Animation onCreateShowAnimation() {
//        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
//    }
//
//    @Override
//    protected Animation onCreateDismissAnimation() {
//        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
//    }

    private void initViews(View view) {
        tvName = view.findViewById(R.id.tv_name);
        tvIdentificationNo = view.findViewById(R.id.tv_identification_no);
        ivPortrait = view.findViewById(R.id.iv_portrait);
        ivEmblem = view.findViewById(R.id.iv_emblem);
        btnSubmit = view.findViewById(R.id.btn_commit);

        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IdCardVerifyPopup.this.dismiss();
            }
        });

        ivPortrait.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtil.hideSoftInputMethod(mActivity, v);
                showChoicePictureSourcePopup(true);
            }
        });

        ivEmblem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtil.hideSoftInputMethod(mActivity, v);
                showChoicePictureSourcePopup(false);
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //提交
                doCertification();
            }
        });

        tvName.addTextChangedListener(getTextWatcher());

        tvIdentificationNo.addTextChangedListener(getTextWatcher());
    }

    public void setUserName(String name){
        if (tvName != null && !TextUtils.isEmpty(name)) {
            addressName = name;
            tvName.setText(name);
        }
    }

    private TextWatcher getTextWatcher(){
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                verifyCommitEnable();
            }
        };
    }


    private void showChoicePictureSourcePopup(boolean isPortrait) {
        this.isPortrait = isPortrait;
        QuickPopupBuilder.with(mActivity)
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

    PermissionExplainPopup permissionCameraExplainPopup;
    PermissionExplainPopup permissionStorageExplainPopup;
    private String[] neededCameraPermissions() {
        return new String[]{Manifest.permission.CAMERA};
    }
    private String[] neededStoragePermissions() {
        return new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE};
    }

    /**
     * 检查相机拍照权限
     */
    private void doTakePhotoWithVerifyPermissions() {
        String[] permissions = neededCameraPermissions();
        if (!EasyPermissions.hasPermissions(mActivity, permissions)) {
            permissionCameraExplainPopup = new PermissionExplainPopup(mActivity);
            permissionCameraExplainPopup.setContent("相机权限使用说明：\n用于拍照").showPopupWindow();
        }
        Dexter.withActivity(mActivity)
                .withPermissions(
                        Manifest.permission.CAMERA)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if(permissionCameraExplainPopup != null && permissionCameraExplainPopup.isShowing()){
                            permissionCameraExplainPopup.dismiss();
                        }
                        if (report.areAllPermissionsGranted()) {
                            //调起相机开始拍照
                            File photoFile = createImageFile();
                            if (photoFile == null) {
                                return;
                            }
                            final String packageName = mActivity.getPackageName();
                            photoUri = FileProvider.getUriForFile(mActivity, packageName + ".fileprovider", photoFile);
                            if (callBack != null) {
                                callBack.onTakePhoto(photoUri);
                            }
                        }
                    }
                })
                .check();
    }


    /**
     * 检查选择图片的权限
     */
    private void doChoicePhotoWithVerifyPermissions() {
        String[] permissions = neededStoragePermissions();
        if (!EasyPermissions.hasPermissions(mActivity, permissions)) {
            permissionStorageExplainPopup = new PermissionExplainPopup(mActivity);
            permissionStorageExplainPopup.setContent("相册权限使用说明：\n用于选择照片").showPopupWindow();
        }
        Dexter.withActivity(mActivity)
                .withPermissions(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if(permissionStorageExplainPopup != null && permissionStorageExplainPopup.isShowing()){
                            permissionStorageExplainPopup.dismiss();
                        }
                        if (report.areAllPermissionsGranted()) {
                            //调起相册选择图片
                            if (callBack != null) {
                                callBack.onChoicePhoto();
                            }
                        }
                    }
                })
                .check();
    }

    /**
     * 创建文件路径
     */
    private File createImageFile() {
        try {
            // Create an image file name
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String imageFileName = "JPEG_" + timeStamp + "_";
            File storageDir = mActivity.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File image = File.createTempFile(
                    imageFileName,  /* prefix */
                    ".jpg",         /* suffix */
                    storageDir      /* directory */
            );

            Timber.e("File: %s", image.getAbsolutePath());
            return image;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 验证按钮可以点状态
     */
    private void verifyCommitEnable() {
        final String mName = tvName.getText().toString().trim();
        final String identifyNo = tvIdentificationNo.getText().toString().trim();
        if (TextUtils.isEmpty(mName) || TextUtils.isEmpty(identifyNo)) {
            btnSubmit.setEnabled(false);
            return;
        }
        btnSubmit.setEnabled(true);
    }

    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_TAKE_PHOTO:
                case REQUEST_CODE_CHOICE_PHOTO:
                    if (data != null) {
                        photoUri = data.getData();
                    }
                    if (isPortrait) {
                        Glide.with(mActivity).load(photoUri).fitCenter().into(ivPortrait);
                    } else {
                        Glide.with(mActivity).load(photoUri).fitCenter().into(ivEmblem);
                    }
                    photoUriMap.put(isPortrait, photoUri);
                    doUploadPhoto(isPortrait, photoUri);
                    break;
            }
        }
    }

    /**
     * 开始上传图片服务器
     */
    @SuppressLint("CheckResult")
    private void doUploadPhoto(boolean isPortrait, Uri photoUri) {
        DialogUtil.showLoadingDialog(mActivity);
        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {
                        final InputStream inputStream = mActivity.getContentResolver().openInputStream(uri);
                        final byte[] bytes = FileUtil.toByteArray(inputStream);
                        final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
                        StringBuilder stringBuilder = new StringBuilder().append("data:image/png;base64,").append(photoBase64);
                        String str = stringBuilder.toString();
                        Timber.i("Uri: %s, Base64：%s ", uri.toString(), photoBase64);
                        HashMap<String, String> map = new HashMap<>();
                        map.put("file", str);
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
                    photoUrlMap.put(isPortrait, uploadVOUrl);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(mActivity, throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    @SuppressLint("CheckResult")
    private void doCertification() {
        final String identifyNo = tvIdentificationNo.getText().toString().trim();
        if (!StringUtil.isIdCard(identifyNo)) {
            ToastUtil.alertCenter(mActivity, "请确认身份证号码输入是否正确");
            return;
        }
        if (tvName.getText().toString() != null && !tvName.getText().toString().equals(addressName)) {
            ToastUtil.alertCenterLong(mActivity, "实名认证信息与收件人姓名不符，请修改实名认证信息或收件人信息");
            return;
        }

        final String positiveUrl = photoUrlMap.get(true);
        final String backUrl = photoUrlMap.get(false);

        Map<String, Object> options = new HashMap<>();
        options.put("realName", tvName.getText().toString());
        options.put("identityCardNumber", identifyNo);
        options.put("identityCardImg1", positiveUrl);
        options.put("identityCardImg2", backUrl);
        DialogUtil.showLoadingDialog(mActivity);
        RetrofitClient.getInstance().getNewApiService()
                .realNameAuth2(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<Result2>(mActivity) {

                    @Override
                    public void onSuccess(Result2 result2) {
                        DialogUtil.dismissLoadingDialog();
                        if (callBack != null) {
                            callBack.onVerifySuccess();
                        }
                        IdCardVerifyPopup.this.dismiss();
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                        DialogUtil.dismissLoadingDialog();
                    }
                });

    }


    public OnSelectCallBack callBack;

    public void setOnSelectCallBack(OnSelectCallBack onSelectCallBack) {
        this.callBack = onSelectCallBack;
    }

    public interface OnSelectCallBack {
        void onTakePhoto(Uri photoUri);

        void onChoicePhoto();

        void onVerifySuccess();
    }
}
