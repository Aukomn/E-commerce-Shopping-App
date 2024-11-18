package com.yijiago.ecstore.order.o2ohome.fragment;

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
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.order.o2ohome.model.PrescriptionInfoBean;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;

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

/**
 * ClassName: HomePrescriptionInfoFragment
 * Description: 到家订单确认页处方单信息
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.fragment
 * @date 2021/7/2 3:56 PM
 */
public class HomePrescriptionInfoFragment extends BaseFragment {
    //编辑后的处方信息
    public static final String EDIT_PRESCRIPTION_INFO = "com.yijiago.EDIT_PRESCRIPTION_INFO";
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    @BindView(R.id.rb_have_drugs_yes)
    RadioButton rbHaveDrugsYes;
    @BindView(R.id.rb_have_drugs_no)
    RadioButton rbHaveDrugsNo;
    @BindView(R.id.rg_have_drugs)
    RadioGroup rgHaveDrugs;

    @BindView(R.id.rb_drug_allergy_yes)
    RadioButton rbDrugAllergyYes;
    @BindView(R.id.rb_drug_allergy_no)
    RadioButton rbDrugAllergyNo;
    @BindView(R.id.rg_drug_allergy)
    RadioGroup rgDrugAllergy;

    @BindView(R.id.rb_adverse_reactions_yes)
    RadioButton rbAdverseReactionsYes;
    @BindView(R.id.rb_adverse_reactions_no)
    RadioButton rbAdverseReactionsNo;
    @BindView(R.id.rg_adverse_reactions)
    RadioGroup rgAdverseReactions;

    @BindView(R.id.iv_add_img)
    ImageView ivAddImg;

    @BindView(R.id.iv_delete_img)
    ImageView ivDeleteImg;

    @BindView(R.id.cb_letter_auth)
    CheckBox cbLetterAuth;

    @BindView(R.id.btn_submit)
    StateButton btnSubmit;
    private Uri photoUri;
    /**
     * 服务端路径
     * 上传后的图片链接
     */
    private String presUrls;

    public static String EXTRA_INFO = "extra_info";

    private PrescriptionInfoBean mInfoBean;
    private int haveDrugsSelect = 0;
    private int drugAllergySelect = 0;
    private int adverseReactionsSelect = 0;

    public static HomePrescriptionInfoFragment newInstance(PrescriptionInfoBean bean) {
        HomePrescriptionInfoFragment fragment = new HomePrescriptionInfoFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelable(EXTRA_INFO, bean);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_perscription_info_fragment;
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

    @SuppressLint("SetTextI18n")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mInfoBean = getArguments().getParcelable(EXTRA_INFO);
        }
        initData();
        initListener();
    }

    /**
     * 初始化数据
     */
    private void initData() {
        if (mInfoBean == null) {
            return;
        }
        if (mInfoBean.select1 == 1) {
            rbHaveDrugsYes.setChecked(true);
            rbHaveDrugsNo.setChecked(false);
        } else if (mInfoBean.select1 == 2) {
            rbHaveDrugsYes.setChecked(false);
            rbHaveDrugsNo.setChecked(true);
        } else {
            rbHaveDrugsYes.setChecked(false);
            rbHaveDrugsNo.setChecked(false);
        }

        if (mInfoBean.select2 == 1) {
            rbDrugAllergyYes.setChecked(true);
            rbDrugAllergyNo.setChecked(false);
        } else if (mInfoBean.select2 == 2) {
            rbDrugAllergyYes.setChecked(false);
            rbDrugAllergyNo.setChecked(true);
        } else {
            rbDrugAllergyYes.setChecked(false);
            rbDrugAllergyNo.setChecked(false);
        }

        if (mInfoBean.select3 == 1) {
            rbAdverseReactionsYes.setChecked(true);
            rbAdverseReactionsNo.setChecked(false);
        } else if (mInfoBean.select3 == 2) {
            rbAdverseReactionsYes.setChecked(false);
            rbAdverseReactionsNo.setChecked(true);
        } else {
            rbAdverseReactionsYes.setChecked(false);
            rbAdverseReactionsNo.setChecked(false);
        }

        if (!TextUtils.isEmpty(mInfoBean.presUrls)) {
            presUrls = mInfoBean.presUrls;
            Glide.with(getContext()).load(mInfoBean.presUrls).fitCenter().into(ivAddImg);
            ivDeleteImg.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 监听事件
     */
    private void initListener() {
        cbLetterAuth.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isCheck) {
                verifyCommitEnable();
            }
        });

        rgHaveDrugs.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rb_have_drugs_yes:
                        haveDrugsSelect = 1;
                        break;
                    case R.id.rb_have_drugs_no:
                        haveDrugsSelect = 2;
                        break;
                }
            }
        });

        rgDrugAllergy.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rb_drug_allergy_yes:
                        drugAllergySelect = 1;
                        break;
                    case R.id.rb_drug_allergy_no:
                        drugAllergySelect = 2;
                        break;
                }
            }
        });

        rgAdverseReactions.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rb_adverse_reactions_yes:
                        adverseReactionsSelect = 1;
                        break;
                    case R.id.rb_adverse_reactions_no:
                        adverseReactionsSelect = 2;
                        break;
                }
            }
        });
    }

    @OnClick({R.id.iv_goback, R.id.iv_add_img, R.id.btn_submit, R.id.iv_delete_img, R.id.tv_agree})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;

            case R.id.iv_add_img:
                showChoicePictureSourcePopup();
                break;

            case R.id.iv_delete_img:
                ivAddImg.setImageResource(R.mipmap.icon_take_up);
                presUrls = "";
                ivDeleteImg.setVisibility(View.GONE);
                verifyCommitEnable();
                break;

            case R.id.tv_agree:
                //处方协议
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_16));
                break;

            case R.id.btn_submit:
                savePrescriptionInfo();
                break;
        }
    }

    /**
     * 保存处方信息
     * "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/social/1625490616345_24.237143611598878_c6132c9c-311c-4058-a1fe-c4b336b50c84.png"
     */
    @SuppressLint("CheckResult")
    private void savePrescriptionInfo() {
        if (TextUtils.isEmpty(presUrls)) {
            ToastUtil.alert(getContext(), "请上传处方凭证");
            return;
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("presUrls", presUrls);
        RetrofitClient.getInstance().getNewApiService()
                .savePrescriptionInfo(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (mInfoBean != null) {
                        if (haveDrugsSelect > 0) {
                            mInfoBean.select1 = haveDrugsSelect;
                        }
                        if (drugAllergySelect > 0) {
                            mInfoBean.select2 = drugAllergySelect;
                        }
                        if (adverseReactionsSelect > 0) {
                            mInfoBean.select3 = adverseReactionsSelect;
                        }
                        if (!TextUtils.isEmpty(presUrls)) {
                            mInfoBean.presUrls = presUrls;
                        }
                    }
                    Bundle bundle = new Bundle();
                    bundle.putParcelable(EDIT_PRESCRIPTION_INFO, mInfoBean);
                    setFragmentResult(Activity.RESULT_OK, bundle);
                    pop();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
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
                        return RetrofitClient.getInstance().getNewApiService()
                                .putStringWithForm(map)
                                .map(new ResultCodeTransformFunction<>());
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(uploadVO -> {
                    DialogUtil.dismissLoadingDialog();
                    presUrls = uploadVO.getUrl();
                    Glide.with(getContext()).load(presUrls).fitCenter().into(ivAddImg);
                    ivDeleteImg.setVisibility(View.VISIBLE);
                    verifyCommitEnable();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 验证信息
     */
    private void verifyCommitEnable() {
        if (TextUtils.isEmpty(presUrls) || !cbLetterAuth.isChecked()) {
            btnSubmit.setEnabled(false);
            btnSubmit.setNormalBackgroundColor(this.getResources().getColor(R.color.color_bfbfbf));
        } else {
            btnSubmit.setEnabled(true);
            btnSubmit.setNormalBackgroundColor(this.getResources().getColor(R.color.card_red_color));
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
}
