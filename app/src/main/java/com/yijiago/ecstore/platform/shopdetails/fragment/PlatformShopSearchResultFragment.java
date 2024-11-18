package com.yijiago.ecstore.platform.shopdetails.fragment;

import android.os.Bundle;
import androidx.annotation.Nullable;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 普通/全球购店铺搜索结果页
 */
public class PlatformShopSearchResultFragment extends BaseFragment {

    public static final String EXTRA_KEY_WORD = "keyword";

    public static SupportFragment newInstance(String keyword) {

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);

        PlatformShopSearchResultFragment fragment = new PlatformShopSearchResultFragment();
        fragment.setArguments(bundle);

        return fragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.platform_shop_search_result;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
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
