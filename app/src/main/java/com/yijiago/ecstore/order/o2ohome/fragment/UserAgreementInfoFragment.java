package com.yijiago.ecstore.order.o2ohome.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.utils.ToastUtil;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: HomePrescriptionInfoFragment
 * Description: 到家订单确认页处方单协议
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.fragment
 * @date 2021/7/2 3:56 PM
 */
public class UserAgreementInfoFragment extends BaseFragment {
    public static final String EXTRA_ENTRY_TYPE = "entry_type";

    @BindView(R.id.tv_title)
    TextView tvTitle;

    @BindView(R.id.tv_agree_info)
    TextView tvAgreeInfo;

    @BindView(R.id.empty_view)
    View emptyView;

    private String mEntryType;

    public static UserAgreementInfoFragment newInstance(String entryType) {
        UserAgreementInfoFragment fragment = new UserAgreementInfoFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ENTRY_TYPE, entryType);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.user_agreement_info_fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mEntryType = getArguments() != null ? getArguments().getString(EXTRA_ENTRY_TYPE) : "";
        getAgreeInfo();
    }

    @OnClick({R.id.iv_goback})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    /**
     * 获取协议信息
     */
    @SuppressLint("CheckResult")
    private void getAgreeInfo() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("entryType", mEntryType);
        options.put("companyId", "2100001");
        options.put("status", "1");
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTerm(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
                    hideLoading();
                    emptyView.setVisibility(View.GONE);
                    if (infoBean != null) {
                        if (!TextUtils.isEmpty(infoBean.title)) {
                            tvTitle.setText(infoBean.title);
                        }
                        tvAgreeInfo.setText(Html.fromHtml(infoBean.content));
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    emptyView.setVisibility(View.VISIBLE);
                });
    }
}
