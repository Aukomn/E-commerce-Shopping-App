package cn.walmart.app.wemhome;

import android.os.Bundle;
import android.util.Log;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemother.MyCouponFragment;
import cn.walmart.app.wemother.messagecenter.adapter.AccountMsgAdapter;
import cn.walmart.app.wemother.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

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
        return PrivateMsgType.ACCOUNT.value;
    }

    @Override
    protected String getTip() {
        return getString(R.string.no_discount);
    }

    @Override
    protected int getEmptyIconRes() {
        return R.drawable.icon_empty_account_msg;
    }

    @Override
    protected BaseQuickAdapter<OrderSectionEntity, BaseViewHolder> createAdapter() {
        return new AccountMsgAdapter();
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
        path.path= BuriedPointConstantPath.acountMessage; // 页面主路径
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
        path.path= BuriedPointConstantPath.acountMessage; // 页面主路径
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
        Log.d("===pageType==","=="+item.t.pageType);
        switch (item.t.pageType) {
            case 15:
            case 16:
            case 17:
                // 去首页
                popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                break;

            case 1:
            case 2:
            case 3:
            case 4:
            case 8:
                // 去个人中心
                popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_MINE));
                break;

            case 20:
                start(new MyCouponFragment());
                break;
        }
    }
}
