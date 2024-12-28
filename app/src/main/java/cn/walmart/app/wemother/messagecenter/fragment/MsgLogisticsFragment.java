package cn.walmart.app.wemother.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemother.messagecenter.adapter.MessageNotifyAdapter;
import cn.walmart.app.wemhome.MessageNotifyBaseFragment;

/**
 * 交易物流
 *
 * 1、通过给基类的类型，判断接口拉取交易物流数据
 * 2、加载交易物流的布局
 * 3、item类型，在适配器中判断加载item布局
 */
public class MsgLogisticsFragment extends MessageNotifyBaseFragment {

    public static MsgLogisticsFragment newInstance() {
        return new MsgLogisticsFragment();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.message_center_logistics;
    }

    @Override
    public int getItemType() {
        return MessageNotifyAdapter.ITEM_MSG_LOGISTICS;
    }

    @Override
    public int getCategoryType() {
        //0:交易物流，1：账户通知  2：活动促销    3：通知消息
        return TYPE_MSG_LOGISTICS;
    }
}
