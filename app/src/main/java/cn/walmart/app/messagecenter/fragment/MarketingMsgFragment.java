package cn.walmart.app.messagecenter.fragment;

import cn.walmart.app.R;
import cn.walmart.app.messagecenter.model.entity.OrderSectionEntity;

/**
 * @author j0d0pdy
 */
public class MarketingMsgFragment extends BaseMsgFragment {
    @Override
    protected String getPageTitle() {
        return getString(R.string.marketing_activity);
    }

    @Override
    protected int getMsgType() {
        return 3;
    }

    @Override
    protected void onClickMsg(OrderSectionEntity item) {

    }
}
