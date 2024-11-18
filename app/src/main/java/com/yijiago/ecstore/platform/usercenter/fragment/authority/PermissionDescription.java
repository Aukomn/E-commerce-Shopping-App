package com.yijiago.ecstore.platform.usercenter.fragment.authority;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.OpenSuperVipFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.SecurityCenterFragment;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

public class PermissionDescription extends BaseFragment {

    private static final String EXTRA_TYPE = "type";
    int type;

    public static PermissionDescription newInstance(int type) {
        PermissionDescription fragment = new PermissionDescription();
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_TYPE, type);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.recycler_why)
    RecyclerView recycler_why;

    @BindView(R.id.tv_why)
    TextView tv_why;

    @BindView(R.id.tv_title)
    TextView tv_title;
    List<String> stringListWhy = new ArrayList<>();

    int interestsIndex = 1;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_permission_description;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f6f6)
                .init();
    }

    @OnClick({R.id.tv_privacy_permissions, R.id.iv_goback})
    void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_privacy_permissions:
                start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_11));
                break;
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        type = getArguments().getInt(EXTRA_TYPE);

        switch (type) {
            case 1:
                tv_title.setText("麦克风");
                tv_why.setText("为什么需要获取我的麦克风？");
                stringListWhy.add("1.为实现语音搜索商品或购物，需要您主动开启麦克风，以便我们识别您的购物需求；");
                stringListWhy.add("2.为响应您的客服或售后需求，需要您主动开启麦克风，以实现与人工客服联系或客服机器人的语音交互；");
                stringListWhy.add("我们承诺只在为您提供服务所必要的场景中申请获取您设备的麦克风权限。" +
                        "在您同意开启麦克风权限后，只有您主动点击本客户端内麦克风图标或者选择录制视频时，" +
                        "本客户端才会通过麦克风功能获取语音信息。");
                break;
            case 2:
                tv_title.setText("相册");
                tv_why.setText("为什么需要获取我的相册？");
                stringListWhy.add("我们访问您的相册可以帮助您实现您手机中的照片、图片或视频的取用和上传，便于您进行更换头像、发表评论/分享或与客服沟通时证明您所遇到的问题");
                break;
            case 3:
                tv_title.setText("相机");
                tv_why.setText("为什么需要获取我的相机？");
                stringListWhy.add("我们访问您的相机是为了使您可以使用摄像头进行扫码、拍摄，用于登录或购物、扫红包、直接拍摄并上传图片用于评价或相应分享以及特定场景下经您授权的人脸识别等您明确知悉的场景");
                break;
            case 4:
                tv_title.setText("通讯录");
                tv_why.setText("为什么需要获取我的通讯录？");
                stringListWhy.add("我们访问您的通讯录是为了方便您在购物时更加便利的取用您的联系人的信息，无需重复填写其他联系人信息");
                break;
            case 5:
                tv_title.setText("位置信息");
                tv_why.setText("为什么需要获取我的位置信息？");
                stringListWhy.add("我们访问您的位置信息，根据您的位置信息为您提供更契合您需求的页面展示和产品服务，向您推荐精准的导购内容（例如向您推送附近的优惠）");
                break;


        }
        recycler_why.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_why.setAdapter(new ExplainListItemAdapter(stringListWhy));
    }

    public class ExplainListItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public ExplainListItemAdapter(@Nullable List<String> data) {
            super(R.layout.permission_description_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.interests_text, item);
        }
    }

    public class ExplainListNumItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public ExplainListNumItemAdapter(@Nullable List<String> data) {
            super(R.layout.permission_description_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.num, interestsIndex + ".")
                    .setText(R.id.interests_text, item);
            interestsIndex++;
        }
    }

}
