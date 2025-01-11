package cn.walmart.app.wemother.messagecenter.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.fragment.app.FragmentManager;

import com.google.gson.Gson;

import org.json.JSONException;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemother.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.wemorder.order.aftersales.fragment.AfterSaleDetailsFragment;
import cn.walmart.app.wemorder.allorder.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemhome.BaseMsgFragment;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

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
    public void onLazyInitView(Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        upStarEventPoint();
    }
    /**
     * 进入页面上报
     */
    private void upStarEventPoint(){
        if(getPreFragment()!=null){
            referPageUrl=getPreFragment().getClass().getName();
        }
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.orderMessage; // 页面主路径
        path.pageName=getString(R.string.msg_of_order); // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===进入上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true,path,null);
    }
    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }

    private void upEndEventPoint(){

        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.orderMessage; // 页面主路径
        path.pageName=getString(R.string.msg_of_order); // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===离开上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path,null);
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

                start(PlatformOrderDetailFragment.newInstanceMD(orderId, false,BuriedPointConstantPath.orderMessage,"订单信息"));
                break;
            case 13:
            case 14:
                String[] orderData2 = item.t.appUrl.split("=");

                String orderId2 = orderData2[1];
                if (TextUtils.isEmpty(orderId2)) {
                    ToastUtil.alertCenter(requireContext(), "订单信息错误");
                    return;
                }
                start(AfterSaleDetailsFragment.newInstance(orderId2,BuriedPointConstantPath.orderMessage,"订单信息"));
                break;
        }
    }
}
