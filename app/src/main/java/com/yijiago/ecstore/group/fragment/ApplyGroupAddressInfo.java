package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.ShopAddressSelectFragment;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.model.GroupOnePageInfo;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.SeaEditText;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//不用做了，跳小程序
//团长申请
public class ApplyGroupAddressInfo extends BaseFragment {

    @BindView(R.id.submit)
    Button submit;

    @BindView(R.id.pick_name_edit)
    SeaEditText pick_name_edit;

    @BindView(R.id.detailed_address_edit)
    SeaEditText detailed_address_edit;

    public static final String EDIT_ONE_PAGE_INFO = "one";

    public static ApplyGroupAddressInfo newInstance(@Nullable GroupOnePageInfo groupOnePageInfo) {
        final Bundle bundle = new Bundle();
        bundle.putParcelable(EDIT_ONE_PAGE_INFO, groupOnePageInfo);

        ApplyGroupAddressInfo applyGroupAddressInfo = new ApplyGroupAddressInfo();
        applyGroupAddressInfo.setArguments(bundle);

        return applyGroupAddressInfo;
    }

    GroupOnePageInfo groupOnePageInfo;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        groupOnePageInfo = getArguments().getParcelable(EDIT_ONE_PAGE_INFO);

    }

    @OnClick({R.id.iv_goback, R.id.city_item_hint_tv, R.id.submit})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.city_item_hint_tv:
                start(new ShopAddressSelectFragment());
                break;
            case R.id.submit:
                submitApply();
                break;
        }
    }

    private void submitApply() {
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> selfStation = new HashMap<>();
        selfStation.put("Id", "1212333");
        selfStation.put("orgName", pick_name_edit.getText().toString());
        selfStation.put("logo", "");
        selfStation.put("provinceCode", "220000");
        selfStation.put("province", "江西省");
        selfStation.put("cityCode", "222000");
        selfStation.put("city", "九江市");
        selfStation.put("regionCode", "1221212");
        selfStation.put("region", "敬酒路");
        selfStation.put("detailAddress", detailed_address_edit.getText().toString());
        //selfStation.put("lat","");
        //selfStation.put("lng","");

        options.put("captainName", groupOnePageInfo.captainName);
        options.put("captainMobile", groupOnePageInfo.captainMobile);
        options.put("remark", groupOnePageInfo.remark);
        //options.put("selfStationType",groupOnePageInfo.selfStationType);
        options.put("selfStationType", 2);
        options.put("selfStation", selfStation);


        RetrofitClient.getInstance().getNewApiService()
                .communityGrouponCaptain(options)
                //.map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        ToastUtil.alert(getContext(), "申请成功");
                    }

                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.apply_group_pick_info;
    }
}
