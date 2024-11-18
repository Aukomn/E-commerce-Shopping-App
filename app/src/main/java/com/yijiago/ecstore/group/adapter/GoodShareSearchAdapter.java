package com.yijiago.ecstore.group.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.Result2;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.AttrBean;
import com.yijiago.ecstore.platform.goods.bean.AttrData;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.platform.goods.view.BottomGuiGePop;
import com.yijiago.ecstore.platform.search.adapter.CouponViewAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.usercenter.bean.GroupOrderBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.TagHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.business.BuyWidget;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: GoodSearchAdapter
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.adapter
 * @date 2021/7/3 9:38 AM
 */
public class GoodShareSearchAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

    private Context mContext;
    private String tuanZhangId;
    private BottomGuiGePop bottomGuiGePop;
    private BaseFragment mFragment;

    public GoodShareSearchAdapter(Context context, List<GoodsSearchBean.ProductList> data, BaseFragment mFragment) {
        super(R.layout.group_custom_share_goods_item, data);
        this.mContext = context;
        this.mFragment = mFragment;
        tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        //商品封面
        holder.loadImage(R.id.iv_cover, holder.itemView.getContext(), bean.getPicUrl());

        //商品名称
        TagTextView tagTextView = holder.getView(R.id.tv_title);
        String tagText = "";
        String bgColor = "";
        if (bean.getNewTypeOfOperation() != null && !TextUtils.isEmpty(bean.getNewTypeOfOperation().getIconText())) {
            tagText = bean.getNewTypeOfOperation().getIconText();
            bgColor = bean.getNewTypeOfOperation().getBgColor();
        }

        if (getSelectData().size()>=3){
            for (int i = 0; i < getSelectData().size(); i++) {
                if (getSelectData().get(i)==bean){
                    holder.setGone(R.id.group_share_zhutui, true);
                }
            }
        }else {
            for (int i = 0; i < getSelectData().size(); i++) {
                if (getSelectData().get(i)==bean){
                    holder.setGone(R.id.group_share_zhutui, false);
                    holder.setGone(R.id.iv_zhutui, false);
                    bean.setAllSlect(false);


                }
            }
        }


        tagTextView.setContentAndTag(bean.getName(), tagText, TagHelper.getDrawable(bgColor));
        holder.addOnClickListener(R.id.iv_select);
        if (bean.isSlect()) {
            ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
//            holder.setGone(R.id.group_share_zhutui, true);
        } else {
            ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_unselected);
             holder.setGone(R.id.group_share_zhutui, false);
             holder.setGone(R.id.iv_zhutui, false);
        }

        if (getSelectData().size() >= 3) {
            if (bean.isSlect()) {
                ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
            } else {
                ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.group_share_unclick_fouse);
                ((ImageView) holder.getView(R.id.iv_select)).setFocusable(false);
                ((ImageView) holder.getView(R.id.iv_select)).setClickable(false);
            }
        }

//        for (int i = 0; i < getData().size(); i++) {
        if (bean.isAllSlect()) {
            holder.setGone(R.id.iv_zhutui, true);
            TextView textView = holder.getView(R.id.group_share_zhutui);
            textView.setTextColor(mContext.getResources().getColor(R.color.color_999999));
            textView.setBackgroundResource(R.color.transparent);
        } else {
            holder.setGone(R.id.iv_zhutui, false);
            TextView textView = holder.getView(R.id.group_share_zhutui);
//                textView.setTextColor(R.color.color_ff4050);
            textView.setTextColor(mContext.getResources().getColor(R.color.color_ff4050));
            textView.setBackgroundResource(R.drawable.shape_r20_null_red_ff4050_bold);
        }
//        }


        holder.setOnClickListener(R.id.group_share_zhutui, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.setGone(R.id.iv_zhutui, true);
                for (int i = 0; i < getData().size(); i++) {
                    if (bean == getData().get(i)) {
                        getData().get(i).setAllSlect(true);
                    } else {
                        getData().get(i).setAllSlect(false);
                    }
                }
                notifyDataSetChanged();

            }
        });


        //跳转商品
        holder.getView(R.id.ll_item).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callBackListener != null) {
                    callBackListener.onItemClick(bean);
                }
            }
        });


        //价格
        if (bean.getPrice() != 0) {
            String price = "¥ " + bean.getPrice();
            SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);
            holder.setText(R.id.group_share_price, spanColor);

        } else {
            holder.setText(R.id.group_share_price, "");
        }

        //原价
        TextView originPrice = holder.getView(R.id.group_share_original_price);
        if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
            holder.setTextFormatPriceStrickout(R.id.group_share_original_price, bean.getOriginalPrice());
        } else {
            holder.setText(R.id.group_share_original_price, "");
        }


    }

    private ClickCallBackListener callBackListener;

    public void setClickCallBackListener(ClickCallBackListener listener) {
        this.callBackListener = listener;
    }

    public interface ClickCallBackListener {
        //item点击
        void onItemClick(GoodsSearchBean.ProductList bean);

        //加入购物车成功
        void onAddCartSuccess(GoodsSearchBean.ProductList bean);
    }

    public ArrayList<GoodsSearchBean.ProductList> getSelectData() {
        ArrayList<GoodsSearchBean.ProductList> result = new ArrayList<>();
        List<GoodsSearchBean.ProductList> data = getData();
        for (GoodsSearchBean.ProductList iten : data) {
            if (iten.isSlect()) {
                result.add(iten);
            }
        }
        return result;
    }


}
