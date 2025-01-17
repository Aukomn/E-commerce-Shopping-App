package cn.walmart.app.wemhome.provider;

import static cn.walmart.app.wemutil.LinkDataUtil.getLinkValue;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.blankj.utilcode.util.ObjectUtils;
import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.Transformation;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.gson.Gson;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.DisplayWindowBannerDataBean;
import cn.walmart.app.wemhome.bean.MagicCubeDataBean;
import cn.walmart.app.wemhome.bean.MagicCubesBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.BuriedPointEvent;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.RatioImageView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 首页橱窗组件
 */
public class DisplayWindowProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    private final List<Banner> bannerList = new ArrayList<>();
    private Map<Integer,View> childViews = new HashMap<>();
    private ArrayList<MagicCubeDataBean> pointList = new ArrayList<>();
    private int mPosition;
    private String componentName = "橱窗";

    @Override
    public int viewType() {
        return CmsHomeAdapter.DISPLAY_WINDOW;
    }

    @Override
    public int layout() {
        return R.layout.provider_home_display_window;
    }

    public DisplayWindowProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public void convert(@NonNull BaseViewHolderExt holder, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean moduleListBean = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = moduleListBean.getTemplateVariable();
        if (!EventBus.getDefault().isRegistered(this)){
            EventBus.getDefault().register(this);
        }
        if (CmsHomeAdapter.isHttp) {//避免removeItem的时候，接口重复请求
            if (templateVariableBean.getMagicCubes() != null) {
                //int space8 = ScreenUtil.dp2px(16);
                LinearLayout llProvider = holder.getView(R.id.llProvider);
                llProvider.removeAllViews();
                getGoodsData(llProvider, templateVariableBean, moduleListBean.getId(), moduleListBean.getGroupKeys(),position);
            }
        }
    }

    /**
     * 获取橱窗组件的所有商品
     *
     * @param moduleId
     * @param groupKeys
     */
    @SuppressLint("CheckResult")
    private void getGoodsData(LinearLayout llProvider, TemplateVariableBean templateVariableBean, long moduleId, String groupKeys,int position) {
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDisplayWindow(moduleId, positioner, groupKeys, 1, 100)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GoodModuleDataBean.ListObj> list = result.getListObj();
                    //橱窗组件最少要有4个商品，少于4个整个组件不显示
                    if (list != null && list.size() > 3) {
                        getGoodsPrice(llProvider, templateVariableBean, list,position);
                    } else {
                        llProvider.removeAllViews();
                    }
                });
    }

    /**
     * 获取实时价格
     *
     * @param list
     */
    @SuppressLint("CheckResult")
    private void getGoodsPrice(LinearLayout llProvider, TemplateVariableBean templateVariableBean, List<GoodModuleDataBean.ListObj> list,int position) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < list.size(); i++) {
            if (i == list.size() - 1) {
                sb.append(list.get(i).getMpId());
            } else {
                sb.append(list.get(i).getMpId()).append(",");
            }
        }
        if (!sb.toString().isEmpty()) {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getProductPrice(sb.toString(), ShareInfo.getInstance().getAreaCode(),
                            ShareInfo.getInstance().getPositioner())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                            List<CategoryProductsPriceEntity> productsPrice = result.getData();
                            for (GoodModuleDataBean.ListObj obj : list) {//商品列表匹配价格
                                String id = obj.getMpId();
                                for (CategoryProductsPriceEntity entity : productsPrice) {
                                    String id2 = String.valueOf(entity.getMpId());
                                    if (id2.equals(id)) {
                                        double price = getRealPirce(entity.salePriceWithTax, String.valueOf(entity.memberPrice), String.valueOf(entity.hermesPrice));
                                        obj.setPrice(String.valueOf(price));
                                        break;
                                    }
                                }

                            }
                            addView(llProvider, templateVariableBean, list,position);
                        }
                    });
        }
    }

    /**
     * 添加组件
     */
    private void addView(LinearLayout llProvider, TemplateVariableBean templateVariableBean, List<GoodModuleDataBean.ListObj> list,int position) {
        this.bannerList.clear();
        int moduleType = templateVariableBean.getStyle();
        int radiusStyle = templateVariableBean.getRadiusStyle();
        float radius = templateVariableBean.getRadius();
        String pageMargin = templateVariableBean.getPageMargin();
        String marginTop = templateVariableBean.getMarginTop();
        String marginBottom = templateVariableBean.getMarginBottom();
        int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(marginTop)) ? "0" : marginTop);
        int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(marginBottom)) ? "0" : marginBottom);
        llProvider.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
//        int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(pageMargin))? "0":pageMargin);//左右边距
        int bgMarginHor = 16;//左右边距
        //处理数据，分成相应类型的数量
        List<MagicCubesBean> magicCubes = templateVariableBean.getMagicCubes();
        HashMap<Integer, List<GoodModuleDataBean.ListObj>> map = new HashMap<>();
        int index = -1;
        for (GoodModuleDataBean.ListObj obj : list) {
            int i = Integer.parseInt(obj.getIndex());
            if (i == index) {
                map.get(i).add(obj);
            } else {
                List<GoodModuleDataBean.ListObj> listData = new ArrayList<>();
                listData.add(obj);
                map.put(i, listData);
            }
            index = i;
        }
        if (moduleType == 1 && map.size() < 2) {
            //移除橱窗
            llProvider.removeAllViews();
            return;
        }
        if (moduleType == 2 && map.size() < 3) {
            //移除橱窗
            llProvider.removeAllViews();
            return;
        }
        if (moduleType == 3 && map.size() < 4) {
            //移除橱窗
            llProvider.removeAllViews();
            return;
        }
        ArrayList<Integer> mapKeys = new ArrayList<Integer>(map.keySet());
        llProvider.removeAllViews();
        //处理数据，大区，数据必须是双的，每个区必须满足最低商品数量，否则整个橱窗组件不显示
        //动态添加view
        pointList.clear();
        childViews.clear();
        for (int i = 0; i < map.size(); i++) {
            int pageML = 8;
            int pageMR = 8;
            if (i == 0) {
                pageML = bgMarginHor;
            }
            if (i == map.size() - 1) {
                pageMR = bgMarginHor;
            }
            int key = mapKeys.get(i);
            List<GoodModuleDataBean.ListObj> moduleData = map.get(key);
            if (moduleData == null && moduleData.size() == 0) {
                //移除橱窗
                llProvider.removeAllViews();
                return;
            }
            int goodsSize = moduleData.size();
            if (moduleType == 1) {//商品数量必须是双的
                if (goodsSize >= 2) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
                    lp.setMargins(pageML, 0, pageMR, 0);
                    View view = null;
                    if (goodsSize % 2 == 0) {
                        view = setWindowView2(magicCubes.get(i), moduleData, radiusStyle, radius, i);
                    } else {//单数,移除最后一个
                        view = setWindowView2(magicCubes.get(i), moduleData.subList(0, goodsSize - 1), radiusStyle, radius, i);
                    }
                    llProvider.addView(view, lp);
                    if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                        MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                        magic.setIndex(i);
                        pointList.add(magic);
                        childViews.put(i,view);
                    }
                } else {
                    //移除橱窗
                    llProvider.removeAllViews();
                    return;
                }
            } else if (moduleType == 2) {
                if (i == 0 && key == 0) {
                    if (goodsSize >= 2) {
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
                        lp.setMargins(pageML, 0, pageMR, 0);
                        View view = null;
                        if (goodsSize % 2 == 0) {
                            view = setWindowView2(magicCubes.get(i), moduleData, radiusStyle, radius, i);
                        } else {//单数,移除最后一个
                            view = setWindowView2(magicCubes.get(i), moduleData.subList(0, goodsSize - 1), radiusStyle, radius, i);
                        }
                        llProvider.addView(view, lp);
                        if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                            MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                            magic.setIndex(i);
                            pointList.add(magic);
                            childViews.put(i,view);
                        }
                    } else {
                        //移除橱窗
                        llProvider.removeAllViews();
                        return;
                    }
                } else {
                    if (goodsSize > 0) {
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                        lp.setMargins(pageML, 0, pageMR, 0);
                        View view = setWindowView1(magicCubes.get(i), moduleData, radiusStyle, radius, i);
                        llProvider.addView(view, lp);
                        if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                            MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                            magic.setIndex(i);
                            pointList.add(magic);
                            childViews.put(i,view);
                        }
                    } else {
                        //移除橱窗
                        llProvider.removeAllViews();
                        return;
                    }
                }
            } else {
                if (goodsSize > 0) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    lp.setMargins(pageML, 0, pageMR, 0);
                    View view = setWindowView1(magicCubes.get(i), moduleData, radiusStyle, radius, i);
                    llProvider.addView(view, lp);
                    if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                        MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                        magic.setIndex(i);
                        pointList.add(magic);
                        childViews.put(i,view);
                    }
                } else {
                    //移除橱窗
                    llProvider.removeAllViews();
                    return;
                }
            }
        }
        mPosition = position;
        componentName = templateVariableBean.getCustomName();
        for (MagicCubeDataBean magic : pointList){
            View v = childViews.get(magic.getIndex());
            if (v != null){
                int[] location = new int[2];
                v.getLocationOnScreen(location);
                if (location[1]>0 && location[1] < ScreenUtils.getScreenHeight()){
                    addPoint(BuriedPointConstant.type_view, magic.getIndex(), magic.getTitleName(), magic.getLink());
                    childViews.remove(magic.getIndex());
                }
            }
        }
        for (Banner b : bannerList) {
            b.isAutoLoop(true);
            b.start();
        }
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getWindowView(BuriedPointEvent event){
        if (event.pointType == 0){
            for (MagicCubeDataBean magic : pointList){
                View v = childViews.get(magic.getIndex());
                if (v != null){
                    int[] location = new int[2];
                    v.getLocationOnScreen(location);
                    if (location[1]>0 && location[1] < ScreenUtils.getScreenHeight()){
                        addPoint(BuriedPointConstant.type_view, magic.getIndex(), magic.getTitleName(), magic.getLink());
                        childViews.remove(magic.getIndex());
                    }
                }
            }
        }
    }
    /**
     * 添加埋点
     */
    private void addPoint(String type, int index, String title, LinkBean linkBean) {
        ParamExt paramExt = new ParamExt();
        paramExt.setComponent_id(BuriedHomeComponent.module_kitchen);
        paramExt.setComponent_name(BuriedHomeComponent.module_name_kitchen);
        paramExt.setComponent_index(mPosition + 1);
        paramExt.setComponent_title(componentName);
        paramExt.setElement_index(index + 1);
        paramExt.setElement_name(title);
        if (linkBean != null) {
            paramExt.setTarget_path(LinkDataUtil.getLinkPagePath(linkBean));
            paramExt.setTarget_page_id(LinkDataUtil.getLinkValue(linkBean,"hermesId"));
            if ("1".equals(linkBean.getType())){
                ArrayList<ActivityInfo> activityInfos = new ArrayList<>();
                ActivityInfo info = new ActivityInfo();
                info.setActivity_id(getLinkValue(linkBean,"hermesId"));
                info.setActivity_name(getLinkValue(linkBean,"title"));
                info.setActivity_type(getLinkValue(linkBean,"type"));
                activityInfos.add(info);
                paramExt.setActivity_info(activityInfos);
            }
        }


        Path path = new Path();
        if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.HomeContainerFragment";
            path.referPageUrl="cn.walmart.app.wemhome.PlatformHomeFragment";
        }else {
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.PlatformHomeFragment";
        }
        BuriedPointUtil.getInstance().addPoint(type,
                type + "_" + BuriedHomeComponent.module_kitchen,
                paramExt, path);
    }

    /**
     * salePriceWithTax 零售价含税
     * memberPrice 促销价
     * hermesPrice 会员价
     * 展示价格取值公式:min(salePriceWithTax,memberPrice,hermesPrice).
     *
     * @return 最终价格
     */
    private double getRealPirce(double salePriceWithTax, String memberPrice, String hermesPrice) {
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice)) {
            memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice)) {
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if (memberPriceValue == -1 && hermesPriceValue == -1) {
            realPrice = salePriceWithTax;
        } else if (memberPriceValue == -1) {
            realPrice = Math.min(salePriceWithTax, hermesPriceValue);
        } else if (hermesPriceValue == -1) {
            realPrice = Math.min(salePriceWithTax, memberPriceValue);
        } else {
            realPrice = Math.min(salePriceWithTax, Math.min(hermesPriceValue, memberPriceValue));
        }
        return realPrice;
    }

    private View setWindowView1(MagicCubesBean magicCubesBean, List<GoodModuleDataBean.ListObj> list, int radiusStyle, float radius, int index) {
        Gson gson = new Gson();
        Log.e("display", "小的商品数据/n" + gson.toJson(list));
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(mContext).inflate(R.layout.provider_home_display_window1, null);
        MagicCubeDataBean bean = null;
        int moveCount = 1;
        boolean isScroll = true;//是否自动轮播
        if (listBean != null && listBean.size() > 0) {
            CardView cardView = v.findViewById(R.id.cardView);
            if (radiusStyle == 1) {
                cardView.setRadius(0);
            } else {
                cardView.setRadius(ScreenUtils.dp2px(radius));
            }
            ConstraintLayout clCard = v.findViewById(R.id.clCard);
            View bgTop = v.findViewById(R.id.bgTop);
            TextView tvTitle = v.findViewById(R.id.tvName);
            ImageView ivName = v.findViewById(R.id.ivName);
            TextView tvSlogan = v.findViewById(R.id.tvSlogan);
            bean = listBean.get(0);
            isScroll = (bean.getMoveStyle() == 1);
            if (bean.getBgStyle() == 1) {
                int[] colors = new int[]{
                        Color.parseColor(bean.getBgColor()),
                        Color.parseColor("#ffffff")
                };
                GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                bgTop.setBackgroundDrawable(drawable);
            } else {
                setViewBg(clCard, "", bean.getBgImg(), bean.getBgStyle());
            }
            //标题图片和文案同时存在，图片优先
            if (bean.getImg() != null && !bean.getImg().isEmpty()) {
                Transformation<Bitmap> transformation = new RoundedCorners(SizeUtils.dp2px(8));
                ivName.setVisibility(View.VISIBLE);
                tvTitle.setText("");
//                Glide.with(ivName).load(bean.getImg()).into(ivName);
                int width = ivName.getWidth() > 0 ? ivName.getWidth() : ScreenUtils.getScreenWidth() / 4;
                Glide.with(mContext).load(AppCommonValueUtils.smallImageUrl(bean.getImg()))
                        .apply(new RequestOptions()
                                .transform(transformation))
                        .into(ivName);
            } else {
                ivName.setVisibility(View.GONE);
                tvTitle.setText(bean.getTitleName());
                tvTitle.setTextColor(Color.parseColor(bean.getTitleColor()));
            }
            tvSlogan.setText(bean.getSubTitleName());
            tvSlogan.setTextColor(Color.parseColor(bean.getSubTitleNameColor()));
            moveCount = bean.getMoveCount();
        }
        List<GoodModuleDataBean.ListObj> goodList = new ArrayList<>();
        if (list.size() > moveCount) {
            goodList.addAll(list.subList(0, moveCount));
        } else {
            goodList.addAll(list);
        }
        if (goodList != null && goodList.size() > 0) {
            //setTextPrice(tvValue, goodList.get(0).getPrice());
            Banner banner = v.findViewById(R.id.banner);
            banner.setScrollTime(500);
            banner.setDelayTime(2000);
            banner.isAutoLoop(false);
            banner.setUserInputEnabled(false);
            BannerItemAdapter bannerItemAdapter = new BannerItemAdapter(goodList, bean, index);
            banner.setAdapter(bannerItemAdapter);
            if (isScroll) {
                bannerList.add(banner);
            }
        }
        MagicCubeDataBean finalBean = bean;
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (finalBean != null) {
                    addPoint(BuriedPointConstant.type_tap, index, finalBean.getTitleName(), finalBean.getLink());
                    LinkDataUtil.setLinkClick(mFragment, finalBean.getLink());
                }
            }
        });
        return v;
    }

    private View setWindowView2(MagicCubesBean magicCubesBean, List<GoodModuleDataBean.ListObj> list, int radiusStyle, float radius, int index) {
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(mContext).inflate(R.layout.provider_home_display_window2, null);
        MagicCubeDataBean bean = null;
        int moveCount = 2;
        boolean isScroll = true;
        if (listBean != null && listBean.size() > 0) {
            CardView cardView = v.findViewById(R.id.cardView);
            if (radiusStyle == 1) {
                cardView.setRadius(0f);
            } else {
                cardView.setRadius(ScreenUtils.dp2px(radius));
            }
            ConstraintLayout clCard = v.findViewById(R.id.clCard);
            View bgTop = v.findViewById(R.id.bgTop);
            TextView tvTitle = v.findViewById(R.id.tvName);
            ImageView ivName = v.findViewById(R.id.ivName);
            TextView tvSlogan = v.findViewById(R.id.tvSlogan);
            TextView tvTab = v.findViewById(R.id.tvTab);
            View tvTabBg = v.findViewById(R.id.tvTabBg);
            View vTab = v.findViewById(R.id.vTab);
            CardView cardTab = v.findViewById(R.id.cardTab);
            bean = listBean.get(0);
            isScroll = (bean.getMoveStyle() == 1);
            if (bean.getBgStyle() == 1) {
                int[] colors = new int[]{
                        Color.parseColor(bean.getBgColor()),
                        Color.parseColor("#ffffff")
                };
                GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                bgTop.setBackgroundDrawable(drawable);
            } else {
                setViewBg(clCard, "", bean.getBgImg(), bean.getBgStyle());
            }
            //标题图片和文案同时存在，图片优先
            if (bean.getImg() != null && !bean.getImg().isEmpty()) {
                //setViewBg(tvTitle, "", bean.getImg(), 2);
                Transformation<Bitmap> transformation = new RoundedCorners(SizeUtils.dp2px(8));
                ivName.setVisibility(View.VISIBLE);
                tvTitle.setText("");
                int width = ivName.getWidth() > 0 ? ivName.getWidth() : ScreenUtils.getScreenWidth() / 2;
                Glide.with(mContext).load(AppCommonValueUtils.smallImageUrl(bean.getImg()))
                        .apply(new RequestOptions()
                                .transform(transformation))
                        .into(ivName);
//                Glide.with(ivName).load(bean.getImg()).into(ivName);
            } else {
                ivName.setVisibility(View.GONE);
                tvTitle.setText(bean.getTitleName());
                tvTitle.setTextColor(Color.parseColor(bean.getTitleColor()));
            }
            //标题后边的标签
            if (bean.getAirStyle() == 1) {
                vTab.setVisibility(View.GONE);
                if (bean.getAirTitle().isEmpty()) {
                    cardTab.setVisibility(View.GONE);
                } else {
                    cardTab.setVisibility(View.VISIBLE);
                    tvTab.setText(bean.getAirTitle());
                    tvTab.setTextColor(Color.parseColor(bean.getAirTitleColor()));
                    if (bean.getAirColor().contains("linear-gradient")) {
                        Drawable drw = ColorUtil.parseLinearGradient(bean.getAirColor());
                        tvTabBg.setBackgroundDrawable(drw);
                    } else {
                        tvTabBg.setBackgroundColor(Color.parseColor(bean.getAirColor()));
                    }
                }
            } else {
                cardTab.setVisibility(View.GONE);
                if (bean.getAirImg().isEmpty()) {
                    vTab.setVisibility(View.GONE);
                } else {
                    vTab.setVisibility(View.VISIBLE);
                    setViewBg(vTab, "", bean.getAirImg(), 2);
                }
            }

            tvSlogan.setText(bean.getSubTitleName());
            tvSlogan.setTextColor(Color.parseColor(bean.getSubTitleNameColor()));
            moveCount = bean.getMoveCount();

        }
        List<GoodModuleDataBean.ListObj> goodList = new ArrayList<>();
        if (list.size() > moveCount) {
            goodList.addAll(list.subList(0, moveCount));
        } else {
            goodList.addAll(list);
        }
        if (goodList != null && goodList.size() > 0) {
            List<DisplayWindowBannerDataBean> bannerList = new ArrayList<>();
            for (int i = 0; i < goodList.size(); i++) {
                GoodModuleDataBean.ListObj obj = goodList.get(i);
                if (i % 2 == 0) {
                    DisplayWindowBannerDataBean bd = new DisplayWindowBannerDataBean();
                    bd.setPicUrl1(obj.getPicUrl());
                    bd.setPrice1(obj.getPrice());
                    bd.setId1(obj.getMpId());
                    bannerList.add(bd);
                } else {
                    DisplayWindowBannerDataBean bd = bannerList.get(i / 2);
                    bd.setPicUrl2(obj.getPicUrl());
                    bd.setPrice2(obj.getPrice());
                    bd.setId2(obj.getMpId());
                }
            }

            Banner banner = v.findViewById(R.id.banner1);
            banner.setScrollTime(500);
            banner.setDelayTime(2000);
            banner.isAutoLoop(false);
            banner.setUserInputEnabled(false);
            BannerItem2Adapter bannerItemAdapter = new BannerItem2Adapter(bannerList, bean, index);
            banner.setAdapter(bannerItemAdapter);
            if (isScroll) {
                this.bannerList.add(banner);
            }
        }
        MagicCubeDataBean finalBean = bean;
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (finalBean != null) {
                    addPoint(BuriedPointConstant.type_tap, index, finalBean.getTitleName(), finalBean.getLink());
                    LinkDataUtil.setLinkClick(mFragment, finalBean.getLink());
                }
            }
        });
        return v;
    }

    private void setViewBg(View v, String color, String img, int type) {
        if (type == 1) {
            v.setBackgroundColor(Color.parseColor(color));
        } else if (type == 2) {
            Glide.with(mContext)
                    .asDrawable()
                    .load(img)
                    .into(new CustomTarget<Drawable>() {
                        @Override
                        public void onResourceReady(@NonNull Drawable resource,
                                                    @Nullable Transition<? super Drawable> transition) {
                            v.setBackgroundDrawable(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        }
    }

    class BannerItemAdapter extends BannerAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
        private MagicCubeDataBean magicCubeDataBean = null;
        private int index;

        public BannerItemAdapter(List<GoodModuleDataBean.ListObj> list, MagicCubeDataBean magicCubeDataBean, int index) {
            super(list);
            this.magicCubeDataBean = magicCubeDataBean;
            this.index = index;
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext, R.layout.item_banner_display_window, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, GoodModuleDataBean.ListObj data, int position, int size) {
            setTextPrice(holder.getView(R.id.tvValue), data.getPrice());
            RatioImageView imageView = holder.getView(R.id.ivImage);
            Glide.with(mContext).load(AppCommonValueUtils.smallImageUrl(data.getPicUrl())).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(imageView);
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (magicCubeDataBean != null) {
                        addPoint(BuriedPointConstant.type_tap, index, magicCubeDataBean.getTitleName(), magicCubeDataBean.getLink());
                        LinkDataUtil.setLinkClick(mFragment, magicCubeDataBean.getLink());
                    }
                }
            });
        }

        private void setTextPrice(TextView tv, String price) {
            tv.setTypeface(OtfUtil.getBogleBold());
            if (price != null && !price.isEmpty()) {
                //String pri = String.format("%.2f", Float.valueOf(price));
                String pri = PriceUtils.zHuan2(Double.parseDouble(price));
                MySpannableString mySpan = new MySpannableString(mContext, "¥" + pri);
                if (pri.contains(".")) {
                    mySpan.first("¥").size(10).first(pri.substring(pri.indexOf("."))).size(12);
                } else {
                    mySpan.first("¥").size(10);
                }
                tv.setText(mySpan);
                tv.setBackgroundResource(R.drawable.bg_fde9e7_r20);
            } else {
                tv.setText("");
                tv.setBackground(null);
            }
        }
    }

    class BannerItem2Adapter extends BannerAdapter<DisplayWindowBannerDataBean, BaseViewHolderExt> {
        private MagicCubeDataBean magicCubeDataBean = null;
        private int index;

        public BannerItem2Adapter(List<DisplayWindowBannerDataBean> list, MagicCubeDataBean magicCubeDataBean, int index) {
            super(list);
            this.magicCubeDataBean = magicCubeDataBean;
            this.index = index;
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext, R.layout.item_banner_display_window2, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, DisplayWindowBannerDataBean data, int position, int size) {
            ConstraintLayout clItem = holder.getView(R.id.clItem);
            RatioImageView imageView1 = holder.getView(R.id.ivImage1);
            RatioImageView imageView2 = holder.getView(R.id.ivImage2);
            setTextPrice(holder.getView(R.id.tvValue1), data.getPrice1());
            setTextPrice(holder.getView(R.id.tvValue2), data.getPrice2());
            Glide.with(mContext).load(AppCommonValueUtils.smallImageUrl(data.getPicUrl1())).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(imageView1);
            Glide.with(mContext).load(AppCommonValueUtils.smallImageUrl(data.getPicUrl2())).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(imageView2);
            clItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (magicCubeDataBean != null) {
                        addPoint(BuriedPointConstant.type_tap, index, magicCubeDataBean.getTitleName(), magicCubeDataBean.getLink());
                        LinkDataUtil.setLinkClick(mFragment, magicCubeDataBean.getLink());
                    }
                }
            });
        }

        private void setTextPrice(TextView tv, String price) {
            tv.setTypeface(OtfUtil.getBogleBold());
            if (price != null && !price.isEmpty()) {
                //String pri = String.format("%.2f", Float.valueOf(price));
                String pri = PriceUtils.zHuan2(Double.parseDouble(price));
                MySpannableString mySpan = new MySpannableString(mContext, "¥" + pri);
                if (pri.contains(".")) {
                    mySpan.first("¥").size(10).first(pri.substring(pri.indexOf("."))).size(12);
                } else {
                    mySpan.first("¥").size(10);
                }
                tv.setText(mySpan);
                tv.setBackgroundResource(R.drawable.bg_fde9e7_r20);
            } else {
                tv.setText("");
                tv.setBackground(null);
            }
        }
    }


    private void setAlphaAnimation(View view) {
        Animation fadeOut = AnimationUtils.loadAnimation(mContext, R.anim.fade_out);
        Animation fadeIn = AnimationUtils.loadAnimation(mContext, R.anim.fade_in);
        view.startAnimation(fadeOut);
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                // 动画开始时不做处理
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                // 淡出动画结束后开始淡入动画
                view.startAnimation(fadeIn);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

                // 动画重复时不做处理
            }
        });
        // 创建一个AnimationSet
//        AnimationSet animationSet = new AnimationSet(true);
//        // 创建第一个淡入动画（AlphaAnimation）
//        AlphaAnimation fadeInAnimation = new AlphaAnimation(0.0f, 1.0f);
//        fadeInAnimation.setDuration(800); // 淡入时间500毫秒
//        // 创建第二个淡出动画（AlphaAnimation）
//        AlphaAnimation fadeOutAnimation = new AlphaAnimation(1.0f, 0.0f);
//        fadeOutAnimation.setDuration(800); // 淡出时间500毫秒
//        fadeOutAnimation.setStartOffset(200); // 开始淡出的时间延迟1000毫秒
//        // 将两个动画添加到AnimationSet中
//        animationSet.addAnimation(fadeInAnimation);
//        animationSet.addAnimation(fadeOutAnimation);
//        // 应用动画到View
//        view.startAnimation(animationSet);
    }
}
