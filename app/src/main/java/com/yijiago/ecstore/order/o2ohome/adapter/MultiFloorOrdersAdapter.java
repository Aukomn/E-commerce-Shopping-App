package com.yijiago.ecstore.order.o2ohome.adapter;


import android.graphics.Paint;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.bundle.DataHolder;
import com.yijiago.ecstore.cmsformat.adapter.HotSellingAdapter;
import com.yijiago.ecstore.depositcard.dialog.DepositCardBillDialog;
import com.yijiago.ecstore.order.layout.DistributeFeeLayout;
import com.yijiago.ecstore.order.o2ohome.dialog.DeliveryTimeListDialog;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.bean2.WalmartCheckoutBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.popup.ShopListPopup;
import com.yijiago.ecstore.popup.TemporaryStoragePopup;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

public class MultiFloorOrdersAdapter extends BaseQuickAdapter<WalmartCheckoutBean, BaseViewHolderExt> {

    private BaseFragment fragment;

    public MultiFloorOrdersAdapter(@Nullable List<WalmartCheckoutBean> data, BaseFragment fragment) {
        super(R.layout.home_checkout_multi_floor_item, data);
        this.fragment = fragment;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean item) {
        //判断是否是多个商品，展示UI不同
        List<WalmartCheckoutBean.MpList> mpList = item.getMpList();
        handlerGoodsInfo(helper, mpList);
        //预计送达时间
        WalmartCheckoutBean.DeliveryInfo deliveryInfo = item.getDeliveryInfo();
        String deliverDesc = deliveryInfo.getDeliveryDesc();
        List<WalmartCheckoutBean.EstimateDateTimeList> estimateDateTimeList = deliveryInfo.getEstimateDateTimeList();
        helper.setText(R.id.tv_reach_time, deliverDesc);
        //配送费
        DistributeFeeLayout dflDistributeFee = helper.getView(R.id.dfl_distribute_fee);
        dflDistributeFee.setDistributeData(item);
        LinearLayout ll_package_price_sub = helper.getView(R.id.ll_package_price_sub);
        double packageAmount = item.getPackageAmount();
        if(packageAmount > 0){
            ll_package_price_sub.setVisibility(View.VISIBLE);
            helper.setText(R.id.tv_package_price, "￥"+packageAmount+"");
        }
        //订单类型 1极速达
        int deliveryType = item.getDeliveryType();
        helper.setGone(R.id.iv_reach_time_arrow, deliveryType == 1);
        if(deliveryType == 1){
            helper.setBackgroundRes(R.id.tv_shop_type, R.mipmap.delivery_type_2_icon);
        } else if (deliveryType == 2) {
            helper.setBackgroundRes(R.id.tv_shop_type, R.mipmap.delivery_type_2_icon);
        } else if (deliveryType == 3) {
            helper.setBackgroundRes(R.id.tv_shop_type, R.mipmap.delivery_type_3_icon);
        }
        WalmartCheckoutBean.SpecifyLocation specifyLocation = item.getSpecifyLocation();
        helper.setText(R.id.tv_shop_name, item.getStoreName())
                .setOnClickListener(R.id.tv_location_index, v -> {
                    TemporaryStoragePopup temporaryStoragePopup = new TemporaryStoragePopup(fragment.getContext(), fragment, specifyLocation);
                    temporaryStoragePopup.mCallBack = new TemporaryStoragePopup.CallBack() {
                        @Override
                        public void callBack() {
                            callBackListener.onItemPosition(item);
                        }
                    };
                    temporaryStoragePopup.showPopupWindow();
                })
                .setOnClickListener(R.id.tv_reach_time, v -> {
                    if(estimateDateTimeList != null && estimateDateTimeList.size() > 0){
                        showDeliveryTime(estimateDateTimeList, item);
                    }
                });

    }

    /**
     * 处理商品信息
     */
    private void handlerGoodsInfo(BaseViewHolderExt helper,List<WalmartCheckoutBean.MpList> productList) {
        RelativeLayout rlMultiGoodsItem = helper.getView(R.id.rl_multi_goods_item);
        RelativeLayout rlOnceShopInfo = helper.getView(R.id.rl_once_shop_info);
        RoundedImageView ivMultiCover1 = helper.getView(R.id.iv_multi_cover_1);
        RoundedImageView ivMultiCover2 = helper.getView(R.id.iv_multi_cover_2);
        RoundedImageView ivMultiCover3 = helper.getView(R.id.iv_multi_cover_3);
        List<RoundedImageView> ivMultiCovers = new ArrayList<>();
        ivMultiCovers.add(ivMultiCover1);
        ivMultiCovers.add(ivMultiCover2);
        ivMultiCovers.add(ivMultiCover3);
        RoundedImageView ivGoodsCover = helper.getView(R.id.iv_goods_cover);
        TextView tvGoodsName = helper.getView(R.id.tv_goods_name);
        TextView tvGoodsPrice = helper.getView(R.id.tv_goods_price);
        TextView tvGoodsMarketPrice = helper.getView(R.id.tv_goods_market_price);
        TextView tvGoodsCount = helper.getView(R.id.tv_goods_count);
        TextView tvGoodsSpecs = helper.getView(R.id.tv_goods_specs);
        if (productList != null && productList.size() > 1) {
            //多商品类表信息
            DataHolder.getInstance().setProductList(productList);

            //多个商品
            rlMultiGoodsItem.setVisibility(View.VISIBLE);
            rlOnceShopInfo.setVisibility(View.GONE);
            for (ImageView multiCover : ivMultiCovers) {
                multiCover.setVisibility(View.GONE);
            }
            for (int i = 0; i < productList.size(); i++) {
                if (i >= 3) {
                    break;
                }
                WalmartCheckoutBean.MpList productBen = productList.get(i);
                ivMultiCovers.get(i).setVisibility(View.VISIBLE);
                Glide.with(fragment.getContext()).load(productBen.getPicUrl()).fitCenter().into(ivMultiCovers.get(i));
            }
        } else if (productList != null && productList.size() > 0) {
            //单个商品信息
            rlMultiGoodsItem.setVisibility(View.GONE);
            rlOnceShopInfo.setVisibility(View.VISIBLE);
            WalmartCheckoutBean.MpList productBean = productList.get(0);

            Glide.with(fragment.getContext()).load(productBean.getPicUrl()).fitCenter().into(ivGoodsCover);
            tvGoodsName.setText(productBean.getMpName());

            //商品价格
            tvGoodsPrice.setText(PriceUtils.formatPrice(productBean.getFinalPrice()));

            //划线价
            if (productBean.getSalePrice() > productBean.getFinalPrice()) {
                tvGoodsMarketPrice.setVisibility(View.VISIBLE);
                tvGoodsMarketPrice.setText(PriceUtils.formatPrice(productBean.getSalePrice()));
                tvGoodsMarketPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                tvGoodsMarketPrice.setVisibility(View.GONE);
                tvGoodsCount.setText("x" + productBean.getNum());
            }
            //商品数量
            tvGoodsCount.setText("x" + productBean.getNum());
        }
    }

    private DeliveryTimeListDialog timeListDialog;
    private void showDeliveryTime(List<WalmartCheckoutBean.EstimateDateTimeList> estimateDateTimeList, WalmartCheckoutBean item) {
        timeListDialog = new DeliveryTimeListDialog(fragment.getContext(), fragment);
        timeListDialog.setTimeData(estimateDateTimeList);
        timeListDialog.setUpdateTimeCallBack(new DeliveryTimeListDialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(WalmartCheckoutBean.EstimateTimeList data) {
                //advanceFlag == 0  一小时送达
                if (data == null) {
                    return;
                }
                callBackListener.onItemClick(data, item);
            }
        });
        if (!timeListDialog.isShowing()) {
            timeListDialog.show();
        }
    }

    private ClickCallBackListener callBackListener;

    public void setClickCallBackListener(ClickCallBackListener listener) {
        this.callBackListener = listener;
    }

    public interface ClickCallBackListener {
        //item点击
        void onItemClick(WalmartCheckoutBean.EstimateTimeList data, WalmartCheckoutBean item);
        void onItemPosition(WalmartCheckoutBean item);
    }

}