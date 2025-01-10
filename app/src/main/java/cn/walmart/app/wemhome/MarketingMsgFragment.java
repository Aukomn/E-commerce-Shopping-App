package cn.walmart.app.wemhome;

import android.os.Bundle;
import android.util.Log;

import com.google.gson.Gson;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemother.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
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
        path.path= BuriedPointConstantPath.campaignMessage; // 页面主路径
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
        path.path= BuriedPointConstantPath.campaignMessage; // 页面主路径
        path.pageName=getString(R.string.msg_of_order); // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        BuriedPointUtil.getInstance().addPageLeavePoint(path,null);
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
