package com.yijiago.ecstore.utils;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.JiGuangMsgBean;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.coupon.fragment.GetCouponFragment;
import com.yijiago.ecstore.coupon.fragment.MyCouponFragment;
import com.yijiago.ecstore.event.TabBarEvent;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.messagecenter.fragment.MessageCenterFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsSearchFragment;
import com.yijiago.ecstore.order.aftersales.fragment.RefundDetailFragment;
import com.yijiago.ecstore.order.myorder.fragment.OrderFragment;
import com.yijiago.ecstore.order.paybill.fragment.PayBillOrderDetailFragment;
import com.yijiago.ecstore.order.platform.fragment.PlatformOrderDetailFragment;
import com.yijiago.ecstore.order.service.fragment.ServiceOrderDetailFragment;
import com.yijiago.ecstore.pay.fragment.PaymentFragment;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.cate.fragment.PlatformClassificationContainerFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.membercode.fragment.MemberCodeFragment;
import com.yijiago.ecstore.platform.search.fragment.NewPlatformSearchResultFragment;
import com.yijiago.ecstore.seckill.fragment.SeckillFragment;

import org.greenrobot.eventbus.EventBus;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class JiGuangJumpHelper {

    private BaseFragment mFragment;

    public JiGuangJumpHelper(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void linkJump(String data) {

        JiGuangMsgBean jiGuangMsgBean = JsonHelper.parseJson2Obj(data, JiGuangMsgBean.class);
        String extra = jiGuangMsgBean.getN_extras().getExtra();
        String appUrl = "";
        String mark = "";
        JiGuangMsgBean.extraBean extraBean = null;
        if (!TextUtils.isEmpty(extra)) {
            extraBean = JsonHelper.parseJson2Obj(extra, JiGuangMsgBean.extraBean.class);
            appUrl = extraBean.getAppUrl();
            mark = extraBean.getMark();
        }
        if (TextUtils.isEmpty(appUrl)) {
            mFragment.start(new MessageCenterFragment(), SupportFragment.SINGLETASK);
            return;
        }

        linkJump(appUrl, mark);

    }

    public void linkJump(String appUrl, String mark) {
        if (appUrl.equals("COUPON_EXPIRY") || appUrl.equals("SEND_COUPON")) {//我的优惠券
            mFragment.start(new MyCouponFragment());
        } else if (appUrl.equals("ASSETS_ALTERATION")) {//个人中心
            mFragment.popTo(MainFragment.class, false);
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_MINE));
        } else if (appUrl.equals("DO_ORDER_POINT") || appUrl.equals("FALLBACK_INTEGRAL")) {//订单列表
            if(!(mFragment instanceof PaymentFragment)){
                mFragment.start(new OrderFragment());
            }
        } else if (appUrl.equals("BRANDMANU_DESPATCH") || appUrl.equals("SEND_ORDER_SIGN")
                || appUrl.equals("PICKUP_PACKAGE_NOTIFY") || appUrl.equals("SEND_SERVICE_ORDER_EXPIRE_TIME")
                || appUrl.equals("ORDER_TO_PAID")) {//订单详情
            if (!TextUtils.isEmpty(mark)) {
                getGoodList(mark);
            }
        } else if (appUrl.equals("PRODUCT_RETURN_SUC")) {//退款详情
            if (!TextUtils.isEmpty(mark)) {
                mFragment.start(RefundDetailFragment.newInstance(mark));
            }
        } else if (appUrl.equals("SEND_HERMES_START_CAPTAIN")) {//团期商品列表
            if (!TextUtils.isEmpty(mark)) {
                mFragment.start(PeriodAllGoodsFragment.newInstance(mark, 1));
            }
        }
    }

    /**
     * 订单详情接口调用
     */
    @SuppressLint("CheckResult")
    private void getGoodList(String orderCode) {
        Map<String, Object> options = new HashMap<>();
        options.put("flag", "fdpimcsr");
        options.put("orderCode", orderCode);
        options.put("platformId", 3);

        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getProductOperateType() != null) {
                        int operateType = result.getProductOperateType().getOperateType();
                        String iconText = result.getProductOperateType().getIconText();
                        //跳转订单详情
                        // 0：到家商家1：实物类商家2：跨境购商家3：服务类商家4：全平台
                        switch (operateType) {
                            case 0:
                            case 1:
                            case 2:
                            case 4:
                                mFragment.start(PlatformOrderDetailFragment.newInstance(orderCode, false));
                                break;
                            case 3:
                                if ("买单".equals(iconText)) {
                                    mFragment.start(PayBillOrderDetailFragment.newInstance(orderCode));
                                } else {
                                    mFragment.start(ServiceOrderDetailFragment.newInstance(orderCode));
                                }
                                break;
                        }
                    }

                }, throwable -> {
                });
    }

}
