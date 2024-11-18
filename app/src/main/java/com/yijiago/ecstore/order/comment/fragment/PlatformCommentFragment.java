package com.yijiago.ecstore.order.comment.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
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
import com.yijiago.ecstore.order.comment.bean.CommentGoodsBean;
import com.yijiago.ecstore.order.comment.model.SoCommentVO;
import com.yijiago.ecstore.order.comment.widget.GoodsCommentAddScoreView;
import com.yijiago.ecstore.platform.usercenter.bean.GetUrlPicBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.FileUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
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
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

//添加评论（普通订单，服务类订单）
public class PlatformCommentFragment extends BaseFragment {

    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String EXTRA_STORE_ID = "storeId";
    public static final String EXTRA_STORE_OPERATE_TYPE = "operateType";
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    String orderCode;

    @BindView(R.id.rv_comment)
    RecyclerView rv_comment;

    @BindView(R.id.shop_score)
    GoodsCommentAddScoreView shop_score;
    @BindView(R.id.commit_comment)
    TextView commitComment;

    @BindView(R.id.logistics_score)
    GoodsCommentAddScoreView logistics_score;
    @BindView(R.id.ly_logistics_service)
    LinearLayout ly_logistics_service;

    CommentItemAdapter commentItemAdapter;

    //当前选择图片的商品信息
    CommentGoodsBean goodsInfo;

    SoCommentVO soCommentVO;
    List<CommentGoodsBean> userMPCommentVOList;
    Uri photoUri;
    private ImageItemAdapter mAdapter;
    private long storeId;
    private int operateType;

    public static SupportFragment newInstance(String orderCode, long storeId, int operateType) {
        final Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putLong(EXTRA_STORE_ID, storeId);
        bundle.putInt(EXTRA_STORE_OPERATE_TYPE, operateType);

        final PlatformCommentFragment fragment = new PlatformCommentFragment();
        fragment.setArguments(bundle);

        return fragment;
    }

    @OnClick({R.id.commit_comment, R.id.iv_goback})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.commit_comment:
                comment();
                break;
            case R.id.iv_goback:
                pop();
                break;
        }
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
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);

        orderCode = getArguments().getString(EXTRA_ORDER_CODE);
        storeId = getArguments().getLong(EXTRA_STORE_ID);
        operateType = getArguments().getInt(EXTRA_STORE_OPERATE_TYPE);

        soCommentVO = new SoCommentVO();
        userMPCommentVOList = new ArrayList<>();

        commentItemAdapter = new CommentItemAdapter(null);

        commentItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            final CommentGoodsBean item = commentItemAdapter.getItem(position);
            goodsInfo = item;
            switch (view.getId()) {
                case R.id.add_img:
                    addImage();
                    break;
            }
        });
        rv_comment.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_6)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        rv_comment.setAdapter(commentItemAdapter);

        getStoreOrgDetail(String.valueOf(storeId));
        getCommentInfo();

        shop_score.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                soCommentVO.rateMerchant = score;
            }
        });
        logistics_score.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                soCommentVO.rateLogistics = score;
            }
        });
    }

    private void getCommentInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .commentInit("0", "", "", orderCode)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccessful()) {
                        userMPCommentVOList = result.getData();
                        commentItemAdapter.setNewData(result.getData());
                    }
                }, throwable -> {
                    hideLoading();

                    showToast(throwable.getMessage());
                });
    }

    public void getStoreOrgDetail(String goodsId) {

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("source", "1");
        options.put("lang", "zh_CN");
        options.put("platformId", "1");
        options.put("storeId", goodsId);

        RetrofitClient.getInstance().getNewApiService()
                .getStoreOrgDetail(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    Gson gson = new Gson();
                    CommenShopBean bean = gson.fromJson(result, CommenShopBean.class);
                    bindShop(bean.data);

                }, throwable -> {


                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindShop(CommenShopBean.DataBean data) {
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());

        helper.setGone(R.id.ly_logistics_service, operateType != 3);

        helper.setText(R.id.score_title, data.storeName);
        helper.loadImage(R.id.iv_shop_avatar, getContext(), data.logoUrl);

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
                    commentItemAdapter.notifyDataSetChanged();
                    doUploadPhoto(photoUri);
                    break;
            }
        }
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
        return R.layout.platform_comment_fragment;
    }

    private void comment() {
        showLoading();
        commitComment.setEnabled(false);
        soCommentVO.platformId = "0";
        soCommentVO.rateHome = "";
        soCommentVO.orderCode = orderCode;
        List<String> rateHomeFlagList = new ArrayList<>();
        //rateHomeFlagList.add("不想要");
        soCommentVO.rateHomeFlagList = rateHomeFlagList;

        Map<String, Object> options = new HashMap<>();
        options.put("isHideUserName", 0);
        options.put("soCommentVO", soCommentVO);
        options.put("userMPCommentVOList", userMPCommentVOList);

        if (soCommentVO.rateMerchant == 0) {
            ToastUtil.alert(getContext(), "商家服务未评分！");
            return;
        }

        if (ly_logistics_service.getVisibility() == View.VISIBLE) {
            if (soCommentVO.rateLogistics == 0) {
                ToastUtil.alert(getContext(), "物流服务未评分！");
                return;
            }
        }

        for (CommentGoodsBean bean : userMPCommentVOList) {
            if (TextUtils.isEmpty(bean.getContent())) {
                bean.setContent("此用户没有填写任何评价内容");
            }

            if (bean.getRate() == 0) {
                ToastUtil.alert(getContext(), "商品未评分！");
                return;
            }
        }

        RetrofitClient.getInstance().getNewApiService()
                .commentOrder(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccessful()) {
                        showToast("评价成功");
                        pop();
                    } else {
                        DialogUtil.dismissLoadingDialog();
                        commitComment.setEnabled(true);
                        showToast("提交失败");
                    }
                }, throwable -> {
                    hideLoading();
                    commitComment.setEnabled(true);
                    showToast("提交失败");
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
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

                    if (goodsInfo != null) {
//                        goodsInfo.setUrlStr(goodsInfo.getUrlStr() + "`" + uploadVOUrl);
                        CommentGoodsBean.MpShinePicList bean = new CommentGoodsBean.MpShinePicList();
                        bean.name = "图片";
                        bean.url = uploadVOUrl;
//                        bean.deletable = true;
                        if (goodsInfo.mpShinePicList == null) {
                            goodsInfo.mpShinePicList = new ArrayList<>();
                            goodsInfo.mpcPicList = new ArrayList<>();
                        }
                        goodsInfo.mpShinePicList.add(bean);
                        goodsInfo.mpcPicList.add(uploadVOUrl);
                        commentItemAdapter.notifyDataSetChanged();
                    }

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class CommentItemAdapter extends BaseQuickAdapter<CommentGoodsBean, BaseViewHolderExt> {
        public CommentItemAdapter(@Nullable ArrayList<CommentGoodsBean> data) {
            super(R.layout.goods_comment_add_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CommentGoodsBean item) {
            helper.loadImage(R.id.image_iv, getContext(), item.getMpPicPath())
                    .setText(R.id.good_name, item.getMpName())
                    .addOnClickListener(R.id.add_img);

            EditText content = helper.getView(R.id.content);

            content.addTextChangedListener(new TextWatcher() {

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count,
                                              int after) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    item.setContent(s.toString());
                }
            });
            GoodsCommentAddScoreView score1 = helper.getView(R.id.score);
//            item.setRate(item.getRate());
//            score.setScore(item.getRate());
            score1.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
                @Override
                public void onScoreChange(int score) {
                    item.setRate(score);
                    score1.setScore(score);
                }
            });


            final RecyclerView recycler_add_img = helper.getView(R.id.recycler_add_img);
            mAdapter = new ImageItemAdapter(item.mpShinePicList);
            mAdapter.setOnItemChildClickListener((adapter, view, position) -> {
                switch (view.getId()) {
                    case R.id.delete:
                        if (item.mpShinePicList != null) {
                            item.mpShinePicList.remove(position);
                            item.mpcPicList.remove(position);
                        }

//                        item.setUrlStr(item.getUrlStr().replace(mAdapter.getItem(position), ""));
                        mAdapter.notifyDataSetChanged();
                        break;
                }
            });
            recycler_add_img.setAdapter(mAdapter);

        }
    }

    class ImageItemAdapter extends BaseQuickAdapter<CommentGoodsBean.MpShinePicList, BaseViewHolderExt> {
        public ImageItemAdapter(@Nullable ArrayList<CommentGoodsBean.MpShinePicList> data) {
            super(R.layout.image_upload_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CommentGoodsBean.MpShinePicList item) {
            helper.loadImage(R.id.img, getContext(), item.url)
                    .addOnClickListener(R.id.delete);
        }
    }
}
