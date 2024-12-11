package cn.walmart.app.push;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.util.Log;

import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.base.App;
import cn.walmart.app.coupon.fragment.MyCouponFragment;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.messagecenter.model.entity.MsgItem;
import cn.walmart.app.order.platform.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.utils.ToastUtil;
import me.yokeyword.fragmentation.SupportActivity;

/**
 * @author j0d0pdy
 */
@SuppressLint("LogNotTimber")
public final class PushAction {
    private static final Gson GSON = new Gson();

    public static void onReceiveMsg(String payload, SupportActivity activity) {
        Log.d("PUSH MSG", "payload = " + payload);
        if (TextUtils.isEmpty(payload)) {
            return;
        }

        try {
            MsgItem msgItem = GSON.fromJson(payload, MsgItem.class);
            switch (msgItem.pageType) {
                // 去个人中心
                case 1:
                case 2:
                case 3:
                case 4:
                case 8:
                    activity.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_MINE));
                    break;

                // 去订单详情
                case 7:
                case 9:
                case 10:
                case 11:
                case 12:
                case 13:
                case 14:
                    if (TextUtils.isEmpty(msgItem.appUrl)) {
                        ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                        return;
                    }

                    String[] orderData = msgItem.appUrl.split("=");
                    if (orderData.length != 2) {
                        ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                        return;
                    }

                    String orderId = orderData[1];
                    if (TextUtils.isEmpty(orderId)) {
                        ToastUtil.alertCenter(App.getInstance(), "订单信息错误");
                        return;
                    }

                    activity.start(PlatformOrderDetailFragment.newInstance(orderId, false));
                    break;

                case 15:
                case 16:
                case 17:
                    // 去首页
                    activity.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_HOME));
                    break;

                case 20:
                    activity.start(new MyCouponFragment());
                    break;
            }

        } catch (Exception e) {
            Log.e("PUSH MSG", "parse payload exception:" + e.getMessage());
        }

    }
}
