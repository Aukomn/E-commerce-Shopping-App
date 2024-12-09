package cn.walmart.app.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.timber.TimerWidget;

import java.util.List;

import static cn.walmart.app.utils.DateUtil.DateFormatYMdHms;

//首页挂件--倒计时
public class CountDownProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    public CountDownProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.COUNT_DOWN;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_count_down;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();

        LinearLayout ly_item = helper.getView(R.id.ly_item);

        TimerWidget mPaymentTimeoutLy = helper.getView(R.id.ly_active_timer);
        List<Long> countDownUse = templateVariableBean.getCountDownUse();
        if(countDownUse != null && countDownUse.size() == 2){
            String currentTime = DateUtil.getCurrentTime(DateFormatYMdHms);
            long timestamp = DateUtil.timestampFromTime(currentTime, DateFormatYMdHms);
            final long countdownTimestamp = countDownUse.get(1) - timestamp;
            mPaymentTimeoutLy.start(countdownTimestamp);
            //在倒计时为0时，需要隐藏倒计时挂件
            ViewGroup.LayoutParams layoutParams = ly_item.getLayoutParams();
            /*if (countdownTimestamp <= 0){
                //隐藏item要把高度宽度设为0；
                ly_item.setVisibility(View.GONE);
                layoutParams.height = 0;
                layoutParams.width = 0;
                ly_item.setLayoutParams(layoutParams);
                return;
            }else {
                //显示item要重新设置高度宽度；
                ly_item.setVisibility(View.VISIBLE);
                layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
                ly_item.setLayoutParams(layoutParams);
            }*/
        }

        helper.setText(R.id.tv_title, templateVariableBean.getDesc());

        if(!StringUtil.isEmpty(templateVariableBean.getBackgroundImg())){
            Glide.with(mFragment).asBitmap().load(module.getTemplateVariable().getBackgroundImg()).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    Drawable drawable = new BitmapDrawable(resource);
                    ly_item.setBackground(drawable);
                }
            });
        }else {
            if(!StringUtil.isEmpty(templateVariableBean.getComponentBgColor())){
                ly_item.setBackgroundColor(Color.parseColor(templateVariableBean.getComponentBgColor()));
            }
        }

        //文案字体颜色
        String descColor = templateVariableBean.getDescColor();
        //提示文字颜色
        String tipColor = templateVariableBean.getTipColor();
        //提示符号颜色
        String symboColor = templateVariableBean.getSymboColor();
        //倒计时背景颜色
        String stylebgColor = templateVariableBean.getStylebgColor();
        //文字颜色
        String styleColor = templateVariableBean.getStyleColor();

        if(!StringUtil.isEmpty(descColor)){
            TextView tv_title = helper.getView(R.id.tv_title);
            tv_title.setTextColor(Color.parseColor(descColor));
        }
        if(!StringUtil.isEmpty(tipColor)){
            TextView tv_tip = helper.getView(R.id.tv_tip);
            tv_tip.setTextColor(Color.parseColor(tipColor));
        }

        mPaymentTimeoutLy.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                .setSuffixTextColor(!StringUtil.isEmpty(symboColor) ? Color.parseColor(symboColor) : Color.parseColor("#ffffff"))
                .setTimeTextColor(!StringUtil.isEmpty(styleColor) ? Color.parseColor(styleColor) : Color.parseColor("#FF4050"))
                .setDayTextColor(!StringUtil.isEmpty(styleColor) ? Color.parseColor(styleColor) : Color.parseColor("#FF4050"))
                .setBackgroundInfo(new TimerWidget.DynamicConfig.BackgroundInfo().setColor(
                        !StringUtil.isEmpty(stylebgColor) ? Color.parseColor(stylebgColor) : Color.parseColor("#ffffff")
                ))
                .build());

        //跳转
        helper.setOnClickListener(R.id.ly_item, view -> {
            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
            //widgetsSkipHelper.skipFragment(templateVariableBean.getLink());

            LinkBean link = templateVariableBean.getLink();
            LinkDataUtil.setLinkClick(mFragment,link);
        });

    }

}