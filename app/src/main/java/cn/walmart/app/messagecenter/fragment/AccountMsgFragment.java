package cn.walmart.app.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.messagecenter.model.entity.OrderSectionEntity;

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
        return 2;
    }

    @Override
    protected void onClickMsg(OrderSectionEntity item) {

    }
}
