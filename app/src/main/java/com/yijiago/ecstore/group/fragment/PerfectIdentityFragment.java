package com.yijiago.ecstore.group.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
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
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.login.fragment.CountDownTimerButton;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;

import org.greenrobot.eventbus.EventBus;

import java.io.ByteArrayOutputStream;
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
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

//完善身份
public class PerfectIdentityFragment extends BaseFragment implements View.OnClickListener {

    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;

    @BindView(R.id.et_name)
    SeaEditText et_name;

    @BindView(R.id.et_phone)
    SeaEditText et_phone;

    @BindView(R.id.et_identification)
    SeaEditText et_identification;

    @BindView(R.id.et_identity_no)
    SeaEditText et_identity_no;

    @BindView(R.id.et_bank_no)
    SeaEditText et_bank_no;

    @BindView(R.id.et_bank_of_deposit)
    SeaEditText et_bank_of_deposit;

    @BindView(R.id.iv_portrait)
    ImageView mPortraitIV;

    @BindView(R.id.iv_emblem)
    ImageView mEmblemIV;

    @BindView(R.id.btn_commit)
    StateButton mCommitBtn;

    @BindView(R.id.rl_warning)
    RelativeLayout rl_warning;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;

    @BindView(R.id.count_down_text)
    CountDownTimerButton countDownTimerButton;

    boolean isPortrait;
    boolean isVerificationCode;//验证码成功验证

    Uri photoUri;

    // boolean 表示身份证正反面
    Map<Boolean, Uri> photoUriMap = new HashMap();// 本地路径
    Map<Boolean, String> photoUrlMap = new HashMap();// 服务端路径

    private double amount;
    public PerfectIdentityFragment(double amount){
        this.amount = amount;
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
        return R.layout.perfect_identity_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        et_name.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        et_phone.setText(mMobile);
        /*et_phone.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });*/
        et_identification.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                if(s.length() == 6){
                    verificationCode();
                }
                verifyCommitEnable();
            }
        });
        et_identity_no.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });
        et_bank_no.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });
        et_bank_of_deposit.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                verifyCommitEnable();
            }
        });
    }

    @OnClick({R.id.iv_goback,R.id.iv_portrait,R.id.iv_emblem,R.id.btn_commit,R.id.delete_icon,R.id.count_down_text,R.id.user_protocol})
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
                cashOut();
                break;
            case R.id.delete_icon:
                rl_warning.setVisibility(View.GONE);
                break;
            case R.id.count_down_text:
                String nPhone = et_phone.getText().toString().trim();
                if (!StringUtil.isMoile(nPhone)) {
                    showToast("请确认手机号输入是否正确");
                    return;
                }
                getSmsCode(nPhone);
                break;
            case R.id.user_protocol:
                start(CmsFormatFragment.newInstance(Constant.isOnline() ? "2207160000555199" : "2207160000001427"));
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
        String mName = et_name.getText().toString().trim();
        String nPhone = et_phone.getText().toString().trim();
        String nIdentification = et_identification.getText().toString().trim();
        String nIdentityNo = et_identity_no.getText().toString().trim();
        String nBankNo = et_bank_no.getText().toString().trim();
        String nBankOfDeposit = et_bank_of_deposit.getText().toString().trim();
        if (TextUtils.isEmpty(mName) || TextUtils.isEmpty(nPhone) || TextUtils.isEmpty(nIdentification)
                || TextUtils.isEmpty(nIdentityNo) || TextUtils.isEmpty(nBankNo) || TextUtils.isEmpty(nBankOfDeposit)) {
            mCommitBtn.setEnabled(false);
            return;
        }

        mCommitBtn.setEnabled(true);
    }

    @SuppressLint("CheckResult")
    public void getSmsCode(String nPhone) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("mobile", nPhone);
        options.put("captchasType", 3);
        options.put("type", 11);
        options.put("platformId", 3);
        RetrofitClient.getInstance()
                .getNewApiService()
                .sendCaptchas(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MmsCode -> {
                    hideLoading();
                    countDownTimerButton.setStartTimerFlag(true);
                    countDownTimerButton.startTimer();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    public void verificationCode() {
        showLoading();
        String nPhone = et_phone.getText().toString().trim();
        String nIdentification = et_identification.getText().toString().trim();
        if(StringUtil.isEmpty(nPhone) || StringUtil.isEmpty(nIdentification)){
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .checkCaptchasForm(nPhone, nIdentification, 11, 3)
                //.map(new ResultTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result != null && "0".equals(result.getCode())){
                        isVerificationCode = true;
                    }else {
                        showToast("验证码校验失败");
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    hideLoading();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    private void cashOut() {

        if(!cb_item_choice.isChecked()){
            showToast("请先阅读并同意《银联灵活用工平台注册协议》");
            return;
        }

        String identifyNo = et_identity_no.getText().toString().trim();
        if (!StringUtil.isIdCard(identifyNo)) {
            showToast("请确认身份证号码输入是否正确");
            return;
        }

        String nPhone = et_phone.getText().toString().trim();
        if (!StringUtil.isMoile(nPhone)) {
            showToast("请确认手机号输入是否正确");
            return;
        }

        String positiveUrl = photoUrlMap.get(true);
        String backUrl = photoUrlMap.get(false);

        if(positiveUrl == null || backUrl == null){
            ToastUtil.alert(getContext(), "请上传身份证件照片");
            return;
        }

        if(!isVerificationCode){
            showToast("请输入正确的验证码");
            return;
        }

        mCommitBtn.setEnabled(false);
        mCommitBtn.setText("资料提交中，请勿关闭页面");

        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        Map<String, Object> options = new HashMap<>();
        options.put("cashAmount", amount);
        options.put("openId", "owPSa5ds7Up63cEfcqMvS0iF37Ag");
        options.put("certNo", identifyNo);
        options.put("cardNo", et_bank_no.getText().toString().trim());
        options.put("bankName", et_bank_of_deposit.getText().toString().trim());
        options.put("identityCardImgFront", positiveUrl);
        options.put("identityCardImgBack", backUrl);
        options.put("name", et_name.getText().toString().trim());
        options.put("signFlag", "0");
        options.put("mobile", nPhone);
        options.put("captainId", tuanZhangId);

        RetrofitClient.getInstance().getNewApiService()
                .cashOut(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(withdrawalResultBean -> {
                    hideLoading();
                    if ("0".equals(withdrawalResultBean.getCode())) {
                        ToastUtil.alert(getContext(), StringUtil.isEmpty(withdrawalResultBean.getData()) ? "提现成功" : withdrawalResultBean.getData());
                        popTo(MainFragment.class, false);
                        EventBus.getDefault().post(new TabBarEvent()
                                .setPageType(TabBarEvent.PAGE_HOME)
                                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                                .setIndex(MainFragment.TAB_INDEX_MINE));
                    } else {
                        ToastUtil.alert(getContext(), withdrawalResultBean.getMessage());
                    }

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void doUploadPhoto(boolean isPortrait, Uri photoUri) {
        DialogUtil.showLoadingDialog(getContext());
        showToast("身份证图片上传中...");

        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {

                        final InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                        Bitmap bm = BitmapFactory.decodeStream(inputStream);
                        String urlType = "";
                        if(uri != null && uri.toString().contains(".")){
                            urlType = uri.toString().substring(uri.toString().lastIndexOf("."));
                        }
                        //final byte[] bytes = FileUtil.toByteArray(inputStream);
                        final byte[] bytes = bmpToByteArray(bm, urlType);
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

    public byte[] bmpToByteArray(final Bitmap bmp, String urlType) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        //图片压缩到500kb
        if(!StringUtil.isEmpty(urlType) && ".jpg".equals(urlType)){
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, output);

            int options = 100;
            while (output.toByteArray().length > 512000 && options != 0) {
                output.reset(); //清空output
                bmp.compress(Bitmap.CompressFormat.JPEG, options, output);//这里压缩options%，把压缩后的数据存放到output中
                options -= 10;
            }

        }else {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, output);

            int options = 100;
            while (output.toByteArray().length > 512000 && options != 0) {
                output.reset(); //清空output
                bmp.compress(Bitmap.CompressFormat.JPEG, options, output);//这里压缩options%，把压缩后的数据存放到output中
                options -= 10;
            }

        }

        bmp.recycle();

        byte[] result = output.toByteArray();
        try {
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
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
