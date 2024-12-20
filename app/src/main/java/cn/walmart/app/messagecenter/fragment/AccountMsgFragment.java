package cn.walmart.app.messagecenter.fragment;

import android.util.Log;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.R;
import cn.walmart.app.coupon.fragment.MyCouponFragment;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.messagecenter.adapter.AccountMsgAdapter;
import cn.walmart.app.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.platform.MainFragment;

/**
 * @author j0d0pdy
 */
public class AccountMsgFragment extends BaseMsgFragment {

    @Override
    protected String getPageTitle() {
        return getString(R.string.my_account);
    }

    @Override
    protected int getMsgType() {
        return PrivateMsgType.ACCOUNT.value;
    }

    @Override
    protected String getTip() {
        return getString(R.string.no_discount);
    }

    @Override
    protected int getEmptyIconRes() {
        return R.drawable.icon_empty_account_msg;
    }

    @Override
    protected BaseQuickAdapter<OrderSectionEntity, BaseViewHolder> createAdapter() {
        return new AccountMsgAdapter();
    }

    @Override
    protected void onClickMsg(OrderSectionEntity item) {
        Log.d("===pageType==","=="+item.t.pageType);
        switch (item.t.pageType) {
            case 15:
            case 16:
            case 17:
                // 去首页
                popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                break;

            case 1:
            case 2:
            case 3:
            case 4:
            case 8:
                // 去个人中心
                popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_MINE));
                break;

            case 20:
                start(new MyCouponFragment());
                break;
        }
    }
}
