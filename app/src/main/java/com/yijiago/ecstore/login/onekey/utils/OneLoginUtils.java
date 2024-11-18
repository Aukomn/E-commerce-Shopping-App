package com.yijiago.ecstore.login.onekey.utils;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.geetest.onelogin.OneLoginHelper;
import com.geetest.onelogin.config.AuthRegisterViewConfig;
import com.geetest.onelogin.config.OneLoginThemeConfig;
import com.geetest.onelogin.listener.AbstractOneLoginListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.LoginSuccessEvent;
import com.yijiago.ecstore.event.UserEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.fragment.LoginAllFragment;
import com.yijiago.ecstore.login.fragment.LoginBaseActivity;
import com.yijiago.ecstore.login.fragment.LoginBaseFragment;
import com.yijiago.ecstore.login.fragment.LoginFragment;
import com.yijiago.ecstore.login.fragment.WXLoginItem;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import cn.jpush.android.api.JPushInterface;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * OneLogin 工具类
 * 管理一键登录 SDK 的初始化、预取号/取号，以及通过获取的 token 请求服务端换取手机号
 */
public class OneLoginUtils {

    BaseFragment mFragment;
    private final Handler backHandler;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Activity context;
    private Activity oneLoginActivity;
    private final OneLoginResult oneLoginResult;
    private ProgressDialog progressDialog;
    /**
     * 一键登录取号时是否使用自定义 loading 对话框
     */
    private final boolean useCustomLoading = true;
    /**
     * 为了避免内存泄漏，建议设计为静态内部类
     */
    private final AbstractOneLoginListener oneLoginListener = new AbstractOneLoginListener() {
        /**
         * 拉起授权页、点一键登录取号以及授权页其他用户操作的回调
         * @param jsonObject
         */
        @Override
        public void onResult(final JSONObject jsonObject) {
            Log.i("TAG", "取号结果为：" + jsonObject.toString());
            try {
                int status = jsonObject.getInt("status");
                //status=200 表示取号成功，可携带 process_id、token、authcode 去服务端换取手机号
                if (status == 200) {
                    final String process_id = jsonObject.getString("process_id");
                    final String token = jsonObject.getString("token");
                    /**
                     * authcode值在电信卡通过 token 换取手机号时必要参数，为了避免服务端校验出错，尽量三网都传
                     */
                    final String authCode = jsonObject.optString("authcode");
                    backHandler.post(() -> verify(process_id, token, authCode));
                    return;
                } else {
                    //在页面返回失败的情况下 如果不注重实用返回的监听事件，可以对于返回的事件不进行处理
                    String errorCode = jsonObject.getString("errorCode");
                    if (errorCode.equals("-20301") || errorCode.equals("-20302")) {
                        onVerifyEnd();
                        Log.d("TAG", "用户点击返回键关闭了授权页面");
                        return;
                    }
                    // 用户选择切换账号登录，收到此回调后可关闭授权页，跳转或降级走其他方式登录，或者待用户选择
                    // 重新拉起授权页进行一键登录
                    if (errorCode.equals("-20303")) {
                        Log.d("TAG", "用户点击切换账号");
                    }
                    //其他错误码产生原因与处理方式，请参考部署文档中的错误码说明
                    //Utils.toastMessage(context, "取号失败:" + jsonObject.toString());
                }
            } catch (JSONException e) {
                //Utils.toastMessage(context, "取号失败:" + jsonObject.toString());
            }
            onVerifyEnd();
            OneLoginHelper.with().dismissAuthActivity();
        }

        /**
         * 授权页面点击隐私协议条款的回调
         * 如有需要自定义隐私条款页，可在此回调中跳转到自定义隐私条款页展示隐私条款
         * 自定义隐私条款页参考 setPrivacyLayout 接口说明
         * @param name 隐私条款名字
         * @param url  隐私条款URL
         */
        @Override
        public void onPrivacyClick(String name, String url) {
            Log.d("TAG", "当前点击了隐私条款名为：" + name + "---地址为:" + url);
        }

        /**
         * 授权页点击一键登录按钮的回调
         */
        @Override
        public void onLoginButtonClick() {
            Log.d("TAG", "当前点击了登录按钮");
        }

        /**
         * 授权页点击切换账号按钮的回调
         * 2.1.4 版本新增，同时 onResult 回调中仍然会返回 -20303 返回码的回调结果
         */
        @Override
        public void onSwitchButtonClick() {
            super.onSwitchButtonClick();
            Intent intent = LoginBaseActivity.getIntentWithFragment(context, LoginFragment.class);
            context.startActivity(intent);
        }

        /**
         * 授权页点击标题栏返回按钮或者手机返回键的回调
         * 2.1.4 版本新增，同时 onResult 回调中仍然会返回 -20301 和 -20302 返回码的回调结果
         */
        @Override
        public void onBackButtonClick() {
            super.onBackButtonClick();
        }

        /**
         * 拉起授权页时返回脱敏手机号的回调
         * @param phone 脱敏手机号
         */
        @Override
        public void onRequestTokenSecurityPhone(String phone) {
            super.onRequestTokenSecurityPhone(phone);
        }

        /**
         * 授权页点击一键登录按钮后开始启动 loading 的回调
         * 当用户未集成第三方验证时，onLoginButtonClick 与 onLoginLoading 先后几乎同时发回
         * 当用户集成了第三方验证时，onLoginButtonClick 在点击一键登录时立即发回调，
         *  onLoginLoading 在验证结束后开始取号时发回调
         */
        @Override
        public void onLoginLoading() {
            Log.d("TAG", "开始加载 loading");
            /**
             * 如需自定义对话框式 loading，可在此处开始显示自定义 loading 对话框
             */
//            if (useCustomLoading && oneLoginActivity != null) {
//                progressDialog = ProgressDialog.show(oneLoginActivity, null, "一键登录取号中", true, true);
//            }
        }

        /**
         * 拉起授权页成功时授权页 Activity 创建时的回调
         * @param activity 授权页 Activity 实例
         */
        @Override
        public void onAuthActivityCreate(Activity activity) {
            Log.d("TAG", "当前弹起授权页面:" + activity.getClass().getSimpleName());
            // 如需设置弹框模式背景蒙层透明度，可在此处设置
            //activity.getWindow().setDimAmount(0.8f);

            // 保存当前授权页 Activity 实例，可用于弹出自定义弹框。
            // 如果用授权页之前的 Activity 作为 Context，弹出的对话框会被授权页遮盖
            if (useCustomLoading) {
                oneLoginActivity = activity;
            }
        }

        /**
         * 一键登录授权页跳转第三方登录后的 onActivityResult 回调
         * OneLoginActivity 覆写(Override) 了 onActivityResult 回调，
         *  并通过 onAuthActivityResult 回调透传全部参数
         *
         * @param requestCode 请求码
         * @param resultCode  结果码
         * @param data        返回数据
         */
        @Override
        public void onAuthActivityResult(int requestCode, int resultCode, Intent data) {
            super.onAuthActivityResult(requestCode, resultCode, data);
            // 解析返回参数，处理登录结果
            // 如成功则关闭一键登录授权页，更新登录状态，或者跳转登录成功后的页面
            // 失败时，可继续停留在一键登录授权页面，可继续登录
        }

        /**
         * 点一键登录之前用户可增加一些其他额外的校验功能，防止被异常攻击
         * @return true 接入其他验证, 验证成功结束后调用 requestTokenDelay 启动正常取号
         *         false 默认验证
         */
        @Override
        public boolean onRequestOtherVerify() {
            return super.onRequestOtherVerify();
        }

        /**
         * 用户点击授权页隐私条款项跳转到隐私页显示隐私条款内容，隐私页 Activity 创建时的回调
         * 用户若自定义了隐私页，就不会受到该回调
         * @param activity 隐私条款页 Activity 实例
         */
        @Override
        public void onAuthWebActivityCreate(Activity activity) {
            Log.d("TAG", "当前弹起授权Web页面:" + activity.getClass().getSimpleName());
        }

        /**
         * 授权页隐私栏选择框点击事件回调
         * @param isChecked 选择框当前的选择状态
         */
        @Override
        public void onPrivacyCheckBoxClick(boolean isChecked) {
            Log.d("TAG", "当前点击了CheckBox, CheckBox 选择状态:" + isChecked);
            if(WXItem != null){
                WXItem.setChecked(isChecked);
            }
        }
    };

    public OneLoginUtils(Activity context, OneLoginResult oneLoginResult) {
        this.context = context;
        this.oneLoginResult = oneLoginResult;
        HandlerThread handlerThread = new HandlerThread("oneLogin-demo");
        handlerThread.start();
        backHandler = new Handler(handlerThread.getLooper());
    }

    /**
     * 初始化注册接口
     */
    public static void init(Context context) {
        OneLoginHelper.with()
                //开启日志打印功能，Release 版本可以关闭
                .setLogEnable(true)
                /**
                 * OneLogin 与 OnePass 属于不同的产品，注意产品 APPID 不可混用，请在后台分别申请对用的 APPID
                 */
                .init(context, Constant.sdk.oneKey.APP_ID_OL)
                //新的 init 接口第二个参数支持配置 APP_ID，register 接口无需重复配置，可传空字符串
                .register(null, 8000);
        /**
         * register 方法建议在应用启动或进入登录页的前一个页面、用户登出时时调用
         * 1. 提前注册用于提前预取号，便于快速拉起授权页
         * 2. 用户退出登录后，再次调用重新预取号，方便下次登录能迅速进入授权页
         */
    }

    /**
     * 判断是否有NavigationBar
     *
     * @param activity
     * @return
     */
    public static boolean checkHasNavigationBar(Activity activity) {
        WindowManager windowManager = activity.getWindowManager();
        Display d = windowManager.getDefaultDisplay();

        DisplayMetrics realDisplayMetrics = new DisplayMetrics();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            d.getRealMetrics(realDisplayMetrics);
        }

        int realHeight = realDisplayMetrics.heightPixels;
        int realWidth = realDisplayMetrics.widthPixels;

        DisplayMetrics displayMetrics = new DisplayMetrics();
        d.getMetrics(displayMetrics);

        int displayHeight = displayMetrics.heightPixels;
        int displayWidth = displayMetrics.widthPixels;

        return (realWidth - displayWidth) > 0 || (realHeight - displayHeight) > 0;
    }

    /**
     * 获得NavigationBar的高度
     */
    public static int getNavigationBarHeight(Activity activity) {
        int result = 0;
        Resources resources = activity.getResources();
        int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId > 0 && checkHasNavigationBar(activity)) {
            result = resources.getDimensionPixelSize(resourceId);
        }
        return result;
    }

    /**
     * 配置页面布局(默认竖屏)
     * 注意事项：
     * 1. 配置项的图片，地址都应为`drawable`目录下资源文件名称，支持配置静态 png/jpg 图片，或者带状态选择的 xml 文件
     * 2. OffsetY 与 OffsetY_B 两者必须有一个值为 0,偏移量以不为 0 的方向作为基准。
     * 3. 颜色为int类型
     *
     * @return config
     */
    private OneLoginThemeConfig initConfig() {
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        int width = DensityUtils.px2dip(context, screenWidth);
        int navigationHeight = DensityUtils.px2dip(context, getNavigationBarHeight(context));
        int height = DensityUtils.px2dip(context, screenHeight);
        return new OneLoginThemeConfig.Builder()
                //.setAuthBGImgPath("login_bg")
                .setAuthNavReturnImgView("back_icon_black", 12, 22, false, 20)
                // 一键登录背景支持配置带状态选择器 selector 的 drawable，配合 setLogBtnDisableIfUnChecked 接口可实现登录按钮状态随选择框选中状态切换
                .setLogBtnLayout("login_code_button_light","login_code_button_grey", 279 * width / 375, 40, 173 * height / 667, 0, 0)
                .setLogBtnTextView("本机号码一键登录", 0xFFFFFFFF, 16)
                .setAuthNavTextView("", 0, 0, true, "", 0, 0)
                .setLogBtnLoadingView(useCustomLoading ? "" : "umcsdk_load_dot_white", 20, 20, 12)
                .setLogoImgView("app_icon", 71, 71, false, 80 - navigationHeight, 0, 0)
                .setSwitchView("其他号码登录", 0xFF333333, 16, true, 228 * height / 667, 0, 0)
                .setSwitchViewLayout("shape_login_other_phone", 279 * width / 375, 40 * height / 667)
                .setNumberView(0xFF3D424C, 24, 105 * height / 667, 0, 0)
                .setSloganView(Color.parseColor("#333333"), 10, 135 * height / 667, 0, 0)
                // .setSwitchViewLayout("", switchWidth, 25)
                .setPrivacyLayout(279 * width / 375, 270 * height / 667, 0, 0, true)
                .setPrivacyCheckBox("uncheck_icon", "checked_icon", false, 16, 16)
                .setPrivacyClauseView(0xFFA8A8A8, Color.parseColor("#1F69FF"), 12)
                .setPrivacyClauseViewTypeface(Typeface.defaultFromStyle(Typeface.BOLD), Typeface.defaultFromStyle(Typeface.NORMAL))
                // 预留一组条款，SDK 填充运营商隐私条款http://www.yijiago.com/protocol/privaceProtocol.html
                .setPrivacyClauseTextStrings("未注册手机号登录后将自动生成账号，且代表您已阅读并同意", "用户服务协议", "http://mb2c.yijiago.com/protocol/readPrivacy.html", "",
                        "、", "隐私协议", "http://mb2c.yijiago.com/protocol/privaceProtocol.html", "",
                        "和\n", "", "", "")
                .setPrivacyTextGravity(Gravity.CENTER)
                .setPrivacyAddFrenchQuotes(true)
                .build();
    }

    /**
     * 自定义控件
     * 注意：横屏的自定义控件的边距需要自己再重新按照设计图设计
     * Demo中自定义控件只支持竖屏，横屏的自定义控件需要自己实现
     */
    private void initView() {
        Context newContext;
        if (context == null) {
            newContext = App.getInstance().getApplicationContext();
        } else {
            newContext = context;
        }

        int screenWidth = newContext.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = newContext.getResources().getDisplayMetrics().heightPixels;
        int width = DensityUtils.px2dip(newContext, screenWidth);
        int height = DensityUtils.px2dip(newContext, screenHeight);
        Button mBtn = new Button(newContext);
        mBtn.setText("其他号码登录");
        mBtn.setTextColor(0xff3a404c);
        mBtn.setBackgroundResource(R.drawable.shape_login_other_phone);
        mBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        RelativeLayout.LayoutParams mLayoutParams1 = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        mLayoutParams1.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
        mLayoutParams1.width = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 279 * width / 375, newContext.getResources().getDisplayMetrics());
        mLayoutParams1.height = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 40, newContext.getResources().getDisplayMetrics());
        mLayoutParams1.setMargins(0, DensityUtils.dip2px(newContext, 228 * height / 667), 0, 0);
        mBtn.setLayoutParams(mLayoutParams1);
        OneLoginHelper.with().addOneLoginRegisterViewConfig("other_button", new AuthRegisterViewConfig.Builder()
                .setView(mBtn)
                .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_BODY)
                .setCustomInterface(context1 -> {
                    Intent intent = LoginBaseActivity.getIntentWithFragment(newContext, LoginAllFragment.class);
                    newContext.startActivity(intent);
                })
                .build()
        );

    }

    WXLoginItem WXItem;
    /**
     * 定义的第三方登录设置
     */
    private void initLogin() {
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;
        LayoutInflater inflater1 = LayoutInflater.from(context);
        LinearLayout relativeLayout = (LinearLayout) inflater1.inflate(R.layout.login_wx_item, null);
        LinearLayout.LayoutParams layoutParamsOther = new LinearLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        layoutParamsOther.setMargins(0, 520 * screenHeight / 667, 0, 0);
        relativeLayout.setLayoutParams(layoutParamsOther);
        LinearLayout linearLayout = relativeLayout.findViewById(R.id.ll_root);
        linearLayout.setPadding(0, 0, 0, 0);
        WXItem = relativeLayout.findViewById(R.id.wx_login_item_ly);
        WXItem.setFragment(mFragment);
        WXItem.setOneLogin(true);
        //将监听事件都去掉，交给微信item去登录
        /*relativeLayout.findViewById(R.id.wx_login).setOnClickListener(v -> {
            // 自定义的第三方登录
            // context 为一键登录授权页 的 Context(即 OneLoginActivity 的 Context)，注意判空
            // oneLoginActivity.startActivityForResult(new Intent(oneLoginActivity, ThirdLoginActivity.class), Constants.THIRD_LOGIN_CODE);
        });*/
        /**
         * 添加自定义控件，addOneLoginRegisterViewConfig 调用多次可添加多个自定义控件，用不同的 id 区分
         * 注意添加的控件不要覆盖下面原有的控件，不然可能导致无法点击的问题
         */
        OneLoginHelper.with().addOneLoginRegisterViewConfig("title_button", new AuthRegisterViewConfig.Builder()
                .setView(relativeLayout)
                .setRootViewId(AuthRegisterViewConfig.RootViewId.ROOT_VIEW_ID_BODY)
                /*.setCustomInterface(context -> {
                })*/
                .build()
        );
    }

    /**
     * 取号接口
     * 在这个方法里也可以配置自定义的布局页面
     * 比如    initView() initLogin()
     * 注意:0.8.0之后的版本loading由用户自己控制消失时间
     */
    public void requestToken(BaseFragment fragment) {

        this.mFragment = fragment;
        initView();
        initLogin();
        OneLoginHelper.with().requestToken(initConfig(), oneLoginListener);

        EventBus.getDefault().register(this);
    }

    /**
     * 手机号校验接口 需要网站主配置相关接口进行获取手机号等操作
     * 在这个阶段，也需要调用 OneLoginHelper.with().dismissAuthActivity() 来进行授权页的销毁
     * 注意: 0.8.0 之后的版本 loading 由用户自己控制消失时间
     */
    private void verify(String id, String token, String authCode) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("process_id", id);
            jsonObject.put("token", token);
            jsonObject.put("authcode", authCode);
            //服务器验证
            oneKeyLogin(jsonObject);
            /**
             * 注意，此处的id_2_sign参数是<url>https://onepass.geetest.com/onelogin/result</url>服务端 demo 接口所需要的参数
             * 具体的参数与网站主服务端有关
             */
            jsonObject.put("id_2_sign", Constant.sdk.oneKey.APP_ID_OL);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        //final String result = HttpUtils.requestNetwork("https://onepass.geetest.com/onelogin/result", jsonObject);
        //Log.i("TAG", "校验结果为:" + result);
        mainHandler.post(() -> {
            /**
             * 关闭 loading 动画
             */
            OneLoginHelper.with().stopLoading();

            onVerifyEnd();
        });
    }

    private void oneKeyLogin(JSONObject jsonObject) {
        Log.v("acsds", "jsonObject==" + jsonObject);
        Map<String, Object> options = new HashMap<>();
        try {
            options.put("extra", jsonObject.getString("process_id"));
            options.put("extParams", jsonObject.getString("token"));
            options.put("iv", jsonObject.getString("authcode"));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .oneKeyLogin(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(resultBean -> {
                    AccountHelper.getInstance().login(mFragment, resultBean.getUt());
                    //登录成功，将一键登录页面隐藏
                    onVerifyEnd();
                    onLogin();
                }, throwable -> {
                });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onLoginSuccess(LoginSuccessEvent loginSuccessEvent) {
        BaseFragment fragment = loginSuccessEvent.getBaseFragment();
        //若是LoginBaseFragment发出来的登录成功信息，由LoginFragment去处理
        if (fragment instanceof LoginBaseFragment) {
            return;
        }
        AccountHelper.getInstance().login(mFragment, loginSuccessEvent.getToken());

        onLogin();

    }

    protected void onLogin() {
        EventBus.getDefault().post(new UserEvent(this, UserEvent.TYPE_LOGIN));
        //将一键登录页面隐藏
        bundleAlias();

    }

    public void bundleAlias() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .bundleAlias(JPushInterface.getRegistrationID(mFragment.getActivity()), 1)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(MmsCode -> {
                    if (MmsCode.isSuccessful()) {
                        JPushInterface.setAlias(mFragment.getActivity(), 1, MmsCode.getData());
                    }
                    EventBus.getDefault().unregister(this);
                    OneLoginHelper.with().dismissAuthActivity();
                }, throwable -> {
                    EventBus.getDefault().unregister(this);
                    OneLoginHelper.with().dismissAuthActivity();
                });

    }

    /**
     * 一键登录结束
     */
    private void onVerifyEnd() {
        // 回调发往关联的 Activity，可用于更新登录成功后的用户信息，实现 Activity 的 onActivityResult 效果
        oneLoginResult.onResult();
        if (useCustomLoading) {
            if (progressDialog != null) {
                progressDialog.dismiss();
                progressDialog = null;
            }
            // 注意结束时释放引用，避免内存泄漏
            oneLoginActivity = null;
        }
    }
}
