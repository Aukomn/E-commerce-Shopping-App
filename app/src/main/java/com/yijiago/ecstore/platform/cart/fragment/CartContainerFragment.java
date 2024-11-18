package com.yijiago.ecstore.platform.cart.fragment;

import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.FragmentTransaction;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/23 23:44
 * @description : 购物车 - 容器跳转类 (跳转购物车必须使用此类)
 */
public class CartContainerFragment extends BaseFragment {

    /**
     * 跳转购物车必须使用此类
     */
    public static CartContainerFragment newInstance() {
        CartContainerFragment fragment = new CartContainerFragment();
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

        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.fl_container, CartFragment.newInstance(true));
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
