package cn.walmart.app.home;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;
import static cn.walmart.app.wemutil.PermissionsUtils.necessaryPermissions;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.motion.widget.MotionLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.amap.api.maps2d.model.LatLng;
import com.azhon.appupdate.config.UpdateConfiguration;
import com.azhon.appupdate.manager.DownloadManager;
import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.base.launcher.push.PushViewModel;
import cn.walmart.app.databinding.FragmentHomeDcBinding;
import cn.walmart.app.home.decoration.DecorationWidget;
import cn.walmart.app.home.decoration.entity.HomeTabSelectEvent;
import cn.walmart.app.home.decoration.listener.MotionLayoutTransitionListener;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.shimmerlayout.Skeleton;
import cn.walmart.app.shimmerlayout.SkeletonScreen;
import cn.walmart.app.wemhome.MsgCentreFragment;
import cn.walmart.app.wemhome.bean.HomePopupADListBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AddressChangeSuccessEvent;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.event.UserInfoSavedEvent;
import cn.walmart.app.wemmodel.event.WindowEvent;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.wemother.address.model.AddressListItem;
import cn.walmart.app.wemother.address.viewmodel.AddressViewModel;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.search.fragment.PlatformSearchFragment;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.PreferenceUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.network.NetworkEvent;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.popup.CommonPopup;
import cn.walmart.app.wemwidget.popup.HomeAdPopup;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;

public class HomeDcFragment extends HyperBaseFragment implements EasyPermissions.PermissionCallbacks {

    private FragmentHomeDcBinding binding;
    private HomeDcViewModel viewModel;
    private DecorationWidget decorationWidget;

    private boolean statusBarDarkFont = false;

    private boolean isInitOver = false;
    private boolean requestLocationStepStart = false;

    private AddressViewModel mAddressViewModel;
    private PushViewModel mPushViewModel;
    private static final int REQUEST_CODE_OPEN_GPS = 2;//之后写到公共配置里
    //手动点击关闭定位提醒
    private static final String MANUAL_CLOSE_LOCATION_KEY = "manualCloseLocation";

    public static HomeDcFragment newInstance(String id) {
        Bundle args = new Bundle();
        if (!TextUtils.isEmpty(id)) {
            args.putString("id", id);
        }
        HomeDcFragment fragment = new HomeDcFragment();
        fragment.setArguments(args);
        return fragment;
    }

    private boolean isVisible = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeDcBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initViewModel();
        initView();
        initContainer();
        initData();
        if (AccountHelper.getInstance().isLogin()) {
            mPushViewModel.bindUser(this);
        }
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HomeDcViewModel.class);
        initBaseViewModel(viewModel);
        mAddressViewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        mPushViewModel = new ViewModelProvider(this).get(PushViewModel.class);
        mAddressViewModel.addressInfosLiveData.observe(this, new Observer<List<AddressListItem>>() {
            @Override
            public void onChanged(List<AddressListItem> infos) {
                if (AccountHelper.getInstance().isLogin()) {
                    if (infos != null && infos.isEmpty()) {//地址为空
                        showNoAddressLocationPopup(1, LocationManager.getInstance().locationAndGpsEnable());
                    }
                }
            }
        });
        mAddressViewModel.callAddressChangeLiveData.observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                ShareInfo.getInstance().setPositionerInited(true);
                if (success == null) return;
                if (!success) {
                    showToast("更换地址失败，请稍后再试");
                    binding.tvLocationName.setText("地址获取失败");
                    return;
                }
                if (AccountHelper.getInstance().isLogin()) {
                    EventBus.getDefault().post(new CartNumberEvent());
                }
            }
        });

        viewModel.adInfoMaterial.observe(this, materialContent -> {
            showAdPopup(materialContent);
        });
        viewModel.deliveryTime.observe(this, time -> {
            if (TextUtils.isEmpty(time)) {
                //不显示送达时间
                binding.tvDeliveryTime.setVisibility(View.GONE);
            } else {
                //显示送达时间
                binding.tvDeliveryTime.setText(time);
                binding.tvDeliveryTime.setVisibility(View.VISIBLE);
            }
        });
        viewModel.unReadMsgCount.observe(this, count -> {
            if (count > 0) {
                binding.tvMessageBadge.setVisibility(View.VISIBLE);
                binding.tvMessageBadge.setText(String.valueOf(count));
                binding.clHomeEmpty.tvMessageBadge.setVisibility(View.VISIBLE);
                binding.clHomeEmpty.tvMessageBadge.setText(String.valueOf(count));
            } else {
                binding.tvMessageBadge.setVisibility(View.GONE);
                binding.clHomeEmpty.tvMessageBadge.setVisibility(View.GONE);
            }
        });
        viewModel.upgradeBean.observe(this, result -> {
            //更新标志位(0:不更新,1:更新)
            //result.getData().updateFlag = 1;//测试用，让它更新
            if (result.updateFlag != 0) {
                if (AppUtil.getAppVersionName(getContext()).equals(result.versionCode)) {
                    return;
                }
                if (result.isGetDesc) {
                    viewModel.getUpdateApkInfo(result);
                } else {
                    updateAPK(result.obtainUrl, result.describe, result.updateType == 2, result.versionCode);
                }
            }
        });
    }

    private int topHeightMin = 0;
    private int topHeightMax = 0;

    private void initView() {
        binding.clHomeEmpty.homeEmptyView.setVisibility(View.GONE);
        decorationWidget = new DecorationWidget(this, binding.decorationWidget);
        binding.motionLayout.setTransitionListener(new MotionLayoutTransitionListener() {
            @Override
            public void onTransitionCompleted(MotionLayout motionLayout, int currentId) {
                if (TextUtils.isEmpty(getArguments().getString("id"))) {
                    ImmersionBar.with(HomeDcFragment.this)
                            .titleBar(binding.flTitleBar)
                            .statusBarDarkFont(currentId == R.id.end)
                            .init();
                }
                statusBarDarkFont = currentId == R.id.end;

            }
        });
        binding.topBg.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            topHeightMax = Math.max(topHeightMax, bottom);
            if (topHeightMin == 0) {
                topHeightMin = topHeightMax;
            }
            topHeightMin = Math.min(topHeightMin, bottom);
            //Log.e("decoration", topHeightMax+"--onScrolled: "+ bottom+"--"+topHeightMin+"--"+oldBottom);
            if (bottom == topHeightMin) {
                binding.decorationWidget.refreshLayout.setEnableRefresh(false);
            } else if (bottom == topHeightMax) {
                binding.decorationWidget.refreshLayout.setEnableRefresh(true);
            }
        });
        binding.viewLocationAddress.setOnClickListener(v -> {
            ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
        });
        binding.flSearchLayout.setOnClickListener(v -> {
            ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("platformHome"));
        });
        binding.ivLocationMessage.setOnClickListener(v -> {
            //跳转到消息中心
            AccountHelper.getInstance().doLoginIfNeed(null, (currentFragment) -> {
                ((SupportFragment) getParentFragment()).start(new MsgCentreFragment());
            });
        });
        binding.rlNewLocation.tvLocationOpen.setOnClickListener(v -> {
            setRlNewLocationVisible();
            locationDialog();
        });
        binding.clHomeEmpty.viewLocationAddress.setOnClickListener(v -> {
            ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
        });
        binding.clHomeEmpty.btnEmptyAction.setOnClickListener(v -> {
            ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
        });
        binding.clHomeEmpty.ivLocationMessage.setOnClickListener(v -> {
            //跳转到消息中心
            AccountHelper.getInstance().doLoginIfNeed(null, (currentFragment) -> {
                ((SupportFragment) getParentFragment()).start(new MsgCentreFragment());
            });
        });
        binding.clHomeEmpty.homeEmptyView.setOnClickListener(v -> {

        });
        binding.rlNewLocation.locationViewClose.setOnClickListener(v -> {
            if (binding.rlNewLocation.rlLocationView.getVisibility() == View.VISIBLE) {
                binding.rlNewLocation.rlLocationView.setVisibility(View.GONE);
                PreferenceUtil.putLong(requireContext(), MANUAL_CLOSE_LOCATION_KEY, System.currentTimeMillis());
            }
        });
    }

    private void initContainer() {
        Bundle args = new Bundle();
        args.putString("type", "1");
        String pageId = getArguments().getString("id");
        if (!TextUtils.isEmpty(pageId)) {
            args.putString("id", pageId);
            BuriedPointUtil.getInstance().setContainerPageId(pageId);
            binding.appBar.setVisibility(View.VISIBLE);
            binding.ivBack.setOnClickListener(v-> pop());
        }else {
            binding.appBar.setVisibility(View.GONE);
        }
        setArguments(args);
        startSkeletonScreen();
        decorationWidget.onCreatedView();
        decorationWidget.getViewModel().decorationBackground.observe(this, bgImage -> {
            Glide.with(this).load(bgImage + getImageWebpUrl() + ScreenUtils.getScreenWidth()).into(binding.ivBackgroundTop);
        });
        decorationWidget.getViewModel().decorationBgColor.observe(this, bgColor -> {
            binding.motionLayout.setBackgroundColor(Color.parseColor(bgColor));
        });
        decorationWidget.getViewModel().engineDecorationList.observe(this, list -> {
            if (list.isEmpty()) {
                binding.motionLayout.transitionToEnd();
                binding.clHomeEmpty.homeEmptyView.setVisibility(View.VISIBLE);
            }else {
                binding.motionLayout.transitionToStart();
                binding.clHomeEmpty.homeEmptyView.setVisibility(View.GONE);
                isInitOver = true;
                hideSkeletonScreen();
            }
        });
    }

    private void initData() {
        if (locationEnable() && isGpsOPen(getContext())) {
            homePageLocation();
        } else {
            //自动弹位置授权
            boolean isFirstCome = PreferenceUtil.getBoolean(getContext(), "first_come", true);
            if (isFirstCome) {
                binding.rlNewLocation.tvLocationOpen.performClick();
                PreferenceUtil.putBoolean(getContext(), "first_come", false);
            }
            homePageLocation();
        }
        viewModel.updateAPKData();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isNeedShowADPop()) {
                    viewModel.getAdPopWidgetsInfo();
                }
            }
        }, 3000);
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (!TextUtils.isEmpty(getArguments().getString("id"))) {
            ImmersionBar.with(this)
                    .titleBar(binding.appBar)
                    .statusBarDarkFont(statusBarDarkFont)
                    .init();
        }else {
            ImmersionBar.with(this)
                    .titleBar(binding.flTitleBar)
                    .statusBarDarkFont(statusBarDarkFont)
                    .init();
        }
        IOThreadUtil.runIOThread(()->BuriedPointUtil.getInstance().addPageViewPoint(true, getPath(), null));
        isVisible = true;
        if (locationEnable() && isInitOver && !requestLocationStepStart) {
            startLocationByEnable();
        }
        if (isInitOver) {
            viewModel.requestDeliveryTime();
            viewModel.requestUnreadMsgCount();
        }
        setRlNewLocationVisible();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isVisible = false;
        IOThreadUtil.runIOThread(() -> BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), null));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (decorationWidget != null) {
            decorationWidget.onDestroyView();
            decorationWidget = null;
        }
        binding = null;
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    /**
     * 获取/切换地址后，才可以请求首页组件和送达时间
     */
    private void requestHomeData() {
        String positioner = ShareInfo.getInstance().getPositioner();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        String cityCode = ShareInfo.getInstance().getCityCode();
        String areaCode = ShareInfo.getInstance().getAreaCode();
        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
            binding.motionLayout.transitionToEnd();
            binding.clHomeEmpty.homeEmptyView.setVisibility(View.VISIBLE);
            return;
        }
        decorationWidget.onRefreshView();
    }

    /**
     * 是否需要展示广告弹窗
     *
     * @return
     */
    private boolean isNeedShowADPop() {
        long latestTimeStamp = PreferenceUtil.getLong(getContext(), PreferenceUtil.KEY_AD_LATEST_SHOW, -1);
        if (latestTimeStamp > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String latestDate = sdf.format(new Date(latestTimeStamp));
            String todayDate = sdf.format(new Date());
            return latestDate == null || !latestDate.equals(todayDate);
        }
        return true;
    }

    /**
     * 展示广告弹窗
     */
    private void showAdPopup(HomePopupADListBean.AdInfo.AdMaterial.MaterialContent materialContent) {
        HomePopupADListBean.AdInfo.AdMaterial.MaterialContent.Picture picture = null;
        if (materialContent != null && materialContent.getPicture() != null) {
            picture = materialContent.getPicture();
        }
        if (null == picture || TextUtils.isEmpty(picture.getImg()) || !picture.getImg().startsWith("http")) {
            return;
        }
        final String imageUrl = picture.getImg();
        LinkBean linkBean = picture.getLink();
        HomeAdPopup homeAdPopup = new HomeAdPopup(getContext(), materialContent.getButtonPosition());
        homeAdPopup.setPopupFadeEnable(true);
        homeAdPopup.setBackgroundColor(Color.parseColor("#af000000"));
        homeAdPopup.setImg(imageUrl, v -> {
            if (v.getId() == R.id.iv_image) {
                LinkDataUtil.setLinkClick(((BaseFragment) getParentFragment()), linkBean);
                if (homeAdPopup != null) {
                    homeAdPopup.dismiss();
                }
            }
        });
        if (!homeAdPopup.isShowing()) {
            homeAdPopup.showPopupWindow();
            PreferenceUtil.putLong(getContext(), PreferenceUtil.KEY_AD_LATEST_SHOW, System.currentTimeMillis());
        }
    }

    /**
     * 更新APK
     */
    private void updateAPK(String url, String describe, boolean forcedUpgrade, String versionCode) {
        //forcedUpgrade = true;//测试用，让它强制更新
        final int netVersion = StringUtil.parseInt(versionCode.replace(".", ""));
        UpdateConfiguration configuration = new UpdateConfiguration()
                //输出错误日志
                .setEnableLog(true)
                //设置自定义的下载
                //.setHttpManager()
                //下载完成自动跳动安装页面
                .setJumpInstallPage(true)
                //设置按钮的颜色
                //.setDialogButtonColor(Color.parseColor("#E743DA"))
                //设置对话框强制更新时进度条和文字的颜色
                //.setDialogProgressBarColor(Color.parseColor("#E743DA"))
                //设置按钮的文字颜色
                .setDialogButtonTextColor(Color.WHITE)
                //设置是否显示通知栏进度
                .setShowNotification(true)
                //设置是否提示后台下载toast
                .setShowBgdToast(false)
                //设置强制更新
                .setForcedUpgrade(forcedUpgrade);
        //设置对话框按钮的点击监听
//                .setButtonClickListener(this);
//                //设置下载过程的监听
//                .setOnDownloadListener(listenerAdapter);

        DownloadManager manager = DownloadManager.getInstance(getContext());
        manager.setApkName("HyperApp.apk")
                .setApkUrl(url)
                .setSmallIcon(R.mipmap.app_icon)
                .setConfiguration(configuration)
                .setApkVersionCode(netVersion)
                .setApkVersionName("100.0.0")
                .setApkDescription(describe)
                .download();
    }

    //判断是否可以定位
    public boolean locationEnable() {
        return EasyPermissions.hasPermissions(getContext(), necessaryPermissions());
    }

    /**
     * 获取定位权限提示弹窗
     */
    private void locationDialog() {
        PermissionsUtils.getInstance(this, isSuccess -> {
            if (isSuccess) {
                requestLocationStepStart = true;
            }
        }).showPermissionDialog(PermissionsUtils.PERMISSION_LOCATION);
    }

    private void showNoAddressLocationPopup(int source, boolean isOpenLocation) {
        //每天弹一次
        String noAddressPopRecordKey = "noAddressPopRecord";
        long noAddressPopRecordDate = PreferenceUtil.getLong(getContext(), noAddressPopRecordKey, 0);
        if (DateUtil.isToday(noAddressPopRecordDate)) return;
        PreferenceUtil.putLong(getContext(), noAddressPopRecordKey, System.currentTimeMillis());
        CommonPopup commonPopup = new CommonPopup(getContext());
        commonPopup.setTitle("未找到您的收货地址");
        commonPopup.setContent(isOpenLocation ? "建议您新增收货地址\n便于我们更准确地为您展示商品" : "建议您开启定位或新增收货地址\n便于我们更准确地为您展示商品");
        commonPopup.setCloseListener(new CommonPopup.OnCloseListener() {
            @Override
            public void close() {

            }
        });
        View.OnClickListener onClickListener = v -> AccountHelper.getInstance().doLoginIfNeed(null, (currentFragment) -> {
            binding.tvLocationName.performClick();
        });
        if (!isOpenLocation) {
            commonPopup.setTopText("开启定位").withTopClick(v -> locationDialog());
            commonPopup.setBottomText("新增收货地址")
                    .withBottomClick(onClickListener)
                    .showPopupWindow();
            //rl_new_location.setVisibility(View.GONE);
            PreferenceUtil.putLong(getContext(), MANUAL_CLOSE_LOCATION_KEY, System.currentTimeMillis());
        } else {
            commonPopup.setTopText("新增收货地址").withTopClick(onClickListener);
        }
        commonPopup.showPopupWindow();
    }

    public void startLocationByEnable() {
        //定位权限开启后,重新获取地址
        if (ShareInfo.getInstance().hasAddress() && !ShareInfo.getInstance().isDefaultLocation()) {
            //有非默认地址
            LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
                @Override
                public Fragment getFragment() {
                    return null;
                }
            });
            return;
        }
        homePageLocation();
    }

    public void homePageLocation() {
        binding.tvLocationName.setText("获取地址中...");
        mAddressViewModel.initAddress(2, this, LocationManager.getInstance().locationAndGpsEnable());
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        new Handler().postDelayed(() -> requestLocationStepStart = false, 500);
        if (isGpsOPen(getContext())) {
            startLocationByEnable();
        } else {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
        new Handler().postDelayed(() -> requestLocationStepStart = false, 500);
        if (!isGpsOPen(getContext())) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
        } else {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + getContext().getPackageName()));
            startActivity(intent);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    /**
     * 判断GPS是否开启，GPS或者AGPS开启一个就认为是开启的
     *
     * @param context
     * @return true 表示开启
     */
    public boolean isGpsOPen(Context context) {
        try {
            android.location.LocationManager locationManager = (android.location.LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
        } catch (Exception e) {
            LogUtil.e("isGpsOPen", e.toString());
        }
        return false;
    }

    @Override
    public Path getPath() {
        Path path = super.getPath();
        path.path = BuriedPointConstantPath.homePage;
        path.pageName = "首页";
        path.pageId = BuriedPointUtil.getInstance().getHomePageId();
        path.pageUrl = "cn.walmart.app.home.HomeDcFragment";
        return path;
    }

    private SkeletonScreen skeletonScreen;//骨架屏

    /**
     * 骨架屏初始化
     */
    private void startSkeletonScreen() {
        skeletonScreen = Skeleton.bind(binding.motionLayout)
                .load(R.layout.layout_home_layout_skeleton)
                .shimmer(false)
                .angle(1)
                .duration(1200)
                .color(R.color.color_F3F5F6)
                .show();
    }

    /**
     * 关闭骨架屏
     */
    private void hideSkeletonScreen() {
        if (skeletonScreen != null) {
            skeletonScreen.hide();
        }
    }

    /**
     * 更改店铺事件触发
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPositionerSuccess(AddressChangeSuccessEvent event) {
        if (event.getType() == AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS) {
            binding.tvLocationName.setText(R.string.str_locating);
            binding.tvLocationName.setText(ShareInfo.getInstance().getAddress());
            binding.clHomeEmpty.tvLocationName.setText(ShareInfo.getInstance().getAddress());
            viewModel.requestDeliveryTime();
            viewModel.requestUnreadMsgCount();
            setRlNewLocationVisible();
            if (isVisible() || !isInitOver) {
                requestHomeData();
            }
        }
    }

    /**
     * 开启定位是否显示
     */
    private void setRlNewLocationVisible() {
        long manualCloseLocationDate = PreferenceUtil.getLong(getContext(), MANUAL_CLOSE_LOCATION_KEY, 0);
        if (DateUtil.isToday(manualCloseLocationDate)) {
            binding.rlNewLocation.rlLocationView.setVisibility(View.GONE);
            return;
        }
        binding.rlNewLocation.rlLocationView.setVisibility((locationEnable() && isGpsOPen(getContext())) ? View.GONE : View.VISIBLE);

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserInfoSaved(UserInfoSavedEvent event) {
        mPushViewModel.bindUser(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onNetWorkConnect(NetworkEvent event) {
        Log.e("network---", event.isOld() + "onNetWorkConnect: 网络发生变化了" + event.isNow());
        if (!isInitOver && !event.isOld() && event.isNow()) {//old  为false ，now 为true  代表无网到有网 这时候更新接口
            homePageLocation();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void clickTabScrollTop(HomeTabSelectEvent event) {
        if (isVisible && event.getType() == 2) {
            binding.motionLayout.transitionToEnd();
            decorationWidget.refreshTopTabs();
        }
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void clickTabScrollTop(WindowEvent event) {
        setRlNewLocationVisible();
    }
}
