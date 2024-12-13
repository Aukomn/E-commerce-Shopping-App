package cn.walmart.app.platform.about.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;


import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.event.PictureEntityEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.SharedPreferencesUtils;

public class ChoiceUseHeadIconFragment extends BaseFragment {
    @BindView(R.id.default_avatar)
    RelativeLayout defaultAvatar;
    @BindView(R.id.boy_rl_ava)
    RelativeLayout boyRlAva;
    @BindView(R.id.girl_rl_ava)
    RelativeLayout girlRlAva;
    @BindView(R.id.tv_persion_picture_head_btn)
    TextView tvPersionPictureHeadBtn;
    @BindView(R.id.iv_default_choice_head_icon)
    ImageView ivDefaultChoiceHeadIcon;
    @BindView(R.id.iv_choice_boy_head_icon)
    ImageView ivChoiceBoyHeadIcon;
    @BindView(R.id.iv_choice_girl_head_icon)
    ImageView ivChoiceGirlHeadIcon;
    private boolean isChoiceDefaultIcon;

    private boolean isChoiceBodyIcon;
    private boolean isChoiceGirlIcon;
    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_persion_picture_update_info;
    }

    private void initInfo() {

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initInfo();
    }

    @SuppressLint("CheckResult")
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.status_bar)
                .init();
        int type =  SharedPreferencesUtils.getInt(getContext(),"headImageType",0);
        switch (type){
            case 0:
            case 2:
                ivDefaultChoiceHeadIcon.setVisibility(View.VISIBLE);
                break;
            case 3:
                ivChoiceBoyHeadIcon.setVisibility(View.VISIBLE);
                break;
            case 4:
                ivChoiceGirlHeadIcon.setVisibility(View.VISIBLE);
                break;
        }
    }

    @OnClick({R.id.iv_goback, R.id.default_avatar, R.id.boy_rl_ava, R.id.girl_rl_ava,R.id.tv_persion_picture_head_btn})
    public void onViewClicked(View view) {
        int i = 0;
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.default_avatar:
                i++;
                  if(i % 2 == 0){
                     isChoiceDefaultIcon = false;
                  }else{
                      isChoiceDefaultIcon = true;
                      ivDefaultChoiceHeadIcon.setVisibility(View.VISIBLE);
                  }
                isChoiceBodyIcon  = false;
                isChoiceGirlIcon = false;
                ivChoiceBoyHeadIcon.setVisibility(View.GONE);
                ivChoiceGirlHeadIcon.setVisibility(View.GONE);
                break;
            case R.id.boy_rl_ava:
                i++;
                if(i % 2 == 0){
                    isChoiceBodyIcon = false;
                }else{
                    isChoiceBodyIcon = true;
                    ivChoiceBoyHeadIcon.setVisibility(View.VISIBLE);
                }
                isChoiceDefaultIcon  = false;
                isChoiceGirlIcon = false;
                ivDefaultChoiceHeadIcon.setVisibility(View.GONE);
                ivChoiceGirlHeadIcon.setVisibility(View.GONE);
                break;
            case R.id.girl_rl_ava:
                i++;
                if(i % 2 == 0){
                    isChoiceGirlIcon = false;
                }else{
                    isChoiceGirlIcon = true;
                    ivChoiceGirlHeadIcon.setVisibility(View.VISIBLE);
                }
                isChoiceBodyIcon = false;
                isChoiceDefaultIcon = false;
                ivDefaultChoiceHeadIcon.setVisibility(View.GONE);
                ivChoiceBoyHeadIcon.setVisibility(View.GONE);
                break;
            case R.id.tv_persion_picture_head_btn:
                int choiceNumFlag = R.mipmap.default_avatar_icon;
                int type = 0;
                if(isChoiceDefaultIcon){
                    choiceNumFlag = R.mipmap.default_avatar_icon;
                    EventBus.getDefault().post(new PictureEntityEvent(this,2,null));
                    type = 2;
                }
                if(isChoiceBodyIcon){
                    choiceNumFlag = R.mipmap.boy_avatar;
                    EventBus.getDefault().post(new PictureEntityEvent(this,3,null));
                    type = 3;
                }
                if(isChoiceGirlIcon){
                    choiceNumFlag = R.mipmap.girl_avatar;
                    EventBus.getDefault().post(new PictureEntityEvent(this,4,null));
                    type = 4;
                }
                //todo: 保存用户修改的头像，应该调用接口保存，暂时使用本地头像
                if(AccountHelper.getInstance().getUserInfo() != null){
                    AccountHelper.getInstance().getUserInfo().getData().getUserInfo().setHeadPicUrl(""+choiceNumFlag);
                }
                SharedPreferencesUtils.saveInt(getContext(),"headImageType",type);
                pop();
                break;
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
            }
        }
    }

}

