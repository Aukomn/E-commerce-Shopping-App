package cn.walmart.app.platform.about.fragment;

import android.content.Intent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.ActivityEvent;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.event.PrivacyEvent;
import cn.walmart.app.event.UserEvent;
import cn.walmart.app.launcher.ProtocolDetailActivity;
import cn.walmart.app.launcher.bean.EntryTerm;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class PrivacyFragment extends BaseFragment {
    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.rel_indiv)
    RelativeLayout relIndiv;
    @BindView(R.id.rel_privacy)
    RelativeLayout relPrivacy;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_privacy;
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

    @OnClick({R.id.iv_goback, R.id.rel_indiv, R.id.rel_privacy})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.rel_indiv:
                start(new IndivFragment());
                break;
            case R.id.rel_privacy:
                bumpProtocolPage(1001);
                break;
        }
    }
    private void bumpProtocolPage(int protocolId) {
        showLoading();
        Disposable subscribe = fetchProtocol(protocolId)
                .subscribe(
                        result -> {
                            hideLoading();
                            if (result == null || result.isEmpty()) {
                                showToast("获取协议内容失败");
                                return;
                            }
                            Intent intent = new Intent(getActivity(), ProtocolDetailActivity.class);
                            intent.putExtra("detail", result.get(0));
                            startActivity(intent);
                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            hideLoading();
                        }
                );
    }

    private Observable<List<EntryTerm>> fetchProtocol(int protocolId) {
        return RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{protocolId})
                .map(new ResultCodeTransformFunction<>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }
}
