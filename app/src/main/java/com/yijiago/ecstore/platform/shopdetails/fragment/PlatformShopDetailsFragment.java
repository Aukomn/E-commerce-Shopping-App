package com.yijiago.ecstore.platform.shopdetails.fragment;

import android.view.View;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetail;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.PlatformShopDetailsPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;

import butterknife.OnClick;
import me.yokeyword.fragmentation.SupportFragment;

public class PlatformShopDetailsFragment extends BaseFragment {

    ShareNavPopup mShareNavPopup;
    PlatformShopDetailsPopup mPlatformShopDetailsPopup;

    @Override
    protected int getLayoutId() {
        return R.layout.shop_platform_details;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_search_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

    }

    @OnClick({R.id.ly_share,R.id.ly_shop_name,R.id.ly_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.ly_share:
                showShareNavPopup();
                break;
            case R.id.ly_shop_name:
                showDetailsPopup();
                break;
            case R.id.ly_search:
                start(PlatformSearchFragment.newInstance("platformShopDetails"));
                break;
        }
    }



    private void showDetailsPopup() {
        if (mPlatformShopDetailsPopup == null) {
            mPlatformShopDetailsPopup = new PlatformShopDetailsPopup(getContext());
        }

        mPlatformShopDetailsPopup.showPopupWindow();
    }

    private void showShareNavPopup() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }

        mShareNavPopup.showPopupWindow();
    }
}
