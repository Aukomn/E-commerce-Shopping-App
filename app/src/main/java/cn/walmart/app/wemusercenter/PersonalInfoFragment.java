package cn.walmart.app.wemusercenter;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.event.UserEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.wemother.other.AnnulFragment;
import cn.walmart.app.wemother.ChoiceUseHeadIconFragment;
import cn.walmart.app.platform.usercenter.personinfo.PersonInfoBean;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.GlideUtils;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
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
            UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();

            Glide.with(_mActivity).load(userInfoBean.getHeadPicUrl()).error(R.mipmap.picture1).placeholder(R.mipmap.picture1).apply(GlideUtils.circleCrop(4)).into(avatar);
            try {
                final String moblie = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                personalInfoPhone.setText(moblie);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }

            final String user_id = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
            personalInfoUid.setText(user_id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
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
        initInfo();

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

//    private void updateAvatar() {
//        showChoicePictureSourcePopup();
//    }

    private void choiceUseHeadIconAction() {
        start(new ChoiceUseHeadIconFragment());
    }

//    /**
//     * 显示选择图片和拍照的弹框
//     */
//    private void showChoicePictureSourcePopup() {
//        QuickPopupBuilder.with(getContext())
//                .contentView(R.layout.popup_choice_picture_source)
//                .config(new QuickPopupConfig()
//                        .gravity(Gravity.BOTTOM)
//                        .withShowAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(1f, 0f, 400))
//                        .withDismissAnimation(SimpleAnimationUtils.getTranslateVerticalAnimation(0, 1f, 400))
//                        .withClick(R.id.btn_cancel, null, true)
//                        .withClick(R.id.tv_take_photo, v -> {
//                            doTakePhotoWithVerifyPermissions();
//                        }, true)
//                        .withClick(R.id.tv_choice_photo, v -> {
//                            doChoicePhotoWithVerifyPermissions();
//                        }, true)
//                )
//                .show();
//    }
//
//    /**
//     * 拍照
//     */
//    private void doTakePhotoWithVerifyPermissions() {
//        Dexter.withActivity(getActivity())
//                .withPermissions(
//                        Manifest.permission.CAMERA,
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                        Manifest.permission.READ_EXTERNAL_STORAGE)
//                .withListener(new BaseMultiplePermissionsListener() {
//                    @Override
//                    public void onPermissionsChecked(MultiplePermissionsReport report) {
//                        super.onPermissionsChecked(report);
//                        if (report.areAllPermissionsGranted()) {
//                            doTakePhoto();
//                        }
//                    }
//                })
//                .check();
//    }
//
//    /**
//     * 选择图片验证权限
//     */
//    private void doChoicePhotoWithVerifyPermissions() {
//        Dexter.withActivity(getActivity())
//                .withPermissions(
//                        Manifest.permission.CAMERA,
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                        Manifest.permission.READ_EXTERNAL_STORAGE)
//                .withListener(new BaseMultiplePermissionsListener() {
//                    @Override
//                    public void onPermissionsChecked(MultiplePermissionsReport report) {
//                        super.onPermissionsChecked(report);
//                        if (report.areAllPermissionsGranted()) {
//                            doChoicePhoto();
//                        }
//                    }
//                })
//                .check();
//    }
//
//    /**
//     * 选择照片
//     */
//    private void doChoicePhoto() {
//        final Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//        startActivityForResult(intent, REQUEST_CODE_CHOICE_PHOTO);
//    }
//
//    /**
//     * 拍照
//     */
//    private void doTakePhoto() {
//        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//        // Ensure that there's a camera activity to handle the intent
//        if (takePictureIntent.resolveActivity(getContext().getPackageManager()) != null) {
//            // Create the File where the photo should go
//            File photoFile = null;
//            try {
//                photoFile = createImageFile();
//            } catch (IOException ex) {
//                // Error occurred while creating the File
//            }
//            // Continue only if the File was successfully created
//            if (photoFile != null) {
//                final String packageName = getContext().getPackageName();
//                photoUri = FileProvider.getUriForFile(getContext(), packageName + ".fileprovider", photoFile);
//                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
//                startActivityForResult(takePictureIntent, REQUEST_CODE_TAKE_PHOTO);
//            }
//        }
//    }
//
//    /**
//     * 创建图片路径
//     */
//    private File createImageFile() throws IOException {
//        // Create an image file name
//        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
//        String imageFileName = "JPEG_" + timeStamp + "_";
//        File storageDir = getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
//        File image = File.createTempFile(
//                imageFileName,  /* prefix */
//                ".jpg",         /* suffix */
//                storageDir      /* directory */
//        );
//        Timber.e("File: %s", image.getAbsolutePath());
//        return image;
//    }
//
//    @Override
//    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == Activity.RESULT_OK) {
//            switch (requestCode) {
//                case REQUEST_CODE_TAKE_PHOTO:
//                case REQUEST_CODE_CHOICE_PHOTO:
//                    if (data != null) {
//                        photoUri = data.getData();
//                    }
//
//                    //获取本地图片更新到头像上
////                    EventBus.getDefault().post(new PictureEntityEvent(this, 1, photoUri));
//                    break;
//            }
//        }
//    }


    @Override
    public void onDestroy() {
        super.onDestroy();
//        EventBus.getDefault().unregister(this);
    }

}
