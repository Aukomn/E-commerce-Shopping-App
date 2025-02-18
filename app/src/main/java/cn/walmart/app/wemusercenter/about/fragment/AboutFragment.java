package cn.walmart.app.wemusercenter.about.fragment;

import static cn.walmart.app.wemother.qrcode.fragment.QRCodeScanFragment.TYPE_PREVIEW;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.azhon.appupdate.utils.ApkUtil;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.launcher.ProtocolDetailActivity;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemother.qrcode.fragment.QRCodeScanFragment;
import cn.walmart.app.wemusercenter.AptitudeActivity;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class AboutFragment extends BaseFragment {
    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    @BindView(R.id.rel1)
    RelativeLayout rel1;
    @BindView(R.id.rel2)
    RelativeLayout rel2;
    @BindView(R.id.rel_privacy)
    RelativeLayout rel_privacy;
    @BindView(R.id.rel4)
    RelativeLayout rel4;
    @BindView(R.id.rel5)
    RelativeLayout rel5;
    @BindView(R.id.rel6)
    RelativeLayout rel6;
    @BindView(R.id.rel7)
    RelativeLayout rel7;
    @BindView(R.id.tv_version)
    TextView tv_version;

    private static final int TARGET_CLICKS = 5; // 目标点击次数
    private static final long TIME_LIMIT = 3000; // 时间限制（3 秒）

    private int clickCount = 0; // 点击次数计数器
    private long startTime = 0; // 第一次点击的时间

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_about;
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        tv_version.setText("V" + ApkUtil.getVersionName(getContext()));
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

    @OnClick({R.id.iv_goback, R.id.rel1, R.id.rel2, R.id.rel_privacy, R.id.rel4, R.id.rel5, R.id.rel6, R.id.rel7, R.id.rel8})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.rel1:
                break;
            case R.id.rel2:
                bumpProtocolPage(1005);
                break;
            case R.id.rel_privacy:
                start(new PrivacyFragment());
//                Toast.makeText(getActivity(),"111",Toast.LENGTH_SHORT).show();
//                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    ((SupportFragment) getParentFragment()).start(new PrivacyFragment());
//                });
                break;
            case R.id.rel4:
                bumpProtocolPage(1003);
                break;
            case R.id.rel5:
                bumpProtocolPage(1004);
                break;
            case R.id.rel6:
                bumpProtocolPage(1006);
                break;
            case R.id.rel7:
                bumpProtocolPage(1002);
                break;
            case R.id.rel8://3秒内点击5次 进入扫描页面
                boolean isSatisfied = startRecordingClick();
                if (isSatisfied) {
                    start(QRCodeScanFragment.newInstance(TYPE_PREVIEW));
                }
                break;
        }
    }

    public boolean startRecordingClick() {
        long currentTime = System.currentTimeMillis();
        // 如果是第一次点击，记录开始时间
        if (clickCount == 0) {
            startTime = currentTime;
        }
        // 检查是否在时间限制内
        if (currentTime - startTime <= TIME_LIMIT) {
            clickCount++; // 增加点击次数
            // 如果达到目标点击次数
            if (clickCount == TARGET_CLICKS) {
                System.out.println("恭喜！你在 3 秒内点击了 5 次！");
                reset(); // 重置计数器和计时器
                return true;
            }
        } else {
            // 如果超过时间限制，重置计数器和计时器
            reset();
        }
        return false;
    }

    /**
     * 重置连点变量
     */
    private void reset() {
        clickCount = 0;
        startTime = 0;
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
                            Intent intent;
                            if (1005 == protocolId || 1006 == protocolId) {
                                intent = new Intent(getActivity(), AptitudeActivity.class);
                            } else {
                                intent = new Intent(getActivity(), ProtocolDetailActivity.class);
                            }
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
