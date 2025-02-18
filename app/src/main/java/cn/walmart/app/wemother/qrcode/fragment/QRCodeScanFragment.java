package cn.walmart.app.wemother.qrcode.fragment;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;

import java.io.UnsupportedEncodingException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.ScanFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.home.FloorDcFragment;
import cn.walmart.app.wemother.CmsFormatFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.group.bean.ZiTiScanResult;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.qrcode.QRCodeUtils;
import cn.walmart.app.wemother.qrcode.widget.QRCodeInputView;
import cn.walmart.app.wemother.qrcode.widget.QRCodeScanBackgroundView;
import cn.walmart.app.wemother.shop.shopdetails.fragment.NewServiceShopPaymentFragment;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
import cn.walmart.app.wemusercenter.usercenter.fragment.ZiTiMoreOrderDetailFragment;
import cn.walmart.app.wemusercenter.usercenter.fragment.ZiTiOrderDetailFragment;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.H5WebFragment;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.listener.OnSingleClickListener;
import cn.walmart.app.wemwidget.popup.PermissionExplainPopup;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;


/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/17 21:01
 * @description : 扫一扫
 */
public class QRCodeScanFragment extends ScanFragment implements View.OnClickListener {

    public static final String EXTRA_SCAN_TYPE = "scanType";
    public static final String EXTRA_CALLBACK = "callback";

    public static final int TYPE_INNER_URL = 5;
    public static final int TYPE_PAY_BILL = 4;
    public static final int TYPE_LOGISTICS = 3;
    public static final int TYPE_COUPONS = 2;
    public static final int TYPE_GOODS = 1;
    public static final int TYPE_UNKNOWN = 0;
    public static final int TYPE_WULIU = 6;
    public static final int TYPE_OTHER = 7;
    public static final int TYPE_PREVIEW = 8;

    /**
     * 商品详情
     * detail.itemId,2106150000000828
     */
    public static final String TYPE_DETAIL_ITEM_ID = "detail.itemId";
    /**
     * 买单页
     * offlinePay,2105110000012103
     */
    public static final String TYPE_OFFLINE_PAY = "offlinePay";
    /**
     * 营销页
     * pageId,2105110000012103
     */
    public static final String TYPE_PAGE_ID = "pageId";
    /**
     * H5
     * https://www.yijiago.com/yjsk_wisdom/KowloonVIP/choujiang3.html?isNeedUT=1&id=2207280000470383
     */
    public static final String TYPE_HTTP = "http";
    private static final int REQUEST_CODE_SCAN_GALLERY = 100;
    //容器
    private ViewGroup mContainer;
    //扫描背景
    private QRCodeScanBackgroundView mScanBackgroundView;
    //输入框
    private QRCodeInputView mCodeInputView;
    @ResultType
    private int scanType = TYPE_UNKNOWN;
    private OnScanResultListener mOnScanResultListener;
    ///是否正在开灯
    private boolean mOpenLamp = false;
    ///选择相册
    private ImageView album_select;
    private ProgressDialog mProgress;
    private Bitmap scanBitmap;

    private BaseFragment mFragment;

    /**
     * 营销页和首页预览
     */
    public static final String TYPE_PAGE_Floor= "marketing.html";
    public static final String TYPE_PAGE_HOME= "index.html";

    public QRCodeScanFragment setBaseFragment(BaseFragment mFragment){
        this.mFragment = mFragment;
        return this;
    }

    public static QRCodeScanFragment newInstance(@ResultType int type) {
        QRCodeScanFragment fragment = new QRCodeScanFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_SCAN_TYPE, type);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(@ResultType int type, OnScanResultListener listener) {
        QRCodeScanFragment fragment = new QRCodeScanFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_SCAN_TYPE, type);
        bundle.putParcelable(EXTRA_CALLBACK, listener);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected void initialize(LayoutInflater inflater, ViewGroup container, Bundle saveInstanceState) {
        super.initialize(inflater, container, saveInstanceState);
        scanType = getExtraIntFromBundle(EXTRA_SCAN_TYPE, TYPE_UNKNOWN);
        if(mScanBackgroundView != null){
            mScanBackgroundView.setScanType(scanType);
        }
        mOnScanResultListener = getExtraParcelableFromBundle(EXTRA_CALLBACK);
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.nav)
                .autoDarkModeEnable(false)
                .statusBarColor(R.color.color_transparent)
                .keyboardMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
                .init();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.nav)
                .autoDarkModeEnable(false)
                .statusBarColor(R.color.color_transparent)
                //.keyboardEnable(true)
                .keyboardMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
                .init();
        resumeCamera();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @Override
    protected boolean showNavigationBar() {
        return false;
    }

    @Override
    protected boolean showBackItem() {
        return false;
    }

    @NonNull
    @Override
    public Rect getScanRect(int width, int height) {
        return mScanBackgroundView.getScanRect();
    }

    @Override
    public void back() {
        hideSoftInput();
        getActivity().onBackPressed();
    }

    @NonNull
    @Override
    public View getContentView(LayoutInflater inflater, FrameLayout container) {
        mContainer = (ViewGroup) inflater.inflate(R.layout.qrcode_scan_fragment, container, false);
        mScanBackgroundView = mContainer.findViewById(R.id.scan_background);
        mScanBackgroundView.setNavigationBar(mContainer.findViewById(R.id.navigation_bar));
        mContainer.findViewById(R.id.back).setOnClickListener(new OnSingleClickListener() {
            @Override
            public void onSingleClick(View v) {
                back();
            }
        });
        mScanBackgroundView.setLoading(true);
        mScanBackgroundView.getKeyboardTextView().setOnClickListener(this);
        mScanBackgroundView.getLampTextView().setOnClickListener(this);

        mCodeInputView = mContainer.findViewById(R.id.ly_input);
        mCodeInputView.getChangeTextView().setOnClickListener(this);
        mCodeInputView.getConfirmTextView().setOnClickListener(this);

        album_select = mContainer.findViewById(R.id.album_select);
        album_select.setOnClickListener(this);

        if (getExtraIntFromBundle(EXTRA_SCAN_TYPE, TYPE_UNKNOWN) == TYPE_PREVIEW){
            mContainer.findViewById(R.id.llOtherAction).setVisibility(View.GONE);
        }

        setShouldActivityResult(true);

        return mContainer;
    }

    /**
     * 处理选择的图片
     */
    private void handleAlbumPic(Intent data) {
        //获取选中图片的路径
        final Uri uri = data.getData();

        mProgress = new ProgressDialog(getContext());
        mProgress.setMessage("正在扫描...");
        mProgress.setCancelable(false);
        mProgress.show();

        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Result result = scanningImage(uri);
                mProgress.dismiss();
                if (result != null) {
                    processResult(String.valueOf(result.getText()));
                } else {
                    Toast.makeText(getContext(), "识别失败", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * 扫描二维码图片的方法
     */
    public Result scanningImage(Uri uri) {
        if (uri == null) {
            return null;
        }
        Hashtable<DecodeHintType, String> hints = new Hashtable<>();
        //设置二维码内容的编码
        hints.put(DecodeHintType.CHARACTER_SET, "UTF8");

        scanBitmap = BitmapUtil.decodeUri(getContext(), uri, 500, 500);
        RGBLuminanceSource source = new RGBLuminanceSource(scanBitmap);
        BinaryBitmap bitmap1 = new BinaryBitmap(new HybridBinarizer(source));
        QRCodeReader reader = new QRCodeReader();
        try {
            return reader.decode(bitmap1, hints);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void onScanSuccess(@NonNull Result result) {
        mScanBackgroundView.setLoading(false);
        processResult(String.valueOf(result.getText()));
    }

    @Override
    public void onCameraStart() {
        if (mScanBackgroundView != null) {
            mScanBackgroundView.startScanAnimate();
            mScanBackgroundView.setLoading(false);
        }
    }

    @Override
    public void onCameraStop() {
        if (mScanBackgroundView != null) {
            mScanBackgroundView.setLoading(false);
            mScanBackgroundView.stopScanAnimate();
        }
    }

    /**
     * 处理扫描结果
     *
     * @param result 扫描结果字符
     */
    public void processResult(String result) {
        if (scanType == TYPE_UNKNOWN) {
            if (isH5(result)) {
                // 类型 - h5
                startH5(result);
                return;
            }
            if (isPageId(result)) {
                // 类型 - 营销页
                startPage(result);
                return;
            }
            if (isPayBill(result)) {
                // 类型 - 买单
                if (mOnScanResultListener != null) {
                    mOnScanResultListener.onScanResult(TYPE_PAY_BILL, result);
                }
                startPayBillPage(result);
                return;
            }
            if (isGoods(result)) {
                // 类型 - 商品
                if (mOnScanResultListener != null) {
                    mOnScanResultListener.onScanResult(TYPE_GOODS, result);
                }
                startGoodsDetailPage(result);
                return;
            }
            Toast.makeText(getActivity(), "没有商品", Toast.LENGTH_SHORT).show();
        } else if (scanType == TYPE_WULIU) {
            QRCodeUtils.qrcode = result;
            back();
        }else if(scanType==TYPE_OTHER){
            if (mOnScanResultListener != null) {
                startSearch(result);
                pauseCamera();
                resumeCamera();
            }
        }else if (result.contains(TYPE_PAGE_Floor)){
            String id = getPreviewPageId(result);
            id="2502120000693959";
            start(FloorDcFragment.newInstance(id));
        }else if (result.contains(TYPE_PAGE_HOME)){
            String id = getPreviewPageId(result);
            start(FloorDcFragment.newInstance(id));
        }
    }
    private String getPreviewPageId(String urlString){
        String id = "";
        if (urlString.contains("id=")){
            String first = urlString.substring(urlString.indexOf("id=")+3);
            String[] arr = first.split("&");
            id = arr[0];
        }
        return id;
    }

    PromptNewPopup promptNewPopup;
    public void startSearch(String result) {
        List<String> option = new ArrayList<>();
        option.add(result);
        RetrofitClient.getInstance().getNewApiService()
                .getZiTiOrder(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    if (null != restut && null != restut.getData() && restut.getData().size() == 1) {
                        startWithPop(ZiTiOrderDetailFragment.getInstance(restut.getData().get(0).getOrderCode()));
                    } else if(null != restut && null != restut.getData() && restut.getData().size() > 1){
                        if(promptNewPopup == null){
                            SupportFragment preFragment = (SupportFragment) getPreFragment();
                            ArrayList<String> orderCodeList = new ArrayList<>();
                            String mobile = restut.getData().get(0).getMobile();
                            String currentOrder = "";
                            for (ZiTiScanResult.DataBean dataBean : restut.getData()){
                                orderCodeList.add(dataBean.getOrderCode());
                                if(dataBean.getIsAvailable() == 1){
                                    currentOrder = dataBean.getOrderCode();
                                }
                            }
                            String finalCurrentOrder = currentOrder;
                            promptNewPopup = new PromptNewPopup(getContext()).setImg()
                                    .setContent("该用户今日可提" + restut.getData().get(0).getPickupOrderNum() + "笔订单，是否合并提货？")
                                    .setLeftText("否")
                                    .setRightText("是")
                                    .withLeftClick(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            if(StringUtil.isEmpty(finalCurrentOrder)){
                                                new PromptNewPopup(preFragment.getContext()).setImg()
                                                        .setContent("该笔订单暂无")
                                                        .setRightText("确认")
                                                        .showPopupWindow();
                                                return;
                                            }
                                            preFragment.start(ZiTiOrderDetailFragment.getInstance(finalCurrentOrder));
                                        }
                                    }).withRightClick(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            preFragment.start(ZiTiMoreOrderDetailFragment.getInstance(orderCodeList,mobile));
                                        }
                                    });
                            promptNewPopup.showPopupWindow();
                            pop();
                        }
                    } else {
                        if (null != restut && null != restut.getData() && restut.getData().size() == 0) {
                            mOnScanResultListener.onScanResult(TYPE_OTHER, "没有可以核销的订单");
                        }else {
                            mOnScanResultListener.onScanResult(TYPE_OTHER, restut.getMessage());
                        }
                    }
                }, throwable -> {
                    mOnScanResultListener.onScanResult(TYPE_OTHER, "未找到任何订单");
                });
    }

    /**
     * 获取二维码结果 - 跳转买单
     */
    private void startPayBillPage(String result) {
        if (result.contains(",")) {
            String[] split = result.split(",");
            if (split.length >= 2) {
                start(NewServiceShopPaymentFragment.newInstance(String.valueOf(split[1])));
            }
        } else {
            Toast.makeText(getActivity(), "买单二维码有误", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 获取二维码结果 - 跳转商品详情
     */
    private void startGoodsDetailPage(String result) {
        if (result.contains(",")) {
            String[] split = result.split(",");
            if (split.length >= 2) {
//                start(GoodsDetailFragment.newInstance(String.valueOf(split[1])));
                GoodsDetailFragment.startFragment(this, String.valueOf(split[1]));
            }
        } else {
            Toast.makeText(getActivity(), "商品二维码有误", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 获取二维码结果 - 跳转营销页
     */
    private void startPage(String result) {
        if (result.contains(",")) {
            String[] split = result.split(",");
            if (split.length == 2) {
                start(CmsFormatFragment.newInstance(String.valueOf(split[1])));
            } else if(split.length > 2){
                start(CmsFormatFragment.newInstance(String.valueOf(split[1]), String.valueOf(split[2])));
            }
        } else {
            Toast.makeText(getActivity(), "营销页二维码有误", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 获取二维码结果 - 跳转H5
     */
    private void startH5(String result) {
        if (result.contains("isNeedUT=1")) {
            if(mFragment != null){
                AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                    String token = AccountHelper.getInstance().getToken();
                    String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
                    startWithPop(H5WebFragment.getInstance(result + "&ut=" + token + "&mobile=" + mobile));
                });
            }else {
                startWithPop(H5WebFragment.getInstance(result));
            }
        } else {
            startWithPop(H5WebFragment.getInstance(result));
        }
    }

    /**
     * 二维码类型 - 商品
     */
    private boolean isGoods(String result) {
        return result.startsWith(TYPE_DETAIL_ITEM_ID);
    }

    /**
     * 二维码类型 - 买单
     */
    private boolean isPayBill(String result) {
        return result.startsWith(TYPE_OFFLINE_PAY);
    }

    /**
     * 二维码类型 - 营销页
     */
    private boolean isPageId(String result) {
        return result.startsWith(TYPE_PAGE_ID);
    }

    /**
     * 二维码类型 - H5
     */
    private boolean isH5(String result) {
        return result.startsWith(TYPE_HTTP);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        switch (id) {
            case R.id.lamp:
                // 开灯
                String str = setOpenLamp(!mOpenLamp);
                if (StringUtil.isEmpty(str)) {
                    mOpenLamp = !mOpenLamp;
                    mScanBackgroundView.setOpenLamp(mOpenLamp);
                } else {
                    //Run.alert(mContext, str);
                }
                break;
            case R.id.keyboard:
                // 键盘输入
                mScanBackgroundView.setVisibility(View.INVISIBLE);
                mCodeInputView.setVisibility(View.VISIBLE);
                showSoftInput(mCodeInputView.getEditText());
                pauseCamera();
                break;
            case R.id.change:
                // 手动输入 - 切换扫码
                mScanBackgroundView.setVisibility(View.VISIBLE);
                mCodeInputView.setVisibility(View.INVISIBLE);
                mCodeInputView.getEditText().setText("");
                hideSoftInput();
                resumeCamera();
                break;
            case R.id.confirm:
                // 手动输入 - 确定
                String text = mCodeInputView.getEditText().getText().toString();
                if (StringUtil.isEmpty(text)) {
                    //Run.alert(mContext, "请输入要添加的券/码");
                    return;
                }
                processResult(text);
                break;
            case R.id.album_select:
                // 右上角 - 相册
                //selectAlbum();
                doChoicePhotoWithVerifyPermissions();
                break;
        }
    }

    private String[] neededPermissions() {
        return new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE};
    }

    PermissionExplainPopup permissionExplainPopup;
    private void doChoicePhotoWithVerifyPermissions() {
        String[] permissions = neededPermissions();
        if (!EasyPermissions.hasPermissions(getActivity(), permissions)) {
            permissionExplainPopup = new PermissionExplainPopup(getActivity());
            permissionExplainPopup.setContent("手机相册权限使用说明：\n用于获取图片扫码").showPopupWindow();
        }
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                            permissionExplainPopup.dismiss();
                        }
                        if (report.areAllPermissionsGranted()) {
                            selectAlbum();
                        }
                    }
                })
                .check();
    }

    /**
     * 打开手机中的相册
     */
    private void selectAlbum() {
        Intent innerIntent = new Intent(Intent.ACTION_GET_CONTENT); //"android.intent.action.GET_CONTENT"
        innerIntent.setType("image/*");
        startActivityForResult(innerIntent, REQUEST_CODE_SCAN_GALLERY);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CODE_SCAN_GALLERY:
                    // 选择图片回调
                    handleAlbumPic(data);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + requestCode);
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @IntDef({
            QRCodeScanFragment.TYPE_INNER_URL,
            QRCodeScanFragment.TYPE_PAY_BILL,
            QRCodeScanFragment.TYPE_LOGISTICS,
            QRCodeScanFragment.TYPE_COUPONS,
            QRCodeScanFragment.TYPE_GOODS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ResultType {
    }

    public interface OnScanResultListener extends Parcelable {
        void onScanResult(@ResultType int type, String result);
    }
}
