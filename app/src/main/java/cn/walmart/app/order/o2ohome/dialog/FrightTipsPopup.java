package cn.walmart.app.order.o2ohome.dialog;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.o2ohome.model.PackingTipBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;

//运费说明
public class FrightTipsPopup extends BasePopupWindow {

    RecyclerView rv_packing_list;
    ImageView close;
    ArrayList<WalmartCheckoutBean.FrightSummary.FrightDa> frightDas = new ArrayList<>();

    public FrightTipsPopup(Context context, ArrayList<WalmartCheckoutBean.FrightSummary.FrightDa> frightDas) {
        super(context);
        this.frightDas = frightDas;
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_fright_tips);
    }


    private void initView() {
        rv_packing_list = findViewById(R.id.rv_packing_list);
        close = findViewById(R.id.close);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        rv_packing_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.transparent)
                .sizeResId(R.dimen.dp_18)
                .showLastDivider()
                .build());
        FrightListItemAdapter packingListItemAdapter = new FrightListItemAdapter(frightDas);
        rv_packing_list.setAdapter(packingListItemAdapter);

    }


    class FrightListItemAdapter extends BaseQuickAdapter<WalmartCheckoutBean.FrightSummary.FrightDa, BaseViewHolderExt> {
        public FrightListItemAdapter(@Nullable ArrayList<WalmartCheckoutBean.FrightSummary.FrightDa> data) {
            super(R.layout.popup_fright_tips_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean.FrightSummary.FrightDa item) {
            helper.setText(R.id.tv_title, item.frightName)
                    .setText(R.id.tv_price, "¥"+ PriceUtils.zHuan22(item.fright))
                    //.setGone(R.id.rl_base_fright, item.baseFright > 0)
                    .setText(R.id.tv_base_fright, "+¥"+PriceUtils.zHuan22(item.baseFright))
                    //.setGone(R.id.rl_over_weight_fees, item.overWeightFees > 0)
                    .setText(R.id.tv_over_weight_fees, "+¥"+PriceUtils.zHuan22(item.overWeightFees))
                    //.setGone(R.id.rl_over_distance_fees, item.overDistanceFees > 0)
                    .setText(R.id.tv_over_distance_fees, "+¥"+PriceUtils.zHuan22(item.overDistanceFees))
                    //.setGone(R.id.rl_full_discount, item.reduce > 0)
                    .setText(R.id.tv_full_discount, "-¥"+PriceUtils.zHuan22(item.reduce))
                    .setGone(R.id.rl_fees_tip, !StringUtil.isEmpty(item.descByCheckout))
                    .setText(R.id.tv_fees_tip, "运费："+item.descByCheckout)
                    .setGone(R.id.rl_other_fees_tip, !StringUtil.isEmpty(item.descByOther))
                    .setText(R.id.tv_other_fees_tip, "其他说明："+item.descByOther);;
        }
    }

    OnCloseListener onClosListener;

    public void setCloseListener(OnCloseListener onSuccessListener) {
        this.onClosListener = onSuccessListener;
    }

    public interface OnCloseListener {
        void close();
    }

}