package cn.walmart.app.popup;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.bundle.DataHolder;
import cn.walmart.app.order.o2ohome.model.StoreInfoItemBean;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

//放置位置说明
public class MultiGoodsDetailPopup extends BasePopupWindow {

    RecyclerView recycler_view;
    ImageView close;
    List<WalmartCheckoutBean.MpList> productList;
    TextView tv_total_weight;
    String orderWeight;

    public MultiGoodsDetailPopup(Context context, List<WalmartCheckoutBean.MpList> productList, String orderWeight) {
        super(context);
        setOutSideDismiss(true);
        this.productList = productList;
        this.orderWeight = orderWeight;
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_multi_goods);
    }

    private void initView() {
        recycler_view = findViewById(R.id.recycler_view);
        close = findViewById(R.id.close);
        tv_total_weight = findViewById(R.id.tv_total_weight);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        MultiDetailAdapter detailAdapter = new MultiDetailAdapter(productList, getContext());
        recycler_view.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_view.setAdapter(detailAdapter);
        if(!StringUtil.isEmpty(orderWeight)){
            tv_total_weight.setText("包裹重量约为："+ PriceUtils.zHuan2String2(orderWeight)+"kg");
        }
    }


    static class MultiDetailAdapter extends BaseQuickAdapter<WalmartCheckoutBean.MpList, BaseViewHolderExt> {
        private final Context mContext;

        public MultiDetailAdapter(@Nullable List<WalmartCheckoutBean.MpList> data, Context context) {
            super(R.layout.home_checkout_goods_list_item, data);
            this.mContext = context;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, WalmartCheckoutBean.MpList productBean) {
            ImageView imageView = holder.getView(R.id.iv_goods_cover);
            Glide.with(mContext).load(productBean.getPicUrl()).fitCenter().into(imageView);
            holder.setVisible(R.id.rl_once_shop_info, true);
            holder.setText(R.id.tv_goods_name, productBean.getMpName());
            StringBuilder builderTag = new StringBuilder();
            /*for (CheckoutBean.PropertyTagBean tag : productBean.getPropertyTags()) {
                builderTag.append(tag.getName()).append(":").append(tag.getValue()).append(" ");
            }
            if (TextUtils.isEmpty(builderTag.toString())) {
                holder.setGone(R.id.tv_goods_specs, false);
                if (!TextUtils.isEmpty(productBean.getCheckProductAttr())) {
                    holder.setGone(R.id.tv_goods_specs, true);
                    holder.setText(R.id.tv_goods_specs, productBean.getCheckProductAttr());
                }
            } else {
                holder.setGone(R.id.tv_goods_specs, true);
                if (!TextUtils.isEmpty(productBean.getCheckProductAttr())) {
                    holder.setText(R.id.tv_goods_specs, builderTag.toString() + "," + productBean.getCheckProductAttr());
                } else {
                    holder.setText(R.id.tv_goods_specs, builderTag.toString());
                }
            }*/
            holder.setText(R.id.tv_goods_price, "￥" + productBean.getProductAmount() + "");
            holder.setText(R.id.tv_goods_count, "x" + productBean.getNum());
        }
    }

}