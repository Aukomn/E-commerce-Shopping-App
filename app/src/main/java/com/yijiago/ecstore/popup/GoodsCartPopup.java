package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionInfoBean;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 商品详情页--购物车弹框
 */
public class GoodsCartPopup extends BasePopupWindow {
    private RecyclerView recyclerView;
    private GoodsCartAdapter mAdapter;
    /**
     * 包装费
     */
    private TextView tvPackerFee;

    /**
     * 底部购物车view
     */
    private BadgeValueTextView badgeValueTextView;
    private TextView fee;
    private TextView price;
    private TextView confirm;
    private TextView tip;
    private ImageView shopcard;

    public GoodsCartPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
        getPromotionInfo();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_goods_cart);
    }

    private void initViews() {
        //清空购物车
        findViewById(R.id.tv_clean_cart).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
        tvPackerFee = findViewById(R.id.tv_packer_fee);
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_white)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        mAdapter = new GoodsCartAdapter(null);
        recyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                ToastUtil.alert(getContext(), "跳到哪去");
            }
        });

        badgeValueTextView = findViewById(R.id.count);
        fee = findViewById(R.id.fee);
        shopcard = findViewById(R.id.shopcard);
        price = findViewById(R.id.price);
        confirm = findViewById(R.id.confirm);
        tip = findViewById(R.id.tip);
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });
        shopcard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });
    }

    /**
     * 获取商品促销信息
     */
    @SuppressLint("CheckResult")
    private void getPromotionInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", "2106200000004543");
        options.put("companyId", "2100001");
        options.put("platformId", "0");
        RetrofitClient.getInstance().getNewApiService()
                .getPromotionInfo(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
//                    if (mAdapter == null) {
//                        return;
//                    }
//                    List<PromotionInfoBean.PromotionInfo> promotionInfo = infoBean.getPromotionInfo();
//                    if (promotionInfo == null || promotionInfo.isEmpty()) {
//                        mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
//                        return;
//                    }
//                    mAdapter.setNewData(promotionInfo.get(0).getPromotions());
                }, throwable -> {
//                    if (mAdapter != null) {
//                        mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
//                    }
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    class GoodsCartAdapter extends BaseQuickAdapter<PromotionInfoBean.PromotionsEntity, BaseViewHolderExt> {

        public GoodsCartAdapter(@Nullable List<PromotionInfoBean.PromotionsEntity> data) {
            super(R.layout.popup_goods_cart_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionInfoBean.PromotionsEntity item) {
            holder.setText(R.id.tv_shop_name, item.getPromotionName());
            holder.setText(R.id.tv_shop_tag, item.getPromotionName());
            holder.setText(R.id.tv_price_integer, item.getPromotionName());
            holder.setText(R.id.tv_price_decimal, item.getPromotionName());

            BuyWidget buyWidget = holder.getView(R.id.ly_buy_widget);
            buyWidget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
            //设置库存最大值
            //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
            //buyWidget.setBuyMax(item.getStore());
            //buyWidget.setCurrentNumber(item.getNum());
            buyWidget.setOnChangeValueListener((value, position) -> {
                //updateGoodNum(item, buyWidget.getNumber());
            });
            buyWidget.setOnWarnListener(new BuyWidget.OnSimpleWareListener() {
                @Override
                public void onWarningForInventory(int inventory) {
                    super.onWarningForInventory(inventory);
                    ToastUtil.alertCenter(getContext(), "您当前所购买的商品，已超出活动档期内可购买数量");
                }

                @Override
                public void onWarningForBuyMax(int max) {
                    super.onWarningForBuyMax(max);
                    ToastUtil.alertCenter(getContext(), "已超过最大库存数量");
                }

                @Override
                public void onWarningForBuyMin(int min) {
                    super.onWarningForBuyMin(min);
                    //removeClassesItemIfNeed(helper.getAdapterPosition(), item);
                }
            });
        }
    }


    private PromotionCallBack promotionCallBack;

    public GoodsCartPopup setPromotionCallBack(PromotionCallBack listener) {
        this.promotionCallBack = listener;
        return this;
    }

    public interface PromotionCallBack {
        void onCallBack();
    }
}
