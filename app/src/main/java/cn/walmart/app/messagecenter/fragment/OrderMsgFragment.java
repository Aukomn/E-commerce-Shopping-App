package cn.walmart.app.messagecenter.fragment;

import android.text.TextUtils;
import android.util.Log;

import cn.walmart.app.R;
import cn.walmart.app.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.order.platform.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.utils.ToastUtil;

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
    protected int getEmptyIconRes() {
        return R.drawable.icon_empty_account_msg_list;
    }

    @Override
    protected void onClickMsg(OrderSectionEntity item) {
        switch (item.t.pageType) {
            // 去订单详情
            case 7:
            case 9:
            case 10:
            case 11:
            case 12:
                if (TextUtils.isEmpty(item.t.appUrl)) {
                    ToastUtil.alertCenter(requireContext(), "订单信息错误");
                    return;
                }

                String[] orderData = item.t.appUrl.split("=");
                if (orderData.length != 2) {
                    ToastUtil.alertCenter(requireContext(), "订单信息错误");
                    return;
                }

                String orderId = orderData[1];
                if (TextUtils.isEmpty(orderId)) {
                    ToastUtil.alertCenter(requireContext(), "订单信息错误");
                    return;
                }

                start(PlatformOrderDetailFragment.newInstance(orderId, false));
                break;
            case 13:
            case 14:
                String[] orderData2 = item.t.appUrl.split("=");

                String orderId2 = orderData2[1];
                if (TextUtils.isEmpty(orderId2)) {
                    ToastUtil.alertCenter(requireContext(), "订单信息错误");
                    return;
                }
                Log.d("====orderId2==","=="+orderId2);
                start(AfterSaleDetailsFragment.newInstance(orderId2+""));
                break;
        }
    }
}
