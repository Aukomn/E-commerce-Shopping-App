package cn.walmart.app.wemhome;

import android.util.Log;

import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemother.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.wemwidget.LinkBean;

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
        return PrivateMsgType.MARKETING.value;
    }

    @Override
    protected String getTip() {
        return getString(R.string.no_sales);
    }

    @Override
    protected int getEmptyIconRes() {
        return R.drawable.icon_empty_marketing_msg;
    }

    @Override
    protected void onClickMsg(OrderSectionEntity item) {
        switch (item.t.pageType){
            case 5:
            case 6:
                LinkBean linkBean =new LinkBean();
                String[] orderData2 = item.t.appUrl.split("=");
                Log.d("==appUrl===",item.t.h5Url+"---->"+item.t.appUrl);
                String orderId2 = orderData2[1];
                linkBean.setData(item.t.h5Url+"?hermesId="+orderId2);
                linkBean.setType("1");
                LinkDataUtil.setLinkClick(MarketingMsgFragment.this, linkBean);

                break;
            case 20:
                // 去优惠券
                start(new MyCouponFragment());
                break;
        }

    }
}
