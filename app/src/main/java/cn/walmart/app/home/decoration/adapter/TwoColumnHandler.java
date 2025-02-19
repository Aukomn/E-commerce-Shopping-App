package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TWO_COLUMN;
import static cn.walmart.app.wemutil.AppCommonValueUtils.userIsLoginClick;

import android.text.TextUtils;

import com.chad.library.adapter4.BaseQuickAdapter;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.home.decoration.DecorationViewModel;
import cn.walmart.app.home.decoration.listener.AdapterViewAttachedToWindow;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.wemhome.bean.MainNavAdapterBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.GoodsListItemBean;

public class TwoColumnHandler {

    private final DecorationService decorationService;

    private TwoColumnAdapter serviceAdapter;
    private final BaseFragment mFragment;
    private final DecorationViewModel mViewModel;

    public TwoColumnHandler(BaseFragment fragment, DecorationViewModel viewModel, DecorationService decorationService) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;
        this.decorationService = decorationService;
    }

    public BaseQuickAdapter<?, ?> build() {
        serviceAdapter = new TwoColumnAdapter(SERVICE_TWO_COLUMN.getItemType());
        serviceAdapter.setAttachListener((bean, position) -> {
            if (bean instanceof GoodsListItemBean){
                IOThreadUtil.runIOThread(() -> addPoint("view", position, (GoodsListItemBean)bean));
            }
        });
        serviceAdapter.addOnItemChildClickListener(R.id.llGoodsItemView, (baseQuickAdapter, view, i) -> {
            GoodsListItemBean bean = serviceAdapter.getItem(i);
            IOThreadUtil.runIOThread(() -> addPoint("tap", i, bean));
            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
            widgetsGoodsCommonsHelper.clickItem(String.valueOf(bean.getId()));
        });
        serviceAdapter.addOnItemChildClickListener(R.id.ivAddBtn, (baseQuickAdapter, view, i) -> {
            GoodsListItemBean bean = serviceAdapter.getItem(i);
            if (bean.getStockNum() > 0) {
                if (userIsLoginClick()) {
                    IOThreadUtil.runIOThread(() -> addPoint("add", i, bean));
                    int[] rlAddLocation = new int[2];
                    view.getLocationOnScreen(rlAddLocation);
                    mViewModel.addProductToCart(decorationService, i, ShareInfo.getInstance().getPositioner(), String.valueOf(bean.getId()), bean.isShowNewCustomer() ? 8 : 0, rlAddLocation);
                }
            }
        });
        return serviceAdapter;
    }

    /**
     * 添加埋点--点击--推荐商品
     */
    private void addPoint(String type, int index, GoodsListItemBean bean) {
        if (bean == null) {
            return;
        }
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_recommend_goods);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_recommend_goods);
        paramExt.setComponent_index(bean.getIndex() + 1);
        paramExt.setComponent_title(bean.getTitle());
        if (!TextUtils.isEmpty(bean.getTabsTitle())) {
            paramExt.setTab_1(bean.getTabsTitle());
        }
        if (bean.getTabsIndex() > 0) {
            paramExt.setTab_1_index(bean.getTabsIndex());
        }
        paramExt.setUpc(bean.getCode());
        paramExt.setUpc_name(bean.getFirstName());
        paramExt.setUpc_index((index + 1) + "");
        int upcType = 1;//上架
        if (bean.getStockNum() == 0) {
            upcType = 3;//售罄
        } else if (bean.getStockNum() < 0) {
            upcType = 4;//超配
        }
        paramExt.setUpc_type(upcType);//售卖状态
        paramExt.setUpc_biztype(bean.getDeliveryType() + "");
        paramExt.setSpu_id(bean.getSpuId());
        paramExt.setSpu_name(bean.getSpuName());
        if (bean.getStrikePrice() > 0) {
            paramExt.setOriginal_price(bean.getStrikePrice());
        }
        if (bean.getPrice() > 0) {
            paramExt.setCurrent_price(bean.getPrice());
        }
        if (bean.getRecommendService() != null) {
            RecommendService rs = new RecommendService();
            rs.setRequest_id(bean.getRecommendService().getRequestId());
            rs.setTrace_id(bean.getRecommendService().getTraceId());
            rs.setAlg_id(bean.getRecommendService().getAlgId());
            paramExt.setRecommend_service(rs);
        }

        String eventType = "";
        String eventName = "";
        if ("tap".equals(type)) {
            eventType = "trigger_sku_component";
            eventName = "tap_sku_card";
        } else if ("add".equals(type)) {
            eventType = "add_to_cart";
            eventName = "add_to_cart";
        } else {
            eventType = "expose_sku_component";
            eventName = "view_sku_card";
        }
        Path path = new Path();
        if ("FloorDcFragment".equals(mFragment.getClass().getSimpleName())) {
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.home.FloorDcFragment";
            path.referPageUrl = "cn.walmart.app.home.HomeDcFragment";
        } else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.home.HomeDcFragment";
        }
        BuriedPointUtil.getInstance().addPoint(eventType, eventName,
                paramExt, path);
    }

}
