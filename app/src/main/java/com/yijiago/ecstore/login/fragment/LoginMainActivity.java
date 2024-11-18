package com.yijiago.ecstore.login.fragment;

import android.os.Bundle;

import androidx.annotation.LayoutRes;

import com.yijiago.ecstore.R;

import me.yokeyword.fragmentation.SupportActivity;

public class LoginMainActivity extends SupportActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadRootFragment(R.id.fragment_container, new LoginFragment());

    }

    //获取视图内容，如果为0，则忽略 可以包含 fragment_container
    public
    @LayoutRes
    int getContentViewRes() {
        return R.layout.app_base_activity;
    }

}
