package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetail;

import org.greenrobot.eventbus.EventBus;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

//到家店铺
public class HomeQuickNavPopup extends BasePopupWindow {

    public interface OnQuickNavListener {
        void doShare();
    }

    public void setOnQuickNavListener(OnQuickNavListener listener) {
        this.mQuickNavListener = listener;
    }

    View mHomeLy;
    View mMineLy;
    View mShareLy;
    OnQuickNavListener mQuickNavListener;

    int goodsType;

    View.OnClickListener mListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_home:
                    doGoHome();
                    break;
                case R.id.ly_mime:
                    doGoMine();
                    break;
                case R.id.ly_share:
                    if (mQuickNavListener != null) {
                        mQuickNavListener.doShare();
                    }
                    break;
            }
            dismiss();
        }
    };

    BaseFragment mFragment;

    public HomeQuickNavPopup(Context context, BaseFragment fragment) {
        super(context);
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);

        this.mFragment = fragment;

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_home_quick_nav);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getScaleAnimation(0f, 1.0f, 0f, 1.0f
                , Animation.RELATIVE_TO_SELF, 0.8f, Animation.RELATIVE_TO_SELF, 0f);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getScaleAnimation(1.0f, 0f, 1.0f, 0f
                , Animation.RELATIVE_TO_SELF, 0.8f, Animation.RELATIVE_TO_SELF, 0f);
    }

    private void initView() {

        mHomeLy = findViewById(R.id.ly_home);
        mHomeLy.setOnClickListener(mListener);

        mMineLy = findViewById(R.id.ly_mime);
        mMineLy.setOnClickListener(mListener);

        mShareLy = findViewById(R.id.ly_share);
        mShareLy.setOnClickListener(mListener);
    }

    private void doGoHome() {
        if (goodsType == GoodsDetail.ItemBean.TYPE_MARKETS) {
            mFragment.popTo(CmsFormatFragment.class, false);
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_MARKETS)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(CmsFormatFragment.TAB_INDEX_HOME));
        } else {
            mFragment.popTo(MainFragment.class, false);
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_HOME));
        }
    }

    private void doGoMine() {
        mFragment.popTo(MainFragment.class, false);
        EventBus.getDefault().post(new TabBarEvent()
                .setPageType(TabBarEvent.PAGE_HOME)
                .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                .setIndex(MainFragment.TAB_INDEX_MINE));
    }

}
