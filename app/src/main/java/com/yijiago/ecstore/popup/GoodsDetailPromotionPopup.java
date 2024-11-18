package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionInfoBean;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.fragment.classify.PromotionGoodsFragment;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * 客服商品订单弹框
 */
public class GoodsDetailPromotionPopup extends BasePopupWindow {
    private final SupportFragment fragment;
    private RecyclerView recyclerView;
    private PromotionInfoAdapter mAdapter;
    private String storeId;
    //促销类型等于这些的可以跳转 '1001', '1002', '1003', '1004', '1016', '1017'
    private List<Integer> list = new ArrayList<Integer>();
    private boolean daoJiaType;

    public GoodsDetailPromotionPopup(Context context, String goodsId,SupportFragment fragment,boolean daoJiaType) {
        super(context);
        this.fragment = fragment;
        this.daoJiaType = daoJiaType;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
        getPromotionInfo(goodsId);
        list.add(1001);
        list.add(1002);
        list.add(1003);
        list.add(1004);
        list.add(1016);
        list.add(1017);
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_goods_detail_promotion);
    }

    private void initViews() {
        findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GoodsDetailPromotionPopup.this.dismiss();
            }
        });
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_white)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        mAdapter = new PromotionInfoAdapter(null);
        recyclerView.setAdapter(mAdapter);
    }

    /**
     * 获取商品促销信息
     * 测试：2106200000004543
     */
    @SuppressLint("CheckResult")
    private void getPromotionInfo(String goodsId) {
        if (TextUtils.isEmpty(goodsId)) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsId);
        options.put("companyId", "2100001");
        options.put("platformId", "0");
        RetrofitClient.getInstance().getNewApiService()
                .getPromotionInfo(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
                    if (mAdapter == null) {
                        return;
                    }
                    List<PromotionInfoBean.PromotionInfo> promotionInfo = infoBean.getPromotionInfo();
                    if (promotionInfo == null || promotionInfo.isEmpty()) {
                        mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                        return;
                    }
                    for (PromotionInfoBean.PromotionsEntity promotion : promotionInfo.get(0).getPromotions()) {
                        mAdapter.setNewData(promotionInfo.get(0).getPromotions());
                    }

                }, throwable -> {
                    if (mAdapter != null) {
                        mAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                    }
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

    class PromotionInfoAdapter extends BaseQuickAdapter<PromotionInfoBean.PromotionsEntity, BaseViewHolderExt> {
        public PromotionInfoAdapter(@Nullable List<PromotionInfoBean.PromotionsEntity> data) {
            super(R.layout.popup_goods_detail_promotion_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionInfoBean.PromotionsEntity item) {
            if(!daoJiaType){
                if(!StringUtil.isEmpty(item.description)){
                    item.description = item.description.replace("免配送费","包邮");
                }
            }
            holder.setText(R.id.tv_promotion_name, item.ruleDesc);
            holder.setVisible(R.id.iv_right_arrow,list.contains(item.promotionType));
            CouponView couponView = holder.getView(R.id.tv_promotions_offer);
            couponView.setPromotionType(item.promotionType).setLeftText(item.iconText).setRigthText(item.description);
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (list.contains(item.promotionType)) {
                        dismiss();
                        fragment.start(PromotionGoodsFragment.newInstance(String.valueOf(item.promotionId), storeId));
                    }
                }
            });
        }
    }

    private PromotionCallBack promotionCallBack;

    public GoodsDetailPromotionPopup setPromotionCallBack(PromotionCallBack listener) {
        this.promotionCallBack = listener;
        return this;
    }

    public interface PromotionCallBack {
        void onCallBack();
    }
}
