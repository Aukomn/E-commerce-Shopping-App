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

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_about;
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
    @OnClick({R.id.iv_goback, R.id.rel1, R.id.rel2, R.id.rel_privacy, R.id.rel4, R.id.rel5, R.id.rel6, R.id.rel7})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.rel1:
                break;
            case R.id.rel2:
                break;
            case R.id.rel_privacy:
                start(new PrivacyFragment());
//                Toast.makeText(getActivity(),"111",Toast.LENGTH_SHORT).show();
//                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                    ((SupportFragment) getParentFragment()).start(new PrivacyFragment());
//                });
                break;
            case R.id.rel4:
                break;
            case R.id.rel5:
                break;
            case R.id.rel6:
                break;
            case R.id.rel7:
                break;
        }
    }

}
