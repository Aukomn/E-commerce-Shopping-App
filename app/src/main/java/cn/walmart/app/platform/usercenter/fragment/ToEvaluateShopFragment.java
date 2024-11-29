package cn.walmart.app.platform.usercenter.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;

import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.sobot.chat.utils.ToastUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.baseadapter.BaseViewHolder;
import cn.walmart.app.order.comment.bean.AddCommentGoodsBean;
import cn.walmart.app.order.comment.widget.GoodsCommentAddScoreView;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.order.myorder.bean.OrderListBean;
import cn.walmart.app.platform.usercenter.bean.GetUrlPicBean;
import cn.walmart.app.platform.usercenter.bean.LocalMedia;
import cn.walmart.app.platform.usercenter.layoutmanage.FlowLayoutManager;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.FileUtil;
import cn.walmart.app.utils.GlideUtils;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ToEvaluateShopFragment#newInstance} factory method to
 * create an instance of this fragment.
 */

/**
 * 评价
 */
public class ToEvaluateShopFragment extends BaseFragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;
    @BindView(R.id.recyclerEvaluate)
    RecyclerView recyclerEvaluate;
    @BindView(R.id.shop_QSscore)
    GoodsCommentAddScoreView shop_QSscore;
    @BindView(R.id.logistics_SJscore)
    GoodsCommentAddScoreView logistics_SJscore;
    @BindView(R.id.tv_QSMYD)
    TextView tv_QSMYD;
    @BindView(R.id.tv_SJMYD)
    TextView tv_SJMYD;
    @BindView(R.id.tv_NMPingJ)
    TextView tv_NMPingJ;
    @BindView(R.id.reccy_QSMYDView)
    RecyclerView reccy_QSMYDView;
    @BindView(R.id.reccy_SJMYDView)
    RecyclerView reccy_SJMYDView;
    @BindView(R.id.ll_serviceView)
    LinearLayout ll_serviceView;
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    Uri photoUri;
    private List<LocalMedia> selectList = new ArrayList<>();
    private BaseRVAdapter baseRVAdapterAll;
    public static ToEvaluateShopFragment newInstance(String param1, String param2) {
        ToEvaluateShopFragment fragment = new ToEvaluateShopFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_to_evaluate_shop;
    }
    public void onLazyInitView(@Nullable Bundle savedInstanceState){
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        initView();
    }

    private void initView() {
        selectList.clear();
        selectList.add(new LocalMedia());

        shop_QSscore.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                if(score==5){
                    tv_QSMYD.setVisibility(View.VISIBLE);
                }else {
                    tv_QSMYD.setVisibility(View.GONE);
                }
                if(score>0){
                    reccy_QSMYDView.setVisibility(View.VISIBLE);
                }else {
                    reccy_QSMYDView.setVisibility(View.GONE);
                }
                getShopFWBiaoQian("RIDER SATISFACTION");

            }
        });
        logistics_SJscore.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                if(score==5){
                    tv_SJMYD.setVisibility(View.VISIBLE);
                }else {
                    tv_SJMYD.setVisibility(View.GONE);
                }
                if(score>0){
                    reccy_SJMYDView.setVisibility(View.VISIBLE);
                }else {
                    reccy_SJMYDView.setVisibility(View.GONE);
                }
                getShopFWBiaoQian("MERCHANT SATISFACTION");

            }
        });
        NoScrollLayoutManager layoutManager = new NoScrollLayoutManager(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerEvaluate.setLayoutManager(layoutManager);
        List<String> list=new ArrayList<>();
        list.add("");list.add("");list.add("");
        recyclerEvaluate.setHasFixedSize(true);

        baseRVAdapterAll= new BaseRVAdapter(getActivity(),orderlist) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppinglist_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                ImageView iv_picture=holder.getImageView(R.id.iv_picture);
                ImageView iv_pingjiaCP=holder.getImageView(R.id.iv_pingjiaCP);
                ImageView iv_pingjiaHP=holder.getImageView(R.id.iv_pingjiaHP);
                RecyclerView recy_PJBQView=holder.getView(R.id.recy_PJBQView);
                LinearLayout ll_pingjiaView=holder.getView(R.id.ll_pingjiaView);
                TextView tv_ShopName=holder.getView(R.id.tv_ShopName);
                tv_ShopName.setText(orderlist.get(position).getItems().get(0).getProductCname());
                Glide.with(mContext)
                        .load(orderlist.get(position).getItems().get(0).getProductPicPath())
                        .apply(GlideUtils.circleCrop(8))
                        .into(iv_picture);
//                if(position==0){
//                    ll_pingjiaView.setVisibility(View.VISIBLE);
//                }else {
//                    ll_pingjiaView.setVisibility(View.GONE);
//                }
                EditText et_pingjia=holder.getView(R.id.et_pingjia);
                TextView tv_wordText=holder.getTextView(R.id.tv_wordText);
                et_pingjia.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }
                    @Override
                    public void afterTextChanged(Editable s) {
                        String money=s.toString().trim();
                        if(money.length()>0){
                            if(money.length()==200){
                                ToastUtil.showToast(getActivity(),"最多输入200字");
                            }
                            tv_wordText.setText("("+money.length()+"/200）");
                        }
                    }
                });
                recy_PJBQView.setLayoutManager(new FlowLayoutManager());
                List<String> list1=new ArrayList<>();
                list1.add("分量足");list1.add("口味佳");list1.add("日期新鲜");list1.add("品质放心");list1.add("口感酥脆");list1.add("包装完整");
                recy_PJBQView.setHasFixedSize(true);
                recy_PJBQView.setAdapter(new BaseRVAdapter(getActivity(),list1) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.recy_shoppingjia_item_layout;
                    }
                    @Override
                    public void onBind(BaseViewHolder holder2, int position2) {
                        TextView tv_shuxing=holder2.getTextView(R.id.tv_shuxing);
                        tv_shuxing.setText(list1.get(position2));
                        tv_shuxing.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                                tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                            }
                        });
                    }

                });
                RecyclerView recy_imageView=holder.getView(R.id.recy_imageView);
                recy_imageView.setLayoutManager(new GridLayoutManager(getActivity(),4,LinearLayoutManager.VERTICAL,false));
                BaseRVAdapter  baseRVAdapterImage= new BaseRVAdapter(getActivity(),selectList) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.recy_image_updata_layout;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder, int position) {
                        ImageView iv_imageshow=holder.getImageView(R.id.iv_imageshow);
                        TextView tv_Addimage=holder.getTextView(R.id.tv_Addimage);
                        ImageView iv_remove=holder.getImageView(R.id.iv_remove);
                        if(position==selectList.size()-1){
                            iv_remove.setVisibility(View.GONE);
                            tv_Addimage.setVisibility(View.VISIBLE);
                            iv_imageshow.setVisibility(View.GONE);
                        }else {
                            iv_imageshow.setVisibility(View.VISIBLE);
                            iv_remove.setVisibility(View.VISIBLE);
                            Glide.with(mContext)
                                    .load(selectList.get(position).getPath()+"")
                                    .apply(GlideUtils.circleCrop(8))
                                    .into(iv_imageshow);
                            tv_Addimage.setVisibility(View.GONE);
                        }
                        iv_remove.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                selectList.remove(position);
                                notifyDataSetChanged();
                            }
                        });
                        tv_Addimage.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                addImage();
                            }
                        });

                    }

                };
                recy_imageView.setAdapter(baseRVAdapterImage);
                iv_pingjiaCP.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        iv_pingjiaCP.setImageResource(R.mipmap.pingjia_chaping_icons);
                        iv_pingjiaHP.setImageResource(R.mipmap.haoping_icons);
                        et_pingjia.setHint("我哪里做的不好，你一定要告诉我！");
                        if(position==0){
                            ll_pingjiaView.setVisibility(View.VISIBLE);
                        }else {
                            ll_pingjiaView.setVisibility(View.GONE);
                        }
                        getShopBiaoQian(orderlist.get(position).getItems().get(0).getStoreMpId()+"","1");
                        notifyDataSetChanged();
                    }
                });
                iv_pingjiaHP.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        iv_pingjiaCP.setImageResource(R.mipmap.chaping_icons);
                        iv_pingjiaHP.setImageResource(R.mipmap.pingjia_haoping_icons);
                        et_pingjia.setHint("尽情夸奖我吧！");
                        if(position==0){
                            ll_pingjiaView.setVisibility(View.VISIBLE);
                        }else {
                            ll_pingjiaView.setVisibility(View.GONE);
                        }
                        getShopBiaoQian(orderlist.get(position).getItems().get(0).getStoreMpId()+"","0");
                       notifyDataSetChanged();
                    }
                });

            }

        };
        recyclerEvaluate.setAdapter(baseRVAdapterAll);
        List<String> list1=new ArrayList<>();
        list1.add("敲门不礼貌");list1.add("未签收已送达");list1.add("未提醒核对商品");
        list1.add("服务态度差");list1.add("不愿意送货上门");list1.add("包装完整");
        list1.add("仪表不整");
        reccy_QSMYDView.setLayoutManager(new FlowLayoutManager());
//        reccy_QSMYDView.setLayoutManager(new GridLayoutManager(getActivity(),2,LinearLayoutManager.VERTICAL,false));
        reccy_QSMYDView.setHasFixedSize(true);
        reccy_QSMYDView.setNestedScrollingEnabled(false);

        reccy_QSMYDView.setAdapter(new BaseRVAdapter(getActivity(),list1) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppingjia_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                TextView tv_shuxing=holder.getTextView(R.id.tv_shuxing);
                tv_shuxing.setText(list1.get(position));
                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                        tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                    }
                });
            }


        });
        reccy_SJMYDView.setLayoutManager(new FlowLayoutManager());
        reccy_SJMYDView.setHasFixedSize(true);
        reccy_SJMYDView.setNestedScrollingEnabled(false);
        reccy_SJMYDView.setAdapter(new BaseRVAdapter(getActivity(),list1) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppingjia_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                TextView tv_shuxing=holder.getTextView(R.id.tv_shuxing);
                tv_shuxing.setText(list1.get(position));
                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                        tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                    }
                });
            }


        });
        int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, ll_serviceView.getHeight(), getResources().getDisplayMetrics());
        ll_serviceView.getLayoutParams().height = heightInPx+30;
        ll_serviceView.requestLayout();
        getGoodList();
        getShopFWBiaoQian("RIDER SATISFACTION");
    }
    private List<OrderListBean.Orders> orderlist=new ArrayList<>();
    private void getGoodList() {
        Map<String, Object> options = new HashMap<>();
//        options.put("flag", "fdpimcsr");
//        options.put("orderCode", orderCode);
//        options.put("platformId", 3);
        options.put("flag", "fdpimcsro");
        options.put("orderCode", mParam1);
        options.put("platformId", 3);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    orderlist.clear();
                    orderlist.addAll(result.getOrders());
                    baseRVAdapterAll.notifyDataSetChanged();
                }, throwable -> {
                    hideLoading();
                    cn.walmart.app.utils.ToastUtil.alert(getContext(), "系统异常！");
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @OnClick({R.id.iv_goback,R.id.tv_NMPingJ,R.id.commit_btn})
    public void OnEvenView(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();

                break;
            case R.id.tv_NMPingJ:
                if(tv_NMPingJ.isSelected()){
                    tv_NMPingJ.setSelected(false);
                }else {
                    tv_NMPingJ.setSelected(true);
                }
                break;
            case R.id.commit_btn:
                break;
        }
    }
    private void getShopBiaoQian(String mpId,String tagFlag){
        Map<String, Object> option = new HashMap<>();
        option.put("mpId", mpId);
        option.put("tagFlag", tagFlag);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShopevaluateTags(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.getData());
                    hideLoading();
                    if (result != null && result.isSuccessful()) {

                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private void getShopFWBiaoQian(String categories){
        Map<String, Object> option = new HashMap<>();
        option.put("categories", categories);
        option.put("pool", "social");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShoplistMultiCode(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.getData());
                    hideLoading();
                    if (result != null && result.isSuccessful()) {

                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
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
                    List<LocalMedia> localList=new ArrayList<>();
                    final String uploadVOUrl = uploadVO.getUrl();
//                    Log.d("===uploadVOUrl==","=="+uploadVOUrl);
                    LocalMedia localMedia=new  LocalMedia();
                    localMedia.setPath(uploadVOUrl);
                    localList.add(localMedia);
                    for (int i = 0; i < selectList.size(); i++) {
                        LocalMedia localMedia2 = selectList.get(i);
                        localList.add(localMedia2);
                    }
                    selectList.clear();
                    selectList.addAll(localList);
                    baseRVAdapterAll.notifyDataSetChanged();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    cn.walmart.app.utils.ToastUtil.alert(getContext(), throwable.getMessage());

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

}