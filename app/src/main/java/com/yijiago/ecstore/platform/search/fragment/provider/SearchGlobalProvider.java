package com.yijiago.ecstore.platform.search.fragment.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.os.Build;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.enums.PopupPosition;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.ShopAddressSelectFragment;
import com.yijiago.ecstore.arrivalshop.fragment.ArrivalShopCmsFragment;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.bean.GroupHomeSearchBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.home.widget.WidgetsGoodsCommonsHelper;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.SearchAllDataBean;
import com.yijiago.ecstore.platform.search.bean.SearchMultiItem;
import com.yijiago.ecstore.platform.search.bean.SearchResultTypeBean;
import com.yijiago.ecstore.platform.search.fragment.adapter.SearchResultCateAdapter;
import com.yijiago.ecstore.platform.search.fragment.adapter.SearchResultListAdapter;
import com.yijiago.ecstore.platform.search.fragment.all.SearchAllGoodsResultFragment;
import com.yijiago.ecstore.platform.search.fragment.all.SearchAllHomeResultFragment;
import com.yijiago.ecstore.platform.search.widget.CustomDrawerPopupView;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//搜索-跨境好物
public class SearchGlobalProvider extends BaseItemProvider<SearchMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    private String mKeyWord;

    GoodsListAdapter goodsListAdapter;
    SearchResultCateAdapter searchResultCateAdapter;
    String searchWord;
    boolean isRefresh;
    //是否是团长
    boolean isTuanZhang;

    private CustomDrawerPopupView drawerPopupView;
    private Map<String, String> filterMap = new HashMap<>();

    public SearchGlobalProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return SearchResultListAdapter.ITEM_GLOBAL;
    }

    @Override
    public int layout() {
        return R.layout.provider_search_global;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, SearchMultiItem item, int position) {
        mKeyWord = item.getKeyword();
        if (!mKeyWord.equals(searchWord)) {
            isRefresh = true;
        }
        searchWord = mKeyWord;
        SearchAllDataBean searchAllDataBean = item.getModule();
        GoodsSearchBean goodsSearchBean = searchAllDataBean.getGoodsSearchBean();
        List<GoodsSearchBean.ProductList> listObj = goodsSearchBean.getProductList();

        if (goodsListAdapter == null || isRefresh) {
            isRefresh = false;
            goodsListAdapter = new GoodsListAdapter(null);
            RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
            recommendGoodsRV.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
            recommendGoodsRV.setAdapter(goodsListAdapter);
            if (listObj != null && listObj.size() > 0) {
                getPriceStockList(helper, listObj);
            }
        }

        if (searchResultCateAdapter == null) {
            searchResultCateAdapter = new SearchResultCateAdapter(null);
            RecyclerView classificationRV = helper.getView(R.id.rv_classification);
            classificationRV.setAdapter(searchResultCateAdapter);
            searchResultCateAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    if (searchResultCateAdapter.getKeyWorkPos() == i) {
                        return;
                    }
                    searchResultCateAdapter.setKeyWorkPos(i);
                    searchResultCateAdapter.notifyDataSetChanged();
                    mFragment.start(SearchAllGoodsResultFragment.newInstance(2, mKeyWord, ((SearchResultTypeBean) baseQuickAdapter.getItem(i)).getSortType()));
                }
            });
        }

        if (listObj != null && listObj.size() > 0) {
            helper.setGone(R.id.search_empty, false)
                    .setGone(R.id.ly_more, true)
                    .setGone(R.id.rl_cate, true);
            List<SearchResultTypeBean> typeList = new ArrayList<>();
            typeList.add(new SearchResultTypeBean("综合排序", "10"));
            typeList.add(new SearchResultTypeBean("价格最低", "13"));
            typeList.add(new SearchResultTypeBean("销量最高", "15"));
            typeList.add(new SearchResultTypeBean("最新上架", "12"));
            searchResultCateAdapter.setNewData(typeList);

            helper.setText(R.id.tv_type_search, "跨境好物")
                    .setGone(R.id.ly_more, true);
        } else {
            helper.setGone(R.id.search_empty, true)
                    .setGone(R.id.ly_more, false)
                    .setGone(R.id.rl_cate, false);
            if (!StringUtil.isEmpty(mKeyWord)) {
                TextView not_keyword_content = helper.getView(R.id.not_keyword_content);
                SpannableStringBuilder builder = new SpannableStringBuilder("与“" + mKeyWord + "”相关的跨境好物内容");
                builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mFragment.getContext(), R.color.color_ff101b)), 2, mKeyWord.length() + 2,
                        Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                not_keyword_content.setText(builder);
            }
        }
        if (!StringUtil.isEmpty(mKeyWord)) {
            helper.setText(R.id.tv_keyword, mKeyWord)
                    .setText(R.id.tv_keyword2, mKeyWord);
        }

        drawerPopupView = new CustomDrawerPopupView(mFragment.getContext());
        drawerPopupView.setOnConfirmListener(new CustomDrawerPopupView.OnConfirmListener2() {
            @Override
            public void confirm(Map<String, String> map, List<SectionEntityImpl<FilterBean>> list) {
                filterMap = map;
                //mFragment.start(SearchAllGoodsResultFragment.newInstance(2, mKeyWord, "10"));
                SearchAllGoodsResultFragment searchAllGoodsResultFragment = (SearchAllGoodsResultFragment)SearchAllGoodsResultFragment.newInstance(2, mKeyWord, "10",filterMap);
                searchAllGoodsResultFragment.setGoodsSearchBean(list);
                mFragment.start(searchAllGoodsResultFragment);
            }
        });
        getFilterBean(goodsSearchBean);

        helper.setOnClickListener(R.id.ly_more, v -> {
            mFragment.start(SearchAllGoodsResultFragment.newInstance(2, mKeyWord, "10"));
        }).setOnClickListener(R.id.ly_title, v -> {
            mFragment.start(SearchAllGoodsResultFragment.newInstance(2, mKeyWord, "10"));
        })
                .setOnClickListener(R.id.sort_screen, v -> {
                    //筛选
                    new XPopup.Builder(mFragment.getContext())
                            .popupPosition(PopupPosition.Right)//右边
                            .hasStatusBarShadow(false) //启用状态栏阴影
                            .asCustom(drawerPopupView)
                            .show();
                });

        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }

    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodsSearchBean.ProductList> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodsSearchBean.ProductList obj : listObj) {
            goodsIdList.add(obj.getMpId() + "");
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodsSearchBean.ProductList obj : listObj) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getMpId() == plist.getMpId()) {
                                obj.setPlist(plist);
                            }
                        }
                    }
                    //还要调一下距离接口
                    setMultiItem(helper, listObj);

                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public class GoodsListAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

        public GoodsListAdapter(@Nullable List<GoodsSearchBean.ProductList> data) {
            super(R.layout.provider_search_group_discount_item, data);
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.ProductList item) {
            int screenWidth = ScreenUtils.getScreenWidth();
            int itemWidth = screenWidth / 2 - ScreenUtils.dp2px(8);
            ImageView imageView;
            try {
                imageView = helper.getView(R.id.iv_recommend_goods_picture);
                Glide.with(mFragment).asBitmap().load(item.getPicUrl()).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        CardView cardView = helper.getView(R.id.card);
                        if (cardView != null) {
                            ViewGroup.LayoutParams params = cardView.getLayoutParams();
                            params.width = itemWidth;
                            params.height = itemWidth * height / width;
                            cardView.setLayoutParams(params);
                            resource = zoomImg(resource, params.width, params.height);
                            imageView.setImageBitmap(resource);
                        }
                    }
                });

                //促销标签
                RecyclerView recyclerView = helper.getView(R.id.rv_coupons);
                if (item.getPlist() != null && item.getPlist().getPromotionIcon() != null && !item.getPlist().getPromotionIcon().isEmpty()) {
                    List<PromotionIcon> tempList = new ArrayList<>();
                    //表格视图 只取一个
                    for (PromotionIcon icon : item.getPlist().getPromotionIcon()) {
                        if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                            tempList.add(icon);
                        }
                        //联盛团商品（有分享赚金额）
                        if (icon.getPromotionType() == 2900) {
                            item.setAmount(icon.getCaptainCommission());

                            if(icon.getCaptainCommission() > 0){
                                item.getPlist().setCommissionAmount(icon.getCaptainCommission());
                            }
                            if(icon.getSelfCommission() > 0){
                                item.getPlist().setSelfCommissionAmount(icon.getSelfCommission());
                            }
                        }
                    }
                    if (tempList.size() > 0) {
                        recyclerView.setVisibility(View.VISIBLE);
                        CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                        recyclerView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                        recyclerView.setAdapter(adapter);
                    } else {
                        recyclerView.setVisibility(View.GONE);
                    }
                } else {
                    recyclerView.setVisibility(View.GONE);
                }

                boolean hasPrice2 = false;
                double price2 = 0;
                if (item.getPlist().getOriginalPrice() > 0 && item.getPlist().getOriginalPrice() > item.getPlist().getAvailablePrice()) {
                    hasPrice2 = true;
                    price2 = item.getPlist().getOriginalPrice();
                    //helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getPlist().getOriginalPrice());
                }
                //服务类划线价
                if (item.getPlist().getTypeOfOperation().getOperateType() == 3) {
                    if (!(item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                        if (item.getPlist().getMarketPrice() > 0 && item.getPlist().getMarketPrice() > item.getPlist().getAvailablePrice()) {
                            hasPrice2 = true;
                            price2 = item.getPlist().getMarketPrice();
                            //helper.setTextFormatPriceStrickout(R.id.tv_price2, item.getPlist().getMarketPrice());
                        }
                    }
                }
                helper.setGone(R.id.tv_price2, hasPrice2);
                helper.setTextFormatPriceStrickout(R.id.tv_price2, price2);

                boolean isLianSheng = false;
                TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                /*TextView iv_recommend_goods_picture_button = helper.getView(R.id.iv_recommend_goods_picture_button);
                FrameLayout iv_recommend_goods_fragment = helper.getView(R.id.iv_recommend_goods_fragment);
                TextView shareTitle = helper.getView(R.id.tv_share_title);
                LinearLayout share_price_linear = helper.getView(R.id.tv_share_linear);
                ImageView iv_recommend_goods_fragment_image = helper.getView(R.id.iv_recommend_goods_fragment_image);*/
                if ((item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("联盛团"))) {
                    //isLianSheng = true;
                    SpanUtils.setCmsGoodsName(mContext, tv_recommend_goods_description, "联盛团",
                            "#ffffff", "#FF9101", item.getName());
                    /*iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.liansheng_gorup_border_botton_new);
                    //iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
                    iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
                    iv_recommend_goods_fragment_image.setVisibility(View.VISIBLE);
                    share_price_linear.setVisibility(View.VISIBLE);*/
                    //shareTitle.setText("团购价 ¥");

                } else if ((item.getPlist().getPromotionIconTexts() != null && item.getPlist().getPromotionIconTexts().contains("秒杀"))) {
                    //isLianSheng = true;
                    SpanUtils.setCmsGoodsName(mContext, tv_recommend_goods_description, "秒杀",
                            "#ffffff", "#FF9101", item.getName());
                    /*iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.seconds_kill_border_botton);
                    //iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
                    iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
                    share_price_linear.setVisibility(View.VISIBLE);
                    shareTitle.setText("秒杀价 ¥");*/

                } else {
                    //isLianSheng = false;
                    helper.setText(R.id.tv_recommend_goods_description, item.getName());
                    /*FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(imageView.getLayoutParams());
                    lp.setMargins(0, 0, 0, 0);
                    imageView.setLayoutParams(lp);
                    //iv_recommend_goods_fragment.setBackgroundResource(R.color.transparent);
                    iv_recommend_goods_picture_button.setVisibility(View.GONE);
                    share_price_linear.setVisibility(View.GONE);
                    iv_recommend_goods_fragment_image.setVisibility(View.GONE);*/

                }

                LinearLayout ly_share_view_big_left=helper.getView(R.id.ly_share_view_big_left);
                if(item.getPlist().getCommissionAmount() > 0 && isTuanZhang){
                    ly_share_view_big_left.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_big_left, ""+item.getPlist().getCommissionAmount());
                } else {
                    ly_share_view_big_left.setVisibility(View.GONE);
                }

                if (item.getPlist().getStockNum() > 0) {
                    helper.setGone(R.id.tv_failure_state, false);
                    helper.setGone(R.id.tv_failure_state_bg, false);
                } else {
                    helper.setGone(R.id.tv_failure_state, true);
                    helper.setGone(R.id.tv_failure_state_bg, true);
                }


                helper.setVisible(R.id.add, true);

                /*LinearLayout ll_top_bg=helper.getView(R.id.ll_top_bg);
                if(item.getPlist().getCommissionAmount() > 0 && item.getPlist().getSelfCommissionAmount() > 0){
                    ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg);
                    ll_top_bg.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_share_price_new, "分享赚"+item.getPlist().getCommissionAmount()+"元")
                            .setText(R.id.tv_self_purchase_price_new, "自购省"+item.getPlist().getSelfCommissionAmount()+"元")
                            .setGone(R.id.tv_share_price_new, true)
                            .setGone(R.id.tv_self_purchase_price_new, true);
                } else if (item.getPlist().getCommissionAmount() > 0 && item.getPlist().getSelfCommissionAmount() == 0){
                    ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg_1);
                    ll_top_bg.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_share_price_new, "分享赚"+item.getPlist().getCommissionAmount()+"元")
                            .setGone(R.id.tv_share_price_new, true)
                            .setGone(R.id.tv_self_purchase_price_new, false);
                } else if (item.getPlist().getCommissionAmount() == 0 && item.getPlist().getSelfCommissionAmount() > 0){
                    ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg_2);
                    ll_top_bg.setVisibility(View.VISIBLE);
                    helper.setText(R.id.tv_self_purchase_price_new, "自购省"+item.getPlist().getSelfCommissionAmount()+"元")
                            .setGone(R.id.tv_self_purchase_price_new, true)
                            .setGone(R.id.tv_share_price_new, false);
                } else {
                    ll_top_bg.setVisibility(View.GONE);
                }*/

                helper.setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPlist().getAvailablePrice())))
                        .setGone(R.id.tv_share, isLianSheng)
                        .setText(R.id.tv_share, PriceUtils.zHuan2(item.getPlist().getAvailablePrice()))
                        /*.setGone(R.id.ly_share_view, isTuanZhang && isLianSheng)
                        .setText(R.id.tv_left, "分享赚" + PriceUtils.zHuan2(item.getAmount())+"元")
                        .setGone(R.id.tv_share_new, isTuanZhang && !isLianSheng && item.getPlist().getCommissionAmount() != 0)
                        .setText(R.id.tv_share_new, "分享赚" + PriceUtils.zHuan2(item.getPlist().getCommissionAmount())+"元")*/
                        .setOnClickListener(R.id.rl_top_view, v -> {
                            mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                        }).setOnClickListener(R.id.add, v -> {


                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    String promotionId = "0";
                    widgetsGoodsCommonsHelper.clickAddSearchButtonIfLogin(item, Long.parseLong(promotionId));


                });


            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void setMultiItem(BaseViewHolderExt helper, List<GoodsSearchBean.ProductList> listObj) {
        goodsListAdapter.setNewData(listObj);
    }

    private void getFilterBean(GoodsSearchBean searchResult) {
        drawerPopupView.setData(searchResult, false);
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

    private String distanceFormat(long distance) {
        if (distance < 1000) {
            return distance + "m";
        } else {
            return (double) distance / 1000 + "km";
        }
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
