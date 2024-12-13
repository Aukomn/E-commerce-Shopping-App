package cn.walmart.app.platform.about.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gyf.immersionbar.BarHide;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.event.MainTabSelectEvent;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.login.fragment.PrivacyAgreementText;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.about.dialog.AnnulAccountDialog;
import cn.walmart.app.platform.about.event.GoHomeEvent;
import cn.walmart.app.platform.cart.bean.NewCartBean;
import cn.walmart.app.platform.cart.fragment.CartFragment;
import cn.walmart.app.platform.dialog.SwitchYtaiDialog;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 注销
 */
public class AnnulFragment extends BaseFragment {
    @BindView(R.id.phone)
    TextView phone;
    @BindView(R.id.content)
    WebView webView;
    @BindView(R.id.confim_annul_tv)
    TextView confim_annul_tv;
    String userid;
    String moblie;
    private AnnulAccountDialog dialog;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_annul;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        EventBus.getDefault().register(this);
        moblie = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        userid = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        if (!TextUtils.isEmpty(moblie)) {
            phone.setText(getResources().getString(R.string.unnul_phone, moblie));
            getenTryTermsList();
        }
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setSupportZoom(false);
    }

    /**
     * 富文本适配
     */
    private String getHtmlData(String bodyHTML) {
        String head = "<head>"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, user-scalable=no\"> "
                + "<style>img{max-width: 100%; width:auto; height:auto;}</style>"
                + "</head>";
        return "<html>" + head + "<body style='text-align: justify;'>" + bodyHTML + "</body></html>";
    }

    @SuppressLint("CheckResult")
    private void getenTryTermsList() {
        showLoading();

        RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{1012})
                .map(new ResultCodeTransformFunction<>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(entryTerms -> {
                            hideLoading();


//                            String head = "<head>"
//                                    + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, user-scalable=no\"> "
//                                    + "<style>img{max-width: 100%; width:auto; height:auto;}</style>"
//                                    + "</head>";
//
//                            StringBuilder builder = new StringBuilder(head);
//                            builder.append(entryTerms.get(0).getContent().replaceAll("<p>", "").replaceAll("</p>", ""));
//                            builder.append("<br/>");
                            webView.loadDataWithBaseURL(null, getHtmlData(entryTerms.get(0).getContent()), "text/html", "UTF-8", null);


//                            termsLiveData.setValue(entryTerms);
                        },
                        throwable -> {
                            Timber.tag("privacy").e(throwable);
                            hideLoading();
//                            termsLiveData.setValue(null);
                        },
                        () -> Timber.tag("privacy").d("get content of privacy policy finished")
                );
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        EventBus.getDefault().unregister(this);
    }

    @Subscribe
    public void goHome(GoHomeEvent event) {
        EventBus.getDefault().post(new TabBarEvent()
                .setPageType(TabBarEvent.PAGE_HOME)
                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                .setIndex(MainFragment.TAB_INDEX_HOME));
        startWithPop(new MainFragment());
        // 切换至首页
//    EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_HOME));
//    final Fragment parentFragment = getParentFragment();
//    if (parentFragment != null && parentFragment instanceof CmsFormatFragment) {
//        ((CmsFormatFragment) parentFragment).(MainFragment.class, false);
//    }
//    if (parentFragment != null && parentFragment instanceof GroupFragment) {
//        ((GroupFragment) parentFragment).popTo(MainFragment.class, false);
//    }

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.status_bar)

                .hideBar(BarHide.FLAG_HIDE_STATUS_BAR)
                .init();
    }

    @OnClick({R.id.iv_goback, R.id.confim_annul_tv})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.confim_annul_tv:
                dialog = new AnnulAccountDialog(getContext(), moblie);
                dialog.setCanceledOnTouchOutside(false);
                dialog.setCancelable(false);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                if (!dialog.isShowing()) {
                    dialog.show();
                }
                break;
        }
    }

}
