package com.yijiago.ecstore.messagecenter.activity;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.sobot.chat.SobotUIConfig;
import com.sobot.chat.ZCSobotApi;
import com.sobot.chat.api.model.Information;
import com.sobot.chat.conversation.SobotChatFragment;
import com.sobot.chat.listener.SobotFunctionClickListener;
import com.sobot.chat.listener.SobotFunctionType;
import com.sobot.chat.listener.SobotPlusMenuListener;
import com.sobot.chat.utils.ToastUtil;
import com.sobot.chat.utils.ZhiChiConstant;
import com.sobot.chat.widget.SobotWebview;
import com.sobot.chat.widget.kpswitch.view.ChattingPanelUploadView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.activity.BaseActivity;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.popup.PermissionExplainPopup;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.popup.ServiceGoodsOrderPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.LogUtils;

import java.io.PipedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import pub.devrel.easypermissions.EasyPermissions;

/**
 * 平台客服中心
 *
 * 主要逻辑：
 * 1、接入智齿俩天的SobotChatFragment
 * 2、通过FragmentManager绑定SobotChatFragment到当前页面中
 * 3、通过Information设置智齿需要的数据
 * 注意：
 * 需要在application中初始化智齿
 */
public class CustomerServiceActivity extends BaseActivity {

    private static final String ACTION_ORDER = "action_order";
    private static final String ACTION_GOODS = "action_goods";

    /**
     * 创建类
     */
    public static Intent newInstance(Activity activity) {
        return new Intent(activity, CustomerServiceActivity.class);
    }

    /**
     * 初始化布局
     */
    @Override
    protected int getLayoutId() {
        return R.layout.activity_customer_service;
    }

    @Override
    protected void init(View view) {
        changeStatusBarTextImgColor(true);
        addFragment();
        initListener();
        //customMenu();
    }

    /**
     * 添加fragment
     */
    private void addFragment() {
        Bundle informationBundle = new Bundle();
        informationBundle.putSerializable(ZhiChiConstant.SOBOT_BUNDLE_INFO, getInformation());
        SobotChatFragment fragment = SobotChatFragment.newInstance(informationBundle);
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction transaction = fm.beginTransaction();
        // containerId 为 ViewGroup 的 resId
        transaction.replace(R.id.fl_container, fragment);
        try {
            transaction.commitAllowingStateLoss();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 初始化监听
     */
    public void initListener() {
        ZCSobotApi.setFunctionClickListener(new SobotFunctionClickListener() {
            @Override
            public void onClickFunction(Context context, SobotFunctionType functionType) {
                //1:留言返回,2:会话页面返回,3:帮助中心返回,4:电商消息中心页面返回,5:电话联系客服
                LogUtils.i("zm123", "onClickFunction==>" + functionType.toString());
                if (functionType == SobotFunctionType.ZC_ChatPhoneCustomerService) {
                    //电话联系
                    confirmPhoneService();
                }
            }
        });
    }

    /**
     * 自定义菜单
     * SobotPlusEntity为自定义菜单实体类
     */
    public void customMenu() {
        //添加扩展菜单数据
        /*
         *      @param iconResId 菜单图标 drawableId
         *      @param name      菜单名称
         *      @param action    菜单动作 当点击按钮时会将对应action返回给callback
         *                       以此作为依据，判断用户点击了哪个按钮
         */
        ArrayList<ChattingPanelUploadView.SobotPlusEntity> objects = new ArrayList<>();
        objects.add(new ChattingPanelUploadView.SobotPlusEntity(R.mipmap.sobot_camera_picture_order, "订单", ACTION_ORDER));
        objects.add(new ChattingPanelUploadView.SobotPlusEntity(R.mipmap.sobot_camera_picture_goods, "商品", ACTION_GOODS));
        //添加数据
        SobotUIConfig.pulsMenu.menus = objects;
        //设置回调
        SobotUIConfig.pulsMenu.sSobotPlusMenuListener = new SobotPlusMenuListener() {
            @Override
            public void onClick(View view, String action) {
                //action与实体类中的action对应
                ServiceGoodsOrderPopup popup = new ServiceGoodsOrderPopup(CustomerServiceActivity.this, ACTION_GOODS.equals(action) ? 2 : 0);
                popup.showDialog(getSupportFragmentManager());
            }
        };
    }

    /**
     * 界面设置状态栏字体颜色
     */
    public void changeStatusBarTextImgColor(boolean isBlack) {
        if (isBlack) {
            //设置状态栏黑色字体
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        } else {
            //恢复状态栏白色字体
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    /**
     * 获取Information数据
     */
    private Information getInformation() {
        Information info = new Information();
        //自定义用户料
        Map<String, String> customInfo = new HashMap<>();
        final String token = AccountHelper.getInstance().getToken();
        customInfo.put("ut",token);
        info.setParams(customInfo);
        // appkey 必填
        info.setApp_key(Constant.SobotApi.APP_KEY);
        info.setService_mode(Constant.SobotApi.SERVICE_MODE);

        //是否使用语音功能 true使用 false不使用   默认为true
        info.setUseVoice(false);
        //隐藏留言功能 true 隐藏,false 显示,默认false
        info.setHideMenuLeave(true);
        //隐藏评价功能 true 隐藏,false 显示,默认false
        info.setHideMenuSatisfaction(true);
        //隐藏图片功能 true 隐藏,false 显示,默认false
        info.setHideMenuPicture(false);
        //隐藏视频功能 true 隐藏,false 显示,默认false
        info.setHideMenuVedio(true);
        //隐藏文件功能 true 隐藏,false 显示,默认false
        info.setHideMenuFile(true);
        //隐藏拍摄功能 true 隐藏,false 显示,默认false
        info.setHideMenuCamera(false);
        //点击返回时是否弹出弹窗(您是否结束会话？)
        info.setShowLeftBackPop(true);
        //导航栏左侧点击返回时是否弹出满意度评价。true弹出,false不弹;默认false
        info.setShowSatisfaction(true);

        //预设技能组编号
        info.setGroupid(Constant.SobotApi.GROUP_ID);
        //预设技能组名称，选填
        info.setGroup_name(Constant.SobotApi.GROUP_NAME);
        return info;
    }

    /**
     * 电话联系
     */
    private void confirmPhoneService() {
        final PromptPopup promptPopup = new PromptPopup(this);
        promptPopup.setCustomView(R.layout.customer_service_phone_layout)
                .setConfirmText("拨打")
                .setCancelText("否")
                .withConfirmClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        String[] permissions = neededPermissions();
                        if (!EasyPermissions.hasPermissions(CustomerServiceActivity.this, permissions)) {
                            permissionExplainPopup = new PermissionExplainPopup(CustomerServiceActivity.this);
                            permissionExplainPopup.setContent("拨打电话权限使用说明：\n用于打电话给客服").showPopupWindow();
                        }

                        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                                .with(v, "权限被拒绝，请授权后使用")
                                .withOpenSettingsButton(R.string.str_opening)
                                .build();
                        //联系客服电话
                        Dexter.withActivity(CustomerServiceActivity.this)
                                .withPermission(Manifest.permission.CALL_PHONE)
                                .withListener(new CompositePermissionListener(new BasePermissionListener() {
                                    @Override
                                    public void onPermissionGranted(PermissionGrantedResponse response) {
                                        super.onPermissionGranted(response);
                                        if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                                            permissionExplainPopup.dismiss();
                                        }
                                        AppUtil.makeSafePhoneCall(CustomerServiceActivity.this, "400-079-2999");
                                    }
                                    @Override
                                    public void onPermissionDenied(PermissionDeniedResponse response) {
                                        super.onPermissionDenied(response);
                                        if(permissionExplainPopup != null && permissionExplainPopup.isShowing()){
                                            permissionExplainPopup.dismiss();
                                        }
                                    }
                                }))
                                .check();
                    }
                }, true)
                .showPopupWindow();
    }

    private String[] neededPermissions() {
        return new String[]{Manifest.permission.CALL_PHONE};
    }

    PermissionExplainPopup permissionExplainPopup;
}