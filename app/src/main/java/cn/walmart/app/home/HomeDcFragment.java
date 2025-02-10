package cn.walmart.app.home;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.motion.widget.MotionLayout;
import androidx.lifecycle.ViewModelProvider;

import com.azhon.appupdate.config.UpdateConfiguration;
import com.azhon.appupdate.manager.DownloadManager;
import com.gyf.immersionbar.ImmersionBar;

import java.text.SimpleDateFormat;
import java.util.Date;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentHomeDcBinding;
import cn.walmart.app.home.decoration.DecorationWidget;
import cn.walmart.app.home.decoration.listener.MotionLayoutTransitionListener;
import cn.walmart.app.home.viewmodel.HomeDcViewModel;
import cn.walmart.app.wemhome.bean.HomePopupADListBean;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.PreferenceUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.popup.HomeAdPopup;

public class HomeDcFragment extends HyperBaseFragment {

    private FragmentHomeDcBinding binding;
    private HomeDcViewModel viewModel;
    private DecorationWidget decorationWidget;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeDcBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initViewModel();
        initView();
        initContainer();
        initData();
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HomeDcViewModel.class);
        initBaseViewModel(viewModel);

        viewModel.adInfoMaterial.observe(this, materialContent -> {
            showAdPopup(materialContent);
        });
        viewModel.deliveryTime.observe(this, time -> {
            if (TextUtils.isEmpty(time)) {
                //不显示送达时间
            } else {
                //显示送达时间
                //tvDeliveryTime.setText(time);
            }
        });
        viewModel.unReadMsgCount.observe(this, count -> {
            if (count > 0) {
                //badgeValueTextView.setVisibility(View.VISIBLE);
                //badgeValueTextView.setText(String.valueOf(count), TextView.BufferType.NORMAL);
            } else {
                //badgeValueTextView.setVisibility(View.GONE);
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

    private void initView() {
        decorationWidget = new DecorationWidget(this, binding.decorationWidget);
        binding.motionLayout.setTransitionListener(new MotionLayoutTransitionListener() {
            @Override
            public void onTransitionCompleted(MotionLayout motionLayout, int currentId) {
                ImmersionBar.with(HomeDcFragment.this)
                        .titleBar(binding.flTitleBar)
                        .statusBarDarkFont(currentId == R.id.end)
                        .init();
            }
        });
    }

    private void initContainer() {
        Bundle args = new Bundle();
        args.putString("type", "1");
        setArguments(args);
        decorationWidget.onCreatedView();
    }

    private void initData() {
//        viewModel.updateAPKData();
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if (isNeedShowADPop()) {
//                    viewModel.getAdPopWidgetsInfo();
//                }
//            }
//        }, 3000);
//        viewModel.requestDeliveryTime();
//        viewModel.requestUnreadMsgCount();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(binding.flTitleBar)
                .statusBarDarkFont(false)
                .init();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        decorationWidget.onDestroyView();
        binding = null;
    }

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

}
