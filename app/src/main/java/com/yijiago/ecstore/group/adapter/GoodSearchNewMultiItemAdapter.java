package com.yijiago.ecstore.group.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.bean.ProductListBean;
import com.yijiago.ecstore.group.fragment.PeriodAllGoodsFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.AttrBean;
import com.yijiago.ecstore.platform.goods.bean.AttrData;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.goods.view.BottomGuiGePop;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TagHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: GoodSearchAdapter
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.adapter
 * @date 2021/7/3 9:38 AM
 */
public class GoodSearchNewMultiItemAdapter extends BaseMultiItemQuickAdapter<MultiItemEntity, BaseViewHolderExt> {

    public static final int SELECTION_GOODS = 0;
    public static final int SEARCH_GOODS = 1;
    public static final int RIGHT_GOODS = 2;
    public static final int RIGHT_SORT = 3;
    private Context mContext;
    private String tuanZhangId;
    private BottomGuiGePop bottomGuiGePop;
    private BaseFragment mFragment;

    public GoodSearchNewMultiItemAdapter(Context context, List<MultiItemEntity> data, BaseFragment mFragment) {
        super(null);
        addItemType(SELECTION_GOODS, R.layout.period_selection_goods);
        addItemType(SEARCH_GOODS, R.layout.period_all_goods_new_item);
        addItemType(RIGHT_GOODS, R.layout.period_all_goods_right_item);
        addItemType(RIGHT_SORT, R.layout.period_goods_right_screen);
        this.mContext = context;
        this.mFragment = mFragment;
        tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, MultiItemEntity data) {

        switch (data.getItemType()) {
            case SELECTION_GOODS:
                ProductListBean productListBean = (ProductListBean)data;
                List<GoodsSearchBean.ProductList> selectionProductList = productListBean.getProductList();
                holder.setText(R.id.tv_selection_title,StringUtil.isEmpty(productListBean.getTitle()) ? "平台力荐" : productListBean.getTitle());
                holder.setText(R.id.selection_goods_num,selectionProductList.size()+"件");
                RecyclerView rv_selection_goods = holder.getView(R.id.rv_selection_goods);
                rv_selection_goods.setLayoutManager(new LinearLayoutManager(mContext));
                GoodSearchNewAdapter mSelectionGoodsAdapter = new GoodSearchNewAdapter(mContext, selectionProductList, mFragment);
                if (rv_selection_goods.getItemDecorationCount() == 0) {
                    rv_selection_goods.addItemDecoration(new HorizontalDividerItemDecoration.Builder(mContext)
                            .sizeResId(R.dimen.dp_15)
                            .colorResId(R.color.color_transparent)
                            .build());
                }
                rv_selection_goods.setAdapter(mSelectionGoodsAdapter);

                //点击监听回调
                mSelectionGoodsAdapter.setClickCallBackListener(new GoodSearchNewAdapter.ClickCallBackListener() {
                    @Override
                    public void onItemClick(GoodsSearchBean.ProductList bean) {
                        if (callBackListener != null) {
                            callBackListener.onItemClick(bean);
                        }
                    }

                    @Override
                    public void onAddCartSuccess(GoodsSearchBean.ProductList bean) {
                        if (callBackListener != null) {
                            callBackListener.onAddCartSuccess(bean);
                        }
                    }
                });

                break;

            case RIGHT_SORT:
                GoodsSearchBean.NavCategoryTreeResult dataBean = (GoodsSearchBean.NavCategoryTreeResult) data;
                holder.setText(R.id.tv_kind_name_right, dataBean.getName());
                holder.setTextColor(R.id.tv_sort_all_right, Color.parseColor("#99222222"));
                holder.setTextColor(R.id.tv_sort_price_right, Color.parseColor("#99222222"));
                holder.setTextColor(R.id.tv_sort_sold_right, Color.parseColor("#99222222"));
                holder.setImageResource(R.id.iv_sort_price_right, R.mipmap.price_new_normal);
                switch (dataBean.getSortType()) {
                    case 0:
                        holder.setTextColor(R.id.tv_sort_all_right, Color.parseColor("#FF2942"));
                        break;
                    case 1:
                        holder.setTextColor(R.id.tv_sort_sold_right, Color.parseColor("#FF2942"));
                        break;
                    case 2:
                        holder.setTextColor(R.id.tv_sort_price_right, Color.parseColor("#FF2942"));
                        holder.setImageResource(R.id.iv_sort_price_right, R.mipmap.price_new_asc);
                        break;
                    case 3:
                        holder.setImageResource(R.id.iv_sort_price_right, R.mipmap.price_new_desc);
                        holder.setTextColor(R.id.tv_sort_price_right, Color.parseColor("#FF2942"));
                        break;
                }
                holder.addOnClickListener(R.id.tv_sort_all_right, R.id.tv_sort_sold_right, R.id.ll_sort_price_right);
                break;

            case SEARCH_GOODS:
            case RIGHT_GOODS:
                GoodsSearchBean.ProductList bean = (GoodsSearchBean.ProductList) data;

                //商品封面
                if(!StringUtil.isEmpty(bean.getPicUrl())){
                    holder.loadImage(R.id.iv_cover, holder.itemView.getContext(), bean.getPicUrl());
                }else {
                    holder.loadGoodsImageWithDefault(R.id.iv_cover, holder.itemView.getContext(), "");
                }

                //商品名称
                TagTextView tagTextView = holder.getView(R.id.tv_title);
                String tagText = "";
                String bgColor = "";
                if (bean.getNewTypeOfOperation() != null && !TextUtils.isEmpty(bean.getNewTypeOfOperation().getIconText())) {
                    tagText = bean.getNewTypeOfOperation().getIconText();
                    bgColor = bean.getNewTypeOfOperation().getBgColor();
                }
                if (bean.getNewTypeOfOperation() != null && bean.getOperateType() == null && bean.getNewTypeOfOperation().getOperateType() != -1) {
                    bean.setOperateType(bean.getNewTypeOfOperation().getOperateType()+"");
                }
//        tagTextView.setContentAndTag(bean.getName(), tagText, LabelHelper.getRes(tagText));
                if(bean.getIsRecommend()){
                    tagTextView.setContentAndTag(bean.getName(), StringUtil.isEmpty(bean.getRecommendTitle()) ? "平台力荐" : bean.getRecommendTitle(), TagHelper.getDrawable("#FEA917"));
                }else {
                    tagTextView.setContentAndTag(bean.getName(), tagText, TagHelper.getDrawable(bgColor));
                }

                holder.setText(R.id.tv_sub_title,StringUtil.isEmpty(bean.getSubtitle()) ? "" : bean.getSubtitle());
                holder.setGone(R.id.tv_sub_title, !StringUtil.isEmpty(bean.getSubtitle()));
                //tagTextView.setMaxLines((!StringUtil.isEmpty(bean.getSubtitle()) && data.getItemType() == SEARCH_GOODS) ? 1 : 2);

                if(bean.getProductStatus() != null && "2".equals(bean.getProductStatus())){
                    if(data.getItemType() == SEARCH_GOODS){
                        holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_grey);
                    }else {
                        holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_grey_small);
                    }
                    holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#99222222"));
                } else {
                    if(data.getItemType() == SEARCH_GOODS){
                        holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_new);
                    }else if (data.getItemType() == RIGHT_GOODS){
                        holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_new_small);
                    }
                    holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#FFFFFF"));
                }

                holder.setGone(R.id.ll_group_preview, false);
                if(bean.getProductStatus() != null && "0".equals(bean.getProductStatus())){
                    holder.setText(R.id.tv_support_time,bean.getTimeStr()+" 开抢");
                    //holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#99222222"));
                    holder.setEnabled(R.id.btn_add_cart, false);
                    //holder.setGone(R.id.ll_group_preview, true);
                    if(bean.getTypeOfProduct() > 0 || "30".equals(bean.getExtField5())){
                        holder.setText(R.id.btn_add_cart,"选规格");
                    }else {
                        if("3".equals(bean.getOperateType())){
                            holder.setText(R.id.btn_add_cart,"去购买");
                        }else {
                            holder.setText(R.id.btn_add_cart,"加入购物车");
                        }
                    }
                    if(bean.getTimeStr() != null && bean.getTimeStr().contains(" ")){
                        String month = bean.getTimeStr().substring(0,bean.getTimeStr().indexOf(" "));
                        String time = bean.getTimeStr().substring(bean.getTimeStr().indexOf(" ") + 1);
                        holder.setText(R.id.btn_add_cart,month+"\n"+time+"开抢");
                    }
                    //holder.setBackgroundRes(R.id.btn_add_cart, R.drawable.bg_d3d3d3_r28);
                } else if(bean.getProductStatus() != null && "2".equals(bean.getProductStatus())){
                    holder.setText(R.id.btn_add_cart,"抢购结束");
                    //holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#99222222"));
                    holder.setEnabled(R.id.btn_add_cart, false);
                    //holder.setBackgroundRes(R.id.btn_add_cart, R.drawable.bg_d3d3d3_r28);
                } else {
                    holder.setEnabled(R.id.btn_add_cart, true);
                    //holder.setBackgroundRes(R.id.btn_add_cart, R.drawable.bg_ff2942_r28);
                    holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#ffffff"));

                    if(bean.getGroupLimitNum() > 0){
                        holder.setText(R.id.btn_add_cart,"限购"+bean.getGroupLimitNum()+"件");
                    } else if(bean.getMinPurchaseQty() > 1 && bean.getMinPurchaserTurn() == 1 && bean.getNum() == 0){
                        holder.setText(R.id.btn_add_cart,bean.getMinPurchaseQty()+"份起购");
                    }else {
                        if(bean.getTypeOfProduct() > 0 || "30".equals(bean.getExtField5())){
                            holder.setText(R.id.btn_add_cart,"选规格");
                        }else {
                            if("3".equals(bean.getOperateType())){
                                holder.setText(R.id.btn_add_cart,"去购买");
                            }else {
                                holder.setText(R.id.btn_add_cart,"加入购物车");
                            }
                        }
                    }

                    if (bean.getStockNum() == 0) {
                        //商品已售罄 库存等于0就是售馨
                        holder.setGone(R.id.ll_shop_sell_out, true);
                        holder.setEnabled(R.id.btn_add_cart, false);
                        if(data.getItemType() == SEARCH_GOODS){
                            holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_grey);
                        }else {
                            holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_grey_small);
                        }
                        holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#99222222"));
                        //holder.setBackgroundRes(R.id.btn_add_cart, R.drawable.bg_d3d3d3_r28);
                    } else {
                        holder.setGone(R.id.ll_shop_sell_out, false);
                        holder.setEnabled(R.id.btn_add_cart, true);
                        if(data.getItemType() == SEARCH_GOODS){
                            holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_new);
                        }else if (data.getItemType() == RIGHT_GOODS){
                            holder.setBackgroundRes(R.id.rl_price, R.mipmap.period_add_cart_bg_new_small);
                        }
                        holder.setTextColor(R.id.btn_add_cart,Color.parseColor("#FFFFFF"));
                        //holder.setBackgroundRes(R.id.btn_add_cart, R.drawable.bg_ff2942_r28);
                    }
                }

                //联盛团角标
                //holder.setVisible(R.id.iv_type, bean.isLianSheng());

                boolean isLianshenGroup = false;
                //标签
                RecyclerView recyclerView = holder.getView(R.id.rv_cv);
                if (bean.getPromotionIcon() != null && !bean.getPromotionIcon().isEmpty()) {
                    List<PromotionIcon> tempList = new ArrayList<>();
                    //表格视图 只取一个
                    for (PromotionIcon icon : bean.getPromotionIcon()) {
                        if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                            tempList.add(icon);
                        }
                        if ("联盛团".equals(icon.getIconText())){
                            isLianshenGroup = true;
                        }
                    }
                    if (tempList.size() > 0) {
                        recyclerView.setVisibility(View.VISIBLE);
                        if(bean.getProductStatus() != null && "0".equals(bean.getProductStatus())){
                            recyclerView.setVisibility(View.GONE);
                        }
                        CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                        recyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
                        recyclerView.setAdapter(adapter);
                    } else {
                        recyclerView.setVisibility(View.GONE);
                    }
                } else {
                    recyclerView.setVisibility(View.GONE);
                }

                //跳转商品
                holder.getView(R.id.ll_item).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (callBackListener != null) {
                            callBackListener.onItemClick(bean);
                        }
                    }
                });

                //加入购物车
                TextView btnAddCart = holder.getView(R.id.btn_add_cart);
                btnAddCart.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
                            if ("3".equals(bean.getOperateType())) {
                                //服务类的商品  点击直接进入商品详情页
                                if (callBackListener != null) {
                                    callBackListener.onItemClick(bean);
                                }
                            } else {
                                if(bean.getTypeOfProduct() > 0 || "30".equals(bean.getExtField5())){
                                    //showGuiGePop(bean);
                                    getGuiGeMapId(bean);
                                }else {
                                    addCart(bean,1);
                                }
                            }
                        });
                    }
                });

        /*holder.setText(R.id.tv_xian_gou, "限购"+bean.getGroupLimitNum()+"份");
        holder.setGone(R.id.tv_xian_gou, bean.getGroupLimitNum() > 0);*/

                BuyWidget buyWidget = holder.getView(R.id.ly_buy_widget);

                buyWidget.setMinPurchaseQty(0);
                buyWidget.setStep(1);
                if(bean.getMinPurchaseQty() > 1 && bean.getMinPurchaserTurn() == 1){
                    buyWidget.setMinPurchaseQty(bean.getMinPurchaseQty());
                    if(bean.getMultiple() == 1){
                        buyWidget.setStep(bean.getMinPurchaseQty());
                    }
                }

                holder.setGone(R.id.tv_num, false);
                if (bean.getNum() > 0) {
                    if(bean.getTypeOfProduct() > 0 || "30".equals(bean.getExtField5())){
                        buyWidget.setVisibility(View.GONE);
                        btnAddCart.setVisibility(View.VISIBLE);
                        holder.setGone(R.id.tv_num, true);
                        holder.setText(R.id.tv_num, bean.getNum() + "");
                    }else {
                        buyWidget.setVisibility(View.VISIBLE);
                        btnAddCart.setVisibility(View.GONE);
                    }
                } else {
                    buyWidget.setVisibility(View.GONE);
                    //判断是否是服务类商品 服务类商品不显示加如购物车
                    btnAddCart.setVisibility(View.VISIBLE);
                }
                buyWidget.setOnChangeValueListener(null);
                buyWidget.setBuyMin(0);
                if (bean.getLimitNum() > 0) {
                    buyWidget.setBuyMax(bean.getLimitNum());
                } else {
                    buyWidget.setBuyMax(bean.getStockNum());
                }
                buyWidget.setCurrentNumber(bean.getNum());
                buyWidget.setOnChangeValueListener((value, position) -> {
                    // 增加或减少商品数据
                    //单规格SeriesParentId和MpId一样,设置一下SeriesParentId用于getShopCarInfo方法刷新购物车数量时比较
                    bean.setSeriesParentId(bean.getMpId());
                    updateGoodNum(bean, value);
                });
                buyWidget.setOnWarnListener(new BuyWidget.OnSimpleWareListener() {
                    @Override
                    public void onWarningForInventory(int inventory) {
                        super.onWarningForInventory(inventory);
                        ToastUtil.alertCenter(mContext, "不能购买更多了");
                    }

                    @Override
                    public void onWarningForBuyMax(int max) {
                        super.onWarningForBuyMax(max);
                        if (bean.getLimitNum() > 0) {
                            ToastUtil.alertCenter(mContext, "商品每用户限购" + bean.getLimitNum() + "件");
                        } else {
                            ToastUtil.alertCenter(mContext, "商品每用户限购" + bean.getStockNum() + "件");
                        }
                    }
                });

                //佣金
                /*if (!StringUtil.isEmpty(tuanZhangId)) {
                    //团长身份
                    holder.setText(R.id.tv_share, "分享赚￥" + PriceUtils.zHuan2(bean.getAmount()));
                    holder.setVisible(R.id.tv_share, bean.getAmount() > 0 && bean.getStockNum() > 0);
                } else {
                    //非团长身份
                    holder.setVisible(R.id.tv_share, false);
                }*/

                /*LinearLayout ll_partner_share=holder.getView(R.id.ll_partner_share);
                RelativeLayout rl_share_profit=holder.getView(R.id.rl_share_profit);
                RelativeLayout rl_self_purchase_profit=holder.getView(R.id.rl_self_purchase_profit);
                if(bean.getCommissionAmount() > 0 || bean.getSelfCommissionAmount() > 0){
                    ll_partner_share.setVisibility(View.VISIBLE);
                    if(bean.getCommissionAmount() > 0){
                        rl_share_profit.setVisibility(View.VISIBLE);
                        holder.setText(R.id.tv_share_profit, "￥"+bean.getCommissionAmount());
                    } else {
                        rl_share_profit.setVisibility(View.GONE);
                    }
                    if(bean.getSelfCommissionAmount() > 0){
                        rl_self_purchase_profit.setVisibility(View.VISIBLE);
                        holder.setText(R.id.tv_self_purchase_profit, "￥"+bean.getSelfCommissionAmount());
                    } else {
                        rl_self_purchase_profit.setVisibility(View.GONE);
                    }
                } else {
                    ll_partner_share.setVisibility(View.GONE);
                }*/

                holder.setGone(R.id.ll_partner_share_small_new, bean.getCommissionAmount() > 0 && !StringUtil.isEmpty(tuanZhangId))
                        .setText(R.id.tv_share_small_new, "分享赚"+bean.getCommissionAmount());

                //剩余多少份
                holder.setText(R.id.tv_surplus_num, "剩余 " + bean.getStockNum() + " 份");

                //价格
                if (bean.getPrice() != 0) {
                    String price = "¥ " + PriceUtils.zHuan2(bean.getPrice());
            /*SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);*/
                    holder.setText(R.id.tv_price, price);
                } else {
                    holder.setText(R.id.tv_price, "");
                }

                //原价
                TextView originPrice = holder.getView(R.id.tv_origin_price);


                LogUtil.d("liansheng",bean.getOriginalPrice()+"=====团========"+bean.getPrice()+"============="+bean.getOperateType());

                //服务类划线价
                if (/*"3".equals(bean.getOperateType())*/false) {
                    //if(!isLianshenGroup) {
                        if (bean.getMarketPrice() > 0 && bean.getMarketPrice() > bean.getPrice()) {
                            holder.setTextFormatPriceStrickout2(R.id.tv_origin_price, "¥" +PriceUtils.zHuan2(bean.getMarketPrice()));
                            holder.setGone(R.id.tv_origin_price, true);
                        }else {
                            holder.setText(R.id.tv_origin_price, "");
                            holder.setGone(R.id.tv_origin_price, false);
                        }
                    //}
                }else {
                    if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
                        holder.setTextFormatPriceStrickout2(R.id.tv_origin_price, "¥" +PriceUtils.zHuan2(bean.getOriginalPrice()));
                        holder.setGone(R.id.tv_origin_price, true);
                    }else {
                        holder.setText(R.id.tv_origin_price, "");
                        holder.setGone(R.id.tv_origin_price, false);
                    }
                }

        /*try {
            //新需求 原价小于现价不显示原价
            double marketPrice = 0, price = 0;
            if (!TextUtils.isEmpty(bean.getMarketPrice())) {
                marketPrice = Double.parseDouble(bean.getMarketPrice());
            }
            if (!TextUtils.isEmpty(bean.getPrice())) {
                price = Double.parseDouble(bean.getPrice());
            }
            holder.setVisible(R.id.tv_origin_price, marketPrice > price);
        } catch (Exception e) {
            //正常逻辑处理，不需要上报
            e.printStackTrace();
        }*/

                break;

        }


    }

    private ClickCallBackListener callBackListener;

    public void setClickCallBackListener(ClickCallBackListener listener) {
        this.callBackListener = listener;
    }

    public interface ClickCallBackListener {
        //item点击
        void onItemClick(GoodsSearchBean.ProductList bean);

        //加入购物车成功
        void onAddCartSuccess(GoodsSearchBean.ProductList bean);
    }

    /**
     * 没有数量时，第一加入购物车
     */
    @SuppressLint("CheckResult")
    public void addCart(GoodsSearchBean.ProductList productList, int num) {
        if(productList.getMinPurchaseQty() > 1 && productList.getMinPurchaserTurn() == 1){
            num = productList.getMinPurchaseQty();
        }
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", num);
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", productList.getMpId());
        HttpObserver<Result2> httpObserver = new HttpObserver<Result2>(mContext) {
            @Override
            public void onSuccess(Result2 result2) {
                if (callBackListener != null) {
                    callBackListener.onAddCartSuccess(productList);
                }
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                if (callBackListener != null) {
                    callBackListener.onItemClick(productList);
                }
            }
        };
        httpObserver.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .addCartNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(httpObserver);
    }


    /**
     * 修改商品数量
     * {
     * "num": 3,
     * "itemId": "ce27e7220f838103517e584ec8adb73b",
     * "mpId": 2107250000015536,
     * "platformId": 3,
     * "areaCode": "110114",
     * "companyId": 2100001
     * }
     */
    @SuppressLint("CheckResult")
    private void updateGoodNum(GoodsSearchBean.ProductList productList, int num) {
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", productList.getItemId());
        options.put("mpId", productList.getMpId());
        options.put("num", num);
        if (num == 0) {
            productList.setNum(0);
        }
        RetrofitClient.getInstance().getNewApiService()
                .editItemNumNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<Result2>(mContext) {

                    @Override
                    public void onSuccess(Result2 result2) {
                        if (callBackListener != null) {
                            callBackListener.onAddCartSuccess(productList);
                        }
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                    }
                });
    }

    private void showGuiGePop(GoodsSearchBean.ProductList productList){
        storeId = productList.getStoreId();
        bottomGuiGePop = new BottomGuiGePop(mContext);
        bottomGuiGePop.setListener(new BottomGuiGePop.IAddOrSubGoods() {
            @Override
            public void popAddCart(List<GuiGeBean> selectBean, int num) {
                if (guiGeMap.isEmpty()) {
                    //updateGoodNum(goodsId, num);
                } else {
                    List<String> keys = new ArrayList<>();
                    for (GuiGeBean guiGeBean : selectBean) {
                        keys.add(guiGeBean.attValueId);
                    }
//                            Collections.sort(keys);
//                            String key = "";
//                            for (Long guige : keys) {
//                                key += guige + ",";
//                            }
//                            Log.e("szfdszf", "guiGeMap:" + key);
                    String mpKey = getMpKey(keys);
                    if (!TextUtils.isEmpty(mpKey)) {
                        GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                        productList.setMpId(Long.parseLong(guiGeMap.get(mpKey)));
                        addCart(productList, num);
                    } else {
                        //addCartIfLogin(goodsId, num);
                    }
                }
            }

            @Override
            public void popRemoveCart(List<GuiGeBean> selectBean, String itemIds) {
                //removeCard(itemIds);
            }

            @Override
            public void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cart, int num) {
                GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                productList.setMpId(cart.getMpId());
                productList.setItemId(cart.getItemId());
                productList.setSeriesParentId(cart.getSeriesParentId());
                updateGoodNum(productList, num);
            }

            @Override
            public void guigeChange(String key) {
                /*if (guiGeMap.containsKey(key)) {
                    currMpId = guiGeMap.get(key);
                }*/
            }

            @Override
            public void forPay(int num, List<GuiGeBean> selectBean) {
                /*List<String> keys = new ArrayList<>();
                for (GuiGeBean guiGeBean : selectBean) {
                    keys.add(guiGeBean.attValueId);
                }
                String mpKey = getMpKey(keys);
                if (!TextUtils.isEmpty(mpKey)) {
                    ArrayList<String> itemIds = new ArrayList<>();
                    itemIds.add(guiGeMap.get(mpKey));
                    // 结算 - 跳转 我的订单 ( 订单确认 )
                    String s = "[{\"mpId\":" + guiGeMap.get(mpKey) + ",\"num\":"+num+",\"isMain\":0}]";
                    if (LIANSHEN_TYPE.equals(type)){// 联盛团
                        if (currType == 3){
                            servicePay(itemIds,s,Long.parseLong(promotionId));
                        }else {
                            lianShenPay(itemIds,s,Long.parseLong(promotionId));
                        }
                        return;
                    }
                    normalAndGolbalPay(itemIds,s);
                }*/
            }
        });
        bottomGuiGePop.setData(productList.getName(), guiGeBeans, cartList, guiGeMap, priceForMpId, productList.getPrice(), productList.getOriginalPrice(), productList.getPicUrl(), productList.getStockNum());
        bottomGuiGePop.setStoreNum(productList.getStockNum());
        bottomGuiGePop.setGuiGeInfo(mpIdMap);
        bottomGuiGePop.setPriceForMpId(cartList, priceForMpId);
        bottomGuiGePop.isForPay(false);
        bottomGuiGePop.showPopupWindow();

        getCartNum();
    }

    /**
     * 各个规格对应的mapid
     *
     * @param keys
     * @return
     */
    @NotNull
    private String getMpKey(List<String> keys) {
        Iterator<String> iterator = guiGeMap.keySet().iterator();
        String mpKey = "";
        while (iterator.hasNext()) {
            String mapKey = iterator.next();
            String[] split = mapKey.split(",");
            boolean isEqual = true;
            if (split.length == keys.size()) {
                for (String s : split) {
                    if (!keys.contains(s)) {
                        isEqual = false;
                        break;
                    }
                }
            }
            if (isEqual) {
                mpKey = mapKey;
            }
        }
        return mpKey;
    }

    /**
     * 增加商品数量
     */
    @SuppressLint("CheckResult")
    private void updateGoodsCount(CartListBean.ProductList goodsVO, int count) {
        Log.e("szfdzf---------","updateGoodsCount");
//        showLoading();
        DialogUtil.showYJGLoadingDialog(mContext);
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", goodsVO.getItemId());
        options.put("mpId", goodsVO.getMpId());
        options.put("num", count);

        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemNum(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
//                    hideLoading();
                    DialogUtil.dismissYJGLoadingDialog();
                    if (o.getCode() == 0) {
//                        ToastUtil.alertCenter(getContext(), "加入购物车成功");
                    }else {
                        ToastUtil.alertCenter(mContext, o.getMessage());
                    }

                }, throwable -> {
//                    hideLoading();
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(mContext, throwable.getMessage());
                    // 修改失败重置数据
                });
    }

    /**
     * 删除商品
     * @param itemIds
     */
    @SuppressLint("CheckResult")
    public void deleteGoodsItem(String itemIds) {
        Log.e("szfdzf---------","deleteGoodsItem");

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemIds", itemIds);

        RetrofitClient.getInstance()
                .getNewApiService()
                .removeItemBatch(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        ToastUtil.alertCenter(mContext, "删除成功");
                        // 刷新整个列表
//                        getShopcarInfo();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(mContext, throwable.getMessage());
                });
    }


    //店铺id
    private long storeId;
    Map<String, String> guiGeMap = new HashMap<>();//各个规格对应的mapid
    private Map<String, GuiGePriceBean> mpIdMap= new HashMap<>();//多规格时 所有mpId对应的价格和库存
    private List<String> mpIdList= new ArrayList<>();//多规格时 所有mpId
    private Map<String, Double> priceForMpId = new HashMap<>();
    //购物车列表：当前商品所在店铺的购物车列表
    private List<CartListBean.ProductList> cartList = new ArrayList<>();
    private List<GuiGeBean> guiGeBeans = new ArrayList<>();
    GoodsSearchBean.ProductList productList;
    /**
     * 获取对应规格的id
     */
    private void getGuiGeMapId(GoodsSearchBean.ProductList productList) {
        this.productList = productList;
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", productList.getStoreId());
        options.put("platformId", "1");
        options.put("mpId", productList.getMpId());

        RetrofitClient.getInstance().getNewApiService()
                .getGuiGeMapId(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    guiGeMap.clear();
                    guiGeBeans.clear();
                    mpIdList.clear();
                    mpIdMap.clear();
                    priceForMpId.clear();
                    //组装规格弹窗里recycleview的数据guiGeBeans
                    for (AttrData datum : result.getData()) {
                        if (datum != null && datum.serialAttrList != null) {
                            mpIdList.add(String.valueOf(datum.mpid));
                            for (AttrBean attrBean : datum.serialAttrList) {
                                if (!isContaint(attrBean)) {
                                    GuiGeBean guiGeBean = new GuiGeBean();
                                    guiGeBean.attNameId = attrBean.attrid;
                                    guiGeBean.attValueId = attrBean.valueId;
                                    guiGeBean.attName = attrBean.attrName;
                                    guiGeBean.attValue = attrBean.valueName;
                                    guiGeBeans.add(guiGeBean);
                                }
                            }
                        }
                    }
                    //将数据进行排序
                    Collections.sort(guiGeBeans);
                    //将各个规格组合对应的mpId组装成map，方便后期取值，比如取对应mpId的价格或者库存等
                    //guiGeMap：key->mpId  value:各组合属性通过,拼接
                    for (AttrData datum : result.getData()) {
                        if (datum != null) {
//                            Collections.sort(datum.serialAttrList);
                            List<String> key = new ArrayList<>();
                            for (AttrBean attrBean : datum.serialAttrList) {
                                key.add(attrBean.valueId);
//                                key += attrBean.valueId + ",";
                            }
                            Log.e("szfdzf", "key:" + key + "  datum.mpid:" + datum.mpid);
                            guiGeMap.put(TextUtils.join(",",key), String.valueOf(datum.mpid));
                        }
                    }
                    //getCartNum();
                    getPriceListMore(mpIdList);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    List<String> surplusMpIdList;//剩余商品ID（超过50个商品，分批查价格）
    /**
     * 通过id获取商品详情价格(兼容一下超过50的情况)
     */
    @SuppressLint("CheckResult")
    private void getPriceListMore(List<String> mpIdList) {
        if (mpIdList.isEmpty()) return;
        final boolean isMoreThan50;
        int size = mpIdList.size();
        List<String> currentMpIdList = new ArrayList<>();
        if(size > 50){
            currentMpIdList = mpIdList.subList(0,50);
            surplusMpIdList = mpIdList.subList(50,mpIdList.size());
            isMoreThan50 = true;
        }else {
            currentMpIdList = mpIdList;
            isMoreThan50 = false;
        }
        String itemIdsString = TextUtils.join(",", currentMpIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                        Log.v("sasdasdas","11price.getStockNum()=="+price.getStockNum());
                        mpIdMap.put(String.valueOf(price.getMpId()),new GuiGePriceBean(price.getAvailablePrice(),price.getOriginalPrice(),price.getStockNum()));
                        priceForMpId.put(String.valueOf(price.getMpId()), price.getOriginalPrice());
                    }
                    if(isMoreThan50){
                        getPriceListMore(surplusMpIdList);
                    }else {
                        showGuiGePop(productList);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取购物车数量
     * 在当前方法中需要梳理当前商品所属商铺在购物车中的商铺有哪些
     */
    private void getCartNum() {
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("v", "1.2");
        options.put("platformId", "3");
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance().getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    cartList.clear();
                    for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
                        if (merchantList.getProductGroups() != null) {
                            for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
                                if (productGroup.getStoreId() == storeId) {
                                    cartList.addAll(productGroup.getProductList());
                                    }
                                }
                            }
                        }
                    bottomGuiGePop.setCartList(cartList);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    /**
     * guiGeBeans中是否已经包含当前规格
     * @param attrBean
     * @return
     */
    private boolean isContaint(AttrBean attrBean) {
        for (GuiGeBean guiGeBean : guiGeBeans) {
            if ((!TextUtils.isEmpty(attrBean.valueId) && attrBean.valueId.equals(guiGeBean.attValueId))  && guiGeBean.attNameId == attrBean.attrid) {
                return true;
            }
        }
        return false;
    }
}
