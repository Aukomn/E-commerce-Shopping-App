package com.yijiago.ecstore.platform.cate.fragment;

import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.FragmentTransaction;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.cart.fragment.CartFragment;
import com.yijiago.ecstore.utils.StringUtil;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/23 23:44
 * @description : 主页 - 平台分类页 (容器跳转类 , 跳转平台分类页必须使用此类)
 * (包含 超市到家 餐饮外卖 医药到家 全球购 热门商圈)
 */
public class PlatformClassificationContainerFragment extends BaseFragment {

    private static final String TAG_IS_GOBACK = "is_goback";
    private static final String TAG_TYPE = "type";

    /**
     * 跳转平台分类页必须使用此类
     */
    public static PlatformClassificationContainerFragment newInstance(boolean isGoback, String type) {
        PlatformClassificationContainerFragment fragment = new PlatformClassificationContainerFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean(TAG_IS_GOBACK, isGoback);
        bundle.putString(TAG_TYPE, type);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_common_container;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        Bundle arguments = getArguments();
        boolean isGoback = arguments.getBoolean(TAG_IS_GOBACK, false);
        String mType = arguments.getString(TAG_TYPE, "");

        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.fl_container, PlatformClassificationFragment.newInstance(isGoback, mType));
        transaction.commit();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

}
