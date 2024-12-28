package cn.walmart.app.wemother.login.fragment;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import cn.walmart.app.base.fragment.BaseFragment;

import java.util.ArrayList;

public class LoginBaseFragment extends BaseFragment {

    //该activity 必须在 onActivityCreated 之后使用，否则为空，最好是使用 mContext
    protected Activity mActivity;

    //当前显示的activity
    private static final ArrayList<Activity> activities = new ArrayList<>();


    @Override
    protected int getLayoutId() {
        return 0;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mActivity = getActivity();
        addActivity(mActivity);
    }

    /**
     * 添加activity
     *
     * @param activity 要添加的activity
     */
    public static void addActivity(@NonNull Activity activity) {
        if (!activities.contains(activity)) {
            activities.add(activity);
        }
    }

    /**
     * 删除activity
     *
     * @param activity 要删除的activity
     */
    public static void removeActivity(@NonNull Activity activity) {
        activities.remove(activity);
    }

    public void back(int resultCode) {
        if (mActivity != null) {
            removeActivity(mActivity);
            mActivity.setResult(resultCode);
            mActivity.finish();
        }
    }

    /**
     * 销毁所有activity
     */
    public static void finishAllActivities(int resultCode) {
        if (activities == null || activities.size() == 0) {
            return;
        }
        for (Activity activity : activities) {
            activity.setResult(resultCode);
            activity.finish();
        }
    }

    //返回时，activity还在队列没有销毁，这时候验证码延时到了，，会闪退的，，，所以每次返回，都要销毁这个页面。
    //login总页面返回出去，销毁整个页面。。。其实也可以按照第一个，返回一个销毁一个。。。
    //至于在里面多次跳转，没有销毁，应该问题不大，正常activity页面也会跳转多次，应该也没有特意去销毁啊


    //明天试一下，放在一个activity吧。。。
    //关于超市到家按返回键，为什么可以退到主页，是特意控制了返回键。按左上角的返回键不用说，(子fragment)执行的pop()


    //点击获取验证码。可能没有马上成功，这时候再点一次，可能最终会进2次验证码输入界面。。。接入定向无感会不解决
}
