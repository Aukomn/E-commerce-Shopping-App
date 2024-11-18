package com.yijiago.ecstore.platform.about.fragment;

import android.view.View;
import android.view.WindowManager;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.about.view.Switch;
import com.yijiago.ecstore.popup.PromptNewPopup;

import butterknife.BindView;
import butterknife.OnClick;

public class IndivFragment extends BaseFragment {
    @BindView(R.id.switch_indiv)
    Switch switchIndiv;

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

        return R.layout.fragmeny_indiv;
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


    @OnClick({R.id.iv_goback, R.id.switch_indiv})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.switch_indiv:
                if(switchIndiv.isOpen()){
                    new PromptNewPopup(getContext())
                            .setTitle("关闭个性化推荐")
                            .setContent("关闭提供个性化推荐服务，我们无法根据您喜好推荐，将采用系统推荐。推荐商品满意度将受到影响。")
                            .setRightText("再想想")
                            .setLeftText("确认关闭")
                            .withLeftClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    switchIndiv.close();
                                }
                            })
                            .showPopupWindow();
                }
                break;
        }
    }
}
