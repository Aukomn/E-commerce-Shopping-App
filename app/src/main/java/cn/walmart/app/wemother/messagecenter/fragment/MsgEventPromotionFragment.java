package cn.walmart.app.wemother.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemother.messagecenter.adapter.MessageNotifyAdapter;
import cn.walmart.app.wemhome.MessageNotifyBaseFragment;

/**
 * 活动促销
 * 页面逻辑：
 *
 * 1、通过给基类的类型，判断接口拉取活动促销数据
 * 2、加载活动促销的布局
 * 3、item类型，在适配器中判断加载item布局
 */
public class MsgEventPromotionFragment extends MessageNotifyBaseFragment {

    public static MsgEventPromotionFragment newInstance() {
        return new MsgEventPromotionFragment();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.message_center_event_promotion;
    }

    @Override
    public int getItemType() {
        return MessageNotifyAdapter.ITEM_EVENT_PROMOTION;
    }

    @Override
    public int getCategoryType() {
        //0:交易物流，1：账户通知   2：活动促销  3：通知消息
        return TYPE_EVENT_PROMOTION;
    }
}
