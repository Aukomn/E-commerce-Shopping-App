package cn.walmart.app.order.o2ohome.adapter;


import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.bundle.DataHolder;
import cn.walmart.app.cmsformat.adapter.HotSellingAdapter;
import cn.walmart.app.depositcard.dialog.DepositCardBillDialog;
import cn.walmart.app.order.layout.DistributeFeeLayout;
import cn.walmart.app.order.o2ohome.dialog.DeliveryTimeListDialog;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.platform.membercode.mode.PaymentChannelVO;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.bean.ShopBean;
import cn.walmart.app.popup.MultiGoodsDetailPopup;
import cn.walmart.app.popup.PlacementLocationTipsPopup;
import cn.walmart.app.popup.ShopListPopup;
import cn.walmart.app.popup.StoreInfoPopup;
import cn.walmart.app.popup.TemporaryStoragePopup;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.SeaEditText;
import cn.walmart.app.widget.keyboad.KeyboardVisibleEvent;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;

public class MultiFloorOrdersAdapter extends BaseQuickAdapter<WalmartCheckoutBean, BaseViewHolderExt> {

    private final BaseFragment fragment;
    private boolean isMultiFloor;//是否是多业态
    private boolean isSplitOrder;//是否是拆单
    private boolean isTextChangedProgrammatically;//备注是否是赋值

    private final HashMap<String,String> reMakeMap=new HashMap<>();

    private void setReMake(String reMake,WalmartCheckoutBean item) {
       reMakeMap.put(item.getDeliveryType()+"",reMake);
    }

    public HashMap<String, String> getReMakeMap() {
        return reMakeMap;
    }

    public MultiFloorOrdersAdapter(@Nullable List<WalmartCheckoutBean> data, BaseFragment fragment) {
        super(R.layout.home_checkout_multi_floor_item, data);
        this.fragment = fragment;
    }

    @Override
    protected BaseViewHolderExt onCreateDefViewHolder(ViewGroup parent, int viewType) {
        return super.onCreateDefViewHolder(parent, viewType);
    }

    @NonNull
    @Override
    public BaseViewHolderExt onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return super.onCreateViewHolder(parent, viewType);
    }
     private boolean isSureClick=false;
     private String oldSpJson;
    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean item) {
        helper.setIsRecyclable(false);
        isMultiFloor = getData().size() > 1;
        /*//判断是否是多个商品，展示UI不同
        int hasNotSupportReturnPolicy = item.getHasNotSupportReturnPolicy();
        String orderWeight = item.getOrderWeight();*/
        if(item.getMpListSplitOrder() != null && item.getMpListSplitOrder().size() > 0){
            isSplitOrder = true;
        } else {
            isSplitOrder = false;
            List<WalmartCheckoutBean.SplitOrderInformation> mpListSplitOrder = new ArrayList<>();
            List<WalmartCheckoutBean.MpList> mpList = item.getMpList();
            WalmartCheckoutBean.SplitOrderInformation splitOrderInformation = new WalmartCheckoutBean.SplitOrderInformation();
            splitOrderInformation.mpList = mpList;
            splitOrderInformation.hasNotSupportReturnPolicy = item.getHasNotSupportReturnPolicy();
            splitOrderInformation.orderWeight = item.getOrderWeight();
            splitOrderInformation.productOriginalAmount = item.getProductOriginalAmount();
            splitOrderInformation.num = item.getNum();
            splitOrderInformation.isSplit = false;
            mpListSplitOrder.add(splitOrderInformation);
            item.setMpListSplitOrder(mpListSplitOrder);
        }
        helper.setGone(R.id.iv_jisu_split_order_tips, isSplitOrder);
        if(!StringUtil.isEmpty(item.getSplitOrderComment())){
            helper.setText(R.id.iv_jisu_split_order_tips, item.getSplitOrderComment());
        }
        RecyclerView rv_order_goods_list = helper.getView(R.id.rv_order_goods_list);
        OrderGoodsItemAdapter orderGoodsItemAdapter = new OrderGoodsItemAdapter(item.getMpListSplitOrder());
        rv_order_goods_list.setAdapter(orderGoodsItemAdapter);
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
            //ll_package_price_sub.setVisibility(View.VISIBLE);
            helper.setText(R.id.tv_package_price, "￥"+PriceUtils.zHuan22(packageAmount));
        }
        Log.v("dsaaaa","isMultiFloor=="+isMultiFloor);
        dflDistributeFee.setVisibility(isMultiFloor ? View.VISIBLE : View.GONE);
        ll_package_price_sub.setVisibility(isMultiFloor ? View.VISIBLE : View.GONE);
        //订单类型 1极速达
        int deliveryType = item.getDeliveryType();
        helper.setGone(R.id.iv_reach_time_arrow, deliveryType != 3);
        helper.setGone(R.id.ll_placement_location,deliveryType!= 3);
        if(deliveryType == 1){
            helper.setBackgroundRes(R.id.tv_shop_type, R.mipmap.delivery_type_1_icon);
        } else if (deliveryType == 2) {
            helper.setBackgroundRes(R.id.tv_shop_type, R.mipmap.delivery_type_2_icon);
        } else if (deliveryType == 3) {
            helper.setBackgroundRes(R.id.tv_shop_type, R.mipmap.delivery_type_3_icon);
        }
        WalmartCheckoutBean.SpecifyLocation specifyLocation = item.getSpecifyLocation();
        if(specifyLocation != null){
            String placeCode = specifyLocation.getPlaceCode();
            List<WalmartCheckoutBean.PlaceList> placeList = specifyLocation.getPlaceList();
            TextView tv=helper.getView(R.id.tv_location_index);
            if(placeCode != null && placeList != null && placeList.size() > 0){
                for(WalmartCheckoutBean.PlaceList placeItem : placeList){
                    if(placeCode.equals(placeItem.getCode())){
                        helper.setText(R.id.tv_location_index, placeItem.getName());
                    }
                }
                tv.setHint("");
            } else {
                tv.setHint("请选择");
                tv.setText("");
                if(isSureClick){
                    isSureClick=false;
                    ToastUtil.alertCenter(mContext,"已关闭设置，下单后请保持手机畅通");
                }
            }
        }
        SeaEditText etRemark = helper.getView(R.id.et_remark);
        etRemark.setHintTextColor(ContextCompat.getColor(mContext, R.color.color_888E91));
        String note = item.getNote();
        Log.d("mike_","item.getOrderId11:"+item.getOrderId() +" note:"+note);
        if(!StringUtil.isEmpty(note)){
            //isTextChangedProgrammatically = true;
            etRemark.setText(note);
        } else {
            String reMake=reMakeMap.get(item.getDeliveryType()+"");
            Log.d("mike_","item.getOrderId11:"+item.getOrderId() +" remake:"+reMake);
            if(TextUtils.isEmpty(reMake)){
                etRemark.setText("");
            }else{
                etRemark.setText(reMake);
            }
        }
        etRemark.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!isTextChangedProgrammatically) {
                    String reMake = etRemark.getText().toString();
                    callBackListener.onItemRemark(item, reMake);
                    Log.d("mike_","item.getOrderId:"+item.getOrderId() +" remake:"+reMake);
                    setReMake(reMake,item);
                }
                // 重置标志位，确保下次输入时标志位是false
                isTextChangedProgrammatically = false;
            }
        });
        Gson gson = new Gson();
        oldSpJson= gson.toJson(specifyLocation);
        helper.setText(R.id.tv_shop_name, item.getStoreName())
                .setOnClickListener(R.id.tv_location_index, v -> {
                    WalmartCheckoutBean.SpecifyLocation sp=specifyLocation;
                    if(isSureClick){
                    }else{
                        sp=gson.fromJson(oldSpJson,WalmartCheckoutBean.SpecifyLocation.class);
                    }
                    TemporaryStoragePopup temporaryStoragePopup = new TemporaryStoragePopup(fragment.getContext(), fragment, sp);
                    WalmartCheckoutBean.SpecifyLocation finalSp = sp;
                    temporaryStoragePopup.mCallBack = new TemporaryStoragePopup.CallBack() {
                        @Override
                        public void callBack() {
                            isSureClick=true;
                            item.setSpecifyLocation(finalSp);
                            callBackListener.onItemPosition(item);
                        }
                    };
                    temporaryStoragePopup.showPopupWindow();
                })
                .setOnClickListener(R.id.tv_reach_time, v -> {
                    if(estimateDateTimeList != null && estimateDateTimeList.size() > 0){
                        showDeliveryTime(estimateDateTimeList, item);
                    }
                })
                .setOnClickListener(R.id.tv_store_info, v -> {
                    WalmartCheckoutBean.StoreInfo storeInfo = item.getStoreInfo();
                    StoreInfoPopup storeInfoPopup = new StoreInfoPopup(fragment.getContext(), storeInfo);
                    storeInfoPopup.showPopupWindow();
                }).setOnClickListener(R.id.tv_placement_location_tips, v -> {
                    PlacementLocationTipsPopup placementLocationTipsPopup = new PlacementLocationTipsPopup(fragment.getContext());
                    placementLocationTipsPopup.showPopupWindow();
                });


    }

    private static final Map<Integer, Integer> mPriceTagMap = new HashMap<>();
    static {
        mPriceTagMap.put(1400, R.drawable.ic_new_price);
        mPriceTagMap.put(1500, R.drawable.ic_instant_price);
    }
    /**
     * 处理商品信息
     */
    private void handlerGoodsInfo(BaseViewHolderExt helper,WalmartCheckoutBean.SplitOrderInformation item, int interestsIndex) {
        List<WalmartCheckoutBean.MpList> productList = item.mpList;
        int hasNotSupportReturnPolicy = item.hasNotSupportReturnPolicy;
        String orderWeight = item.orderWeight;
        int num = item.num;
        RelativeLayout rlMultiGoodsItem = helper.getView(R.id.rl_multi_goods_item);
        RelativeLayout rlOnceShopInfo = helper.getView(R.id.rl_once_shop_info);
        RecyclerView rv_multi_goods_list = helper.getView(R.id.rv_multi_goods_list);
        TextView tv_multi_count = helper.getView(R.id.tv_multi_count);
        TextView tv_multi_goods_price = helper.getView(R.id.tv_multi_goods_price);
        RoundedImageView ivGoodsCover = helper.getView(R.id.iv_goods_cover);
        TextView tvGoodsName = helper.getView(R.id.tv_goods_name);
        TextView tvGoodsPrice = helper.getView(R.id.tv_goods_price);
        //TextView tvGoodsMarketPrice = helper.getView(R.id.tv_goods_market_price);
        TextView tvGoodsCount = helper.getView(R.id.tv_goods_count);
        TextView tv_return_goods_type = helper.getView(R.id.tv_return_goods_type);
        tv_multi_count.setText("共" + num + "件");
        tv_multi_goods_price.setText("￥"+PriceUtils.zHuan22(item.productOriginalAmount));
        if (productList != null && productList.size() > 1) {
            //多商品类表信息
            DataHolder.getInstance().setProductList(productList);

            //多个商品
            rlMultiGoodsItem.setVisibility(View.VISIBLE);
            rlOnceShopInfo.setVisibility(View.GONE);


            MultiGoodsItemAdapter multiGoodsItemAdapter = new MultiGoodsItemAdapter(productList);
            rv_multi_goods_list.setAdapter(multiGoodsItemAdapter);
            helper.setOnClickListener(R.id.rl_multi_goods_item, v -> {
                MultiGoodsDetailPopup multiGoodsDetailPopup = new MultiGoodsDetailPopup(fragment.getContext(), productList, orderWeight, interestsIndex, item.isSplit);
                multiGoodsDetailPopup.showPopupWindow();
            });
        } else if (productList != null && productList.size() > 0) {
            //单个商品信息
            rlMultiGoodsItem.setVisibility(View.GONE);
            rlOnceShopInfo.setVisibility(View.VISIBLE);
            WalmartCheckoutBean.MpList productBean = productList.get(0);

            Glide.with(fragment.getContext()).load(productBean.getPicUrl())
                    .placeholder(R.mipmap.ic_defualt_picture)
                    .error(R.mipmap.ic_defualt_picture)
                    .fitCenter().into(ivGoodsCover);
            tvGoodsName.setText(productBean.getMpName());

            //商品价格
            tvGoodsPrice.setText("￥"+PriceUtils.zHuan2(productBean.getSalePrice()));

            //划线价
            /*if (productBean.getSalePrice() > productBean.getFinalPrice()) {
                tvGoodsMarketPrice.setVisibility(View.VISIBLE);
                tvGoodsMarketPrice.setText(PriceUtils.formatPrice(productBean.getSalePrice()));
                tvGoodsMarketPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                tvGoodsMarketPrice.setVisibility(View.GONE);
                tvGoodsCount.setText("x" + productBean.getNum());
            }*/
            //商品数量
            tvGoodsCount.setText("x" + productBean.getNum());
            //不用这个判断
            //tv_return_goods_type.setVisibility(hasNotSupportReturnPolicy == 1 ? View.VISIBLE : View.GONE);
            tv_return_goods_type.setVisibility(productBean.getReturnPolicy() == 0 ? View.VISIBLE : View.GONE);
            ImageView ivNewPrice=helper.getView(R.id.iv_new_price);
            if ("1400".equals(productBean.getMainHermesType())) {
                ivNewPrice.setVisibility(View.VISIBLE);
                tvGoodsPrice.setText(PriceUtils.formatPrice(productBean.getHermesPrice()));
            }else{
                ivNewPrice.setVisibility(View.GONE);
            }
        }
    }

    private DeliveryTimeListDialog timeListDialog;
    private final Map<Long, WalmartCheckoutBean.EstimateTimeList> checkedMap = new HashMap<>();
    private void showDeliveryTime(List<WalmartCheckoutBean.EstimateDateTimeList> estimateDateTimeList, WalmartCheckoutBean item) {
        WalmartCheckoutBean.DeliveryMode deliveryMode = item.getDeliveryMode();
        if(deliveryMode != null){
            WalmartCheckoutBean.EstimateTimeList estimateTime = new WalmartCheckoutBean.EstimateTimeList();
            estimateTime.setBeginTime(deliveryMode.getEstimateStartTime());
            estimateTime.setEndTime(deliveryMode.getEstimateEndTime());
            estimateTime.setEstimateDate(deliveryMode.getEstimateDate());
            checkedMap.put(item.getOrderId(), estimateTime);
        }
        timeListDialog = new DeliveryTimeListDialog(fragment.getContext(), fragment, checkedMap);
        timeListDialog.setOrderId(item.getOrderId());
        timeListDialog.setTimeData(estimateDateTimeList);
        timeListDialog.setUpdateTimeCallBack(new DeliveryTimeListDialog.UpdateTimeCallBack() {
            @Override
            public void onCallBack(WalmartCheckoutBean.EstimateTimeList data) {
                //advanceFlag == 0  一小时送达
                if (data == null) {
                    return;
                }
                callBackListener.onItemClick(data, item);
                Log.v("dsasasss","=="+item.getOrderId());
                //checkedMap.put(item.getOrderId(), data);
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
        void onItemRemark(WalmartCheckoutBean item, String remark);
    }

    public class OrderGoodsItemAdapter extends BaseQuickAdapter<WalmartCheckoutBean.SplitOrderInformation, BaseViewHolderExt> {

        int interestsIndex = 1;
        public OrderGoodsItemAdapter(@Nullable List<WalmartCheckoutBean.SplitOrderInformation> data) {
            super(R.layout.order_goods_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean.SplitOrderInformation item) {
            helper.setGone(R.id.tv_order_num, item.isSplit);
            helper.setText(R.id.tv_order_num, "配送单"+interestsIndex);
            handlerGoodsInfo(helper, item, interestsIndex);
            interestsIndex++;
        }

    }

    public class MultiGoodsItemAdapter extends BaseQuickAdapter<WalmartCheckoutBean.MpList, BaseViewHolderExt> {

        int interestsIndex = 1;
        public MultiGoodsItemAdapter(@Nullable List<WalmartCheckoutBean.MpList> data) {
            super(R.layout.home_checkout_multi_goods_item_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean.MpList item) {
            RoundedImageView iv_multi_cover_1 = helper.getView(R.id.iv_multi_cover_1);
            Glide.with(fragment.getContext()).load(item.getPicUrl())
                    .placeholder(R.mipmap.ic_defualt_picture)
                    .error(R.mipmap.ic_defualt_picture)
                    .fitCenter().into(iv_multi_cover_1);
        }

    }

}