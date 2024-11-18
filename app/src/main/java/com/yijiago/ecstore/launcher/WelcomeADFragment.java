package com.yijiago.ecstore.launcher;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.launcher.bean.ADInfoPhp;
import com.yijiago.ecstore.login.fragment.SplashCountDownTimerButton;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;

import butterknife.BindView;
import butterknife.OnClick;

public class WelcomeADFragment extends BaseFragment {
    @BindView(R.id.ly_splash_banner)
    ImageView ly_splash_banner;
    @BindView(R.id.count_down_text)
    SplashCountDownTimerButton countDownTimerButton;
    @BindView(R.id.tv_experience)
    ImageView mImmediateExperienceTV;
    private ADInfoPhp adInfo;
    private boolean isClickAdBack = false;

    public WelcomeADFragment(ADInfoPhp welcomeAdInfo) {
        this.adInfo = welcomeAdInfo;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_welcome;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        handleData();
    }

    private void handleData() {
        try {
            Glide.with(getContext()).load(adInfo.getModuleList().get(0).getTemplateVariable().getPicUrl()).into(ly_splash_banner);
        } catch (Exception e) {
            e.printStackTrace();
            startWithPop(new MainFragment());
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        try {
            countDownTimerButton.setStartTimerFlag(false);
            countDownTimerButton.startTimer(adInfo.getModuleList().get(0).getTemplateVariable().getAdDowntime().getDownTime() * 1000L, adInfo.getModuleList().get(0).getTemplateVariable().getAdDowntime().getSkipTime() * 1000L);
            countDownTimerButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startWithPop(new MainFragment());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        if (isClickAdBack) {
            startWithPop(new MainFragment());
        }
    }

    @OnClick({R.id.ly_splash_banner, R.id.tv_experience})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_experience:
                try {
                    isClickAdBack = true;
                    WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(this);
                    if (adInfo.getModuleList().get(0).getTemplateVariable().getLink() != null & !TextUtils.isEmpty(adInfo.getModuleList().get(0).getTemplateVariable().getLink().getType())) {
                        if (countDownTimerButton != null) {
                            countDownTimerButton.stopTimer(false);
                            widgetsSkipHelper.skipFragment(adInfo.getModuleList().get(0).getTemplateVariable().getLink());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case R.id.ly_splash_banner:
                /*if (countDownTimerButton != null) {
                    countDownTimerButton.stopTimer(false);
                }
                startWithPop(new MainFragment());*/
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }
}
