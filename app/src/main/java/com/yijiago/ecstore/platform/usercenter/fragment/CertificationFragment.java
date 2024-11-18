package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.platform.usercenter.bean.CertificationBean;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.popup.PermissionExplainPopup;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

public class CertificationFragment extends BaseFragment implements View.OnClickListener {

    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;

    @BindView(R.id.tv_name)
    SeaEditText mNameTV;

    @BindView(R.id.tv_identification_no)
    SeaEditText mIdentityNoET;

    @BindView(R.id.iv_portrait)
    ImageView mPortraitIV;

    @BindView(R.id.iv_emblem)
    ImageView mEmblemIV;

    @BindView(R.id.btn_commit)
    StateButton mCommitBtn;

    boolean isPortrait;

    Uri photoUri;

    CertificationBean certificationBean;

    // boolean 表示身份证正反面
    Map<Boolean, Uri> photoUriMap = new HashMap();// 本地路径
    Map<Boolean, String> photoUrlMap = new HashMap();// 服务端路径

    public CertificationFragment(CertificationBean certificationBean) {
        this.certificationBean = certificationBean;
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
    protected int getLayoutId() {
        return R.layout.certification_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        if(certificationBean != null){
            mNameTV.setText(certificationBean.getRealName());
            mIdentityNoET.setText(certificationBean.getIdentityCardNumber());
            if(null!=certificationBean.getIdentityCardImg1()&&!(certificationBean.getIdentityCardImg1().isEmpty())){
                Glide.with(_mActivity).load(certificationBean.getIdentityCardImg1()).fitCenter().into(mPortraitIV);
            }
            if(null!=certificationBean.getIdentityCardImg2()&&!(certificationBean.getIdentityCardImg2().isEmpty())){
                Glide.with(_mActivity).load(certificationBean.getIdentityCardImg2()).fitCenter().into(mEmblemIV);
            }
            verifyCommitEnable();
        }

        mNameTV.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });
        mIdentityNoET.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });
    }

    @OnClick({R.id.iv_goback,R.id.iv_portrait,R.id.iv_emblem,R.id.btn_commit})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.iv_portrait:
                showChoicePictureSourcePopup(true);
                break;
            case R.id.iv_emblem:
                showChoicePictureSourcePopup(false);
                break;
            case R.id.btn_commit:
                doCertification();
                break;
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
                    if (isPortrait) {
                        Glide.with(_mActivity).load(photoUri).fitCenter().into(mPortraitIV);
                    } else {
                        Glide.with(_mActivity).load(photoUri).fitCenter().into(mEmblemIV);
                    }
                    photoUriMap.put(isPortrait, photoUri);

                    verifyCommitEnable();

                    doUploadPhoto(isPortrait, photoUri);
                    break;
            }
        }
    }

    private void verifyCommitEnable() {
        final String mName = mNameTV.getText().toString().trim();
        final String identifyNo = mIdentityNoET.getText().toString().trim();
        if (TextUtils.isEmpty(mName) || TextUtils.isEmpty(identifyNo)) {
            mCommitBtn.setEnabled(false);
            return;
        }

        mCommitBtn.setEnabled(true);
    }

    @SuppressLint("CheckResult")
    private void doCertification() {
        final String identifyNo = mIdentityNoET.getText().toString().trim();
        if (!StringUtil.isIdCard(identifyNo)) {
            ToastUtil.alert(getContext(), "请确认身份证号码输入是否正确");
            return;
        }

        final String positiveUrl = photoUrlMap.get(true);
        final String backUrl = photoUrlMap.get(false);

        if(positiveUrl == null || backUrl == null){
            ToastUtil.alert(getContext(), "请上传身份证件照片");
            return;
        }

        DialogUtil.showLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("realName", mNameTV.getText().toString());
        options.put("identityCardNumber", identifyNo);
        options.put("identityCardImg1", positiveUrl);
        options.put("identityCardImg2", backUrl);

        RetrofitClient.getInstance()
                .getNewApiService()
                .realNameAuth2(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new HttpObserver<Result2>(getActivity()) {

                    @Override
                    public void onSuccess(Result2 result2) {
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(getContext(), "认证成功");
                        pop();
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                        DialogUtil.dismissLoadingDialog();
                        ToastUtil.alert(getContext(), message);
                    }
                });
    }

    @SuppressLint("CheckResult")
    private void doUploadPhoto(boolean isPortrait, Uri photoUri) {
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

                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void showChoicePictureSourcePopup(boolean isPortrait) {
        this.isPortrait = isPortrait;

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

    private String[] neededCameraPermissions() {
        return new String[]{Manifest.permission.CAMERA};
    }
    private String[] neededStoragePermissions() {
        return new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE};
    }
    PermissionExplainPopup permissionCameraExplainPopup;
    PermissionExplainPopup permissionStorageExplainPopup;
    private void doTakePhotoWithVerifyPermissions() {
        String[] permissions = neededCameraPermissions();
        if (!EasyPermissions.hasPermissions(getContext(), permissions)) {
            permissionCameraExplainPopup = new PermissionExplainPopup(getContext());
            permissionCameraExplainPopup.setContent("相机权限使用说明：\n用于拍照").showPopupWindow();
        }
        Dexter.withActivity(getActivity())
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

    private void doChoicePhotoWithVerifyPermissions() {
        String[] permissions = neededStoragePermissions();
        if (!EasyPermissions.hasPermissions(getContext(), permissions)) {
            permissionStorageExplainPopup = new PermissionExplainPopup(getContext());
            permissionStorageExplainPopup.setContent("相册权限使用说明：\n用于选择照片").showPopupWindow();
        }
        Dexter.withActivity(getActivity())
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


}
