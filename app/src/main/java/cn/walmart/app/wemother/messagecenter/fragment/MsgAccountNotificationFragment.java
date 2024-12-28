package cn.walmart.app.wemother.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemother.messagecenter.adapter.MessageNotifyAdapter;
import cn.walmart.app.wemhome.MessageNotifyBaseFragment;

/**
 * 账户通知消息
 *
 * 页面逻辑：
 * 1、通过给基类的类型，判断接口拉取账户通知消息
 * 2、加载账号通知的布局
 * 3、item类型，在适配器中判断加载item布局
 */
public class MsgAccountNotificationFragment extends MessageNotifyBaseFragment {

    public static MsgAccountNotificationFragment newInstance() {
        return new MsgAccountNotificationFragment();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.message_center_account_notification;
    }

    @Override
    public int getItemType() {
        return MessageNotifyAdapter.ITEM_ACCOUNT_NOTIFY;
    }

    @Override
    public int getCategoryType() {
        //0:交易物流，1：账户通知  2：活动促销  3：通知消息
        return TYPE_ACCOUNT_NOTIFY;
    }
}
