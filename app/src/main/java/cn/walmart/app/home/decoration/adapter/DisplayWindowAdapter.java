package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;
import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.Transformation;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.gson.Gson;
import com.youth.banner.Banner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.wemhome.bean.DisplayWindowBannerDataBean;
import cn.walmart.app.wemhome.bean.MagicCubeDataBean;
import cn.walmart.app.wemhome.bean.MagicCubesBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.buriedpoint.ActivityInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedHomeComponent;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.LinkBean;

/**
 * 橱窗组件
 */
public class DisplayWindowAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {

    private List<Banner> bannerList;
    private int mPosition;
    private String componentName = "橱窗";
    public DisplayWindowAdapter(int viewType) {
        super(viewType);
    }


    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {

        if (item != null && !item.getEngineList().isEmpty() && item.getEngineList().size() > 4){

            List<GoodModuleDataBean.ListObj> mGoodsList = (List<GoodModuleDataBean.ListObj>) item.getEngineList();

            ReleasePageBean.ModuleListBean module = item.getModuleListBean();
            TemplateVariableBean temp = module.getTemplateVariable();
            int moduleType = temp.getStyle();
            //处理数据，分成相应类型的数量
            List<MagicCubesBean> magicCubes = temp.getMagicCubes();
            HashMap<Integer, List<GoodModuleDataBean.ListObj>> map = new HashMap<>();
            int index = -1;
            for (GoodModuleDataBean.ListObj obj : mGoodsList) {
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
            if ((moduleType == 1 && map.size() >= 2) || (moduleType == 2 && map.size() >= 3) || (moduleType == 3 && map.size() >= 4)){
                LinearLayout llItem = holder.getView(R.id.llItem);
                llItem.removeAllViews();
                bannerList = new ArrayList<>();
                int radiusStyle = temp.getRadiusStyle();
                float radius = temp.getRadius();
                String pageMargin = temp.getPageMargin();
                String marginTop = temp.getMarginTop();
                String marginBottom = temp.getMarginBottom();
                int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(marginTop)) ? "0" : marginTop);
                int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(marginBottom)) ? "0" : marginBottom);
                llItem.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
                //int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(pageMargin))? "0":pageMargin);//左右边距
                int bgMarginHor = 16;//左右边距
                ArrayList<Integer> mapKeys = new ArrayList<Integer>(map.keySet());
                //处理数据，大区，数据必须是双的，每个区必须满足最低商品数量，否则整个橱窗组件不显示
                //动态添加view
                ArrayList<MagicCubeDataBean> pointList = new ArrayList<>();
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
                        llItem.removeAllViews();
                        return;
                    }
                    int goodsSize = moduleData.size();
                    if (moduleType == 1) {//商品数量必须是双的
                        if (goodsSize >= 2) {
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
                            lp.setMargins(pageML, 0, pageMR, 0);
                            if (goodsSize % 2 == 0) {
                                llItem.addView(setWindowView2(magicCubes.get(i), moduleData, radiusStyle, radius, i), lp);
                            } else {//单数,移除最后一个
                                llItem.addView(setWindowView2(magicCubes.get(i), moduleData.subList(0, goodsSize - 1), radiusStyle, radius, i), lp);
                            }
                            if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                                MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                                magic.setIndex(i);
                                pointList.add(magic);
                            }
                        } else {
                            //移除橱窗
                            llItem.removeAllViews();
                            return;
                        }
                    } else if (moduleType == 2) {
                        if (i == 0 && key == 0) {
                            if (goodsSize >= 2) {
                                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
                                lp.setMargins(pageML, 0, pageMR, 0);
                                if (goodsSize % 2 == 0) {
                                    llItem.addView(setWindowView2(magicCubes.get(i), moduleData, radiusStyle, radius, i), lp);
                                } else {//单数,移除最后一个
                                    llItem.addView(setWindowView2(magicCubes.get(i), moduleData.subList(0, goodsSize - 1), radiusStyle, radius, i), lp);
                                }
                                if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                                    MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                                    magic.setIndex(i);
                                    pointList.add(magic);
                                }
                            } else {
                                //移除橱窗
                                llItem.removeAllViews();
                                return;
                            }
                        } else {
                            if (goodsSize > 0) {
                                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                                lp.setMargins(pageML, 0, pageMR, 0);
                                llItem.addView(setWindowView1(magicCubes.get(i), moduleData, radiusStyle, radius, i), lp);
                                if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                                    MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                                    magic.setIndex(i);
                                    pointList.add(magic);
                                }
                            } else {
                                //移除橱窗
                                llItem.removeAllViews();
                                return;
                            }
                        }
                    } else {
                        if (goodsSize > 0) {
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                            lp.setMargins(pageML, 0, pageMR, 0);
                            llItem.addView(setWindowView1(magicCubes.get(i), moduleData, radiusStyle, radius, i), lp);
                            if (magicCubes.get(i).getDataList() != null && magicCubes.get(i).getDataList().size() > 0) {
                                MagicCubeDataBean magic = magicCubes.get(i).getDataList().get(0);
                                pointList.add(magic);
                                int finalI = i;
                                IOThreadUtil.runIOThread(() -> addPoint(BuriedPointConstant.type_view, finalI, magic.getTitleName(), magic.getLink()));
                            }
                        } else {
                            //移除橱窗
                            llItem.removeAllViews();
                            return;
                        }
                    }
                }
                mPosition = holder.getLayoutPosition();
                componentName = temp.getCustomName();
                for (MagicCubeDataBean magic : pointList){
                    IOThreadUtil.runIOThread(() -> addPoint(BuriedPointConstant.type_view, magic.getIndex(), magic.getTitleName(), magic.getLink()));
                }
                for (Banner b : bannerList) {
                    b.isAutoLoop(true);
                    b.start();
                }
            }
        }
    }
    private View setWindowView1(MagicCubesBean magicCubesBean, List<GoodModuleDataBean.ListObj> list, int radiusStyle, float radius, int index) {
        Gson gson = new Gson();
        Log.e("display", "小的商品数据/n" + gson.toJson(list));
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(getContext()).inflate(R.layout.provider_home_display_window1, null);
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
                Glide.with(getContext()).load(getImageUrl(bean.getImg(), width))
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
            Banner banner = v.findViewById(R.id.banner);
            banner.setScrollTime(500);
            banner.setDelayTime(2000);
            banner.isAutoLoop(false);
            banner.setUserInputEnabled(false);
            DisplayWindowBanner1Adapter bannerItemAdapter = new DisplayWindowBanner1Adapter(getContext(),goodList, bean, index);
            banner.setAdapter(bannerItemAdapter);
            banner.setClickable(false);
            if (isScroll) {
                bannerList.add(banner);
            }
        }
        MagicCubeDataBean finalBean = bean;
        v.setOnClickListener(v1 -> {
            if (finalBean != null) {
                IOThreadUtil.runIOThread(() -> addPoint(BuriedPointConstant.type_tap, index, finalBean.getTitleName(), finalBean.getLink()));
                addClickEvent(v1,finalBean.getLink(),0);
            }
        });
        return v;
    }

    private View setWindowView2(MagicCubesBean magicCubesBean, List<GoodModuleDataBean.ListObj> list, int radiusStyle, float radius, int index) {
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(getContext()).inflate(R.layout.provider_home_display_window2, null);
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
                Transformation<Bitmap> transformation = new RoundedCorners(SizeUtils.dp2px(8));
                ivName.setVisibility(View.VISIBLE);
                tvTitle.setText("");
                int width = ivName.getWidth() > 0 ? ivName.getWidth() : ScreenUtils.getScreenWidth() / 2;
                Glide.with(getContext()).load(bean.getImg() + getImageWebpUrl() + width)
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
            DisplayWindowBanner2Adapter bannerItemAdapter = new DisplayWindowBanner2Adapter(getContext(),bannerList, bean, index);
            banner.setAdapter(bannerItemAdapter);
            if (isScroll) {
                this.bannerList.add(banner);
            }
        }
        MagicCubeDataBean finalBean = bean;
        v.setOnClickListener(v1 -> {
            if (finalBean != null) {
                IOThreadUtil.runIOThread(() -> addPoint(BuriedPointConstant.type_tap, index, finalBean.getTitleName(), finalBean.getLink()));
                addClickEvent(v1,finalBean.getLink(),0);
            }
        });
        return v;
    }

    private void setViewBg(View v, String color, String img, int type) {
        if (type == 1) {
            v.setBackgroundColor(Color.parseColor(color));
        } else if (type == 2) {
            Glide.with(getContext())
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
                info.setActivity_id(LinkDataUtil.getLinkValue(linkBean,"hermesId"));
                info.setActivity_name("");
                info.setActivity_type("1");
                activityInfos.add(info);
                paramExt.setActivity_info(activityInfos);
            }
        }


        // TODO: 2025/1/16 埋点判断是首页还是营销页
        Path path = new Path();
        /*if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
            path.path = BuriedPointConstantPath.decorate;
            path.referPath = BuriedPointConstantPath.homePage;
            path.referPageName = "首页";
            path.pageName = "装修活动页";
            path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
            path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.HomeContainerFragment";
            path.referPageUrl="cn.walmart.app.wemhome.PlatformHomeFragment";
        }else {*/
            path.path = BuriedPointConstantPath.homePage;
            path.pageName = "首页";
            path.pageId = BuriedPointUtil.getInstance().getHomePageId();
            path.pageUrl = "cn.walmart.app.wemhome.PlatformHomeFragment";
        //}
        BuriedPointUtil.getInstance().addPoint(type,
                type + "_" + BuriedHomeComponent.module_kitchen,
                paramExt, path);
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_display_window, viewGroup);
    }

}
