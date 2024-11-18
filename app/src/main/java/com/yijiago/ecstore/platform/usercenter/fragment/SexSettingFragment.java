package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @description : 设置 - 性别修改
 */
public class SexSettingFragment extends BaseFragment implements View.OnClickListener {

    private final static String SEX_NUM = "sex_num";

    public static SexSettingFragment newInstance(int sex) {
        SexSettingFragment fragment = new SexSettingFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(SEX_NUM, sex);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.iv_checked_nan)
    ImageView iv_checked_nan;

    @BindView(R.id.iv_checked_nv)
    ImageView iv_checked_nv;

    @Override
    protected int getLayoutId() {
        return R.layout.sex_setting;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        int sex_num = getArguments().getInt(SEX_NUM);
        if(sex_num == 1){
            iv_checked_nv.setVisibility(View.VISIBLE);
        }else {
            iv_checked_nan.setVisibility(View.VISIBLE);
        }

    }

    @SuppressLint("CheckResult")
    private void saveUserInfo() {
        int sex = iv_checked_nan.getVisibility() == View.VISIBLE ? 0 : 1;
        RetrofitClient.getInstance()
                .getNewApiService()
                .updateCmsex(sex)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    showToast("设置成功");
                    pop();
                }, throwable -> {
                });
    }

    @OnClick({R.id.iv_goback, R.id.tv_save, R.id.ly_nan, R.id.ly_nv})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_save:
                saveUserInfo();
                break;
            case R.id.ly_nan:
                iv_checked_nan.setVisibility(View.VISIBLE);
                iv_checked_nv.setVisibility(View.GONE);
                break;
            case R.id.ly_nv:
                iv_checked_nan.setVisibility(View.GONE);
                iv_checked_nv.setVisibility(View.VISIBLE);
                break;
        }
    }

}
