package cn.walmart.app.platform.about.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import cn.walmart.app.R;
import cn.walmart.app.address.fragment.AddressEditFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.ResultCode;
import cn.walmart.app.event.PictureEntityEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.group.bean.GroupBannerBean;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.order.comment.model.ImageUploadInfo;
import cn.walmart.app.platform.usercenter.bean.GetUrlPicBean;
import cn.walmart.app.platform.usercenter.personinfo.PersonInfoBean;
import cn.walmart.app.popup.CommonPopup;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.FileUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.SharedPreferencesUtils;
import cn.walmart.app.utils.ToastUtil;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 个人中心页面
 */
public class PersonalInfoFragment extends BaseFragment {
    @BindView(R.id.avatar)
    ImageView avatar;
    @BindView(R.id.personal_info_uid)
    TextView personalInfoUid;
    @BindView(R.id.personal_info_phone)
    TextView personalInfoPhone;
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    private int haveDrugsSelect = 0;
    private int drugAllergySelect = 0;
    private int adverseReactionsSelect = 0;
    /**
     * 服务端路径
     * 上传后的图片链接
     */
    private String presUrls;
    private Uri photoUri;
    PersonInfoBean mBean;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_personal_info;
    }

    private void initInfo() {
        try {
            int type =  SharedPreferencesUtils.getInt(getContext(),"headImageType",0);
            setHeadImage(type);
//            final String headPicUrl = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.headPicUrl", "");
//            Glide.with(_mActivity).load(headPicUrl).apply(GlideUtils.circleCrop(4)).into(avatar);//由于远端图片太丑了，暂时注释使用本地图片
//            Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).into(avatar);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        try {
            final String moblie = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
            personalInfoPhone.setText(moblie);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        try {
            final String user_id = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
            personalInfoUid.setText(user_id);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
//        RetrofitClient.getInstance().getNewApiService().getPersonInfo()
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                            if (result != null && result.getData() != null) {
//                                mBean = result.getData();
//                                Log.e("PERSON result", mBean.toString());
//                                if (!TextUtils.isEmpty(mBean.getHeadPicUrl())) {
//                                    Glide.with(getContext()).load(mBean.getHeadPicUrl()).apply(RequestOptions.bitmapTransform(new CircleCrop())).into(avatar);
//                                }
//                                personalInfoUid.setText("" + mBean.getId());
//                                personalInfoPhone.setText("" + mBean.getMobile());
//                            } else {
//                                if (result != null) {
//                                    Toast.makeText(_mActivity, result.toString(), Toast.LENGTH_SHORT).show();
//                                    Log.e("PERSON result", result.isSuccessful() + result.getMsg() + result.getData().toString());
//                                }
//                            }
//                        }, throwable -> {
//                            Log.e("PERSON throwable", throwable.getMessage());
//                        }
//                );
    }

    private void setHeadImage(int type){
        switch (type){
            case 0:
            case 2:
                Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(avatar);
                break;
            case 3:
                Glide.with(_mActivity).load(R.mipmap.boy_avatar).apply(GlideUtils.circleCrop(4)).into(avatar);
                break;
            case 4:
                Glide.with(_mActivity).load(R.mipmap.girl_avatar).apply(GlideUtils.circleCrop(4)).into(avatar);
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);
        initInfo();
    }

    @SuppressLint("CheckResult")
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.status_bar)
                .init();


    }

    @OnClick({R.id.iv_goback, R.id.avatar, R.id.annul_layout, R.id.logout})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.avatar:
//                Toast.makeText(_mActivity, "点击了头像", Toast.LENGTH_SHORT).show();
//                updateAvatar();
                //头像icon选择
                choiceUseHeadIconAction();
                break;
            case R.id.annul_layout:
                start(new AnnulFragment());
                break;
            case R.id.logout:
                showLogoutDialog();
                break;
        }
    }
    private PromptNewPopup logoutDialog;
    /**
     * 退出登录弹窗
     */
    protected void showLogoutDialog() {
        logoutDialog = new PromptNewPopup(getContext())
                .setTitle("确定要退出吗？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AccountHelper.getInstance().doLoginIfNeed(PersonalInfoFragment.this, (currentFragment) -> {
                            AccountHelper.getInstance().emptyLoginData();
                            EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGOUT));
                            Toast.makeText(_mActivity, "已退出登录", Toast.LENGTH_SHORT).show();
                            logoutDialog.dismiss();
                            pop();
                        });
                    }
                }).withLeftClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (logoutDialog != null) {
                            logoutDialog.dismiss();
                        }
                    }
                })
                .setNewDismiss(false);
        logoutDialog.showPopupWindow();
    }

    private void updateAvatar() {
        showChoicePictureSourcePopup();
    }

    private void choiceUseHeadIconAction() {
        start(new ChoiceUseHeadIconFragment());
    }

    /**
     * 显示选择图片和拍照的弹框
     */
    private void showChoicePictureSourcePopup() {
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

    /**
     * 拍照
     */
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

    /**
     * 选择图片验证权限
     */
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

    /**
     * 选择照片
     */
    private void doChoicePhoto() {
        final Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_CHOICE_PHOTO);
    }

    /**
     * 拍照
     */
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
                photoUri = FileProvider.getUriForFile(getContext(), packageName + ".fileprovider", photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(takePictureIntent, REQUEST_CODE_TAKE_PHOTO);
            }
        }
    }

    /**
     * 创建图片路径
     */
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

    /**
     * 开始上传图片服务器
     */
//    @SuppressLint("CheckResult")
//    private void doUploadPhoto(Uri photoUri) {
//        DialogUtil.showLoadingDialog(getContext());
//        final InputStream inputStream;
//        try {
//            inputStream = getContext().getContentResolver().openInputStream(photoUri);
//
//            final byte[] bytes = FileUtil.toByteArray(inputStream);
//            final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
//            StringBuilder stringBuilder = new StringBuilder().append("data:image/png;base64,").append(photoBase64);
//            String str = stringBuilder.toString();
//            verifyUpdate(str);
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        Observable.just(photoUri)
//                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
//                    @Override
//                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {
//
//                        Timber.i("Uri: %s, Base64：%s ", uri.toString(), photoBase64);
//                        HashMap<String, String> map = new HashMap<>();
//                        map.put("headPicUrl", str);
//                        return RetrofitClient.getInstance().getNewApiService()
//                                .putStringWithForm(map)
//                                .map(new ResultCodeTransformFunction<>());
//                    }
//                })
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(uploadVO -> {
//                    DialogUtil.dismissLoadingDialog();
//                    presUrls = uploadVO.getUrl();
//
//                }, throwable -> {
//                    DialogUtil.dismissLoadingDialog();
//
//                    ToastUtil.alert(getContext(), throwable.getMessage());
//
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }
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
                    //获取本地图片更新到头像上
                    EventBus.getDefault().post(new PictureEntityEvent(this, 1, photoUri));
                    break;
            }
        }
    }

    @SuppressLint("CheckResult")
    void verifyUpdate(String presUrls) {
//      upload(presUrls);
//        if (a[0].equals("1")) {
//
//        } else {
////            Toast.makeText(_mActivity, "修改头像失败", Toast.LENGTH_SHORT).show();
//        }
    }

    @SuppressLint("CheckResult")
    private void doUploadPhoto(Uri photoUri) {
        DialogUtil.showLoadingDialog(getContext());

        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {

//                        final InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
//                        final byte[] bytes = FileUtil.toByteArray(inputStream);
//                        final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
//
                        StringBuilder stringBuilder = new StringBuilder().append("data:image/png;base64,").append(convertUriToBase64(_mActivity, photoUri));
                        String str = stringBuilder.toString();
                        LogUtils.d("doUploadPhoto","headImageBase64Str="+str);
//                        Timber.i("Uri: %s, Base64：%s ", uri.toString(), photoBase64);

                        HashMap<String, Object> map = new HashMap<>();
                        map.put("file", str);

//                        Log.v("accv", "photoBase64==" + photoBase64);
                        return RetrofitClient.getInstance().getNewApiService()
                                .updatePersonAvatar(map)
                                .map(new ResultCodeTransformFunction<>());
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(uploadVO -> {
                    DialogUtil.dismissLoadingDialog();
                    Toast.makeText(_mActivity, "uploadVO" + uploadVO.getUrl(), Toast.LENGTH_SHORT).show();
                    LogUtils.d("doUploadPhoto","imager url="+uploadVO.getUrl());
                    final String uploadVOUrl = uploadVO.getUrl();
//
//                    ImageUploadInfo imageUploadInfo = new ImageUploadInfo();
//                    imageUploadInfo.setLocalUri(photoUri + "");
//                    imageUploadInfo.setNetUri(uploadVOUrl);
//                    uriList.add(imageUploadInfo);
//                    imageItemAdapter.setNewData(uriList);
//                    imageItemAdapter.notifyDataSetChanged();

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public static String convertUriToBase64(Context context, Uri imageUri) throws Exception {
        ContentResolver contentResolver = context.getContentResolver();
        InputStream inputStream = contentResolver.openInputStream(imageUri);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            byteArrayOutputStream.write(buffer, 0, bytesRead);
        }

        byte[] imageBytes = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }
//    @SuppressLint("CheckResult")
//    private void upload(String presUrls) {
//        HashMap<String, Object> map = new HashMap<>();
//        map.put("headPicUrl", presUrls);
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .updatePersonAvatar(map)
//                .compose(HttpSchedulers.applySchedulers())
//                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .flatMap(response -> {
//                    Toast.makeText(_mActivity, response.getMsg(), Toast.LENGTH_SHORT).show();   if (response.isSuccessful()) {
//                        mBean.setHeadPicUrl(response.getData().getUrl());
//                        String up = JSONObject.toJSONString(mBean);
//                        return RetrofitClient.getInstance().getNewApiService().updatePersonInfo(up);
//                    } else {
//                        return Observable.error(new Throwable("修改头像失败"));
//                    }
//                }).flatMap()
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .doFinally(() -> DialogUtil.dismissLoadingDialog())
//                .subscribe(
//                        result -> {
//                            if (result.isSuccessful()) {
//                                initInfo();
//                            } else {
//                                Toast.makeText(_mActivity, "更新个人信息失败", Toast.LENGTH_SHORT).show();
//                            }
//                        },
//                        throwable -> {
//                            Log.e("verifyUpdate", "Error during update process", throwable);
//                            Toast.makeText(_mActivity, "操作失败，请重试", Toast.LENGTH_SHORT).show();
//                        }
//                );
//        RetrofitClient.getInstance().getNewApiService().updatePersonAvatar(map).compose(HttpSchedulers.applySchedulers())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    DialogUtil.dismissLoadingDialog();
//                    if (result.isSuccessful()) {
//
//                        mBean.setHeadPicUrl(result.getData().getUrl());
//                        String up=JSONObject.toJSONString(mBean);
//
//                        RetrofitClient.getInstance().getNewApiService().updatePersonInfo(up).compose(HttpSchedulers.applySchedulers())
//                                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                                .subscribeOn(Schedulers.io())
//                                .observeOn(AndroidSchedulers.mainThread())
//                                .subscribe(result1 -> {
//                                    DialogUtil.dismissLoadingDialog();
//                                    if (result1.isSuccessful()) {
//                                        initInfo();
//                                    }
//                                }, throwable -> {
//                                    // 错误处理
//                                    DialogUtil.dismissLoadingDialog();
//                                    Log.e("verifyUpdate", "Error updating person info", throwable);
//                                });
//                    } else {
//                        Toast.makeText(_mActivity, "修改头像失败", Toast.LENGTH_SHORT).show();
//                    }
//                }, throwable -> {
//                    // 错误处理
//                    DialogUtil.dismissLoadingDialog();
//                    Toast.makeText(_mActivity, "修改头像失败", Toast.LENGTH_SHORT).show();
//                    Log.e("verifyUpdate", "Error updating person info", throwable);
//                });

//    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PictureEntityEvent event) throws FileNotFoundException {
        switch (event.getType()) {
            case 1:
                Glide.with(_mActivity).load(event.getPictureUrl()).apply(GlideUtils.circleCrop(4)).into(avatar);
                avatar.setImageBitmap(BitmapFactory.decodeStream(this.getContext().getContentResolver().openInputStream(event.getPictureUrl())));
                break;
            case 2:
                Glide.with(_mActivity).load(R.mipmap.default_avatar_icon).apply(GlideUtils.circleCrop(4)).into(avatar);
                break;
            case 3:
                Glide.with(_mActivity).load(R.mipmap.boy_avatar).apply(GlideUtils.circleCrop(4)).into(avatar);

                break;
            case 4:
                Glide.with(_mActivity).load(R.mipmap.girl_avatar).apply(GlideUtils.circleCrop(4)).into(avatar);
                break;
        }

    }
}
