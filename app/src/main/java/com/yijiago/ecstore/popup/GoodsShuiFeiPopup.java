package com.yijiago.ecstore.popup;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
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
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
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
 * 商品详情页--促销弹框
 */
public class GoodsShuiFeiPopup extends BasePopupWindow {

    private TextView tv_content;

    public GoodsShuiFeiPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
        getEntryTerm();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.goods_shuifei_view);
    }

    private void initViews() {
        tv_content = findViewById(R.id.tv_content);
        findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GoodsShuiFeiPopup.this.dismiss();
            }
        });
    }

    /**
     * 获取商品促销信息
     * 测试：2106200000004543
     */
    @SuppressLint("CheckResult")
    private void getEntryTerm() {
        Map<String, Object> options = new HashMap<>();
        options.put("entryType", 15);
        options.put("companyId", "2100001");
        options.put("status", "1");
        RetrofitClient.getInstance().getNewApiService()
                .getEntryTerm(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(infoBean -> {
                    Log.e("szfdzf",infoBean.content);
                    tv_content.setText(Html.fromHtml(infoBean.content));
                }, throwable -> {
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
        private CouponViewAdapter tagAdapter;

        public PromotionInfoAdapter(@Nullable List<PromotionInfoBean.PromotionsEntity> data) {
            super(R.layout.popup_goods_detail_promotion_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, PromotionInfoBean.PromotionsEntity item) {
            holder.setText(R.id.tv_promotion_name, item.getPromotionName());
            CouponView couponView = holder.getView(R.id.tv_promotions_offer);
            couponView.setPromotionType(item.promotionType).setLeftText(item.iconText).setRigthText(item.description);
//            recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
//            recyclerView.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
//                    .colorResId(R.color.color_white)
//                    .sizeResId(R.dimen.dp_8)
//                    .showLastDivider()
//                    .build());
//            tagAdapter = new CouponViewAdapter(null);
//            recyclerView.setAdapter(tagAdapter);
//            tagAdapter.setNewData(item.getPromotionRuleList());
        }
    }

//    static class PromotionTagAdapter extends BaseQuickAdapter<PromotionInfoBean.PromotionRuleListEntity, BaseViewHolderExt> {
//
//        public PromotionTagAdapter(@Nullable List<PromotionInfoBean.PromotionRuleListEntity> data) {
//            super(R.layout.popup_goods_detail_promotion_tag_item, data);
//        }
//
//        @Override
//        protected void convert(@NonNull BaseViewHolderExt holder, PromotionInfoBean.PromotionRuleListEntity item) {
//            CouponView couponView = holder.getView(R.id.cv_tag);
//            couponView.setLeftText(item.getIconText());
//            couponView.setRigthText(item.getDescription());
//        }
//    }

    private PromotionCallBack promotionCallBack;

    public GoodsShuiFeiPopup setPromotionCallBack(PromotionCallBack listener) {
        this.promotionCallBack = listener;
        return this;
    }

    public interface PromotionCallBack {
        void onCallBack();
    }
}
