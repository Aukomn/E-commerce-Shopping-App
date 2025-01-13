package cn.walmart.app.base.launcher;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.gson.Gson;
import com.gyf.immersionbar.BarHide;
import com.gyf.immersionbar.ImmersionBar;
import com.igexin.sdk.PushManager;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.viewmodel.PrivacyViewModel;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.ImageLoaderUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.dialog.PrivacyDialog;
import cn.walmart.app.wemwidget.keyboad.KeyboardVisibilityObserver;

/**
 * @author j0d0pdy
 */
public class PrivacyEmptyFragment extends BaseFragment {

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_empty;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).hideBar(BarHide.FLAG_HIDE_BAR).init();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        PrivacyViewModel viewModel = new ViewModelProvider(this).get(PrivacyViewModel.class);
        viewModel.termsLiveData.observe(getViewLifecycleOwner(), entryTerms -> {
            Log.d("===main==",LauncherFragment.isNeedShow(getContext(),entryTerms)+"==isNeedShow=="+new Gson().toJson(entryTerms));

            if (null == entryTerms || entryTerms.size() == 0) {
                viewModel.getPrivacy(this);
                return;
            }
            if (!LauncherFragment.isNeedShow(getContext(),entryTerms)) {
                Log.d("====entryTerms==","====11");
                //TODO
                initThirdPartySDK();
                startWithPop(new SplashFragment());
                return;
            }

            Log.d("====entryTerms==","====222");

            PrivacyDialog dialog = PrivacyDialog.instance(getString(R.string.privacy_policy), entryTerms);
            dialog.setOnConfirmListener(agree -> {
                if (agree) {
                    CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_PRIVACY_AGREEMENT, true);
                    initThirdPartySDK();
                    LauncherFragment.savePrivacyVersion(getContext(),entryTerms);
                    startWithPop(new SplashFragment());
                } else {
                    System.exit(0);
                }
            });
            dialog.show(getChildFragmentManager(), PrivacyDialog.class.getName());
        });


        viewModel.getPrivacy(this);
    }

    //同意隐私后，再初始化第三方sdk
    public void initThirdPartySDK() {
//        JCollectionAuth.setAuth(App.getInstance(), true);
//        JCollectionAuth.enableAutoWakeup(App.getInstance(), false);
//        JPushInterface.init(App.getInstance());
//        JPushInterface.setDebugMode(BuildConfig.DEBUG);
        PushManager.getInstance().preInit(App.getInstance());
        PushManager.getInstance().initialize(App.getInstance());

        // 定位
        //LocationManager.init(App.getInstance());
        // 图片加载
        ImageLoaderUtil.initialize(App.getInstance());

        KeyboardVisibilityObserver.getInstance().init(App.getInstance());
    }

    @Override
    public boolean onBackPressedSupport() {
        return super.onBackPressedSupport();
    }

}
