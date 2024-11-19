package com.yijiago.ecstore;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.tencent.bugly.crashreport.CrashReport;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.activity.BaseActivity;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.event.PayEvent;
import com.yijiago.ecstore.flutter.FlutterEngineHandler;
import com.yijiago.ecstore.launcher.LauncherFragment;
import com.yijiago.ecstore.launcher.PrivacyPolicyFragment;
import com.yijiago.ecstore.messagecenter.fragment.MessageCenterFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.JiGuangJumpHelper;
import com.yijiago.ecstore.utils.ToastUtil;

import org.greenrobot.eventbus.EventBus;

import cn.jpush.android.api.JPushInterface;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:01
 * @description : 项目单Activity架构容器
 */
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        setTheme(R.style.splashTheme_content);
        super.onCreate(savedInstanceState);
        FlutterEngineHandler.instance().initFlutterEngine(this);
        FlutterEngineHandler.instance().initOrderFlutterEngine(this);
        handleIntent(false);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_main;
    }

    @Override
    protected void init(View view) {
        if (CacheUtil.loadPrefsBoolean(this, Constant.prefs.KEY_PRIVACY_AGREEMENT, false)) {
            loadRootFragment(R.id.ly_container, new LauncherFragment());
        } else {
            loadRootFragment(R.id.ly_container, new PrivacyPolicyFragment());
        }
//        loadRootFragment(R.id.ly_container, new LauncherFragment());
        /*String registrationID = JPushInterface.getRegistrationID(this);
        Log.d("极光推送registrationID", registrationID);*/
        JPushInterface.setBadgeNumber(this,0);
        // 只有在测试环境才打开bugly
        if (BuildConfig.DEBUG) {
            CrashReport.initCrashReport(this, "57e74a863a", true);
        }
    }


    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
//        super.onSaveInstanceState(outState);
        // https://blog.csdn.net/sex_34/article/details/50821765
        // 防止 Activity 回收，导致fragment getContext() == null 问题
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if(intent != null){
            try {
                Uri uri = intent.getData();
                if(uri != null){
                    String url = uri.toString();
                    String errCode = uri.getQueryParameter("errCode");
                    String errStr = uri.getQueryParameter("errStr");
                    if("0000".equals(errCode)){
                        EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
                    }else if("1000".equals(errCode)){
                        EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
                    }
                }
            }catch (Exception e){

            }
            handleIntent(true);
        }
    }

    public void handleIntent(boolean newIntent) {
        String data = null;
        //获取华为平台附带的jpush信息
        if (getIntent().getData() != null) {
            data = getIntent().getData().toString();
        }
        //获取fcm/oppo/小米/vivo/魅族/荣耀 平台附带的jpush信息
        if (TextUtils.isEmpty(data) && getIntent().getExtras() != null) {
            data = getIntent().getExtras().getString("JMessageExtra");
        }

        if(!newIntent && !TextUtils.isEmpty(data) && data.contains("n_extras")){
            CacheUtil.savePrefs(App.getInstance(), "com.yijiago.jiguang.data", data);
        }

        Log.v("jiguangdata","data=="+data);

        if (!TextUtils.isEmpty(data) && newIntent && data.contains("n_extras")) {
            final ISupportFragment topFragment = getTopFragment();
            BaseFragment baseFragment = (BaseFragment) topFragment;
            JiGuangJumpHelper jiGuangJumpHelper = new JiGuangJumpHelper(baseFragment);
            jiGuangJumpHelper.linkJump(data);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data == null || data.getExtras() == null) {
            return;
        }
        String pay_result = data.getExtras().getString("pay_result");
        if ("success".equalsIgnoreCase(pay_result)) {
            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
        } else if ("fail".equalsIgnoreCase(pay_result)) {
            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
        } else if ("cancel".equalsIgnoreCase(pay_result)) {
            EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
        }
    }
}