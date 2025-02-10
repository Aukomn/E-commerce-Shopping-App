package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_NEW_TRY;
import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TWO_COLUMN;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter4.BaseQuickAdapter;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.viewmodel.DecorationViewModel;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemother.login.fragment.LoginBaseActivity;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.GoodsListItemBean;
import cn.walmart.app.wemwidget.LinkBean;

public class TwoColumnHandler {
    private TwoColumnAdapter serviceAdapter;
    private HyperBaseFragment mFragment;
    private DecorationViewModel mViewModel;

    public TwoColumnHandler(HyperBaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;

    }

    public BaseQuickAdapter<?, ?> build() {
        serviceAdapter = new TwoColumnAdapter(SERVICE_TWO_COLUMN.getItemType());
        serviceAdapter.addOnItemChildClickListener(R.id.llGoodsItemView, (baseQuickAdapter, view, i) -> {
            GoodsListItemBean bean = serviceAdapter.getItem(i);
            addPoint("tap",i,bean);
            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
            widgetsGoodsCommonsHelper.clickItem(String.valueOf(bean.getId()));
        });
        serviceAdapter.addOnItemChildClickListener(R.id.ivAddBtn, (baseQuickAdapter, view, i) -> {
            GoodsListItemBean bean = serviceAdapter.getItem(i);
            if (bean.getStockNum() > 0) {
                if (AccountHelper.getInstance().isLogin()) {
                    addPoint("add",i,bean);
                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    int[] rlAddLocation = new int[2];
                    view.getLocationOnScreen(rlAddLocation);
                    widgetsGoodsCommonsHelper.addCartNew(String.valueOf(bean.getId()), rlAddLocation, bean.isShowNewCustomer() ? "1400" : "");
                } else {
                    // 暂时使用 Activity 跳转（Fragment）
                    final Activity activity = App.getInstance().getTopActivity();
                    //防止连点两次登录
                    if (activity instanceof LoginBaseActivity) {
                        return;
                    }
                    if (activity != null) {
                        activity.startActivity(new Intent(activity, LoginActivity.class));
                    }
                }
            }
        });
        return serviceAdapter;
    }

    /**
     * 添加埋点--点击--推荐商品
     */
    private void addPoint(String type, int index, GoodsListItemBean bean){
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_recommend_goods);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_recommend_goods);
        //paramExt.setComponent_index(mPosition+1);
        //paramExt.setComponent_title(componentName);
        paramExt.setUpc(bean.getId()+"");
        paramExt.setUpc_name(bean.getFirstName());
        paramExt.setUpc_index((index+1)+"");
        int upcType = 1;//上架
        if (bean.getStockNum() == 0){
            upcType = 3;//售罄
        }else if (bean.getStockNum() < 0){
            upcType = 4;//超配
        }
        paramExt.setUpc_type(upcType);//售卖状态
        paramExt.setUpc_biztype(bean.getDeliveryType()+"");
        paramExt.setSpu_id(bean.getSpuId());
        paramExt.setSpu_name(bean.getSpuName());
        paramExt.setOriginal_price(bean.getStrikePrice());
        paramExt.setCurrent_price(bean.getPrice());
        if (bean.getRecommendService() != null){
            RecommendService rs = new RecommendService();
            rs.setRequest_id(bean.getRecommendService().getRequestId());
            rs.setTrace_id(bean.getRecommendService().getTraceId());
            rs.setAlg_id(bean.getRecommendService().getAlgId());
            paramExt.setRecommend_service(rs);
        }

        String eventType = "";
        String eventName = "";
        if ("tap".equals(type)){
            eventType = "trigger_sku_component";
            eventName = "tap_sku_card";
        }else if ("add".equals(type)){
            eventType = "add_to_cart";
            eventName = "add_to_cart";
        }else {
            eventType = "expose_sku_component";
            eventName = "view_sku_card";
        }
        Path path = new Path();
        if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
        }else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
        }
        path.pageId = BuriedPointUtil.getInstance().getPageId();
        BuriedPointUtil.getInstance().addPoint(eventType, eventName,
                paramExt,path);
    }

}
