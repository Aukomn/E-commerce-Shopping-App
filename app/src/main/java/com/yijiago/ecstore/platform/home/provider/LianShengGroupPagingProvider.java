package com.yijiago.ecstore.platform.home.provider;


import static com.yijiago.ecstore.utils.DateUtil.DateFormatYMdHms;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.fragment.GroupShareCustomFragment;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.CmsGroupBean;
import com.yijiago.ecstore.platform.home.bean.GrouponFoolJumpBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.popup.ShareNavNewPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.GridItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;


//首页挂件--联盛团挂件(分页)
public class LianShengGroupPagingProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //自提团背景颜色值
    String selfPickLabelBgColor;
    //快递团背景颜色值
    String deliveryLabelBgColor;
    //服务团背景颜色值
    String serviceLabelBgColor;
    //商品显示数量
    int goodsNumber;
    //是否是团长
    boolean isTuanZhang;
    //跳转相关参数
    GrouponFoolJumpBean grouponFoolJump;
    //背景色
    String pageBgColor;
    private ShareNavNewPopup mShareNavNewPopup;

    //可以加载更多。。
    boolean canLoadMore;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    BaseViewHolderExt helper;
    static final int PAGE_SIZE = 4;
    private int mPageNum = 1;
    long id;
    GoodsItemAdapter goodsItemAdapter;

    public LianShengGroupPagingProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load(){
        if(canLoadMore && isLastWidgets) {
            getGroupList();
        }
        Log.v("asdasdasdas","load============SingleLargePagingProvider");
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_lian_sheng_group;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.helper = helper;
        isLastWidgets = item.getIsLastWidgets();
        mPageNum = 1;
        id = item.getModuleListBean().getId();
        pageBgColor = item.getModuleListBean().getPageBgColor();
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }

        selfPickLabelBgColor = templateVariableBean.getGrouponSelfPickLabelBgColor().getLabelColor();
        deliveryLabelBgColor = templateVariableBean.getGrouponDeliveryLabelBgColor().getLabelColor();
        serviceLabelBgColor = templateVariableBean.getGrouponServiceLabelBgColor().getLabelColor();
        grouponFoolJump = templateVariableBean.getGrouponFoolJump();
        String grouponFoolBgUrl = templateVariableBean.getGrouponFoolBgUrl();

        LinearLayout ly_title = helper.getView(R.id.ly_title);
        //背景
        if (!StringUtil.isEmpty(grouponFoolBgUrl)) {
            /*Glide.with(mFragment).asBitmap().load(grouponFoolBgUrl).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    Drawable drawable = new BitmapDrawable(resource);
                    ly_title.setBackground(drawable);
                }
            });*/
            //用imageview接收gif图
            helper.loadImage(R.id.iv_title_bg, mContext, grouponFoolBgUrl);
        }

        if (grouponFoolJump.getFoolJumpSwitch()) {
            helper.setText(R.id.tv_section_more, StringUtil.isEmpty(grouponFoolJump.getFoolJumpTitle()) ? "" : grouponFoolJump.getFoolJumpTitle() + ">")
                    .setGone(R.id.tv_section_more, grouponFoolJump.getFoolJumpSwitch());
        }

        try {
            if (!TextUtils.isEmpty(templateVariableBean.getGrouponFoolTitleColor())) {
                helper.setTextColor(R.id.tv_section_name, Color.parseColor(templateVariableBean.getGrouponFoolTitleColor()));
            }
            helper.loadImage(R.id.iv_section_ahead, mContext, templateVariableBean.getGrouponFoolIconUrl())
                    .setText(R.id.tv_section_name, templateVariableBean.getGrouponFoolTitleName())
                    .setOnClickListener(R.id.ly_title, v -> {
                        WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                        widgetsSkipHelper.skipFragment(grouponFoolJump.getLink());
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean noTitle = StringUtil.isEmpty(grouponFoolBgUrl)
                && StringUtil.isEmpty(templateVariableBean.getGrouponFoolIconUrl())
                && StringUtil.isEmpty(templateVariableBean.getGrouponFoolTitleName())
                && !grouponFoolJump.getFoolJumpSwitch();
        helper.setGone(R.id.rl_title_item, !noTitle);

        goodsNumber = templateVariableBean.getGoodsNumber();

        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rv_recommendation_goods, Color.parseColor(pageBgColor));
            helper.setBackgroundColor(R.id.ly_group_bg, Color.parseColor(pageBgColor));
        }
        if(goodsItemAdapter == null) {
            goodsItemAdapter = new GoodsItemAdapter(null);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_12))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setAdapter(goodsItemAdapter);
        }

        getGroupList();
    }

    private void getGroupList() {
        RetrofitClient.getInstance().getNewApiService()
                .listCommunityGrouponPageUpgrade(id, mPageNum, PAGE_SIZE, true, 1, 1, ShareInfo.getInstance().getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();

                    if(result != null && result.getListObj() != null && !result.getListObj().isEmpty()) {
                        setMultiItem(helper, result);
                        //getPriceList(helper, result);
                    }else {
                        canLoadMore = false;
                        helper.setGone(R.id.load_tips,false);
                        if(isLastWidgets) {
                            helper.setGone(R.id.load_end_view, true);
                        }
                    }


                }, throwable -> {
                    mFragment.hideLoading();
                    canLoadMore = false;
                    helper.setGone(R.id.load_tips,false);
                    if(isLastWidgets) {
                        helper.setGone(R.id.load_end_view, true);
                    }
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getPriceList(BaseViewHolderExt helper, CmsGroupBean moduleData) {
        ArrayList<String> itemIds = new ArrayList<>();
        List<CmsGroupBean.PartProducts> partProducts = new ArrayList<>();
        for (CmsGroupBean.ListObj groupGoodsListBean : moduleData.getListObj()){
            if(groupGoodsListBean.getPartProducts() != null){
                partProducts.addAll(groupGoodsListBean.getPartProducts());
            }
        }
        String itemIdsString = "";
        for (CmsGroupBean.PartProducts viewProductsEntity : partProducts) {
            itemIds.add("" + viewProductsEntity.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList2(itemIdsString, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (CmsGroupBean.PartProducts viewProductsEntity : partProducts) {
                        long mpId = viewProductsEntity.getMpId();
                        for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                            if (price.getMpId() == mpId) {
                                viewProductsEntity.setSalePrice(price.getOriginalPrice()+"");
                                viewProductsEntity.setHermesPrice(price.getAvailablePrice());
                            }
                        }
                    }
                    setMultiItem(helper, moduleData);
                }, throwable -> {
                    setMultiItem(helper, moduleData);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(BaseViewHolderExt helper, CmsGroupBean moduleData) {

        List<CmsGroupBean.ListObj> listObj = moduleData.getListObj();
        List<CmsGroupBean.ListObj> normalStateList = new ArrayList<>();
        for (CmsGroupBean.ListObj item : listObj) {
            if (item.getStatus() == 2 || item.getStatus() == 4) {
                normalStateList.add(item);
            }
        }

        if (mPageNum == 1) {
            goodsItemAdapter.setNewData(normalStateList);
        } else {
            goodsItemAdapter.addData(normalStateList);
        }
        if(normalStateList.size() == PAGE_SIZE && isLastWidgets){
            canLoadMore = true;
            mPageNum++;
            helper.setGone(R.id.load_tips,true);
            if(!StringUtil.isEmpty(pageBgColor)) {
                helper.setBackgroundColor(R.id.load_tips, Color.parseColor(pageBgColor));
            }
        }else {
            canLoadMore = false;
            helper.setGone(R.id.load_tips,false);
            if(isLastWidgets) {
                helper.setGone(R.id.load_end_view, true);
            }
        }

    }

    class GoodsItemAdapter extends BaseQuickAdapter<CmsGroupBean.ListObj, BaseViewHolderExt> {
        public GoodsItemAdapter(@Nullable List<CmsGroupBean.ListObj> data) {
            super(R.layout.fragment_new_home_lian_sheng_group_item, data);
        }
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CmsGroupBean.ListObj item) {
            /*if (0 == helper.getAdapterPosition()) {
                helper.setBackgroundRes(R.id.ly_item, R.drawable.msg_item_img_bottom);
            } else {
                helper.setBackgroundRes(R.id.ly_item, R.drawable.msg_item_img);
            }*/

            //标题
            TextView title = helper.getView(R.id.title);
            String tag = item.getGroupTypeStr();
            int groupType = item.getGroupType();
            if (groupType == 1) {
                SpanUtils.setCmsGoodsName(mContext, title, tag,
                        "#ffffff", deliveryLabelBgColor, item.getTitle());
            } else if (groupType == 0) {
                SpanUtils.setCmsGoodsName(mContext, title, tag,
                        "#ffffff", selfPickLabelBgColor, item.getTitle());
            } else if (groupType == 2) {
                SpanUtils.setCmsGoodsName(mContext, title, tag,
                        "#ffffff", serviceLabelBgColor, item.getTitle());
            }

            //自提/发货时间
                /*TextView delivery_time = helper.getView(R.id.delivery_time);
                if (groupType == 0) {
                    if (item.getStartDeliveryOrPickUpTime() > 0 && item.getEndDeliveryOrPickUpTime() > 0) {
                        String time = String.format("自提时间：%s-%s", DateUtil.getTime(item.getStartDeliveryOrPickUpTime(), 19),
                                DateUtil.getTime(item.getEndDeliveryOrPickUpTime(), 19));
                        delivery_time.setText(time);
                        helper.setVisible(R.id.delivery_time, true);
                    }
                } else {
                    if (item.getStartDeliveryOrPickUpTime() > 0 && item.getEndDeliveryOrPickUpTime() > 0) {
                        String time = String.format("发货时间：%s-%s", DateUtil.getTime(item.getStartDeliveryOrPickUpTime(), 10),
                                DateUtil.getTime(item.getEndDeliveryOrPickUpTime(), 10));
                        delivery_time.setText(time);
                        helper.setVisible(R.id.delivery_time, true);
                    }
                }*/

            //未开始
            LinearLayout ly_no_start = helper.getView(R.id.ly_no_start);
            if (item.getStatus() == 2) {
                ly_no_start.setVisibility(View.VISIBLE);
                String startTime = DateUtil.getTime(item.getStartTime(), 2);
                helper.setText(R.id.tv_start_time, startTime);
            } else {
                ly_no_start.setVisibility(View.GONE);
            }
            //进行中
            LinearLayout ly_count_down = helper.getView(R.id.ly_count_down);
            if (item.getStatus() == 4) {
                ly_count_down.setVisibility(View.VISIBLE);
                TimerWidget mPaymentTimeoutLy = helper.getView(R.id.ly_active_timer);
                String currentTime = DateUtil.getCurrentTime(DateFormatYMdHms);
                long timestamp = DateUtil.timestampFromTime(currentTime, DateFormatYMdHms);
                long endTime = item.getEndTime();
                mPaymentTimeoutLy.start(endTime - timestamp);

            } else {
                ly_count_down.setVisibility(View.GONE);
            }

            List<CmsGroupBean.PartProducts> partProducts = item.getPartProducts();
            if (partProducts != null && partProducts.size() > 3) {
                partProducts = partProducts.subList(0, 3);
            }

            if (partProducts != null && !partProducts.isEmpty()) {
                for(CmsGroupBean.PartProducts products : partProducts ){
                    products.setHermesId(item.getHermesId());
                }
            }

            helper.setOnClickListener(R.id.ly_item, v -> {
                // 跳团期列表
                if(item.getHermesId() != 0){
                    mFragment.start(PeriodAllGoodsFragment.newInstance(item.getHermesId() + "", 1));
                }
            }).setOnClickListener(R.id.ll_share, v -> {
                if (mShareNavNewPopup == null) {
                    mShareNavNewPopup = new ShareNavNewPopup(mFragment.getContext());
                }
                GroupGoodsListBean groupGoodsListBean = new GroupGoodsListBean();
                groupGoodsListBean.setHermesId(item.getHermesId());
                groupGoodsListBean.setTitle(item.getTitle());
                groupGoodsListBean.setStartTime(item.getStartTime()+"");
                groupGoodsListBean.setEndTime(item.getEndTime()+"");
                List<GroupGoodsListBean.ViewProductsEntity> viewProducts = new ArrayList<>();
                List<CmsGroupBean.PartProducts> partProductsList = item.getPartProducts();
                if (partProductsList != null && partProductsList.size() > 0) {
                    for (CmsGroupBean.PartProducts products : partProductsList){
                        GroupGoodsListBean.ViewProductsEntity viewProductsEntity = new GroupGoodsListBean.ViewProductsEntity();
                        viewProductsEntity.setPrice(products.getHermesPrice()+"");
                        viewProductsEntity.setOriginalPrice(products.getSalePrice());
                        viewProductsEntity.productName = products.getMpName();
                        viewProductsEntity.productImg = products.getUrl();
                        viewProducts.add(viewProductsEntity);
                    }
                }
                groupGoodsListBean.setViewProducts(viewProducts);

                mShareNavNewPopup.setFragment(mFragment);
                mShareNavNewPopup.setGroupGoodsListBean(groupGoodsListBean);
                mShareNavNewPopup.setShareType(ShareNavNewPopup.TYPE_TUAN_ACTIVE);
                mShareNavNewPopup.showPopupWindow();
                mShareNavNewPopup.setGoodsOnClickListener(new ShareNavNewPopup.GoodsOnClickListener() {
                    @Override
                    public void onClick() {
                        mShareNavNewPopup.dismiss();
                        long promotionIds = item.getHermesId();
                        String getPromotionIds = String.valueOf(promotionIds);
                        mFragment.start(GroupShareCustomFragment.newInstance(getPromotionIds, 0));
                    }
                });
            });

            final BaseQuickAdapter mAdapter = new BaseQuickAdapter<CmsGroupBean.PartProducts, BaseViewHolderExt>(
                    R.layout.fragment_new_home_lian_sheng_group_item_item, partProducts) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, CmsGroupBean.PartProducts item) {
                    try {
                        helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getUrl())
                                .setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getSalePrice())
                                .setText(R.id.tv_recommend_goods_price, getPrice("¥" + item.getHermesPrice()))
                                .setText(R.id.tv_goods_price, getPriceSpan("¥" + item.getHermesPrice()))
                                .setGone(R.id.tv_share, isTuanZhang && item.getCaptainCommission() > 0)
                                .setText(R.id.tv_share, String.format("分享赚%s元", PriceUtils.zHuan2(item.getCaptainCommission())))
                                .setOnClickListener(R.id.ly_item, v -> {
                                    // 跳团期列表
                                    if(item.getHermesId() != 0) {
                                        mFragment.start(PeriodAllGoodsFragment.newInstance(item.getHermesId() + "", 1));
                                    }
                                });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            };

            GridLayoutManager layoutManager = new GridLayoutManager(mContext, 3);
            final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods_item);
            String extField3 = item.getExtField3();
            ImageView iv_show_case = helper.getView(R.id.iv_show_case);
            CardView cv_sing_large_bg = helper.getView(R.id.cv_sing_large_bg);
            if(StringUtil.isEmpty(extField3)){
                recommendGoodsRV.setVisibility(View.VISIBLE);
                iv_show_case.setVisibility(View.GONE);
                cv_sing_large_bg.setVisibility(View.GONE);
            }else {
                recommendGoodsRV.setVisibility(View.GONE);
                iv_show_case.setVisibility(View.VISIBLE);
                cv_sing_large_bg.setVisibility(View.VISIBLE);
                //helper.loadImage(R.id.iv_show_case, mContext, extField3);
                RoundedCorners roundedCorners = new RoundedCorners(8);//圆角为5
                RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
                int itemWidth = ScreenUtils.getScreenWidth();
                Glide.with(mContext).asBitmap().apply(options).load(extField3).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        CardView cardView = helper.getView(R.id.cv_sing_large_bg);
                        if (cardView != null) {
                            ViewGroup.LayoutParams params = cardView.getLayoutParams();
                            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            params.height = itemWidth * height / width;
                            cardView.setLayoutParams(params);
                            resource = zoomImg(resource, itemWidth, params.height);
                            iv_show_case.setImageBitmap(resource);
                        }
                    }
                });
            }
            layoutManager.setOrientation(GridLayoutManager.VERTICAL);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                        .horSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_9))
                        .verSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_9))
                        .showLastDivider(false)
                        .build());
            }
            recommendGoodsRV.setLayoutManager(layoutManager);
            recommendGoodsRV.setAdapter(mAdapter);

        }
    };

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    private SpannableString getPriceSpan(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price)){
            StyleSpan boldSpan = new StyleSpan(Typeface.BOLD);//粗体
            spanColor.setSpan(boldSpan, 0, price.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
            double dPrice = Double.parseDouble(price.replace("¥",""));
            if(price.contains(".")){
                if(dPrice > 0 && dPrice < 100){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), 0, 1, 0);
                } else if (dPrice >= 100 && dPrice < 1000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(16)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 1000 && dPrice < 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(8)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(8)), 0, 1, 0);
                }
            }else {
                if(dPrice > 0 && dPrice < 100){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), 0, 1, 0);
                } else if (dPrice >= 100 && dPrice < 1000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(16)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 1000 && dPrice < 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(8)), 0, 1, 0);
                }
            }
        }
        return spanColor;
    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 获得图片的宽高
        int width = bm.getWidth();
        int height = bm.getHeight();
        // 计算缩放比例
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 取得想要缩放的matrix参数
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

}