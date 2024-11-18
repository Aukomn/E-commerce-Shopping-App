package com.yijiago.ecstore.order.service.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.utils.StringUtil;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 修改手机号
 */
public class ChangeMobileFragment extends BaseFragment {

    public static final int RESULT_CODE_CHANGED = 999;

    public static final String EXTRA_MOBILE = "mobile";

    @BindView(R.id.et_mobile)
    EditText mMobileET;

    @OnClick({R.id.iv_goback, R.id.tv_confirm})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_confirm:
                doChangeMobile();
                break;
        }
    }

    private void doChangeMobile() {

        final String mobile = mMobileET.getText().toString().trim();

        if (TextUtils.isEmpty(mobile) || !StringUtil.isMoile(mobile)) {
            showToast("请确认手机号是否输入正确");
            return;
        }

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_MOBILE, mobile);
        setFragmentResult(RESULT_CODE_CHANGED, bundle);
        pop();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_change_mobile;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
    }

}
