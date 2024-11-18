package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class AfterSaleGoodsPopup extends BasePopupWindow {
    Context mContext;
    private RecyclerView recyclerView;
    private List<OrderListBean.Items> goodsList = new ArrayList<>();

    public AfterSaleGoodsPopup(Context context, List<OrderListBean.Items> goodsList) {
        super(context);
        mContext = context;
        this.goodsList = goodsList;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.CENTER);
        initViews();
    }

    private void initViews() {
        if (goodsList.size() > 3) {
            goodsList = goodsList.subList(0,3);
        }
        recyclerView = findViewById(R.id.phone_recy);
        GoodsItemAdapter adapter = new GoodsItemAdapter(goodsList);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.tv_confirm).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        findViewById(R.id.ly_item).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_after_sale_list);
    }


    class GoodsItemAdapter extends BaseQuickAdapter<OrderListBean.Items, BaseViewHolderExt> {
        public GoodsItemAdapter(@Nullable List<OrderListBean.Items> data) {
            super(R.layout.popup_after_sale_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OrderListBean.Items item) {
            ImageLoaderUtil.displayRoundImage(helper.getView(R.id.iv_shop_icon), item.getProductPicPath(), 12);
            helper.setText(R.id.tv_title, item.getProductCname())
                    .setText(R.id.tv_price, PriceUtils.formatPrice(item.getProductPriceFinal(), false))
                    .setText(R.id.tv_num, "x"+item.getRefundingNum());
        }
    }
}
