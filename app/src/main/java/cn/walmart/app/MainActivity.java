package cn.walmart.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chinapay.mobilepayment.global.ResultInfo;
import com.chinapay.mobilepayment.utils.Utils;
import com.huawei.hms.framework.common.NetworkUtil;
import com.igexin.sdk.PushManager;
import com.tencent.bugly.crashreport.CrashReport;
import com.zhihu.matisse.Matisse;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.base.App;
import cn.walmart.app.base.activity.BaseActivity;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.launcher.LauncherFragment;
import cn.walmart.app.base.launcher.PrivacyEmptyFragment;
import cn.walmart.app.base.launcher.push.PushAction;
import cn.walmart.app.base.receiver.ApplicationLifecycleListener;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemmodel.event.PushEvent;
import cn.walmart.app.wemmodel.event.WindowEvent;
import cn.walmart.app.wemorder.allorder.bean.ImageLocalMedia;
import cn.walmart.app.wemorder.orderbean.LocalMedia;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.ClipboardManagerUtil;
import cn.walmart.app.wemutil.JiGuangJumpHelper;
import cn.walmart.app.wemutil.KeyboardUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.constant.Constant;
import me.yokeyword.fragmentation.ISupportFragment;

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
        handleIntent(false);
        initLaunchType();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        EventBus.getDefault().post(new WindowEvent());
        if (hasFocus) {
            List<String> clipboardStrs = ClipboardManagerUtil.getClipboardStrs(this);
            for (String str : clipboardStrs) {
                Log.e("bringData", str);
                if (str.contains("bringData")) {
                    try {
                        if (str.contains("sourceType") && str.contains("sourceParameter")) {
                            JSONObject jsonObject = new JSONObject(str);
                            JSONObject JSONObjectParameter = jsonObject.getJSONObject("bringData");
                            CacheUtil.savePrefs(App.getInstance(), "sourceType", JSONObjectParameter.getString("sourceType"));
                            CacheUtil.savePrefs(App.getInstance(), "sourceParameter", JSONObjectParameter.getString("sourceParameter"));
                        } else if (str.contains("shareCode")) {
                            JSONObject jsonObject = new JSONObject(str);
                            JSONObject JSONObjectParameter = jsonObject.getJSONObject("bringData");
                            CacheUtil.savePrefs(App.getInstance(), "shareCode", JSONObjectParameter.getString("shareCode"));
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_main;
    }

    @Override
    protected void init(View view) {

        if (!NetworkUtil.isNetworkAvailable(this)) {
            ToastUtils.show("当前网络不可用，请检查后重试！");
            findViewById(R.id.iv).setVisibility(View.VISIBLE);
            return;
        }

        if (CacheUtil.loadPrefsBoolean(this, Constant.prefs.KEY_PRIVACY_AGREEMENT, false)) {
            loadRootFragment(R.id.ly_container, new LauncherFragment());
        } else {
            loadRootFragment(R.id.ly_container, new PrivacyEmptyFragment());
        }
//        loadRootFragment(R.id.ly_container, new LauncherFragment());
        /*String registrationID = JPushInterface.getRegistrationID(this);
        Log.d("极光推送registrationID", registrationID);*/
//        JPushInterface.setBadgeNumber(this, 0);
        // bugly区分QA和生产环境
        if (Constant.Env.QA.equals(BuildConfig.FLAVOR)) {
            CrashReport.initCrashReport(this, "2fcd91acd3", true);
        } else {
            CrashReport.initCrashReport(this, "4b4bf6c189", true);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
//        super.onSaveInstanceState(outState);
        // https://blog.csdn.net/sex_34/article/details/50821765
        // 防止 Activity 回收，导致fragment getContext() == null 问题
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null) {
            try {
                Uri uri = intent.getData();
                if (uri != null) {
                    String url = uri.toString();
                    String errCode = uri.getQueryParameter("errCode");
                    String errStr = uri.getQueryParameter("errStr");
                    if ("0000".equals(errCode)) {
                        EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
                    } else if ("1000".equals(errCode)) {
                        EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));
                    }
                }

            } catch (Exception e) {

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

        if (!newIntent && !TextUtils.isEmpty(data) && data.contains("n_extras")) {
            CacheUtil.savePrefs(App.getInstance(), "com.yijiago.jiguang.data", data);
        }


        if (!StringUtil.isEmpty(data) && data.startsWith("lianshenghlb://cn.walmart.app") && data.contains("=") && data.split("=").length > 0) {
            CacheUtil.savePrefs(App.getInstance(), "shareCode", data.split("=")[1]);
        }

        Log.v("jiguangdata", "data==" + data);

        if (!TextUtils.isEmpty(data) && newIntent && data.contains("n_extras")) {
            final ISupportFragment topFragment = getTopFragment();
            BaseFragment baseFragment = (BaseFragment) topFragment;
            JiGuangJumpHelper jiGuangJumpHelper = new JiGuangJumpHelper(baseFragment);
            jiGuangJumpHelper.linkJump(data);
        }

        handlePush();
    }

    @SuppressLint("LogNotTimber")
    private void handlePush() {
        String payload = getIntent().getStringExtra(PushAction.PUSH_DATA_KEY);
        if (!TextUtils.isEmpty(payload)) {
            Log.d("MainActivity", "PUSH MSG ====> main activity receive: " + payload);

            final String taskId = getIntent().getStringExtra(PushAction.PUSH_ONLINE_TASK_ID_KEY);
            final String messageId = getIntent().getStringExtra(PushAction.PUSH_ONLINE_MSG_ID_KEY);

            EventBus.getDefault().postSticky(new PushEvent(payload, taskId, messageId));

            int badgeNum = CacheUtil.loadPrefsInt(this, Constant.prefs.KEY_APP_BADGENUM, 0);
            if (badgeNum > 0) {
                badgeNum -= 1;
                CacheUtil.savePrefs(this, Constant.prefs.KEY_APP_BADGENUM, badgeNum);
                PushManager.getInstance().setBadgeNum(this, badgeNum);
            }
        }
    }

    private List<String> mCurrentSelectedPath = new ArrayList<>();//图片集合
    private List<Uri> mCurrentSelecteduri = new ArrayList<>();//图片集合

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data == null || data.getExtras() == null) {
            return;
        }
        if (requestCode == Constant.CHOOSE_REQUEST) {
            ImageLocalMedia imageLocalMedia = new ImageLocalMedia(true);
            List<LocalMedia> localList = new ArrayList<>();
            mCurrentSelectedPath = Matisse.obtainPathResult(data);
            mCurrentSelecteduri = Matisse.obtainResult(data);
            Log.d("====回掉==", "=222=" + mCurrentSelecteduri.size());
            for (Uri uripath : mCurrentSelecteduri) {
                LocalMedia localMedia = new LocalMedia();
                localMedia.setUriPath(uripath);
                localMedia.setPath(uripath.getPath());
                localList.add(localMedia);
            }
            imageLocalMedia.setSelectList(localList);
            EventBus.getDefault().post(imageLocalMedia);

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

    @Override
    protected void onResume() {
        super.onResume();
        //云闪付结果
        ResultInfo resultInfo = Utils.getResultInfo();
        if (resultInfo != null) {
            String respCode = resultInfo.getRespCode();//0000成功，其他失败
            if ("0000".equals(respCode)) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_SUCCESS));
            } else if ("9802".equals(respCode)) {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_CANCEL));//取消支付，中途退出
            } else {
                EventBus.getDefault().post(new PayEvent(this, PayEvent.TYPE_PAY_FAIL));
            }
        }
    }

    //解决点击EditText以外收起键盘问题
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        KeyboardUtils.dispatchTouchHideKeyboard(this, ev);
        return super.dispatchTouchEvent(ev);
    }


    private void initLaunchType() {

        Intent intent = getIntent();
        if (intent != null && intent.getAction() != null && "android.intent.action.VIEW".equals(intent.getAction()) &&
                intent.getData() != null && intent.getData().getScheme() != null) {
            // 应用是被浏览器拉起的
            ApplicationLifecycleListener.from = BuriedPointConstant.deeplink;
        } else {
            // 可能是从桌面等其他方式启动的
            ApplicationLifecycleListener.from = BuriedPointConstant.desktop;

        }
    }

}