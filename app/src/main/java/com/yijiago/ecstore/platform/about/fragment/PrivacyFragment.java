package com.yijiago.ecstore.platform.about.fragment;

import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

import butterknife.BindView;
import butterknife.OnClick;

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
                break;
        }
    }
}
