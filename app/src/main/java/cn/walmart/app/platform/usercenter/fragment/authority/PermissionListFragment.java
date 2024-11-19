package cn.walmart.app.platform.usercenter.fragment.authority;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.order.o2ohome.fragment.UserAgreementInfoFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.StringUtil;

import butterknife.OnClick;

public class PermissionListFragment extends BaseFragment {

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_permission_list;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f6f6)
                .init();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

    }

    @OnClick({R.id.iv_goback, R.id.ly_permission_recording, R.id.ly_permission_album, R.id.permission_setting
            , R.id.ly_permission_camera, R.id.ly_permission_address_book, R.id.ly_permission_location})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ly_permission_recording:
                start(PermissionDescription.newInstance(1));
                break;
            case R.id.ly_permission_album:
                start(PermissionDescription.newInstance(2));
                break;
            case R.id.ly_permission_camera:
                start(PermissionDescription.newInstance(3));
                break;
            case R.id.ly_permission_address_book:
                start(PermissionDescription.newInstance(4));
                break;
            case R.id.ly_permission_location:
                start(PermissionDescription.newInstance(5));
                break;
            case R.id.permission_setting:
                openAppSettings();
                break;
        }
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getContext().getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

}
