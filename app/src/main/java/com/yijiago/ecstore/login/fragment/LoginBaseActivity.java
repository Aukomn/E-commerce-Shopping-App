package com.yijiago.ecstore.login.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.StrictMode;

import androidx.annotation.AnimRes;
import androidx.annotation.CallSuper;
import androidx.annotation.LayoutRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.AppUtil;

import me.yokeyword.fragmentation.SupportActivity;

@SuppressWarnings("unchecked")
public class LoginBaseActivity extends SupportActivity {

    //activity里面fragment的类名
    public static final String FRAGMENT_STRING = "fragmentString";

    //activity 名称 为fragment的类名 或者 activity类名
    private String mName;

    //当前显示的Fragment
    private LoginBaseFragment mFragment;

    //是否可见
    private boolean mVisible;

    public String getName() {
        return mName;
    }

    public void setName(String name) {
        mName = name;
    }

    public boolean isVisible() {
        return mVisible;
    }

    @Override
    protected void onResume() {
        super.onResume();
        mVisible = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        mVisible = false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
//        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
//        Log.d("AppBaseActivity", "onCreate");
        super.onCreate(savedInstanceState);


        AppUtil.setStatusBarStyle(getWindow(), ContextCompat.getColor(this, R.color.color_white), false);
//
        int layoutRes = getContentViewRes();
        if (layoutRes != 0) {
            setContentView(layoutRes);
        }

        //java.net.SocketException: sendto failed: ECONNRESET (Connection reset by peer)
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        ///生成fragment实例
        String className = getIntent().getStringExtra(FRAGMENT_STRING);
        if (className != null && layoutRes != 0) {
            Class clazz;
            try {

                clazz = Class.forName(className);
//                if(!clazz.isAssignableFrom(LoginBaseFragment.class)){
//                    throw new RuntimeException(className + "必须是LoginBaseFragment或者其子类");
//                }

                mName = className;

                LoginBaseFragment currentFragment = (LoginBaseFragment) clazz.newInstance();

                Bundle bundle = getIntent().getExtras();
                if (bundle != null) {
                    currentFragment.setArguments(bundle);
                }

                if (currentFragment != null) {
                    setCurrentFragment(currentFragment);
                } else {
                    throw new RuntimeException(className + "不能实例化");
                }

            } catch (Exception e) {
                e.printStackTrace();
                finish();
            }
        } else {
            mName = getClass().getName();
        }
    }

    /**
     * 重写 getResource 方法，防止系统字体影响
     */
    @Override
    public Resources getResources() {//禁止app字体大小跟随系统字体大小调节
        Resources resources = super.getResources();
        if (resources != null && resources.getConfiguration().fontScale != 1.0f) {
            android.content.res.Configuration configuration = resources.getConfiguration();
            configuration.fontScale = 1.0f;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
        return resources;
    }

    @Override
    @CallSuper
    protected void onDestroy() {
        //从堆栈移除
        super.onDestroy();
    }

    //获取视图内容，如果为0，则忽略 可以包含 fragment_container
    public
    @LayoutRes
    int getContentViewRes() {
        return R.layout.app_base_activity;
    }

    ///设置当前显示的fragment,无动画效果
    public void setCurrentFragment(LoginBaseFragment currentFragment) {
        setCurrentFragment(currentFragment, 0, 0);
    }

    /**
     * 设置当前显示的fragment,可设置动画效果
     *
     * @param currentFragment 当前要显示的fragment
     * @param enter           进场动画
     * @param exit            出场动画
     */
    public void setCurrentFragment(LoginBaseFragment currentFragment, @AnimRes int enter, @AnimRes int exit) {
        mFragment = currentFragment;
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        if (enter != 0 && exit != 0) {
            transaction.setCustomAnimations(enter, exit);
        }
        transaction.replace(R.id.fragment_container, mFragment);
        transaction.commitAllowingStateLoss();
    }

    public static Intent getIntentWithFragment(Context context, Class<? extends LoginBaseFragment> fragmentClass) {
        Intent intent = new Intent(context, LoginBaseActivity.class);
        intent.putExtra(FRAGMENT_STRING, fragmentClass.getName());
        return intent;
    }

    @Override
    public void finish() {
        super.finish();
    }

}
