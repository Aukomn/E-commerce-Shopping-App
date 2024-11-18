package com.yijiago.ecstore.popup;

import android.content.Context;
import android.content.Intent;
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

import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * 快速功能导航弹窗
 * 1. 消息中心
 * 2. 首页
 * 3. 搜索
 * 4. 我的易佳
 * 根据不同商品类型提供不同入口，需要设置商品类型
 * 非超市到家实物类商品：消息/首页/搜索/我的易佳，首页按钮点击跳转平台首页
 * 服务类商品：消息/首页/我的易佳，首页按钮点击跳转到平台首页
 */
public class QuickNavPopup extends BasePopupWindow {

    public interface OnQuickNavListener {
        void doGoHome();

        void doGoMine();

        void doGoMessageCenter();

        void doGoMarketsCart();

        void doMarketsContract();
    }

    public static class OnSimpleQuickNavListener implements OnQuickNavListener {
        @Override
        public void doGoHome() {

        }

        @Override
        public void doGoMine() {

        }

        @Override
        public void doGoMessageCenter() {

        }

        @Override
        public void doGoMarketsCart() {

        }

        @Override
        public void doMarketsContract() {

        }
    }

    public void setOnQuickNavListener(OnQuickNavListener listener) {
        this.mQuickNavListener = listener;
    }

    View mMessageLy;
    View mHomeLy;
    View mSearchLy;
    View mMineLy;
    View mMarketsCartLy;
    View mMarketsContractLy;
    OnQuickNavListener mQuickNavListener;

    int goodsType;

    View.OnClickListener mListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_message:

                    if (mQuickNavListener != null) {
                        mQuickNavListener.doGoMessageCenter();
                    } else {
                        doGoMessageCenter();
                    }
                    break;
                case R.id.ly_home:

                    if (mQuickNavListener != null) {
                        mQuickNavListener.doGoHome();
                    } else {
                        doGoHome();
                    }
                    break;
                case R.id.ly_search:
                    //BaseLoginIfNeed.getInstance().startWebPageIfLogin(Constant.web.URL_SEARCH,false,mFragment);
                    /*mFragment.start(new YJGWebFragment.Builder()
                            .setUrl(Constant.web.URL_SEARCH)
                            .build());*/
                    break;
                case R.id.ly_mime:

                    if (mQuickNavListener != null) {
                        mQuickNavListener.doGoMine();
                    } else {
                        doGoMine();
                    }
                    break;
                case R.id.ly_markets_cart:

                    if (mQuickNavListener != null) {
                        mQuickNavListener.doGoMarketsCart();
                    } else {
                        doGoMarketsCart();
                    }
                    break;
                case R.id.ly_markets_contract:

                    if (mQuickNavListener != null) {
                        mQuickNavListener.doMarketsContract();
                    } else {
                        doMarketsContract();
                    }
                    break;
            }
            dismiss();
        }
    };

    BaseFragment mFragment;

    public QuickNavPopup(Context context, BaseFragment fragment) {
        super(context);
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);

        this.mFragment = fragment;

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_quick_nav);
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

    public void setGoodsType(int goodsType) {
        this.goodsType = goodsType;
        final boolean isNormal = goodsType == GoodsDetail.ItemBean.TYPE_NORMAL;
        final boolean isService = goodsType == GoodsDetail.ItemBean.TYPE_SERVICE;
        final boolean isMarkets = goodsType == GoodsDetail.ItemBean.TYPE_MARKETS;

        mSearchLy.setVisibility(isService || isNormal || isMarkets ? View.GONE : View.VISIBLE);
        mMessageLy.setVisibility(!isMarkets ? View.VISIBLE : View.GONE);
        mHomeLy.setVisibility(!isMarkets ? View.VISIBLE : View.GONE);

        mMarketsCartLy.setVisibility(isMarkets ? View.VISIBLE : View.GONE);
        mMarketsContractLy.setVisibility(isMarkets ? View.VISIBLE : View.GONE);
//        mMineLy.setVisibility(isMarkets ? View.VISIBLE : View.GONE);
        if (goodsType == 7) {
            mMessageLy.setVisibility(View.VISIBLE);
            mHomeLy.setVisibility(View.VISIBLE);
            mSearchLy.setVisibility(View.GONE);
            mMineLy.setVisibility(View.VISIBLE);
            mMarketsCartLy.setVisibility(View.GONE);
            mMarketsContractLy.setVisibility(View.GONE);
        }
    }

    public void hideView(int type) {
        switch (type) {
            case 0:
                mMessageLy.setVisibility(View.GONE);
                break;

            case 1:
                mMessageLy.setVisibility(View.GONE);
                mMineLy.setVisibility(View.GONE);
                break;
        }
    }

    private void initView() {
        mMessageLy = findViewById(R.id.ly_message);
        mMessageLy.setOnClickListener(mListener);

        mHomeLy = findViewById(R.id.ly_home);
        mHomeLy.setOnClickListener(mListener);

        mSearchLy = findViewById(R.id.ly_search);
        mSearchLy.setOnClickListener(mListener);

        mMarketsCartLy = findViewById(R.id.ly_markets_cart);
        mMarketsCartLy.setOnClickListener(mListener);

        mMarketsContractLy = findViewById(R.id.ly_markets_contract);
        mMarketsContractLy.setOnClickListener(mListener);

        mMineLy = findViewById(R.id.ly_mime);
        mMineLy.setOnClickListener(mListener);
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

    private void doGoMessageCenter() {
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            //getContext().startActivity(new Intent(getContext(), MessageCenterActivity.class));
        });
    }

    private void doGoMarketsCart() {

    }

    private void doMarketsContract() {

    }


}
