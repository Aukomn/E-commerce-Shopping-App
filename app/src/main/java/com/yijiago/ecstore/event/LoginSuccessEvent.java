package com.yijiago.ecstore.event;


import com.yijiago.ecstore.base.fragment.BaseFragment;

//登录成功事件
public class LoginSuccessEvent extends BaseEvent {

    private String token;
    private BaseFragment mFragment;

    public LoginSuccessEvent(String token) {
        this.token = token;
    }

    public LoginSuccessEvent(String token, BaseFragment mFragment) {
        this.token = token;
        this.mFragment = mFragment;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public BaseFragment getBaseFragment() {
        return mFragment;
    }

    public void setBaseFragment(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
}
