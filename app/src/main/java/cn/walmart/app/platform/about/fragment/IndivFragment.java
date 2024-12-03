package cn.walmart.app.platform.about.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.gyf.immersionbar.ImmersionBar;

import java.util.Objects;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmenyIndivBinding;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.about.view.Switch;
import cn.walmart.app.platform.about.viewmodel.IndividualViewModel;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;


public class IndivFragment extends BaseFragment {
    private static final String KEY_CUSTOMIZE_SWITCH = "customizeSwitch";

    private FragmenyIndivBinding mBinding;

    @BindView(R.id.switch_indiv)
    Switch switchIndiv;

    private IndividualViewModel mViewModel;

    @Override
    protected int getLayoutId() {
        requireActivity()
                .getWindow()
                .setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragmeny_indiv;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mBinding = FragmenyIndivBinding.bind(view);


//        boolean open = false;
//        if (AccountHelper.getInstance().isLogin()) {
//            open = "1".equals(AccountHelper.getInstance().getUserInfo().getData().getUserInfo().getExtField1());
//        }
//
//        if (open) {
//            mBinding.switchIndiv.open();
//        } else {
//            mBinding.switchIndiv.close();
//        }
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(IndividualViewModel.class);

        final boolean isFirst = CacheUtil.loadPrefsBoolean(requireContext(), Constants.INDIVIDUATION_SWITCH, false);
        if (!isFirst) {
            mViewModel.updateCustomizeStatus(IndivFragment.this, "1");
            CacheUtil.savePrefs(App.getInstance(), Constants.INDIVIDUATION_SWITCH, true);
            CacheUtil.savePrefs(App.getInstance(), KEY_CUSTOMIZE_SWITCH, true);
            mBinding.switchIndiv.open();
        } else {
            final boolean open = CacheUtil.loadPrefsBoolean(requireContext(), KEY_CUSTOMIZE_SWITCH, false);
            if (open) {
                mBinding.switchIndiv.open();
            } else {
                mBinding.switchIndiv.close();
            }
        }

        mViewModel.updateLiveData.observe(getViewLifecycleOwner(), s -> {
            if (s == null) {
                return;
            }

            if (switchIndiv.isOpen()) {
                CacheUtil.savePrefs(App.getInstance(), KEY_CUSTOMIZE_SWITCH, false);
                switchIndiv.close();
            } else {
                CacheUtil.savePrefs(App.getInstance(), KEY_CUSTOMIZE_SWITCH, true);
                switchIndiv.open();
            }
        });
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


    @SuppressLint("NonConstantResourceId")
    @OnClick({R.id.iv_goback, R.id.switch_indiv})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.switch_indiv:
                if (switchIndiv.isOpen()) {
                    new PromptNewPopup(getContext())
                            .setTitle("关闭个性化推荐")
                            .setContent("关闭提供个性化推荐服务，我们无法根据您喜好推荐，将采用系统推荐。推荐商品满意度将受到影响。")
                            .setRightText("再想想")
                            .setLeftText("确认关闭")
                            .withLeftClick(view1 -> mViewModel.updateCustomizeStatus(IndivFragment.this, "0"))
                            .showPopupWindow();
                } else {
                    mViewModel.updateCustomizeStatus(IndivFragment.this, "1");
                }
                break;
        }
    }
}
