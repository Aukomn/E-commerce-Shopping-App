package com.yijiago.ecstore.platform.goods.adapter;

import android.annotation.SuppressLint;
import android.graphics.Paint;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mcxtzhang.swipemenulib.SwipeMenuLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.event.RefreshCartInfo;
import com.yijiago.ecstore.platform.search.fragment.classify.PromotionGoodsFragment;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.popup.PromptNewPopup;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.BigDecimalUtils;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : SongZhiFei
 * @version : 1.0
 * @date : 2021/7/25 21:07
 * @description : 购物车弹窗 - 适配器
 */
public class GoodsItemAdapter extends BaseQuickAdapter<CartListBean.ProductList, BaseViewHolderExt> {

    private CartListBean.ProductGroups productGroupsBean;
    private BaseFragment fragment;

    public GoodsItemAdapter setFragment(BaseFragment fragment) {
        this.fragment = fragment;
        return this;
    }

    public GoodsItemAdapter(@Nullable List<CartListBean.ProductList> data, BaseFragment fragment) {
        super(R.layout.fragment_cart_classes_item_new, data);
        this.fragment = fragment;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, CartListBean.ProductList item) {
        SwipeMenuLayout layout = helper.getView(R.id.root);
        layout.setSwipeEnable(false);
        helper.setGone(R.id.tv_failure_state, false)
                .setText(R.id.tv_failure_state, item.getDisabledReason())
                .setVisible(R.id.cb_item_choice, false)
                .setVisible(R.id.ly_buy_widget, true);

        // 赠品，换购，选择规格，套餐  这期不做

        TextView originPrice = helper.getView(R.id.tv_origin_price);
        originPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);

        helper.setVisible(R.id.tv_origin_price, item.getOriginalPrice() > item.getPrice());
        helper.setText(R.id.tv_origin_price, "¥" + item.getAmount());

        // 促销
        LinearLayout ll_promotion = helper.getView(R.id.ll_promotion);
        CouponView cv_promotion_type = helper.getView(R.id.cv_promotion_type);
        TextView tv_promotion_name = helper.getView(R.id.tv_promotion_name);
        TextView tv_promotion_go = helper.getView(R.id.tv_promotion_go);
        if (productGroupsBean != null && productGroupsBean.getPromotion() != null) {
            ll_promotion.setVisibility(View.VISIBLE);
            CartListBean.PromotionBean promotion = productGroupsBean.getPromotion();
            cv_promotion_type
                    .setPromotionType(promotion.getPromotionType())
                    .setRigthText(promotion.getPromIconText());
            tv_promotion_name.setText(promotion.getDisplayName());
            // 去凑单
            if (!TextUtils.isEmpty(promotion.getPromTips())) {
                tv_promotion_go.setVisibility(View.VISIBLE);
                tv_promotion_go.setText(promotion.getPromTips());
                ll_promotion.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        // 跳转_促销活动页
                        ((SupportFragment) fragment).start(PromotionGoodsFragment.newInstance("" + productGroupsBean.getPromotion().getPromotionId(), "" + productGroupsBean.getStoreId()));
                    }
                });
            } else {
                tv_promotion_go.setVisibility(View.GONE);
            }
        } else {
            ll_promotion.setVisibility(View.GONE);
        }
        // 规格
        TextView tv_standards = helper.getView(R.id.tv_standards);
        if (item.getPropertyTags() != null && item.getPropertyTags().size() != 0) {
            tv_standards.setVisibility(View.VISIBLE);
            ArrayList<String> itemIds = new ArrayList<>();
            String itemIdsString = "";
            for (CartListBean.PropertyTagsBean ptBean : item.getPropertyTags()) {
                if (!TextUtils.isEmpty(ptBean.getValue())) {
                    itemIds.add(ptBean.getValue());
                }
            }
            itemIdsString = TextUtils.join(",", itemIds);
            
            if (!TextUtils.isEmpty(item.getCheckProductAttr())){
                tv_standards.setText(itemIdsString+","+item.getCheckProductAttr());
            }else {
                tv_standards.setText(itemIdsString);                
            }
         
        } else {
            if (!TextUtils.isEmpty(item.getCheckProductAttr())){
                tv_standards.setText(item.getCheckProductAttr());
                tv_standards.setVisibility(View.VISIBLE);
            }else {
                tv_standards.setVisibility(View.GONE);
            }
        }
        // 金额
        TextView tv_price = helper.getView(R.id.tv_price);
        BigDecimalUtils.format(tv_price, item.getTotalPrice() + "", 12);

        helper.loadImage(R.id.iv_goods_picture, fragment.getContext(), item.getPicUrl())
                .setText(R.id.tv_goods_title, item.getName())
                //.setGone(R.id.tv_promotions_special, !TextUtils.isEmpty(promotionBatch))
                //.setText(R.id.tv_promotions_special, promotionBatch)
                //.setText(R.id.tv_promotions_offer, promotionOffer)
                //.setGone(R.id.tv_promotions_offer, !TextUtils.isEmpty(promotionOffer))
                //.setText(R.id.tv_promotions_integral, promotionIntegral)
                //.setGone(R.id.tv_promotions_integral, !TextUtils.isEmpty(promotionIntegral))
                //.setVisible(R.id.ly_active_sum, !item.isRemoved())
                .setChecked(R.id.cb_item_choice, item.isChecked())
                .addOnClickListener(R.id.ly_item);

        // 限购
        // .setText(R.id.tv_limit, String.format("限购%d件", item.getLimitCount()))
        // .setVisible(R.id.tv_limit, item.getLimitCount() > 0 && item.getLimitCount() <= 99 && !item.isRemoved())

        BuyWidget buyWidget = helper.getView(R.id.ly_buy_widget);

        buyWidget.setMinPurchaseQty(0);
        buyWidget.setStep(1);
        if(item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1){
            buyWidget.setMinPurchaseQty(item.getMinPurchaseQty());
            if(item.getMultiple() == 1){
                buyWidget.setStep(item.getMinPurchaseQty());
            }
            buyWidget.setBuyMin(0);
        }

        buyWidget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
        //设置库存最大值
        //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
        //buyWidget.setBuyMax(item.getStore());
        buyWidget.setCurrentNumber(item.getNum());
        buyWidget.setOnChangeValueListener((value, position) -> {
            updateGoodNum(item, buyWidget.getNumber());
        });
        buyWidget.setOnWarnListener(new BuyWidget.OnSimpleWareListener() {
            @Override
            public void onWarningForInventory(int inventory) {
                super.onWarningForInventory(inventory);
                ToastUtil.alertCenter(fragment.getContext(), "您当前所购买的商品，已超出活动档期内可购买数量");
            }

            @Override
            public void onWarningForBuyMax(int max) {
                super.onWarningForBuyMax(max);
                ToastUtil.alertCenter(fragment.getContext(), "已超过最大库存数量");
            }

            @Override
            public void onWarningForBuyMin(int min) {
                super.onWarningForBuyMin(min);
                removeClassesItemIfNeed(helper.getAdapterPosition(), item);
            }
        });

        helper.setOnClickListener(R.id.rl_delete, v -> {
            String itemIds = item.getItemId();
            deleteGoodsItem(itemIds, item);
        });
    }

    // 确定删除商品弹窗
    public void removeClassesItemIfNeed(int position, CartListBean.ProductList goodsVO) {
        new PromptNewPopup(fragment.getContext())
                .setImg()
                .setContent("确定要删除此商品？")
                .setLeftText("取消")
                .setRightText("确定")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String itemIds = goodsVO.getItemId();
                        deleteGoodsItem(itemIds, goodsVO);
                    }
                })
                .showPopupWindow();
    }

    // 修改商品数量
    @SuppressLint("CheckResult")
    private void updateGoodNum(CartListBean.ProductList productList, int num) {

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", productList.getItemId());
        options.put("mpId", productList.getMpId());
        options.put("num", num);

        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemNum(options)
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
                    // TODO: 2021/7/4
//                            getShopcarInfo();
                    if (o.getCode() != 0) {
                        ToastUtil.alertCenter(fragment.getContext(), o.getMessage());
                    }
                    EventBus.getDefault().post(new RefreshCartInfo());
                }, throwable -> {
                    ToastUtil.alertCenter(fragment.getContext(), throwable.getMessage());
                    // 修改失败重置数据
                    notifyDataSetChanged();
                });
    }

    // 删除商品
    @SuppressLint("CheckResult")
    public void deleteGoodsItem(String itemIds, CartListBean.ProductList goodsVO) {

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemIds", itemIds);

        RetrofitClient.getInstance()
                .getNewApiService()
                .removeItemBatch(options)
                .compose(fragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        ToastUtil.alertCenter(fragment.getContext(), "删除成功");
                        // 刷新整个列表 todo
//                        getShopcarInfo();
                        Iterator<CartListBean.ProductList> iterator = getData().iterator();
                        while (iterator.hasNext()) {
                            CartListBean.ProductList next = iterator.next();
                            if (itemIds.equals(next.getItemId())) {
                                iterator.remove();
                            }
                        }

//                        getData().remove(goodsVO);
                        notifyDataSetChanged();

                        EventBus.getDefault().post(new RefreshCartInfo());
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(fragment.getContext(), throwable.getMessage());
                });
    }

    /**
     * 按类型跳转店铺详情
     *
     * @param operateType 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
     * @param storeId     店铺ID
     */
    private void goTypeShopDetails(int operateType, long storeId) {
        switch (operateType) {
            case 0: // 到家商家
                ((SupportFragment) fragment).start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                break;
            case 3: // 服务类商家
                ((SupportFragment) fragment).start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                ((SupportFragment) fragment).start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                ((SupportFragment) fragment).start(new GroupFragment());
                break;
        }
    }
}