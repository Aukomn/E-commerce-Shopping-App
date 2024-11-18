package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.builder.TimePickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.listener.OnTimeSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.bigkoo.pickerview.view.TimePickerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.AddressManagerFragment;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.UserEvent;
import com.yijiago.ecstore.group.fragment.PartnerHomePageNewFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.order.platform.dialog.IdCardVerifyPopup;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.popup.LimitsPopup;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.WithdrawPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.JumpPermissionManagement;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;

import org.greenrobot.eventbus.EventBus;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.jpush.android.api.JPushInterface;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/19 21:45
 * @description : 我的 - 设置
 */
public class SettingFragment extends BaseFragment {

    private static final String EXTRA_IS_PERFECT = "isPerfect";
    int isPerfect;

    public static SettingFragment newInstance(int isPerfect) {
        SettingFragment fragment = new SettingFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_IS_PERFECT, isPerfect);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.phone_num)
    TextView phoneNum;
    @BindView(R.id.ic_avatar)
    ImageView ic_avatar;

    @BindView(R.id.tv_birthday)
    TextView tv_birthday;
    @BindView(R.id.tv_sex)
    TextView tv_sex;

    @BindView(R.id.cache_size)
    TextView cache_size;
    @BindView(R.id.version_name)
    TextView versionName;
    @BindView(R.id.tv_nick_name)
    TextView tv_nick_name;

    @BindView(R.id.login_out_btn)
    Button loginOutButton;

    @BindView(R.id.update_version)
    RelativeLayout update_version;

    int sex;

    //选择照片时，不要调用信息接口，这时候，图片还没保存好
    boolean isCheckPhoto;

    @Override
    protected int getLayoutId() {
        return R.layout.setting_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();

        if(!isCheckPhoto){
            getUserInfo();
        }
    }

    @SuppressLint("CheckResult")
    public void getUserInfo() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        RetrofitClient.getInstance().getNewApiService()
                .getUserInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(userInfoBean -> {
                    hideLoading();
                    bindAccountInfo(userInfoBean);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, "同步失败");
                });
    }

    public void bindAccountInfo(UserInfoBean userInfoBean) {
        // 名称
        /*String mobile = userInfoBean.getData().getUserInfo().getMobile();
        if (!TextUtils.isEmpty(mobile) && mobile.length() == 11) {
            phoneNum.setText(mobile.substring(0, 3) + "****" + mobile.substring(7, 11));
        } else {
            phoneNum.setText(mobile);
        }*/
        if (!TextUtils.isEmpty(userInfoBean.getData().getUserInfo().getNickname())) {
            tv_nick_name.setText(userInfoBean.getData().getUserInfo().getNickname());
        } else {
            String phoneNumber = userInfoBean.getData().getUserInfo().getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            tv_nick_name.setText(phoneNumber);
        }
        // 头像
        Glide.with(getContext())
                .load(userInfoBean.getData().getUserInfo().getHeadPicUrl())
                .fitCenter()
                .placeholder(R.mipmap.default_avatar_icon)
                .error(R.mipmap.default_avatar_icon)
                .apply(RequestOptions.bitmapTransform(new CircleCrop()))
                .into(ic_avatar);
        // 性别
        sex = userInfoBean.getData().getUserInfo().getSex();
        if (sex == 0 || sex == 1) {
            tv_sex.setText(sex == 0 ? "男" : "女");
            //tv_sex.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        } else {
            tv_sex.setText("请补充性别信息");
        }
        // 出生年月
        long birthday = userInfoBean.getData().getUserInfo().getBirthday();
        if (birthday == 0) {
            tv_birthday.setText("请补充生日信息");
        } else {
            tv_birthday.setText(DateUtil.formatTime2(birthday, DateUtil.DateFormatYMd));
            //tv_birthday.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        isPerfect = getArguments().getInt(EXTRA_IS_PERFECT);
        // 缓存大小
        try {
            String size = CacheUtil.getTotalCacheSize(getContext());
            cache_size.setText(size);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 当前版本
        versionName.setText("当前版本 " + AppUtil.getAppVersionName(getContext()));
    }

    @OnClick({R.id.iv_goback, R.id.ly_birthday, R.id.ly_sex, R.id.ly_address_manage, R.id.ly_security_center, R.id.ic_avatar,
            R.id.ly_information_improvement, R.id.ly_clear_cache, R.id.login_out_btn, R.id.ly_open_notify, R.id.tv_nick_name, R.id.update_version})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ly_birthday:
                // 出生年月
                isCheckPhoto = false;
                birthdayChoice();
                //sexChoice();
                break;
            case R.id.ly_sex:
                isCheckPhoto = false;
                start(SexSettingFragment.newInstance(sex));
                break;
            case R.id.ly_address_manage:
                // 地址管理
                start(new AddressManagerFragment());
                break;
            case R.id.ly_security_center:
                // 安全中心
                start(SecurityCenterFragment.newInstance(isPerfect));
                break;
            case R.id.ly_information_improvement:
                // 跨境信息完善
                AccountHelper.getInstance().doLoginIfNeed(SettingFragment.this,(currentFragment) -> {
                    start(new CertificationListFragment());
                });
                break;
            case R.id.ly_clear_cache:
                // 清除缓存
                new PromptNewPopup(getContext())
                        .setImg()
                        .setContent("确定要清除缓存吗？")
                        .setLeftText("取消")
                        .setRightText("确定")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                showLoading();
                                CacheUtil.deleteCacheFolder(getContext(), new Runnable() {
                                    @Override
                                    public void run() {
                                        hideLoading();

                                        Glide.get(getContext()).clearMemory();

                                        if (cache_size != null) {
                                            cache_size.setText("0KB");
                                        }

                                        ToastUtil.alertCenter(getContext(), "缓存已清除");
                                    }
                                });
                            }
                        })
                        .showPopupWindow();
                break;
            case R.id.login_out_btn:
                // 退出登录
                loginOut();
                break;
            case R.id.ly_open_notify:
                openNotify();
                break;
            case R.id.tv_nick_name:
                isCheckPhoto = false;
                start(NickNameSettingFragment.newInstance(tv_nick_name.getText().toString()));
                break;
            case R.id.ic_avatar:
                LimitsPopup limitsPopup = new LimitsPopup(getContext(), SettingFragment.this, 1);
                limitsPopup.setOnSuccessListener(new LimitsPopup.OnSuccessListener(){
                    @Override
                    public void onSuccess() {
                        showChoicePictureSourcePopup();
                    }
                });
                if (!limitsPopup.isShowing()) {
                    //显示窗口 设置layout在PopupWindow中显示的位置
                    limitsPopup.showAtLocation(ic_avatar, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                }
                break;
            case R.id.update_version:
                /*long time = System.currentTimeMillis();
                if(time - mLastTouchTime < 2000){
                    mLastTouchTime = 0;
                    showToast("1s后重启App，切换环境");
                    boolean online = CacheUtil.loadPrefsBoolean(getContext(), Constant.prefs.KEY_ENVIRONMENT_SWITCHING, false);
                    CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_ENVIRONMENT_SWITCHING, !online);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            getActivity().recreate();
                        }
                    }, 1000);
                }
                mLastTouchTime = time;*/
                break;
        }
    }

    private long mLastTouchTime = 0;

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

    private Uri photoUri;
    /**
     * 检查相机拍照权限
     */
    private void doTakePhotoWithVerifyPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.CAMERA)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.areAllPermissionsGranted()) {
                            //调起相机开始拍照
                            File photoFile = createImageFile();
                            if (photoFile == null) {
                                return;
                            }
                            final String packageName = getActivity().getPackageName();
                            photoUri = FileProvider.getUriForFile(getContext(), packageName + ".fileprovider", photoFile);
                            isCheckPhoto = true;
                            doTakePhoto(photoUri);
                        }
                        if (report.isAnyPermissionPermanentlyDenied()) {
                            LimitsPopup limitsPopup = new LimitsPopup(getContext(), SettingFragment.this, 2);
                            limitsPopup.setOnSuccessListener(new LimitsPopup.OnSuccessListener(){
                                @Override
                                public void onSuccess() {
                                    //跳转应用消息，间接打开应用权限设置-效率高
                                    /*Intent intent = new Intent();
                                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                    Uri uri = Uri.fromParts("package", getContext().getPackageName(), null);
                                    intent.setData(uri);
                                    getContext().startActivity(intent);*/
                                    JumpPermissionManagement.GoToSetting(getActivity());
                                }
                            });
                            if (!limitsPopup.isShowing()) {
                                //显示窗口 设置layout在PopupWindow中显示的位置
                                limitsPopup.showAtLocation(ic_avatar, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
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
            File storageDir = getActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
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
     * 检查选择图片的权限
     */
    private void doChoicePhotoWithVerifyPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.areAllPermissionsGranted()) {
                            //调起相册选择图片
                            isCheckPhoto = true;
                            doChoicePhoto();
                        }
                        if (report.isAnyPermissionPermanentlyDenied()) {
                            LimitsPopup limitsPopup = new LimitsPopup(getContext(), SettingFragment.this, 3);
                            limitsPopup.setOnSuccessListener(new LimitsPopup.OnSuccessListener(){
                                @Override
                                public void onSuccess() {
                                    //跳转应用消息，间接打开应用权限设置-效率高
                                    /*Intent intent = new Intent();
                                    intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                    Uri uri = Uri.fromParts("package", getContext().getPackageName(), null);
                                    intent.setData(uri);
                                    getContext().startActivity(intent);*/
                                    JumpPermissionManagement.GoToSetting(getActivity());
                                }
                            });
                            if (!limitsPopup.isShowing()) {
                                //显示窗口 设置layout在PopupWindow中显示的位置
                                limitsPopup.showAtLocation(ic_avatar, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                            }
                        }
                    }
                })
                .check();
    }

    /**
     * 开始选择图片
     */
    private void doChoicePhoto() {
        final Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IdCardVerifyPopup.REQUEST_CODE_CHOICE_PHOTO);
    }

    /**
     * 调起相机开始拍照
     */
    private void doTakePhoto(Uri photoUri) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        // Ensure that there's a camera activity to handle the intent
        if (takePictureIntent.resolveActivity(getContext().getPackageManager()) != null) {
            // Create the File where the photo should go
            // Continue only if the File was successfully created
            if (photoUri == null) {
                return;
            }
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            startActivityForResult(takePictureIntent, IdCardVerifyPopup.REQUEST_CODE_TAKE_PHOTO);
        }
    }

    public static final int REQUEST_CODE_TAKE_PHOTO = 1;
    public static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    /**
     * activity回调
     */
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
                    Glide.with(getActivity()).load(photoUri).fitCenter().apply(RequestOptions.bitmapTransform(new CircleCrop())).into(ic_avatar);
                    doUploadPhoto(photoUri);
                    break;
            }
        }
    }

    /**
     * 开始上传图片服务器
     */
    @SuppressLint("CheckResult")
    private void doUploadPhoto(Uri photoUri) {
        DialogUtil.showLoadingDialog(getContext());
        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {
                        final InputStream inputStream = getActivity().getContentResolver().openInputStream(uri);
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
                    String uploadVOUrl = uploadVO.getUrl();
                    saveUserInfo(uploadVOUrl);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(getActivity(), throwable.getMessage());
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

    @SuppressLint("CheckResult")
    private void saveUserInfo(String uploadVOUrl) {
        RetrofitClient.getInstance()
                .getNewApiService()
                .updateProfile(uploadVOUrl)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                }, throwable -> {
                });
    }

    private void birthdayChoice() {
        int y = 0, m = 0, d = 0;
        if (tv_birthday.getText().toString().contains("-")) {
            String[] split = tv_birthday.getText().toString().split("-");
            if (split.length >= 3) {
                y = Integer.parseInt(split[0]);
                m = Integer.parseInt(split[1]);
                d = Integer.parseInt(split[2]);
            }
        }
        Calendar selectedDate = Calendar.getInstance();
        if (y != 0 && m != 0 && d != 0) {
            selectedDate.set(y, m - 1, d);
        } else {
            selectedDate.set(2018, 2, 3);
        }
        Calendar startDate = Calendar.getInstance();
        startDate.set(1949, 0, 1);
        Calendar endDate = Calendar.getInstance();
        endDate.set(endDate.get(Calendar.YEAR), endDate.get(Calendar.MONTH), endDate.get(Calendar.DAY_OF_MONTH));
        TimePickerView pvTime = new TimePickerBuilder(getContext(), new OnTimeSelectListener() {
            @Override
            public void onTimeSelect(Date date, View v) {
                tv_birthday.setText(getTime(date));
                //tv_birthday.setCompoundDrawables(null, null, null, null);
                setUserInfo(getTime(date));
            }
        })
                .setTitleText("出生年月")//标题文字
                .setTitleSize(17)//标题文字大小
                .setTitleColor(Color.BLACK)//标题文字颜色
                .setSubCalSize(13)//确定和取消文字大小
                .setCancelText("X")//取消按钮文字
                .setCancelColor(Color.BLACK)//取消按钮文字颜色
                .setSubmitColor(Color.RED)//确定按钮文字颜色
                .setRangDate(startDate, endDate)//起始终止年月日设定
                .setDate(selectedDate)// 如果不设置的话，默认是系统时间*/
                .build();
        pvTime.show();
    }

    private String getTime(Date date) {//可根据需要自行截取数据显示
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return format.format(date);
    }

    private void sexChoice() {
        final List<String> listData = getData();
        OptionsPickerView pvOptions = new OptionsPickerBuilder(getContext(), new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int option2, int options3, View v) {
                tv_sex.setText(listData.get(options1));
                tv_sex.setCompoundDrawables(null, null, null, null);
                setUserInfo("0");
            }
        })
                .setTitleText("设置性别")//标题文字
                .setTitleSize(17)//标题文字大小
                .setTitleColor(Color.BLACK)//标题文字颜色
                .setSubCalSize(13)//确定和取消文字大小
                .setCancelText("X")//取消按钮文字
                .setCancelColor(Color.BLACK)//取消按钮文字颜色
                .setSubmitColor(Color.RED)//确定按钮文字颜色
                .build();
        pvOptions.setPicker(listData);
        pvOptions.show();
    }

    private List<String> getData() {
        List<String> list = new ArrayList<>();
        list.add("男");
        list.add("女");
        return list;
    }

    @SuppressLint("CheckResult")
    private void setUserInfo(String birthday) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .updateCmlunar(birthday)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    showToast("修改成功");
                }, throwable -> {
                    hideLoading();
                });
    }

    private void loginOut() {
        new PromptNewPopup(getContext()).setImg()
                .setContent("是否退出当前账号")
                .setLeftText("取消")
                .setRightText("确认")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onLogoutSuccess();
                    }
                })
                .showPopupWindow();
    }

    private void onLogoutSuccess() {
        AccountHelper.getInstance().logout();

        delRegistId(getContext());

        EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGOUT));

        pop();
    }

    @SuppressLint("CheckResult")
    private void delRegistId(final Context context) {
    }

    private void openNotify() {
        try {
            Intent intent = new Intent();
            intent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            //这种方案适用于 API 26, 即8.0（含8.0）以上可以用
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, getContext().getPackageName());
            intent.putExtra(Notification.EXTRA_CHANNEL_ID, getContext().getApplicationInfo().uid);
            //这种方案适用于 API21——25，即 5.0——7.1 之间的版本可以使用
            intent.putExtra("app_package", getContext().getPackageName());
            intent.putExtra("app_uid", getContext().getApplicationInfo().uid);
            getContext().startActivity(intent);
        } catch (Exception e) {
            try {
                // 出现异常则跳转到应用设置界面：锤子坚果3——OC105 API25
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getContext().getPackageName(), null);
                intent.setData(uri);
                getContext().startActivity(intent);
            } catch (Exception ex) {
            }
        }
    }

}
