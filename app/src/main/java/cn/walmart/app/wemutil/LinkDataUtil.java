package cn.walmart.app.wemutil;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;

import androidx.lifecycle.ViewModelProvider;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemcategory.CategoryBackFragment;
import cn.walmart.app.wemhome.HomeContainerFragment;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemhome.MsgCentreFragment;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.SignEntry;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemmodel.viewmodel.PrivacyViewModel;
import cn.walmart.app.wemorder.allorder.fragment.OrderFragment;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemother.login.fragment.LoginBaseActivity;
import cn.walmart.app.wemother.search.fragment.SearchAllFragment;
import cn.walmart.app.wemusercenter.MoneyCardFragment;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.RefBean;
import cn.walmart.app.wemwidget.dialog.PrivacyBigRoundDialog;

/**
 * link跳转动作处理(全局通用)
 */
public class LinkDataUtil {

    private static boolean requireUpdate;

    public static void setLinkClick(BaseFragment mFragment, LinkBean bean) {
        if (bean == null || bean.getType() == null) return;
        //1:外链 2商品详情 3:搜索 4:站内页 5:搜索 6:营销页 7: null 8：加车商品
        switch (bean.getType()) {
            case "1"://外链
                String data = bean.getData();
                if (!TextUtils.isEmpty(data)) {
                    //                String data = "https://h5-qa-happ.walmartmobile.cn/index.html#/pages/activity/lucky-turntable?hermesId=2412080000062741&storeIds=2410170000000004&positioner=2410170000000004-1-0";
                    if (data.contains("/pages/activity/lucky-turntable")) { //大转盘，特殊处理
                        if (AccountHelper.getInstance().isLogin()) {
                            String url = data+"&ut=" + AccountHelper.getInstance().getToken() + "&positioner=" + ShareInfo.getInstance().getPositioner();
                            showBigRound(url, mFragment);
                        } else {
                            goToLogin();
                        }
                    } else {
                        mFragment.start(H5WebFragment.getInstance(data));
                    }
                }
                break;
            case "2"://商品详情
                List<RefBean> ref = bean.getRef();
                if (ref != null && ref.size() > 0) {
                    long mpId = ref.get(0).getMpId();
                    //跳转
//                mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(mpId)));
                    GoodsDetailFragment.startFragment(mFragment, String.valueOf(mpId));
                }
                break;
            case "3"://搜索(关键字)
                String key = bean.getData();
                mFragment.start(SearchAllFragment.newInstance(key));
                break;
            case "4"://站内页
                startToAppPage(mFragment, bean);
                break;
            case "5"://搜索(类目)
//                mFragment.popTo(MainFragment.class, false);
//                EventBus.getDefault().post(new TabBarEvent()
//                        .setPageType(TabBarEvent.PAGE_HOME)
//                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
//                        .setIndex(MainFragment.TAB_INDEX_DISCOVER));
                List<RefBean> categoryRef = bean.getRef();
                if (categoryRef != null && categoryRef.size() > 0) {
//                    CategoryEvent categoryEvent = new CategoryEvent();
                    String categoryCode = categoryRef.get(0).getCategoryCode();
//                    categoryEvent.setCategoryId(categoryCode);
//                    EventBus.getDefault().post(categoryEvent);
                    mFragment.start(CategoryBackFragment.newInstance(true, categoryCode));
                }


                break;
            case "6"://营销页
                //营销页标题，用接口返回的
                String pageId = "";
                if (bean.getRef() != null && !bean.getRef().isEmpty() && !TextUtils.isEmpty(bean.getRef().get(0).getId())) {
                    pageId = bean.getRef().get(0).getId();
                }
                if (TextUtils.isEmpty(pageId)) {
                    mFragment.showToast("pageId为空");
                    return;
                }
                mFragment.start(HomeContainerFragment.newInstance(pageId));
                break;
            case "7"://任务组（不清楚是什么）
                break;
            case "8"://加车动作
                if (AccountHelper.getInstance().isLogin()) {
                    if (bean.getRef() != null && bean.getRef().size() > 0) {
                        long mpId1 = bean.getRef().get(0).getMpId();
                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                        widgetsGoodsCommonsHelper.addCartNew(String.valueOf(mpId1), null);
                    }
                } else {
                    goToLogin();
                }
                break;
            default:
                mFragment.showToast("不知道的跳转类型");
                break;

        }
    }


    private static void startToAppPage(BaseFragment mFragment, LinkBean bean) {
        String pageName = bean.getData();
        switch (pageName) {
            case "首页":
                mFragment.popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_HOME));
                break;
            case "分类":
                mFragment.popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_DISCOVER));
                break;
            case "购物车":
                AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                    mFragment.popTo(MainFragment.class, false);
                    EventBus.getDefault().post(new TabBarEvent()
                            .setPageType(TabBarEvent.PAGE_HOME)
                            .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                            .setIndex(MainFragment.TAB_INDEX_CART));
                });
                break;
            case "个人中心":
                mFragment.popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_MINE));
                break;
            case "消息":
                AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                    mFragment.start(new MsgCentreFragment());
                });
                break;
            case "登录":
                if (AccountHelper.getInstance().isLogin()) {
                    mFragment.showToast("您已登录");
                } else {
                    goToLogin();
                }
                break;
            case "社区":

                break;
            case "社区团购":

                break;
            case "积分商城首页":

                break;
            case "我的订单":
                mFragment.start(OrderFragment.newInstance(OrderFragment.TYPE_ALL, false, false,"个人中心"));
                break;
            case "我的钱包":
                mFragment.start(new MoneyCardFragment());
                break;
        }
    }

    /**
     * 跳转登录页面
     */
    public static void goToLogin() {
        // 暂时使用 Activity 跳转（Fragment）
        final Activity activity = App.getInstance().getTopActivity();
        //防止连点两次登录
        if (activity instanceof LoginBaseActivity) {
            return;
        }
        //一键登录
        if (activity != null) {
            activity.startActivity(new Intent(activity, LoginActivity.class));
        }
    }

    private static PrivacyViewModel viewModel;

    private static void showBigRound(String data, BaseFragment fragment) {
        if (viewModel == null) {
            viewModel = new ViewModelProvider(fragment).get(PrivacyViewModel.class);
            viewModel.bigRoundLiveData.observe(fragment.getViewLifecycleOwner(), pair -> {
                String url = pair.first;
                List<EntryTerm> entryTerms = pair.second;
                if (entryTerms == null || entryTerms.size() == 0) {
                    fragment.start(H5WebFragment.getInstance(url));
                } else {
                    requireUpdate = false;
                    for (EntryTerm entryTerm : entryTerms) {
                        if (entryTerm.isRequireUpdate()) {
                            requireUpdate = true;
                            break;
                        }
                    }
                    if (!requireUpdate) {
                        fragment.start(H5WebFragment.getInstance(url));
                    } else {
                        PrivacyBigRoundDialog dialog = PrivacyBigRoundDialog.instance(fragment.getContext().getString(R.string.choujiang_xieyi), entryTerms);
                        dialog.setOnConfirmListener(agree -> {
                            if (agree) {
                                final String json = CacheUtil.loadPrefsString(fragment.getContext(), "big_round_entry_protocol", null);
                                final List<SignEntry> entries = new Gson().fromJson(json, new TypeToken<List<SignEntry>>() {
                                }.getType());
                                if (entries != null) {
                                    viewModel.signEntry(fragment, entries);
                                }
                                fragment.start(H5WebFragment.getInstance(url));
                            }
                            dialog.dismiss();
                        });
                        assert fragment.getFragmentManager() != null;
                        dialog.show(fragment.getFragmentManager(), PrivacyBigRoundDialog.class.getName());
                    }

                }
            });
        }
        viewModel.getBigRoundPrivacy(fragment,data);

    }

    public static String getLinkPagePath(LinkBean bean){
        String path = "";
        switch (bean.getType()){
            case "1":
                String data = bean.getData();
                if (!TextUtils.isEmpty(data)) {
                    if (data.contains("/pages/activity/lucky-turntable")) {
                        path = BuriedPointConstantPath.bigwheel;
                    }
                }
                break;
            case "2":
                path = BuriedPointConstantPath.goodsDetail;
                break;
            case "3":
                path = BuriedPointConstantPath.searchResult;
                break;
            case "4":
                switch (bean.getData()){
                    case "首页":
                        path = BuriedPointConstantPath.homePage;
                        break;
                    case "分类":
                        path = BuriedPointConstantPath.classification;
                        break;
                    case "购物车":
                        path = BuriedPointConstantPath.cart;
                        break;
                    case "个人中心":
                        path = BuriedPointConstantPath.userCenter;
                        break;
                    case "消息":
                        path = BuriedPointConstantPath.messageCenter;
                        break;
                    case "登录":
                        path = BuriedPointConstantPath.app_launch;
                        break;
                    case "我的订单":
                        path = BuriedPointConstantPath.orderList;
                        break;
                    case "我的钱包":
                        path = BuriedPointConstantPath.moneySavingCard;
                        break;
                }
                break;
            case "5":
                path = BuriedPointConstantPath.classification;
                break;
            case "6":
                path = BuriedPointConstantPath.decorate;
                break;
        }
        return path;
    }
    public static String getLinkPageId(LinkBean bean){
        String id = "";
        switch (bean.getType()){
            case "1":
                String data = bean.getData();
                if (!TextUtils.isEmpty(data)) {
                    if (data.contains("/pages/activity/lucky-turntable")) {
                        int hermesIdIndex = data.indexOf("hermesId=");
                        if (hermesIdIndex > 0){
                            String hermesIdStr = data.substring(hermesIdIndex+9);
                            if (hermesIdStr.contains("&")){
                                id = hermesIdStr.substring(0,hermesIdStr.indexOf("&"));
                            }else {
                                id = hermesIdStr;
                            }
                        }
                    }
                }
                break;
            case "2":
                List<RefBean> ref = bean.getRef();
                if (ref != null && ref.size() > 0) {
                    long mpId = ref.get(0).getMpId();
                    id = String.valueOf(mpId);
                }
                break;
            case "5":
                List<RefBean> categoryRef = bean.getRef();
                if (categoryRef != null && categoryRef.size() > 0) {
                    String categoryCode = categoryRef.get(0).getCategoryCode();
                    id = categoryCode;
                }
                break;
            case "6":
                String pageId = "";
                if (bean.getRef() != null && !bean.getRef().isEmpty() && !TextUtils.isEmpty(bean.getRef().get(0).getId())) {
                    pageId = bean.getRef().get(0).getId();
                }
                id = pageId;
                break;
            case "8":
                if (bean.getRef() != null && bean.getRef().size() > 0) {
                    long mpId1 = bean.getRef().get(0).getMpId();
                    id = String.valueOf(mpId1);
                }
                break;
        }
        return id;
    }

}
