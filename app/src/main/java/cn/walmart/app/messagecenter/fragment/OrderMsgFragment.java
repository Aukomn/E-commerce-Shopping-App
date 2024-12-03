package cn.walmart.app.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.messagecenter.PrivateMsgType;
import cn.walmart.app.messagecenter.model.entity.OrderSectionEntity;

/**
 * @author j0d0pdy
 */
public class OrderMsgFragment extends BaseMsgFragment {

    @Override
    protected String getPageTitle() {
        return getString(R.string.msg_of_order);
    }

    @Override
    protected int getMsgType() {
        return PrivateMsgType.ORDER.value;
    }

    @Override
    protected String getTip() {
        return getString(R.string.no_order_msg);
    }

    @Override
    protected void onClickMsg(OrderSectionEntity item) {

    }
}
