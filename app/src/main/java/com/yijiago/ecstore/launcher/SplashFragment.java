package com.yijiago.ecstore.launcher;

import android.Manifest;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.BarHide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.DexterError;
import com.karumi.dexter.listener.PermissionRequestErrorListener;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.launcher.bean.ADInfoPhp;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.widget.listener.OnSimplePageChangeListener;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;

import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

import static com.yijiago.ecstore.launcher.LauncherFragment.DELAYS;

public class SplashFragment extends BaseFragment {

    @BindView(R.id.ly_splash_banner)
    Banner mSplashBannerLy;

    @BindView(R.id.tv_experience)
    TextView mImmediateExperienceTV;

    @OnClick({R.id.tv_experience})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_experience:

                //doRequestPermissions();
                CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_LAST_APP_CODE, AppUtil.getAppVersionCode(getContext()));
                startWithPop(new MainFragment());
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_splash;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        ImmersionBar.with(this).hideBar(BarHide.FLAG_HIDE_BAR).init();
        getSplashData();
        //doRequestPermissions();
    }

    private void handleData() {
        try {
            List<ADInfoPhp.ModuleListBean.TemplateVariableBean.PictureListBean> splashItemResList = ShareInfo.getInstance().welcomeAdInfo.getModuleList().get(0).getTemplateVariable().getPictureList();
            mSplashBannerLy.setIndicator(new CircleIndicator(getContext()));
            mSplashBannerLy.setAdapter(new SplashItemAdapter(splashItemResList));
            mSplashBannerLy.addOnPageChangeListener(new OnSimplePageChangeListener() {
                @Override
                public void onPageSelected(int position) {
                    mImmediateExperienceTV.setVisibility(position == splashItemResList.size() - 1 ? View.VISIBLE : View.GONE);
                }
            });
        }catch (Exception e){
            e.printStackTrace();
            CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_LAST_APP_CODE, AppUtil.getAppVersionCode(getContext()));
            startWithPop(new MainFragment());
        }
    }

    private void getSplashData() {
        RetrofitClient.getInstance().getNewApiService()
                .getReleasePageByType("19")
                .map(new ResultCodeTransformFunction<ADInfoPhp>())
                .timeout(5, TimeUnit.SECONDS)
                .flatMap(adInfoPhp -> {
                    try {
                        // 预加载图片
                        ShareInfo.getInstance().welcomeAdInfo = adInfoPhp;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return Observable.timer(DELAYS, TimeUnit.SECONDS);
                })
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(o -> {
                    handleData();
                }, throwable -> {
                    handleData();
                    Timber.e(throwable, throwable.getMessage());
                }, () -> {
                    Timber.e("初始化结束");
                });
    }

    private void doRequestPermissions() {
        Dexter.withActivity(getActivity())
                .withPermissions(
                        Manifest.permission.INTERNET,
//                        Manifest.permission.CAMERA,
//                        Manifest.permission.CALL_PHONE,
//                        Manifest.permission.READ_CONTACTS,
                        Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
//                        Manifest.permission.READ_EXTERNAL_STORAGE,
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
                .withListener(new BaseMultiplePermissionsListener())
                .withErrorListener(new PermissionRequestErrorListener() {
                    @Override
                    public void onError(DexterError error) {
                        Timber.e("请求权限错误：" + error.toString());
                    }
                })
                .check();
    }

    class SplashItemAdapter extends BannerAdapter<ADInfoPhp.ModuleListBean.TemplateVariableBean.PictureListBean, BaseViewHolderExt> {

        public SplashItemAdapter(List<ADInfoPhp.ModuleListBean.TemplateVariableBean.PictureListBean> datas) {
            super(datas);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.fragment_splash_banner_item, null);
            view.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, ADInfoPhp.ModuleListBean.TemplateVariableBean.PictureListBean data, int position, int size) {
            Glide.with(getContext()).load(data.getSrc()).into((ImageView) holder.getView(R.id.iv_splash_item));
        }
    }
}
