package cn.walmart.app.platform.about.fragment;

import android.annotation.SuppressLint;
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

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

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
import cn.walmart.app.login.fragment.PrivacyAgreementText;
import cn.walmart.app.platform.cart.fragment.CartFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class AnnulFragment extends BaseFragment {
    @BindView(R.id.phone)
    TextView phone;
    @BindView(R.id.content)
    WebView webView;
    String userid;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_annul;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        String moblie = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        userid = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        if (!TextUtils.isEmpty(moblie)) {
            phone.setText(getResources().getString(R.string.unnul_phone, moblie));
            getenTryTermsList();
        }
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setSupportZoom(false);   }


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
                            StringBuilder builder = new StringBuilder("<head><style>img{max-width: 100%; width:auto; height: auto;}</style></head>");
                            builder.append(entryTerms.get(0).getContent().replaceAll("<p>", "").replaceAll("</p>", ""));
                            builder.append("<br/>");
                            webView.loadDataWithBaseURL(null, builder.toString(), "text/html", "UTF-8", null);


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
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.status_bar)
                .init();
    }

    @OnClick({R.id.iv_goback, R.id.logout})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.logout:
                break;
        }
    }
}
