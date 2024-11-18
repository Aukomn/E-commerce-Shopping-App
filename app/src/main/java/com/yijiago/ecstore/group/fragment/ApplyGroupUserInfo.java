package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.group.model.GroupOnePageInfo;
import com.yijiago.ecstore.widget.SeaEditText;

import butterknife.BindView;
import butterknife.OnClick;

//团长申请
public class ApplyGroupUserInfo extends BaseFragment {

    @BindView(R.id.name_edit)
    SeaEditText name_edit;

    @BindView(R.id.model_edit)
    SeaEditText model_edit;

    @BindView(R.id.remarks_edit)
    SeaEditText remarks_edit;

    @BindView(R.id.rg_choice_invoice_type)
    RadioGroup rg_choice_invoice_type;

    int checkId;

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

        rg_choice_invoice_type.setOnCheckedChangeListener((group, checkedId) -> {
            switch (checkedId) {
                case R.id.rb_delivery_express:
                    checkId = 1;
                    break;
                case R.id.rb_delivery_freedom:
                    checkId = 2;
                    break;
            }
        });
    }

    @OnClick({R.id.iv_goback, R.id.login_out_btn})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.login_out_btn:
                final GroupOnePageInfo info = new GroupOnePageInfo();
                info.captainName = name_edit.getText().toString();
                info.captainMobile = model_edit.getText().toString();
                info.remark = remarks_edit.getText().toString();
                info.selfStationType = checkId;
                start(ApplyGroupAddressInfo.newInstance(info));
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.apply_group_user_info;
    }
}
