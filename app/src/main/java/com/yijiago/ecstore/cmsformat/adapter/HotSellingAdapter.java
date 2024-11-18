package com.yijiago.ecstore.cmsformat.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.goods.view.BottomGuiGePop;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TagHelper;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * ClassName: GoodSearchAdapter
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.adapter
 * @date 2021/7/3 9:38 AM
 */
public class HotSellingAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

    private Context mContext;
    private String tuanZhangId;
    private BaseFragment mFragment;

    public HotSellingAdapter(Context context, BaseFragment mFragment) {
        super(R.layout.hot_selling_goods_item);
        this.mContext = context;
        this.mFragment = mFragment;
        tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {

        TextView iv_ranking = holder.getView(R.id.iv_ranking);

        if(holder.getAdapterPosition() == 0){
            iv_ranking.setBackgroundResource(R.mipmap.hot_selling_top1);
            iv_ranking.setText("");
        }else if(holder.getAdapterPosition() == 1){
            iv_ranking.setBackgroundResource(R.mipmap.hot_selling_top2);
            iv_ranking.setText("");
        }else if(holder.getAdapterPosition() == 2){
            iv_ranking.setBackgroundResource(R.mipmap.hot_selling_top3);
            iv_ranking.setText("");
        }else{
            iv_ranking.setBackgroundResource(R.mipmap.hot_selling_top_other);
            iv_ranking.setText((holder.getAdapterPosition()+1)+"");
        }

        //商品封面
        if (!StringUtil.isEmpty(bean.getPicUrl())) {
            holder.loadImage(R.id.iv_cover, holder.itemView.getContext(), bean.getPicUrl());
        } else {
            holder.loadGoodsImageWithDefault(R.id.iv_cover, holder.itemView.getContext(), "");
        }

        //商品名称
        TagTextView tagTextView = holder.getView(R.id.tv_title);
        tagTextView.setText(bean.getName());
        if (bean.getNewTypeOfOperation() != null && bean.getOperateType() == null && bean.getNewTypeOfOperation().getOperateType() != -1) {
            bean.setOperateType(bean.getNewTypeOfOperation().getOperateType() + "");
        }

        holder.setText(R.id.tv_sub_title, StringUtil.isEmpty(bean.getSubtitle()) ? "" : bean.getSubtitle());
        holder.setGone(R.id.tv_sub_title, !StringUtil.isEmpty(bean.getSubtitle()));

        if (bean.getStockNum() == 0) {
            //商品已售罄 库存等于0就是售馨
            holder.setGone(R.id.ll_shop_sell_out, true);
        } else {
            holder.setGone(R.id.ll_shop_sell_out, false);
        }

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
                if ("联盛团".equals(icon.getIconText())) {
                    isLianshenGroup = true;
                }
            }
            if (tempList.size() > 0) {
                recyclerView.setVisibility(View.VISIBLE);
                if (bean.getProductStatus() != null && "0".equals(bean.getProductStatus())) {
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

        //佣金
        if (!StringUtil.isEmpty(tuanZhangId)) {
            //团长身份
            holder.setText(R.id.tv_share, "分享赚￥" + PriceUtils.zHuan2(bean.getAmount()));
            holder.setVisible(R.id.tv_share, bean.getAmount() > 0 && bean.getStockNum() > 0);
        } else {
            //非团长身份
            holder.setVisible(R.id.tv_share, false);
        }

        //价格
        if (bean.getPrice() != 0) {
            String price = "¥" + PriceUtils.zHuan2(bean.getPrice());
            holder.setText(R.id.tv_price, price);
        } else {
            holder.setText(R.id.tv_price, "");
        }

        //服务类划线价
        if ("3".equals(bean.getOperateType())) {
            if (!isLianshenGroup) {
                if (bean.getMarketPrice() > 0 && bean.getMarketPrice() > bean.getPrice()) {
                    holder.setTextFormatPriceStrickout2(R.id.tv_origin_price, "¥" + PriceUtils.zHuan2(bean.getMarketPrice()));
                    holder.setGone(R.id.tv_origin_price, true);
                } else {
                    holder.setText(R.id.tv_origin_price, "");
                    holder.setGone(R.id.tv_origin_price, false);
                }
            }
        } else {
            if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
                holder.setTextFormatPriceStrickout2(R.id.tv_origin_price, "¥" + PriceUtils.zHuan2(bean.getOriginalPrice()));
                holder.setGone(R.id.tv_origin_price, true);
            } else {
                holder.setText(R.id.tv_origin_price, "");
                holder.setGone(R.id.tv_origin_price, false);
            }
        }

    }

    private ClickCallBackListener callBackListener;

    public void setClickCallBackListener(ClickCallBackListener listener) {
        this.callBackListener = listener;
    }

    public interface ClickCallBackListener {
        //item点击
        void onItemClick(GoodsSearchBean.ProductList bean);
    }

}
