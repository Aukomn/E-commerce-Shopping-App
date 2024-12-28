package cn.walmart.app.wemother.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemother.messagecenter.adapter.MessageNotifyAdapter;
import cn.walmart.app.wemhome.MessageNotifyBaseFragment;

/**
 * 通知消息
 *
 * 1、通过给基类的类型，判断接口拉取通知消息数据
 * 2、加载通知消息的布局
 * 3、item类型，在适配器中判断加载item布局
 */
public class MsgNotificationFragment extends MessageNotifyBaseFragment {

    public static MsgNotificationFragment newInstance() {
        return new MsgNotificationFragment();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.message_center_msg_notification;
    }

    @Override
    public int getItemType() {
        return MessageNotifyAdapter.ITEM_NOTIFY_MESSAGE;
    }

    @Override
    public int getCategoryType() {
        //0:交易物流，1：账户通知 2：活动促销 3：通知消息
        return TYPE_NOTIFY_MESSAGE;
    }
}
